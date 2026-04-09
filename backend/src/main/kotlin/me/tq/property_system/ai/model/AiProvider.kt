package me.tq.property_system.ai.model

interface AiProvider {
    val type: String

    fun chat(request: ProviderChatRequest): ProviderChatResponse
}
