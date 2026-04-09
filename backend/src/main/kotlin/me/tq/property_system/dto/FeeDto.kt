package me.tq.property_system.dto

import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

data class FeeResponse(
    val id: Long,
    val ownerId: Long?,
    val ownerName: String?,
    val feeType: String,
    val amount: BigDecimal,
    val status: String,
    val dueDate: LocalDate?,
    val paidAt: LocalDateTime?,
    val description: String?,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime
)
