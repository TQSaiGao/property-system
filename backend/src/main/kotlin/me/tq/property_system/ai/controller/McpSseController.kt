package me.tq.property_system.ai.controller

import com.fasterxml.jackson.databind.ObjectMapper
import io.swagger.v3.oas.annotations.Hidden
import me.tq.property_system.ai.config.AiProperties
import me.tq.property_system.ai.tools.ToolContext
import me.tq.property_system.ai.tools.ToolRegistry
import org.slf4j.LoggerFactory
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter
import java.util.UUID

/**
 * MCP HTTP+SSE Transport (spec 2024-11-05)
 *
 * 外部 AI 客户端（Chatwise / OpenClaw 等）接入步骤：
 * 1. GET  /api/mcp/sse             — 建立 SSE 长连接，收到 endpoint 事件后获得 POST URL
 * 2. POST /api/mcp/messages?sessionId=xxx — 发送 JSON-RPC 请求，结果通过 SSE 推送回来
 *
 * 同时保留原有 POST /api/mcp 直连模式（[McpController]）。
 */
@Hidden
@RestController
@RequestMapping("/mcp")
class McpSseController(
    private val aiProperties: AiProperties,
    private val toolRegistry: ToolRegistry,
    private val objectMapper: ObjectMapper,
    private val sessionRegistry: McpSessionRegistry,
) {
    private val logger = LoggerFactory.getLogger(McpSseController::class.java)

    /**
     * SSE endpoint — client connects here first.
     * Server sends `event: endpoint` with the POST URL, then keeps the connection alive.
     */
    @GetMapping("/sse", produces = [MediaType.TEXT_EVENT_STREAM_VALUE])
    fun sse(
        @RequestHeader("X-MCP-API-Key", required = false) apiKey: String?,
    ): SseEmitter {
        if (!aiProperties.mcp.enabled) {
            val e = SseEmitter(0L)
            e.completeWithError(RuntimeException("MCP server disabled"))
            return e
        }
        if (aiProperties.mcp.apiKey.isNotBlank() && aiProperties.mcp.apiKey != apiKey) {
            val e = SseEmitter(0L)
            e.completeWithError(RuntimeException("Invalid MCP API key"))
            return e
        }

        val sessionId = UUID.randomUUID().toString()
        val emitter = SseEmitter(3_600_000L) // 1 hour

        sessionRegistry.register(sessionId, emitter)
        emitter.onCompletion { sessionRegistry.remove(sessionId) }
        emitter.onTimeout { sessionRegistry.remove(sessionId) }
        emitter.onError { sessionRegistry.remove(sessionId) }

        // Notify client of the POST endpoint for this session
        emitter.send(
            SseEmitter.event()
                .name("endpoint")
                .data("/mcp/messages?sessionId=$sessionId")
        )
        logger.info("MCP SSE session opened: sessionId={}, activeSessions={}", sessionId, sessionRegistry.activeCount())
        return emitter
    }

    /**
     * JSON-RPC POST endpoint for SSE-connected clients.
     * Processes the request and pushes the result back through the SSE connection.
     */
    @PostMapping("/messages")
    fun messages(
        @RequestParam sessionId: String,
        @RequestBody request: McpRequest,
        @RequestHeader("X-MCP-API-Key", required = false) apiKey: String?,
    ): ResponseEntity<Void> {
        if (!aiProperties.mcp.enabled) {
            return ResponseEntity.notFound().build()
        }
        if (aiProperties.mcp.apiKey.isNotBlank() && aiProperties.mcp.apiKey != apiKey) {
            return ResponseEntity.status(401).build()
        }
        val emitter = sessionRegistry.get(sessionId)
            ?: return ResponseEntity.notFound().build()

        val result = processRequest(request)
        runCatching {
            emitter.send(
                SseEmitter.event()
                    .name("message")
                    .data(objectMapper.writeValueAsString(result))
            )
        }.onFailure {
            logger.warn("Failed to send MCP SSE message: sessionId={}, error={}", sessionId, it.message)
            sessionRegistry.remove(sessionId)
        }
        return ResponseEntity.accepted().build()
    }

    private fun processRequest(request: McpRequest): Map<String, Any?> = runCatching {
        when (request.method) {
            "initialize" -> ok(
                request.id,
                mapOf(
                    "protocolVersion" to "2024-11-05",
                    "serverInfo" to mapOf("name" to "tq-property-mcp", "version" to "0.1.0"),
                    "capabilities" to mapOf("tools" to mapOf("listChanged" to false)),
                ),
            )

            "notifications/initialized" -> ok(request.id, mapOf<String, Any>())

            "tools/list" -> ok(
                request.id,
                mapOf(
                    "tools" to toolRegistry.definitions().map {
                        mapOf(
                            "name" to it.name,
                            "description" to it.description,
                            "inputSchema" to it.parameters,
                        )
                    }
                )
            )

            "tools/call" -> {
                val name = request.params["name"]?.toString().orEmpty()
                val args = request.params["arguments"] ?: emptyMap<String, Any?>()
                val argsJson = if (args is String) args else objectMapper.writeValueAsString(args)
                val result = toolRegistry.invoke(name, argsJson, ToolContext(username = null))
                ok(
                    request.id,
                    mapOf(
                        "content" to listOf(mapOf("type" to "text", "text" to result))
                    )
                )
            }

            else -> error(request.id, -32601, "Method not found: ${request.method}")
        }
    }.fold(
        onSuccess = { it },
        onFailure = { error(request.id, -32000, it.message ?: "MCP error") }
    )

    private fun ok(id: Any?, result: Any): Map<String, Any?> =
        mapOf("jsonrpc" to "2.0", "id" to id, "result" to result)

    private fun error(id: Any?, code: Int, message: String): Map<String, Any?> =
        mapOf(
            "jsonrpc" to "2.0",
            "id" to id,
            "error" to mapOf("code" to code, "message" to message),
        )
}
