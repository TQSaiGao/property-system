package me.tq.property_system.dto

import java.time.LocalDateTime

data class OwnerResponse(
    val id: Long,
    val name: String,
    val phone: String?,
    val email: String?,
    val buildingId: Long?,
    val buildingNo: String?,
    val communityName: String?,
    val houseId: Long?,
    val houseNo: String?,
    val idCard: String?,
    val userId: Long?,
    val username: String?,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime
)
