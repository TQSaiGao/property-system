package me.tq.property_system.ai.tools

import com.fasterxml.jackson.databind.ObjectMapper
import me.tq.property_system.ai.config.AiPromptConfigService
import me.tq.property_system.service.RepairService
import org.springframework.stereotype.Component

@Component
class SubmitRepairTool(
    private val promptConfigService: AiPromptConfigService,
    private val repairService: RepairService,
    private val objectMapper: ObjectMapper,
) : AgentTool {
    override val name: String = "submit_repair"
    override val description: String
        get() = promptConfigService.submitRepairToolDescription()

    override fun parameters(): Map<String, Any> = mapOf(
        "type" to "object",
        "properties" to mapOf(
            "title" to mapOf(
                "type" to "string",
            ),
            "description" to mapOf(
                "type" to "string",
            ),
            "phone" to mapOf(
                "type" to "string",
            ),
            "priority" to mapOf(
                "type" to "string",
            ),
        ),
        "required" to listOf("title"),
    )

    override fun invoke(argumentsJson: String, context: ToolContext): String {
        val args = objectMapper.readTree(argumentsJson)
        val title = args.path("title").asText("").trim()
        if (title.isBlank()) {
            return """{"ok":false,"error":"title is required"}"""
        }

        val description = args.path("description").asText("").ifBlank { null }
        val phone = args.path("phone").asText("").ifBlank { null }
        val priority = args.path("priority").asText("NORMAL").uppercase()

        val repair = repairService.createRepair(
            title = title,
            description = description,
            status = "PENDING",
            priority = priority,
            handlerId = null,
        )

        return objectMapper.writeValueAsString(
            mapOf(
                "ok" to true,
                "repairId" to repair.id,
                "status" to repair.status,
                "priority" to repair.priority,
                "title" to repair.title,
            )
        )
    }
}
