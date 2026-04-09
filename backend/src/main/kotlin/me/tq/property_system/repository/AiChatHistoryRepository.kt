package me.tq.property_system.repository

import me.tq.property_system.jooq.tables.AiChatHistory.Companion.AI_CHAT_HISTORY
import org.jooq.DSLContext
import org.springframework.stereotype.Repository
import java.time.LocalDateTime

@Repository
class AiChatHistoryRepository(private val dsl: DSLContext) {

    fun findHistoryJsonByUserId(userId: Long): String? =
        dsl.select(AI_CHAT_HISTORY.HISTORY_JSON)
            .from(AI_CHAT_HISTORY)
            .where(AI_CHAT_HISTORY.USER_ID.eq(userId))
            .fetchOne(AI_CHAT_HISTORY.HISTORY_JSON)

    fun upsertHistoryJson(userId: Long, historyJson: String) {
        val now = LocalDateTime.now()
        dsl.insertInto(AI_CHAT_HISTORY)
            .set(AI_CHAT_HISTORY.USER_ID, userId)
            .set(AI_CHAT_HISTORY.HISTORY_JSON, historyJson)
            .set(AI_CHAT_HISTORY.CREATED_AT, now)
            .set(AI_CHAT_HISTORY.UPDATED_AT, now)
            .onConflict(AI_CHAT_HISTORY.USER_ID)
            .doUpdate()
            .set(AI_CHAT_HISTORY.HISTORY_JSON, historyJson)
            .set(AI_CHAT_HISTORY.UPDATED_AT, now)
            .execute()
    }
}
