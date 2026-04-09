package me.tq.property_system.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import me.tq.property_system.dto.SurveyResponse
import me.tq.property_system.dto.UserSurveyResponse
import me.tq.property_system.service.SurveyService
import me.tq.property_system.service.UserSurveyService
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.web.bind.annotation.*
import java.time.LocalDateTime

@Tag(name = "Survey Management", description = "投票/问卷调查管理接口")
@RestController
@SecurityRequirement(name = "bearerAuth")
class SurveyController(
    private val surveyService: SurveyService,
    private val userSurveyService: UserSurveyService
) {

    // ─── Admin endpoints ───────────────────────────────────────────────────────

    @Operation(summary = "Get All Surveys (Admin)")
    @GetMapping("/surveys")
    @PreAuthorize("hasRole('ADMIN')")
    fun getAllSurveys(): ResponseEntity<List<SurveyResponse>> =
        ResponseEntity.ok(surveyService.getAllSurveys())

    @Operation(summary = "Get Survey by ID (Admin)")
    @GetMapping("/surveys/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    fun getSurveyById(@PathVariable id: Long): ResponseEntity<SurveyResponse> =
        ResponseEntity.ok(surveyService.getSurveyById(id))

    @Operation(summary = "Create Survey (Admin)")
    @PostMapping("/surveys")
    @PreAuthorize("hasRole('ADMIN')")
    fun createSurvey(
        @RequestBody req: CreateSurveyRequest,
        @AuthenticationPrincipal principal: UserDetails
    ): ResponseEntity<SurveyResponse> =
        ResponseEntity.ok(
            surveyService.createSurvey(
                req.title, req.description, req.type ?: "VOTE",
                req.endAt, req.options, null
            )
        )

    @Operation(summary = "Update Survey (Admin)")
    @PatchMapping("/surveys/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    fun updateSurvey(
        @PathVariable id: Long,
        @RequestBody req: UpdateSurveyRequest
    ): ResponseEntity<SurveyResponse> =
        ResponseEntity.ok(surveyService.updateSurvey(id, req.title, req.description, req.endAt, req.options))

    @Operation(summary = "Close Survey (Admin)")
    @PutMapping("/surveys/{id}/close")
    @PreAuthorize("hasRole('ADMIN')")
    fun closeSurvey(@PathVariable id: Long): ResponseEntity<SurveyResponse> =
        ResponseEntity.ok(surveyService.closeSurvey(id))

    @Operation(summary = "Delete Survey (Admin)")
    @DeleteMapping("/surveys/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    fun deleteSurvey(@PathVariable id: Long): ResponseEntity<Void> {
        surveyService.deleteSurvey(id)
        return ResponseEntity.noContent().build()
    }

    // ─── User endpoints ────────────────────────────────────────────────────────

    @Operation(summary = "Get My Surveys")
    @GetMapping("/me/surveys")
    fun getMySurveys(@AuthenticationPrincipal principal: UserDetails): ResponseEntity<List<UserSurveyResponse>> =
        ResponseEntity.ok(userSurveyService.getMySurveys(principal.username))

    @Operation(summary = "Cast Vote")
    @PostMapping("/me/surveys/{id}/vote")
    fun vote(
        @PathVariable id: Long,
        @RequestBody req: CastVoteRequest,
        @AuthenticationPrincipal principal: UserDetails
    ): ResponseEntity<UserSurveyResponse> =
        ResponseEntity.ok(userSurveyService.vote(id, req.optionId, principal.username))
}

data class CreateSurveyRequest(
    val title: String,
    val description: String? = null,
    val type: String? = null,
    val endAt: LocalDateTime? = null,
    val options: List<String> = emptyList()
)

data class UpdateSurveyRequest(
    val title: String? = null,
    val description: String? = null,
    val endAt: LocalDateTime? = null,
    val options: List<String>? = null
)

data class CastVoteRequest(
    val optionId: Long
)
