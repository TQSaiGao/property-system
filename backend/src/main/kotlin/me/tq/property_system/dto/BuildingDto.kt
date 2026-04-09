package me.tq.property_system.dto

import java.time.LocalDateTime

data class BuildingResponse(
    val id: Long,
    val communityName: String,
    val buildingNo: String,
    val totalFloors: Int,
    val totalHouses: Int,
    val description: String?,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime
)
