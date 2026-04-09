package me.tq.property_system.ai.model

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import me.tq.property_system.exception.BadRequestException
import me.tq.property_system.exception.UnauthorizedException
import org.slf4j.LoggerFactory
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient

@Component
class OpenAiCompatibleProvider(
    private val objectMapper: ObjectMapper,
) : AiProvider {

    private val logger = LoggerFactory.getLogger(OpenAiCompatibleProvider::class.java)

    override val type: String = "openai-compatible"

    override fun chat(request: ProviderChatRequest): ProviderChatResponse {
        if (request.apiKey.isBlank()) {
            throw UnauthorizedException("AI provider API key is empty: ${request.providerName}")
        }
        if (request.baseUrl.isBlank()) {
            throw BadRequestException("AI provider base url is empty: ${request.providerName}")
        }

        val payload = mutableMapOf<String, Any>(
            "model" to request.model,
            "messages" to request.messages.map { message ->
                mutableMapOf<String, Any?>(
                    "role" to message.role,
                    "content" to message.content,
                ).apply {
                    message.toolCallId?.let { put("tool_call_id", it) }
                    message.toolCalls?.let { calls ->
                        put(
                            "tool_calls",
                            calls.map { call ->
                                mapOf(
                                    "id" to call.id,
                                    "type" to "function",
                                    "function" to mapOf(
                                        "name" to call.name,
                                        "arguments" to call.argumentsJson,
                                    ),
                                )
                            }
                        )
                    }
                }
            },
            "temperature" to request.temperature,
        )

        if (request.tools.isNotEmpty()) {
            payload["tool_choice"] = "auto"
            payload["tools"] = request.tools.map {
                mapOf(
                    "type" to "function",
                    "function" to mapOf(
                        "name" to it.name,
                        "description" to it.description,
                        "parameters" to it.parameters,
                    ),
                )
            }
        }

        val client = RestClient.builder()
            .baseUrl(request.baseUrl.removeSuffix("/"))
            .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer ${request.apiKey}")
            .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
            .build()

        val raw = client.post()
            .uri("/chat/completions")
            .body(payload)
            .retrieve()
            .body(String::class.java)
            ?: throw BadRequestException("Empty model response")

        val root = objectMapper.readTree(raw)
        val message = root.path("choices").path(0).path("message")

        val content = readContent(message.path("content"))
        val toolCalls = readToolCalls(message.path("tool_calls"))
        logger.debug("AI response content length={}, toolCalls={}", content.length, toolCalls.size)

        return ProviderChatResponse(content = content, toolCalls = toolCalls)
    }

    private fun readContent(node: JsonNode): String {
        if (node.isMissingNode || node.isNull) return ""
        if (node.isTextual) return node.asText()
        if (node.isArray) {
            return node.mapNotNull {
                if (it.isTextual) it.asText()
                else it.path("text").takeIf { textNode -> textNode.isTextual }?.asText()
            }.joinToString("")
        }
        return node.toString()
    }

    private fun readToolCalls(node: JsonNode): List<AiToolCall> {
        if (!node.isArray) return emptyList()
        return node.mapNotNull { toolCall ->
            val id = toolCall.path("id").asText("")
            val name = toolCall.path("function").path("name").asText("")
            val args = toolCall.path("function").path("arguments").asText("{}")
            if (id.isBlank() || name.isBlank()) null
            else AiToolCall(id = id, name = name, argumentsJson = args)
        }
    }
}
