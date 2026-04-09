package me.tq.property_system.ai.config

import me.tq.property_system.exception.BadRequestException
import me.tq.property_system.repository.AppConfigRepository
import me.tq.property_system.service.AppConfigService
import org.springframework.stereotype.Service

@Service
class AiPromptConfigService(
    private val appConfigRepository: AppConfigRepository,
) {
    fun systemPrompt(): String = requiredPrompt(AppConfigService.KEY_AI_SYSTEM_PROMPT, "ai_system_prompt")

    fun getOwnerFeesToolDescription(): String =
        requiredPrompt(AppConfigService.KEY_AI_TOOL_GET_OWNER_FEES_DESC, "ai_tool_get_owner_fees_desc")

    fun submitRepairToolDescription(): String =
        requiredPrompt(AppConfigService.KEY_AI_TOOL_SUBMIT_REPAIR_DESC, "ai_tool_submit_repair_desc")

    fun getAnnouncementsToolDescription(): String =
        requiredPrompt(AppConfigService.KEY_AI_TOOL_GET_ANNOUNCEMENTS_DESC, "ai_tool_get_announcements_desc")

    private fun requiredPrompt(key: String, displayName: String): String {
        val value = appConfigRepository.get(key)?.trim().orEmpty()
        if (value.isBlank()) {
            throw BadRequestException("AI prompt '$displayName' is empty in app_config")
        }
        return value
    }
}
