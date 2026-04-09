package me.tq.property_system.dto

import java.math.BigDecimal
import java.time.LocalDateTime

data class HouseResponse(
    val id: Long,
    val buildingId: Long,
    val floorNo: Int,
    val houseNo: String,
    val area: BigDecimal?,
    val status: String,
    val ownerId: Long?,
    val ownerName: String?,
    val ownerPhone: String?,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime
)
