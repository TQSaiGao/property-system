package me.tq.property_system.dto

import java.time.LocalDateTime

data class VehicleResponse(
    val id: Long,
    val ownerId: Long,
    val ownerName: String?,
    val plateNo: String,
    val brand: String?,
    val color: String?,
    val parkingNo: String?,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime
)
