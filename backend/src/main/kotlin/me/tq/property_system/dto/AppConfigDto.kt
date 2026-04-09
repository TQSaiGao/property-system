package me.tq.property_system.dto

data class AppConfigResponse(
        val allowPhoneRegister: Boolean,
        val allowUsernameRegister: Boolean,
        val allowAccountRecovery: Boolean,
        val allowWechatLogin: Boolean
)

data class AiPublicConfigResponse(
        val quickTips: List<String>
)

data class AiAdminConfigResponse(
        val defaultProvider: String,
        val providerType: String,
        val baseUrl: String,
        val apiKey: String,
        val defaultModel: String,
        val defaultTemperature: Double,
        val systemPrompt: String,
        val quickTips: List<String>,
        val toolGetOwnerFeesDesc: String,
        val toolSubmitRepairDesc: String,
        val toolGetAnnouncementsDesc: String,
        val repairClassifyEnabled: Boolean,
        val repairClassifyPrompt: String,
        val embeddingModel: String,
        val visionEnabled: Boolean,
        val visionModel: String,
)

data class SetConfigRequest(
        val value: String
)
