package me.tq.property_system.dto

import java.time.LocalDateTime

data class RepairResponse(
    val id: Long,
    val userId: Long?,
    val ownerName: String?,
    val title: String,
    val description: String?,
    val status: String,
    val priority: String,
    val handlerId: Long?,
    val handlerName: String?,
    val resolvedAt: LocalDateTime?,
    val rating: Short?,
    val ratingComment: String?,
    val ratedAt: LocalDateTime?,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime,
    val imageId: Long?,
    val imageUrl: String?,
    val aiCategory: String?,
    val aiPriorityHint: String?,
    val aiVisionStatus: String?,
)
