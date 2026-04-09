package me.tq.property_system.ai.controller

import com.fasterxml.jackson.databind.ObjectMapper
import io.swagger.v3.oas.annotations.Hidden
import me.tq.property_system.ai.config.AiProperties
import me.tq.property_system.ai.tools.ToolContext
import me.tq.property_system.ai.tools.ToolRegistry
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

data class McpRequest(
    val jsonrpc: String = "2.0",
    val id: Any? = null,
    val method: String,
    val params: Map<String, Any?> = emptyMap(),
)

@Hidden
@RestController
@RequestMapping("/mcp")
class McpController(
    private val aiProperties: AiProperties,
    private val toolRegistry: ToolRegistry,
    private val objectMapper: ObjectMapper,
) {
    @PostMapping
    fun call(
        @RequestBody request: McpRequest,
        @RequestHeader("X-MCP-API-Key", required = false) apiKey: String?,
    ): ResponseEntity<Map<String, Any?>> {
        if (!aiProperties.mcp.enabled) {
            return ResponseEntity.status(404).body(error(request.id, -32004, "MCP server disabled"))
        }
        if (aiProperties.mcp.apiKey.isNotBlank() && aiProperties.mcp.apiKey != apiKey) {
            return ResponseEntity.status(401).body(error(request.id, -32001, "Invalid MCP API key"))
        }

        return runCatching {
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
                            "content" to listOf(
                                mapOf(
                                    "type" to "text",
                                    "text" to result,
                                )
                            )
                        )
                    )
                }

                else -> error(request.id, -32601, "Method not found: ${request.method}")
            }
        }.fold(
            onSuccess = { ResponseEntity.ok(it) },
            onFailure = {
                ResponseEntity.badRequest().body(error(request.id, -32000, it.message ?: "MCP error"))
            }
        )
    }

    private fun ok(id: Any?, result: Any): Map<String, Any?> =
        mapOf("jsonrpc" to "2.0", "id" to id, "result" to result)

    private fun error(id: Any?, code: Int, message: String): Map<String, Any?> =
        mapOf(
            "jsonrpc" to "2.0",
            "id" to id,
            "error" to mapOf(
                "code" to code,
                "message" to message,
            ),
        )
}
