package me.tq.property_system.ai.tools

import com.fasterxml.jackson.databind.ObjectMapper
import me.tq.property_system.ai.config.AiPromptConfigService
import me.tq.property_system.jooq.tables.Owners.Companion.OWNERS
import me.tq.property_system.jooq.tables.Users.Companion.USERS
import me.tq.property_system.service.FeeService
import org.jooq.DSLContext
import org.springframework.stereotype.Component

@Component
class GetOwnerFeesTool(
    private val promptConfigService: AiPromptConfigService,
    private val dsl: DSLContext,
    private val feeService: FeeService,
    private val objectMapper: ObjectMapper,
) : AgentTool {
    override val name: String = "get_owner_fees"
    override val description: String
        get() = promptConfigService.getOwnerFeesToolDescription()

    override fun parameters(): Map<String, Any> = mapOf(
        "type" to "object",
        "properties" to mapOf(
            "phone" to mapOf(
                "type" to "string",
            ),
        ),
        "required" to listOf("phone"),
    )

    override fun invoke(argumentsJson: String, context: ToolContext): String {
        val args = objectMapper.readTree(argumentsJson)
        val phone = args.path("phone").asText("").trim()
        if (phone.isBlank()) {
            return """{"ok":false,"error":"phone is required"}"""
        }

        val ownerId = dsl.select(OWNERS.ID)
            .from(OWNERS)
            .leftJoin(USERS).on(OWNERS.USER_ID.eq(USERS.ID))
            .where(OWNERS.PHONE.eq(phone).or(USERS.PHONE.eq(phone)))
            .limit(1)
            .fetchOne(OWNERS.ID)

        if (ownerId == null) {
            return """{"ok":true,"phone":"$phone","fees":[],"message":"owner not found"}"""
        }

        val fees = feeService.getFeesByOwner(ownerId).map {
            mapOf(
                "id" to it.id,
                "feeType" to it.feeType,
                "amount" to it.amount,
                "status" to it.status,
                "dueDate" to it.dueDate,
                "description" to it.description,
            )
        }
        return objectMapper.writeValueAsString(
            mapOf(
                "ok" to true,
                "phone" to phone,
                "ownerId" to ownerId,
                "fees" to fees,
            )
        )
    }
}
