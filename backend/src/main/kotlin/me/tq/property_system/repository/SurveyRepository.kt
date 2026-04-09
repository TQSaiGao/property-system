package me.tq.property_system.repository

import me.tq.property_system.dto.SurveyOptionResponse
import me.tq.property_system.dto.SurveyResponse
import me.tq.property_system.jooq.tables.SurveyOptions.Companion.SURVEY_OPTIONS
import me.tq.property_system.jooq.tables.SurveyResponses.Companion.SURVEY_RESPONSES
import me.tq.property_system.jooq.tables.Surveys.Companion.SURVEYS
import org.jooq.DSLContext
import org.jooq.Record
import org.springframework.stereotype.Repository
import java.time.LocalDateTime

@Repository
class SurveyRepository(private val dsl: DSLContext) {

    // ─── Options ──────────────────────────────────────────────────────────────

    private fun findOptionsBySurveyId(surveyId: Long): List<SurveyOptionResponse> =
        dsl.select(
            SURVEY_OPTIONS.ID,
            SURVEY_OPTIONS.CONTENT,
            SURVEY_OPTIONS.SORT_ORDER,
            dsl.selectCount().from(SURVEY_RESPONSES)
                .where(SURVEY_RESPONSES.OPTION_ID.eq(SURVEY_OPTIONS.ID))
                .asField<Long>("vote_count")
        )
        .from(SURVEY_OPTIONS)
        .where(SURVEY_OPTIONS.SURVEY_ID.eq(surveyId))
        .orderBy(SURVEY_OPTIONS.SORT_ORDER)
        .fetch()
        .map {
            SurveyOptionResponse(
                id = it.get(SURVEY_OPTIONS.ID)!!,
                content = it.get(SURVEY_OPTIONS.CONTENT)!!,
                sortOrder = it.get(SURVEY_OPTIONS.SORT_ORDER)!!.toInt(),
                voteCount = it.get("vote_count", Long::class.java) ?: 0L
            )
        }

    private fun countResponses(surveyId: Long): Long =
        dsl.selectCount().from(SURVEY_RESPONSES)
            .where(SURVEY_RESPONSES.SURVEY_ID.eq(surveyId))
            .fetchOne(0, Long::class.java) ?: 0L

    // ─── Mapping ──────────────────────────────────────────────────────────────

    private fun mapRecord(r: Record): SurveyResponse {
        val id = r.get(SURVEYS.ID)!!
        return SurveyResponse(
            id = id,
            title = r.get(SURVEYS.TITLE)!!,
            description = r.get(SURVEYS.DESCRIPTION),
            type = r.get(SURVEYS.TYPE)!!,
            status = r.get(SURVEYS.STATUS)!!,
            endAt = r.get(SURVEYS.END_AT),
            createdBy = r.get(SURVEYS.CREATED_BY),
            createdAt = r.get(SURVEYS.CREATED_AT)!!,
            options = findOptionsBySurveyId(id),
            responseCount = countResponses(id)
        )
    }

    // ─── Admin queries ────────────────────────────────────────────────────────

    fun findAll(): List<SurveyResponse> =
        dsl.select(SURVEYS.ID, SURVEYS.TITLE, SURVEYS.DESCRIPTION, SURVEYS.TYPE, SURVEYS.STATUS, SURVEYS.END_AT, SURVEYS.CREATED_BY, SURVEYS.CREATED_AT)
            .from(SURVEYS)
            .orderBy(SURVEYS.CREATED_AT.desc())
            .fetch()
            .map { mapRecord(it) }

    fun findById(id: Long): SurveyResponse? =
        dsl.select(SURVEYS.ID, SURVEYS.TITLE, SURVEYS.DESCRIPTION, SURVEYS.TYPE, SURVEYS.STATUS, SURVEYS.END_AT, SURVEYS.CREATED_BY, SURVEYS.CREATED_AT)
            .from(SURVEYS)
            .where(SURVEYS.ID.eq(id))
            .fetchOne()
            ?.let { mapRecord(it) }

    fun existsById(id: Long): Boolean =
        dsl.fetchExists(dsl.selectOne().from(SURVEYS).where(SURVEYS.ID.eq(id)))

    fun create(title: String, description: String?, type: String, endAt: LocalDateTime?, createdBy: Long?): Long =
        dsl.insertInto(SURVEYS)
            .set(SURVEYS.TITLE, title)
            .set(SURVEYS.DESCRIPTION, description)
            .set(SURVEYS.TYPE, type)
            .set(SURVEYS.STATUS, "ACTIVE")
            .set(SURVEYS.END_AT, endAt)
            .set(SURVEYS.CREATED_BY, createdBy)
            .returning(SURVEYS.ID)
            .fetchOne()!!
            .get(SURVEYS.ID)!!

    fun createOption(surveyId: Long, content: String, sortOrder: Int): Long =
        dsl.insertInto(SURVEY_OPTIONS)
            .set(SURVEY_OPTIONS.SURVEY_ID, surveyId)
            .set(SURVEY_OPTIONS.CONTENT, content)
            .set(SURVEY_OPTIONS.SORT_ORDER, sortOrder.toShort())
            .returning(SURVEY_OPTIONS.ID)
            .fetchOne()!!
            .get(SURVEY_OPTIONS.ID)!!

    fun updateSurvey(id: Long, title: String?, description: String?, endAt: LocalDateTime?): Boolean {
        if (title == null && description == null && endAt == null) return false
        val q = dsl.updateQuery(SURVEYS)
        title?.let { q.addValue(SURVEYS.TITLE, it) }
        description?.let { q.addValue(SURVEYS.DESCRIPTION, it) }
        endAt?.let { q.addValue(SURVEYS.END_AT, it) }
        q.addConditions(SURVEYS.ID.eq(id))
        return q.execute() > 0
    }

    fun closeSurvey(id: Long): Boolean =
        dsl.update(SURVEYS).set(SURVEYS.STATUS, "CLOSED").where(SURVEYS.ID.eq(id)).execute() > 0

    fun deleteOptions(surveyId: Long) {
        dsl.deleteFrom(SURVEY_OPTIONS).where(SURVEY_OPTIONS.SURVEY_ID.eq(surveyId)).execute()
    }

    fun delete(id: Long): Boolean =
        dsl.deleteFrom(SURVEYS).where(SURVEYS.ID.eq(id)).execute() > 0

    // ─── User queries ─────────────────────────────────────────────────────────

    fun findAllForUser(): List<SurveyResponse> = findAll()

    fun findUserOptionId(surveyId: Long, userId: Long): Long? =
        dsl.select(SURVEY_RESPONSES.OPTION_ID)
            .from(SURVEY_RESPONSES)
            .where(SURVEY_RESPONSES.SURVEY_ID.eq(surveyId).and(SURVEY_RESPONSES.USER_ID.eq(userId)))
            .fetchOne(SURVEY_RESPONSES.OPTION_ID)

    fun hasUserVoted(surveyId: Long, userId: Long): Boolean =
        dsl.fetchExists(
            dsl.selectOne().from(SURVEY_RESPONSES)
                .where(SURVEY_RESPONSES.SURVEY_ID.eq(surveyId).and(SURVEY_RESPONSES.USER_ID.eq(userId)))
        )

    fun optionBelongsToSurvey(surveyId: Long, optionId: Long): Boolean =
        dsl.fetchExists(
            dsl.selectOne().from(SURVEY_OPTIONS)
                .where(SURVEY_OPTIONS.ID.eq(optionId).and(SURVEY_OPTIONS.SURVEY_ID.eq(surveyId)))
        )

    fun castVote(surveyId: Long, optionId: Long, userId: Long) {
        dsl.insertInto(SURVEY_RESPONSES)
            .set(SURVEY_RESPONSES.SURVEY_ID, surveyId)
            .set(SURVEY_RESPONSES.OPTION_ID, optionId)
            .set(SURVEY_RESPONSES.USER_ID, userId)
            .execute()
    }

    fun getSurveyStatus(id: Long): String? =
        dsl.select(SURVEYS.STATUS).from(SURVEYS).where(SURVEYS.ID.eq(id)).fetchOne(SURVEYS.STATUS)
}
