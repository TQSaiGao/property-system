package me.tq.property_system.service

import me.tq.property_system.dto.UserSurveyResponse
import me.tq.property_system.exception.ResourceNotFoundException
import me.tq.property_system.repository.SurveyRepository
import me.tq.property_system.repository.UserRepositoryJooq
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class UserSurveyService(
    private val surveyRepository: SurveyRepository,
    private val userRepository: UserRepositoryJooq
) {

    @Transactional(readOnly = true)
    fun getMySurveys(username: String): List<UserSurveyResponse> {
        val user = userRepository.findByUsername(username)
            ?: throw ResourceNotFoundException("User not found: $username")
        val userId = user.id!!
        return surveyRepository.findAllForUser().map { survey ->
            toUserResponse(survey.id, userId)
        }
    }

    @Transactional
    fun vote(surveyId: Long, optionId: Long, username: String): UserSurveyResponse {
        val user = userRepository.findByUsername(username)
            ?: throw ResourceNotFoundException("User not found: $username")
        val userId = user.id!!

        val status = surveyRepository.getSurveyStatus(surveyId)
            ?: throw ResourceNotFoundException("Survey not found: $surveyId")

        if (status != "ACTIVE") throw IllegalStateException("Survey is not active")

        if (surveyRepository.hasUserVoted(surveyId, userId)) {
            throw IllegalStateException("You have already voted on this survey")
        }

        if (!surveyRepository.optionBelongsToSurvey(surveyId, optionId)) {
            throw ResourceNotFoundException("Option not found: $optionId")
        }

        surveyRepository.castVote(surveyId, optionId, userId)
        return toUserResponse(surveyId, userId)
    }

    private fun toUserResponse(surveyId: Long, userId: Long): UserSurveyResponse {
        val survey = surveyRepository.findById(surveyId)!!
        val myOptionId = surveyRepository.findUserOptionId(surveyId, userId)
        return UserSurveyResponse(
            id = survey.id,
            title = survey.title,
            description = survey.description,
            type = survey.type,
            status = survey.status,
            endAt = survey.endAt,
            createdAt = survey.createdAt,
            options = survey.options,
            myOptionId = myOptionId,
            totalVotes = survey.responseCount
        )
    }
}
