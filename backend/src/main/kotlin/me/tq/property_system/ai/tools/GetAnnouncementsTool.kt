package me.tq.property_system.ai.tools

import com.fasterxml.jackson.databind.ObjectMapper
import me.tq.property_system.ai.config.AiPromptConfigService
import me.tq.property_system.service.AnnouncementService
import org.springframework.stereotype.Component

@Component
class GetAnnouncementsTool(
    private val promptConfigService: AiPromptConfigService,
    private val announcementService: AnnouncementService,
    private val objectMapper: ObjectMapper,
) : AgentTool {
    override val name: String = "get_announcements"
    override val description: String
        get() = promptConfigService.getAnnouncementsToolDescription()

    override fun parameters(): Map<String, Any> = mapOf(
        "type" to "object",
        "properties" to mapOf(
            "keyword" to mapOf(
                "type" to "string",
            ),
            "limit" to mapOf(
                "type" to "integer",
            ),
        ),
    )

    override fun invoke(argumentsJson: String, context: ToolContext): String {
        val args = objectMapper.readTree(argumentsJson)
        val keyword = args.path("keyword").asText("").ifBlank { null }
        val limit = args.path("limit").asInt(5).coerceIn(1, 20)

        val items = if (keyword.isNullOrBlank()) announcementService.getAllAnnouncements()
        else announcementService.searchAnnouncements(keyword)

        val result = items.take(limit).map {
            mapOf(
                "id" to it.id,
                "title" to it.title,
                "type" to it.type,
                "publishedAt" to it.publishedAt,
                "content" to it.content.take(240),
            )
        }

        return objectMapper.writeValueAsString(
            mapOf(
                "ok" to true,
                "count" to result.size,
                "announcements" to result,
            )
        )
    }
}
