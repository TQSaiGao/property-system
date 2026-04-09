package me.tq.property_system.ai.dto

data class AiChatPersistedMessage(
    val id: Long,
    val role: String,
    val text: String,
    val time: String,
)

data class AiChatHistoryResponse(
    val messages: List<AiChatPersistedMessage>,
)

data class AiChatHistoryUpsertRequest(
    val messages: List<AiChatPersistedMessage> = emptyList(),
)
