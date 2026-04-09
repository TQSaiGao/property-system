package me.tq.property_system.dto

import java.time.LocalDateTime

data class UserResponse(
        val id: Long,
        val username: String,
        val email: String,
        val firstName: String?,
        val lastName: String?,
        val enabled: Boolean,
        val role: String,
        val createdAt: LocalDateTime,
        val updatedAt: LocalDateTime
)
