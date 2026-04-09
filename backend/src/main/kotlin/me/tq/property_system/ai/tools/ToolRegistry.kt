package me.tq.property_system.ai.tools

import me.tq.property_system.ai.model.AiToolDefinition
import me.tq.property_system.exception.BadRequestException
import org.springframework.stereotype.Component

@Component
class ToolRegistry(private val tools: List<AgentTool>) {

    fun definitions(): List<AiToolDefinition> = tools.map {
        AiToolDefinition(
            name = it.name,
            description = it.description,
            parameters = it.parameters(),
        )
    }

    fun invoke(toolName: String, argumentsJson: String, context: ToolContext): String {
        val tool = tools.firstOrNull { it.name == toolName }
            ?: throw BadRequestException("Tool not found: $toolName")
        return tool.invoke(argumentsJson, context)
    }
}
