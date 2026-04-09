package me.tq.property_system.ai.dto

import jakarta.validation.constraints.NotBlank

data class AiChatRequest(
    @field:NotBlank
    val message: String,
    val history: List<AiChatHistoryMessage> = emptyList(),
    val locale: String? = null,
    val provider: String? = null,
    val model: String? = null,
    val temperature: Double? = null,
)

data class AiChatHistoryMessage(
    val role: String,
    val content: String,
)

data class AiChatResponse(
    val message: String,
    val provider: String,
    val model: String,
)
