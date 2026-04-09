package me.tq.property_system.ai.model

import me.tq.property_system.exception.BadRequestException
import org.springframework.stereotype.Component

@Component
class AiProviderRouter(
    private val providers: List<AiProvider>,
) {

    fun chat(request: ProviderChatRequest): ProviderChatResponse {
        val provider = providers.firstOrNull { it.type == request.providerType }
            ?: throw BadRequestException("AI provider type not supported: ${request.providerType}")

        return provider.chat(request)
    }
}
