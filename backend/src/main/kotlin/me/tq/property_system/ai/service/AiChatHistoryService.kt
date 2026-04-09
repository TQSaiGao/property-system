package me.tq.property_system.ai.service

import com.fasterxml.jackson.core.type.TypeReference
import com.fasterxml.jackson.databind.ObjectMapper
import me.tq.property_system.ai.dto.AiChatPersistedMessage
import me.tq.property_system.exception.UnauthorizedException
import me.tq.property_system.repository.AiChatHistoryRepository
import me.tq.property_system.repository.UserRepositoryJooq
import org.springframework.stereotype.Service

@Service
class AiChatHistoryService(
    private val userRepository: UserRepositoryJooq,
    private val historyRepository: AiChatHistoryRepository,
    private val objectMapper: ObjectMapper,
) {
    fun loadByUsername(username: String): List<AiChatPersistedMessage> {
        val userId = resolveUserId(username)
        val raw = historyRepository.findHistoryJsonByUserId(userId)?.trim().orEmpty()
        if (raw.isBlank()) return emptyList()

        return runCatching {
            objectMapper.readValue(raw, object : TypeReference<List<AiChatPersistedMessage>>() {})
        }.getOrDefault(emptyList())
            .filter { (it.role == "user" || it.role == "assistant") && it.text.isNotBlank() }
            .takeLast(80)
    }

    fun saveByUsername(username: String, messages: List<AiChatPersistedMessage>) {
        val userId = resolveUserId(username)
        val cleaned = messages
            .filter { (it.role == "user" || it.role == "assistant") && it.text.isNotBlank() }
            .takeLast(80)
        val json = objectMapper.writeValueAsString(cleaned)
        historyRepository.upsertHistoryJson(userId, json)
    }

    private fun resolveUserId(username: String): Long {
        val user = userRepository.findByUsername(username)
            ?: throw UnauthorizedException("User not found: $username")
        return user.id ?: throw UnauthorizedException("Invalid user id")
    }
}
