package me.tq.property_system.ai.service

import me.tq.property_system.ai.config.AiRuntimeConfigService
import me.tq.property_system.ai.model.AiMessage
import me.tq.property_system.ai.model.AiProviderRouter
import me.tq.property_system.ai.model.ProviderChatRequest
import me.tq.property_system.repository.AppConfigRepository
import me.tq.property_system.repository.RepairRepository
import me.tq.property_system.service.AppConfigService
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.stereotype.Service
import java.util.concurrent.Executor

@Service("aiRepairClassifyService")
class AiRepairClassifyService(
    private val appConfigRepository: AppConfigRepository,
    private val runtimeConfigService: AiRuntimeConfigService,
    private val providerRouter: AiProviderRouter,
    private val repairRepository: RepairRepository,
    private val visionService: AiVisionService,
    @Qualifier("aiStreamExecutor") private val executor: Executor,
) {
    private val logger = LoggerFactory.getLogger(AiRepairClassifyService::class.java)

    fun classifyAsync(repairId: Long, title: String, description: String?, imageUrl: String?) {
        executor.execute {
            try {
                if (!imageUrl.isNullOrBlank()) {
                    val result = visionService.analyzeImage(imageUrl)
                    if (result != null) {
                        repairRepository.updateAiFields(repairId, result.category, result.priorityHint, "DONE")
                        logger.info("Vision analysis done: repairId={}, category={}, priority={}", repairId, result.category, result.priorityHint)
                        return@execute
                    }
                    // Vision returned null — fall through to text classify, mark FAILED
                    repairRepository.updateAiVisionStatus(repairId, "FAILED")
                    logger.warn("Vision analysis returned null, falling back to text classify: repairId={}", repairId)
                }
                val category = classifyText(title, description)
                if (!category.isNullOrBlank()) {
                    repairRepository.updateAiFields(repairId, category, null)
                    logger.info("Repair classified: repairId={}, category={}", repairId, category)
                } else if (imageUrl.isNullOrBlank()) {
                    // No image and no text classify result — mark skipped
                    repairRepository.updateAiVisionStatus(repairId, "SKIPPED")
                }
            } catch (ex: Exception) {
                logger.warn("Repair AI classify failed: repairId={}, error={}", repairId, ex.message)
                repairRepository.updateAiVisionStatus(repairId, "FAILED")
            }
        }
    }

    private fun classifyText(title: String, description: String?): String? {
        val enabled = appConfigRepository.get(AppConfigService.KEY_AI_REPAIR_CLASSIFY_ENABLED)
            ?.trim()?.toBoolean() ?: true
        if (!enabled) return null

        val promptTemplate = appConfigRepository.get(AppConfigService.KEY_AI_REPAIR_CLASSIFY_PROMPT)
            ?.trim().orEmpty()
        if (promptTemplate.isBlank()) return null

        val combinedDesc = listOfNotNull(title, description?.ifBlank { null }).joinToString(" - ")
        val prompt = promptTemplate.replace("{描述}", combinedDesc)

        val response = providerRouter.chat(
            ProviderChatRequest(
                providerName = runtimeConfigService.defaultProvider(),
                providerType = runtimeConfigService.providerType(),
                baseUrl = runtimeConfigService.baseUrl(),
                apiKey = runtimeConfigService.apiKey(),
                model = runtimeConfigService.defaultModel(),
                temperature = 0.1,
                messages = listOf(AiMessage(role = "user", content = prompt)),
                tools = emptyList(),
            )
        )
        return response.content.trim().ifBlank { null }
    }
}
