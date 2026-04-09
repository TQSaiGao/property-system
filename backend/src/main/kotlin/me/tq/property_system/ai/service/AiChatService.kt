package me.tq.property_system.ai.service

import me.tq.property_system.ai.config.AiProperties
import me.tq.property_system.ai.config.AiRuntimeConfigService
import me.tq.property_system.ai.dto.AiChatRequest
import me.tq.property_system.ai.dto.AiChatResponse
import me.tq.property_system.ai.model.AiMessage
import me.tq.property_system.ai.model.AiToolCall
import me.tq.property_system.ai.model.AiProviderRouter
import me.tq.property_system.ai.model.ProviderChatRequest
import me.tq.property_system.ai.prompt.PromptManager
import me.tq.property_system.ai.tools.ToolContext
import me.tq.property_system.ai.tools.ToolRegistry
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.stereotype.Service
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter
import java.util.UUID
import java.util.concurrent.Executor

@Service
class AiChatService(
    private val aiProperties: AiProperties,
    private val runtimeConfigService: AiRuntimeConfigService,
    private val promptManager: PromptManager,
    private val toolRegistry: ToolRegistry,
    private val providerRouter: AiProviderRouter,
    @Qualifier("aiStreamExecutor")
    private val aiStreamExecutor: Executor,
) {
    private val logger = LoggerFactory.getLogger(AiChatService::class.java)

    fun chat(request: AiChatRequest, username: String): AiChatResponse {
        val runtime = resolveRuntime(request)
        val content = runConversation(
            request = request,
            username = username,
            onToolCall = { _, _ -> },
            onToolResult = { _, _ -> },
            onFinalChunk = { _ -> },
        )
        return AiChatResponse(
            message = content,
            provider = runtime.providerName,
            model = runtime.model,
        )
    }

    fun streamChat(request: AiChatRequest, username: String, emitter: SseEmitter) {
        val streamId = UUID.randomUUID().toString().take(8)
        logger.info("AI stream start: streamId={}, username={}", streamId, username)
        aiStreamExecutor.execute {
            try {
                val runtime = resolveRuntime(request)
                val fullText = runConversation(
                    request = request,
                    username = username,
                    onToolCall = { toolName, args ->
                        logger.info(
                            "AI stream tool_call: streamId={}, tool={}, args={}",
                            streamId,
                            toolName,
                            args.safeSnippet(),
                        )
                        sendEvent(
                            emitter,
                            "tool_call",
                            mapOf("name" to toolName, "arguments" to args),
                        )
                    },
                    onToolResult = { toolName, result ->
                        logger.info(
                            "AI stream tool_result: streamId={}, tool={}, result={}",
                            streamId,
                            toolName,
                            result.safeSnippet(),
                        )
                        sendEvent(
                            emitter,
                            "tool_result",
                            mapOf("name" to toolName, "result" to result),
                        )
                    },
                    onFinalChunk = { chunk ->
                        sendEvent(emitter, "delta", mapOf("text" to chunk))
                    },
                )
                sendEvent(
                    emitter,
                    "done",
                    mapOf(
                        "provider" to runtime.providerName,
                        "model" to runtime.model,
                        "text" to fullText,
                    ),
                )
                logger.info("AI stream done: streamId={}, textLength={}", streamId, fullText.length)
                emitter.complete()
            } catch (ex: Exception) {
                logger.error("AI stream failed: streamId={}", streamId, ex)
                runCatching {
                    sendEvent(
                        emitter,
                        "error",
                        mapOf("message" to (ex.message ?: "AI stream failed")),
                    )
                }
                emitter.completeWithError(ex)
            }
        }
    }

    private fun runConversation(
        request: AiChatRequest,
        username: String,
        onToolCall: (toolName: String, argsJson: String) -> Unit,
        onToolResult: (toolName: String, result: String) -> Unit,
        onFinalChunk: (chunk: String) -> Unit,
    ): String {
        val runtime = resolveRuntime(request)
        val messages = mutableListOf<AiMessage>()

        val systemPrompt = promptManager.resolve(
            mapOf(
                "locale" to normalizeLocale(request.locale),
                "reply_language" to resolveReplyLanguage(request.locale),
            )
        )
        val languageInstruction = buildLanguageInstruction(request.locale)
        messages += AiMessage(role = "system", content = systemPrompt)
        messages += AiMessage(role = "system", content = languageInstruction)

        request.history
            .filter { it.role == "user" || it.role == "assistant" }
            .forEach { messages += AiMessage(role = it.role, content = it.content) }
        messages += AiMessage(role = "user", content = request.message)

        repeat(aiProperties.maxToolRoundTrips.coerceAtLeast(1)) {
            val response = providerRouter.chat(
                ProviderChatRequest(
                    providerName = runtime.providerName,
                    providerType = runtime.providerType,
                    baseUrl = runtime.baseUrl,
                    apiKey = runtime.apiKey,
                    model = runtime.model,
                    temperature = runtime.temperature,
                    messages = messages.toList(),
                    tools = toolRegistry.definitions(),
                )
            )

            if (response.toolCalls.isEmpty()) {
                val finalText = response.content.ifBlank { "No response content." }
                streamByChunks(finalText, onFinalChunk)
                return finalText
            }

            messages += AiMessage(
                role = "assistant",
                content = response.content.ifBlank { null },
                toolCalls = response.toolCalls,
            )
            response.toolCalls.forEach { toolCall ->
                onToolCall(toolCall.name, toolCall.argumentsJson)
                val toolResult = invokeTool(toolCall, username)
                onToolResult(toolCall.name, toolResult)
                messages += AiMessage(
                    role = "tool",
                    toolCallId = toolCall.id,
                    content = toolResult,
                )
            }
        }

        val fallback = "Tool round-trip limit exceeded. Please retry with a simpler request."
        streamByChunks(fallback, onFinalChunk)
        return fallback
    }

    private fun invokeTool(toolCall: AiToolCall, username: String): String {
        return runCatching {
            toolRegistry.invoke(
                toolName = toolCall.name,
                argumentsJson = toolCall.argumentsJson,
                context = ToolContext(username = username),
            )
        }.getOrElse { ex ->
            """{"ok":false,"error":"${ex.message ?: "tool invoke failed"}"}"""
        }
    }

    private fun streamByChunks(text: String, onChunk: (chunk: String) -> Unit) {
        text.chunked(aiProperties.streamChunkSize.coerceAtLeast(1)).forEach(onChunk)
    }

    private fun sendEvent(emitter: SseEmitter, event: String, data: Any) {
        emitter.send(
            SseEmitter.event()
                .name(event)
                .data(data)
        )
    }

    private fun resolveRuntime(request: AiChatRequest): RuntimeConfig {
        val providerName = request.provider?.ifBlank { null } ?: runtimeConfigService.defaultProvider()
        val providerType = runtimeConfigService.providerType()
        val baseUrl = runtimeConfigService.baseUrl()
        val apiKey = runtimeConfigService.apiKey()
        val model = request.model?.ifBlank { null } ?: runtimeConfigService.defaultModel()
        val temperature = request.temperature ?: runtimeConfigService.defaultTemperature()
        return RuntimeConfig(
            providerName = providerName,
            providerType = providerType,
            baseUrl = baseUrl,
            apiKey = apiKey,
            model = model,
            temperature = temperature,
        )
    }

    private fun normalizeLocale(locale: String?): String {
        val value = locale?.trim()?.lowercase().orEmpty()
        if (value.isBlank()) return "zh-cn"
        return value
    }

    private fun resolveReplyLanguage(locale: String?): String {
        val normalized = normalizeLocale(locale)
        return when {
            normalized.startsWith("en") -> "English"
            normalized.startsWith("zh") -> "简体中文"
            else -> "简体中文"
        }
    }

    private fun buildLanguageInstruction(locale: String?): String {
        return when (resolveReplyLanguage(locale)) {
            "English" -> "You must answer in English and keep the response language consistent."
            else -> "你必须使用简体中文回答，并保持全程语言一致。"
        }
    }

    private data class RuntimeConfig(
        val providerName: String,
        val providerType: String,
        val baseUrl: String,
        val apiKey: String,
        val model: String,
        val temperature: Double,
    )

    private fun String.safeSnippet(maxLen: Int = 400): String {
        if (length <= maxLen) return this
        return take(maxLen) + "...(truncated)"
    }
}
