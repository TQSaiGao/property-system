package me.tq.property_system.service

import me.tq.property_system.dto.SurveyResponse
import me.tq.property_system.exception.ResourceNotFoundException
import me.tq.property_system.repository.SurveyRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
class SurveyService(private val surveyRepository: SurveyRepository) {

    @Transactional(readOnly = true)
    fun getAllSurveys(): List<SurveyResponse> = surveyRepository.findAll()

    @Transactional(readOnly = true)
    fun getSurveyById(id: Long): SurveyResponse =
        surveyRepository.findById(id) ?: throw ResourceNotFoundException("Survey not found: $id")

    @Transactional
    fun createSurvey(
        title: String,
        description: String?,
        type: String,
        endAt: LocalDateTime?,
        options: List<String>,
        createdBy: Long?
    ): SurveyResponse {
        val id = surveyRepository.create(title, description, type, endAt, createdBy)
        options.forEachIndexed { index, content ->
            surveyRepository.createOption(id, content, index)
        }
        return surveyRepository.findById(id)!!
    }

    @Transactional
    fun updateSurvey(
        id: Long,
        title: String?,
        description: String?,
        endAt: LocalDateTime?,
        options: List<String>?
    ): SurveyResponse {
        if (!surveyRepository.existsById(id)) throw ResourceNotFoundException("Survey not found: $id")
        surveyRepository.updateSurvey(id, title, description, endAt)
        if (options != null) {
            surveyRepository.deleteOptions(id)
            options.forEachIndexed { index, content ->
                surveyRepository.createOption(id, content, index)
            }
        }
        return surveyRepository.findById(id)!!
    }

    @Transactional
    fun closeSurvey(id: Long): SurveyResponse {
        if (!surveyRepository.existsById(id)) throw ResourceNotFoundException("Survey not found: $id")
        surveyRepository.closeSurvey(id)
        return surveyRepository.findById(id)!!
    }

    @Transactional
    fun deleteSurvey(id: Long) {
        if (!surveyRepository.delete(id)) throw ResourceNotFoundException("Survey not found: $id")
    }
}
