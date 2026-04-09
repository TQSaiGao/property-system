package me.tq.property_system.ai.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import me.tq.property_system.ai.dto.AiChatHistoryResponse
import me.tq.property_system.ai.dto.AiChatHistoryUpsertRequest
import me.tq.property_system.ai.dto.AiChatRequest
import me.tq.property_system.ai.dto.AiChatResponse
import me.tq.property_system.ai.service.AiChatHistoryService
import me.tq.property_system.ai.service.AiChatService
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter

@Tag(name = "AI Chat", description = "AI 对话接口")
@RestController
@RequestMapping("/me/ai/chat")
@SecurityRequirement(name = "bearerAuth")
class AiChatController(
    private val aiChatService: AiChatService,
    private val aiChatHistoryService: AiChatHistoryService,
) {
    @Operation(summary = "Get Chat History")
    @GetMapping("/history")
    fun getHistory(
        @AuthenticationPrincipal principal: UserDetails,
    ): ResponseEntity<AiChatHistoryResponse> = ResponseEntity.ok(
        AiChatHistoryResponse(messages = aiChatHistoryService.loadByUsername(principal.username))
    )

    @Operation(summary = "Save Chat History")
    @PutMapping("/history")
    fun saveHistory(
        @Valid @RequestBody request: AiChatHistoryUpsertRequest,
        @AuthenticationPrincipal principal: UserDetails,
    ): ResponseEntity<Void> {
        aiChatHistoryService.saveByUsername(principal.username, request.messages)
        return ResponseEntity.noContent().build()
    }

    @Operation(summary = "Chat Completion")
    @PostMapping
    fun chat(
        @Valid @RequestBody request: AiChatRequest,
        @AuthenticationPrincipal principal: UserDetails,
    ): ResponseEntity<AiChatResponse> = ResponseEntity.ok(
        aiChatService.chat(request, principal.username)
    )

    @Operation(summary = "Chat Streaming (SSE)")
    @PostMapping("/stream", produces = [MediaType.TEXT_EVENT_STREAM_VALUE])
    fun stream(
        @Valid @RequestBody request: AiChatRequest,
        @AuthenticationPrincipal principal: UserDetails,
    ): SseEmitter {
        val emitter = SseEmitter(0L)
        aiChatService.streamChat(request, principal.username, emitter)
        return emitter
    }
}
