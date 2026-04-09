package me.tq.property_system.dto

import java.time.LocalDateTime

data class OtpRecordResponse(
    val id: Long,
    val phone: String,
    val otpCode: String,
    val purpose: String,
    val expiresAt: LocalDateTime,
    val verified: Boolean,
    val used: Boolean,
    val createdAt: LocalDateTime?,
)
