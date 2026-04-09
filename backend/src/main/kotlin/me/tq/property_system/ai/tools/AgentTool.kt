package me.tq.property_system.ai.tools

data class ToolContext(
    val username: String? = null,
)

interface AgentTool {
    val name: String
    val description: String

    fun parameters(): Map<String, Any>

    fun invoke(argumentsJson: String, context: ToolContext): String
}
