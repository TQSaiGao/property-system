package me.tq.property_system.dto

import java.time.LocalDateTime

data class SurveyOptionResponse(
    val id: Long,
    val content: String,
    val sortOrder: Int,
    val voteCount: Long = 0
)

data class SurveyResponse(
    val id: Long,
    val title: String,
    val description: String?,
    val type: String,
    val status: String,
    val endAt: LocalDateTime?,
    val createdBy: Long?,
    val createdAt: LocalDateTime,
    val options: List<SurveyOptionResponse>,
    val responseCount: Long = 0
)

data class UserSurveyResponse(
    val id: Long,
    val title: String,
    val description: String?,
    val type: String,
    val status: String,
    val endAt: LocalDateTime?,
    val createdAt: LocalDateTime,
    val options: List<SurveyOptionResponse>,
    val myOptionId: Long?,
    val totalVotes: Long
)
