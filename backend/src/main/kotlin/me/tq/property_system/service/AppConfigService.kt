package me.tq.property_system.service

import com.fasterxml.jackson.databind.ObjectMapper
import me.tq.property_system.dto.AiAdminConfigResponse
import me.tq.property_system.dto.AiPublicConfigResponse
import me.tq.property_system.dto.AppConfigResponse
import me.tq.property_system.exception.BadRequestException
import me.tq.property_system.repository.AppConfigRepository
import org.springframework.stereotype.Service

@Service
class AppConfigService(
    private val configRepository: AppConfigRepository,
    private val objectMapper: ObjectMapper,
) {

    companion object {
        const val KEY_ALLOW_PHONE_REGISTER = "allow_phone_register"
        const val KEY_ALLOW_USERNAME_REGISTER = "allow_username_register"
        const val KEY_ALLOW_ACCOUNT_RECOVERY = "allow_account_recovery"
        const val KEY_ALLOW_WECHAT_LOGIN = "allow_wechat_login"

        const val KEY_AI_DEFAULT_PROVIDER = "ai_default_provider"
        const val KEY_AI_PROVIDER_TYPE = "ai_provider_type"
        const val KEY_AI_BASE_URL = "ai_base_url"
        const val KEY_AI_API_KEY = "ai_api_key"
        const val KEY_AI_DEFAULT_MODEL = "ai_default_model"
        const val KEY_AI_DEFAULT_TEMPERATURE = "ai_default_temperature"
        const val KEY_AI_SYSTEM_PROMPT = "ai_system_prompt"
        const val KEY_AI_QUICK_TIPS = "ai_quick_tips"
        const val KEY_AI_TOOL_GET_OWNER_FEES_DESC = "ai_tool_get_owner_fees_desc"
        const val KEY_AI_TOOL_SUBMIT_REPAIR_DESC = "ai_tool_submit_repair_desc"
        const val KEY_AI_TOOL_GET_ANNOUNCEMENTS_DESC = "ai_tool_get_announcements_desc"

        // AI-2: repair classification
        const val KEY_AI_REPAIR_CLASSIFY_ENABLED = "ai_repair_classify_enabled"
        const val KEY_AI_REPAIR_CLASSIFY_PROMPT = "ai_repair_classify_prompt"

        // AI-3: semantic search
        const val KEY_AI_EMBEDDING_MODEL = "ai_embedding_model"

        // AI-4: vision analysis
        const val KEY_AI_VISION_ENABLED = "ai_vision_enabled"
        const val KEY_AI_VISION_MODEL = "ai_vision_model"

        private val BOOLEAN_KEYS = setOf(
            KEY_ALLOW_PHONE_REGISTER,
            KEY_ALLOW_USERNAME_REGISTER,
            KEY_ALLOW_ACCOUNT_RECOVERY,
            KEY_ALLOW_WECHAT_LOGIN,
            KEY_AI_REPAIR_CLASSIFY_ENABLED,
            KEY_AI_VISION_ENABLED,
        )

        private val TEXT_KEYS = setOf(
            KEY_AI_DEFAULT_PROVIDER,
            KEY_AI_PROVIDER_TYPE,
            KEY_AI_BASE_URL,
            KEY_AI_API_KEY,
            KEY_AI_DEFAULT_MODEL,
            KEY_AI_SYSTEM_PROMPT,
            KEY_AI_QUICK_TIPS,
            KEY_AI_TOOL_GET_OWNER_FEES_DESC,
            KEY_AI_TOOL_SUBMIT_REPAIR_DESC,
            KEY_AI_TOOL_GET_ANNOUNCEMENTS_DESC,
            KEY_AI_REPAIR_CLASSIFY_PROMPT,
            KEY_AI_EMBEDDING_MODEL,
            KEY_AI_VISION_MODEL,
        )

        val VALID_KEYS = BOOLEAN_KEYS + TEXT_KEYS + setOf(KEY_AI_DEFAULT_TEMPERATURE)
    }

    fun getAppConfig(): AppConfigResponse {
        val configs = configRepository.getAll()
        return AppConfigResponse(
            allowPhoneRegister = configs[KEY_ALLOW_PHONE_REGISTER]?.toBoolean() ?: true,
            allowUsernameRegister = configs[KEY_ALLOW_USERNAME_REGISTER]?.toBoolean() ?: true,
            allowAccountRecovery = configs[KEY_ALLOW_ACCOUNT_RECOVERY]?.toBoolean() ?: true,
            allowWechatLogin = configs[KEY_ALLOW_WECHAT_LOGIN]?.toBoolean() ?: true,
        )
    }

    fun getAiPublicConfig(): AiPublicConfigResponse {
        val configs = configRepository.getAll()
        return AiPublicConfigResponse(
            quickTips = parseQuickTips(configs[KEY_AI_QUICK_TIPS]),
        )
    }

    fun getAiAdminConfig(): AiAdminConfigResponse {
        val configs = configRepository.getAll()
        return AiAdminConfigResponse(
            defaultProvider = configs[KEY_AI_DEFAULT_PROVIDER].orEmpty(),
            providerType = configs[KEY_AI_PROVIDER_TYPE].orEmpty(),
            baseUrl = configs[KEY_AI_BASE_URL].orEmpty(),
            apiKey = configs[KEY_AI_API_KEY].orEmpty(),
            defaultModel = configs[KEY_AI_DEFAULT_MODEL].orEmpty(),
            defaultTemperature = configs[KEY_AI_DEFAULT_TEMPERATURE]?.toDoubleOrNull() ?: 0.2,
            systemPrompt = configs[KEY_AI_SYSTEM_PROMPT].orEmpty(),
            quickTips = parseQuickTips(configs[KEY_AI_QUICK_TIPS]),
            toolGetOwnerFeesDesc = configs[KEY_AI_TOOL_GET_OWNER_FEES_DESC].orEmpty(),
            toolSubmitRepairDesc = configs[KEY_AI_TOOL_SUBMIT_REPAIR_DESC].orEmpty(),
            toolGetAnnouncementsDesc = configs[KEY_AI_TOOL_GET_ANNOUNCEMENTS_DESC].orEmpty(),
            repairClassifyEnabled = configs[KEY_AI_REPAIR_CLASSIFY_ENABLED]?.toBoolean() ?: true,
            repairClassifyPrompt = configs[KEY_AI_REPAIR_CLASSIFY_PROMPT].orEmpty(),
            embeddingModel = configs[KEY_AI_EMBEDDING_MODEL].orEmpty(),
            visionEnabled = configs[KEY_AI_VISION_ENABLED]?.toBoolean() ?: true,
            visionModel = configs[KEY_AI_VISION_MODEL].orEmpty(),
        )
    }

    fun setConfig(key: String, value: String): Boolean {
        if (key !in VALID_KEYS) throw BadRequestException("Invalid config key: $key")

        when {
            key in BOOLEAN_KEYS -> validateBoolean(key, value)
            key == KEY_AI_DEFAULT_TEMPERATURE -> validateTemperature(value)
            key == KEY_AI_PROVIDER_TYPE -> validateProviderType(value)
            key == KEY_AI_BASE_URL -> validateBaseUrl(value)
            key == KEY_AI_QUICK_TIPS -> parseQuickTips(value)
            key in TEXT_KEYS -> Unit
        }
        return configRepository.set(key, value)
    }

    private fun validateBoolean(key: String, value: String) {
        if (value != "true" && value != "false") {
            throw BadRequestException("Config '$key' must be 'true' or 'false'")
        }
    }

    private fun validateTemperature(value: String) {
        val temp = value.toDoubleOrNull() ?: throw BadRequestException("ai_default_temperature must be a number")
        if (temp < 0.0 || temp > 2.0) {
            throw BadRequestException("ai_default_temperature must be within [0, 2]")
        }
    }

    private fun validateProviderType(value: String) {
        if (value.trim() != "openai-compatible") {
            throw BadRequestException("ai_provider_type currently only supports 'openai-compatible'")
        }
    }

    private fun validateBaseUrl(value: String) {
        val v = value.trim()
        if (!v.startsWith("http://") && !v.startsWith("https://")) {
            throw BadRequestException("ai_base_url must start with http:// or https://")
        }
    }

    private fun parseQuickTips(value: String?): List<String> {
        if (value.isNullOrBlank()) return emptyList()
        val node = objectMapper.readTree(value)
        if (!node.isArray) throw BadRequestException("ai_quick_tips must be a JSON array")
        return node.map { it.asText("").trim() }.filter { it.isNotBlank() }
    }
}
