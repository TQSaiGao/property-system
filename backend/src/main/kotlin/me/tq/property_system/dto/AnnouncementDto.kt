package me.tq.property_system.dto

import java.time.LocalDateTime

data class AnnouncementResponse(
    val id: Long,
    val title: String,
    val content: String,
    val type: String,
    val publishedAt: LocalDateTime?,
    val expiresAt: LocalDateTime?,
    val authorId: Long?,
    val authorName: String?,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime
)
