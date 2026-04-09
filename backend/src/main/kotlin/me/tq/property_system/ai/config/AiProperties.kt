package me.tq.property_system.ai.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "ai")
data class AiProperties(
    val enabled: Boolean = true,
    val defaultProvider: String = "qwen",
    val maxToolRoundTrips: Int = 4,
    val streamChunkSize: Int = 12,
    val prompt: Prompt = Prompt(),
    val mcp: Mcp = Mcp(),
    val providers: Map<String, Provider> = emptyMap(),
) {
    data class Prompt(
        val defaultTemplateId: String = "property-assistant",
        val templates: Map<String, String> = emptyMap(),
    )

    data class Mcp(
        val enabled: Boolean = true,
        val apiKey: String = "",
    )

    data class Provider(
        val type: String = "openai-compatible",
        val baseUrl: String = "",
        val apiKey: String = "",
        val model: String = "",
        val timeoutSeconds: Long = 60,
        val temperature: Double = 0.2,
    )
}
