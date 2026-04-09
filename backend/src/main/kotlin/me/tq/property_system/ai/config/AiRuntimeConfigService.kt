package me.tq.property_system.ai.config

import me.tq.property_system.exception.BadRequestException
import me.tq.property_system.exception.UnauthorizedException
import me.tq.property_system.repository.AppConfigRepository
import me.tq.property_system.service.AppConfigService
import org.springframework.stereotype.Service

@Service
class AiRuntimeConfigService(
    private val appConfigRepository: AppConfigRepository,
) {

    fun defaultProvider(): String = requiredText(
        AppConfigService.KEY_AI_DEFAULT_PROVIDER,
        "ai_default_provider",
    )

    fun providerType(): String = requiredText(
        AppConfigService.KEY_AI_PROVIDER_TYPE,
        "ai_provider_type",
    )

    fun baseUrl(): String = requiredText(
        AppConfigService.KEY_AI_BASE_URL,
        "ai_base_url",
    )

    fun apiKey(): String {
        val value = appConfigRepository.get(AppConfigService.KEY_AI_API_KEY)?.trim().orEmpty()
        if (value.isBlank()) throw UnauthorizedException("ai_api_key is empty in app_config")
        return value
    }

    fun defaultModel(): String = requiredText(
        AppConfigService.KEY_AI_DEFAULT_MODEL,
        "ai_default_model",
    )

    fun defaultTemperature(): Double {
        val value = appConfigRepository.get(AppConfigService.KEY_AI_DEFAULT_TEMPERATURE)?.trim().orEmpty()
        val parsed = value.toDoubleOrNull() ?: throw BadRequestException("ai_default_temperature is invalid in app_config")
        if (parsed < 0.0 || parsed > 2.0) throw BadRequestException("ai_default_temperature must be within [0, 2]")
        return parsed
    }

    private fun requiredText(key: String, displayName: String): String {
        val value = appConfigRepository.get(key)?.trim().orEmpty()
        if (value.isBlank()) throw BadRequestException("$displayName is empty in app_config")
        return value
    }
}
