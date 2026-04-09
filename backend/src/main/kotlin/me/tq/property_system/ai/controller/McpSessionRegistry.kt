package me.tq.property_system.ai.controller

import org.springframework.stereotype.Component
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter
import java.util.concurrent.ConcurrentHashMap

@Component
class McpSessionRegistry {
    private val sessions = ConcurrentHashMap<String, SseEmitter>()

    fun register(sessionId: String, emitter: SseEmitter) {
        sessions[sessionId] = emitter
    }

    fun get(sessionId: String): SseEmitter? = sessions[sessionId]

    fun remove(sessionId: String) {
        sessions.remove(sessionId)
    }

    fun activeCount(): Int = sessions.size
}
