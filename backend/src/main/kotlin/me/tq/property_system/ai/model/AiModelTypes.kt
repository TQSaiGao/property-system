package me.tq.property_system.ai.model

data class AiMessage(
    val role: String,
    val content: String? = null,
    val toolCallId: String? = null,
    val toolCalls: List<AiToolCall>? = null,
)

data class AiToolDefinition(
    val name: String,
    val description: String,
    val parameters: Map<String, Any>,
)

data class AiToolCall(
    val id: String,
    val name: String,
    val argumentsJson: String,
)

data class ProviderChatRequest(
    val providerName: String,
    val providerType: String,
    val baseUrl: String,
    val apiKey: String,
    val model: String,
    val temperature: Double,
    val messages: List<AiMessage>,
    val tools: List<AiToolDefinition>,
)

data class ProviderChatResponse(
    val content: String,
    val toolCalls: List<AiToolCall> = emptyList(),
)
