package me.tq.property_system.repository

import me.tq.property_system.jooq.tables.Images.Companion.IMAGES
import me.tq.property_system.jooq.tables.Repairs.Companion.REPAIRS
import me.tq.property_system.jooq.tables.Users.Companion.USERS
import org.jooq.DSLContext
import org.jooq.Record
import org.springframework.stereotype.Repository
import java.time.LocalDateTime

@Repository
class RepairRepository(private val dsl: DSLContext) {

    private val submitter = USERS.`as`("submitter")
    private val img = IMAGES.`as`("img")

    private fun baseSelect() = dsl.select(
        REPAIRS.ID,
        REPAIRS.USER_ID,
        submitter.USERNAME.`as`("owner_name"),
        REPAIRS.TITLE,
        REPAIRS.DESCRIPTION,
        REPAIRS.STATUS,
        REPAIRS.PRIORITY,
        REPAIRS.HANDLER_ID,
        USERS.USERNAME.`as`("handler_name"),
        REPAIRS.RESOLVED_AT,
        REPAIRS.RATING,
        REPAIRS.RATING_COMMENT,
        REPAIRS.RATED_AT,
        REPAIRS.CREATED_AT,
        REPAIRS.UPDATED_AT,
        REPAIRS.AI_CATEGORY,
        REPAIRS.AI_PRIORITY_HINT,
        REPAIRS.IMAGE_ID,
        img.URL.`as`("image_url"),
        REPAIRS.AI_VISION_STATUS,
    ).from(REPAIRS)
        .leftJoin(submitter).on(REPAIRS.USER_ID.eq(submitter.ID))
        .leftJoin(USERS).on(REPAIRS.HANDLER_ID.eq(USERS.ID))
        .leftJoin(img).on(REPAIRS.IMAGE_ID.eq(img.ID))

    fun findAll(): List<Record> =
        baseSelect().orderBy(REPAIRS.CREATED_AT.desc()).fetch()

    fun findById(id: Long): Record? =
        baseSelect().where(REPAIRS.ID.eq(id)).fetchOne()

    fun findByStatus(status: String): List<Record> =
        baseSelect().where(REPAIRS.STATUS.eq(status))
            .orderBy(REPAIRS.PRIORITY.desc(), REPAIRS.CREATED_AT.desc())
            .fetch()

    fun findByUserId(userId: Long): List<Record> =
        baseSelect().where(REPAIRS.USER_ID.eq(userId))
            .orderBy(REPAIRS.CREATED_AT.desc()).fetch()

    fun findByHandlerId(handlerId: Long): List<Record> =
        baseSelect().where(REPAIRS.HANDLER_ID.eq(handlerId)).orderBy(REPAIRS.CREATED_AT.desc()).fetch()

    fun search(keyword: String): List<Record> {
        val pattern = "%$keyword%"
        return baseSelect()
            .where(REPAIRS.TITLE.likeIgnoreCase(pattern)
                .or(submitter.USERNAME.likeIgnoreCase(pattern)))
            .orderBy(REPAIRS.CREATED_AT.desc())
            .fetch()
    }

    fun create(
        title: String,
        description: String?,
        status: String,
        priority: String,
        handlerId: Long?,
        imageId: Long? = null,
        userId: Long? = null,
    ): Long {
        val now = LocalDateTime.now()
        val aiVisionStatus = if (imageId != null) "PENDING" else null
        return dsl.insertInto(REPAIRS)
            .set(REPAIRS.TITLE, title)
            .set(REPAIRS.DESCRIPTION, description)
            .set(REPAIRS.STATUS, status)
            .set(REPAIRS.PRIORITY, priority)
            .set(REPAIRS.HANDLER_ID, handlerId)
            .set(REPAIRS.IMAGE_ID, imageId)
            .set(REPAIRS.AI_VISION_STATUS, aiVisionStatus)
            .set(REPAIRS.USER_ID, userId)
            .set(REPAIRS.CREATED_AT, now)
            .set(REPAIRS.UPDATED_AT, now)
            .returning(REPAIRS.ID)
            .fetchOne()!!
            .get(REPAIRS.ID)!!
    }

    fun update(
        id: Long,
        title: String?,
        description: String?,
        status: String?,
        priority: String?,
        handlerId: Long?,
        resolvedAt: LocalDateTime?
    ): Record? {
        val now = LocalDateTime.now()
        val updateStep = dsl.update(REPAIRS)
        title?.let { updateStep.set(REPAIRS.TITLE, it) }
        if (description != null) updateStep.set(REPAIRS.DESCRIPTION, description)
        status?.let {
            updateStep.set(REPAIRS.STATUS, it)
            if (it == "RESOLVED" && resolvedAt == null) updateStep.set(REPAIRS.RESOLVED_AT, now)
        }
        priority?.let { updateStep.set(REPAIRS.PRIORITY, it) }
        handlerId?.let { updateStep.set(REPAIRS.HANDLER_ID, it) }
        resolvedAt?.let { updateStep.set(REPAIRS.RESOLVED_AT, it) }
        updateStep.set(REPAIRS.UPDATED_AT, now).where(REPAIRS.ID.eq(id)).execute()
        return findById(id)
    }

    fun rate(id: Long, rating: Short, comment: String?): Record? {
        val now = LocalDateTime.now()
        dsl.update(REPAIRS)
            .set(REPAIRS.RATING, rating)
            .set(REPAIRS.RATING_COMMENT, comment)
            .set(REPAIRS.RATED_AT, now)
            .set(REPAIRS.STATUS, "CLOSED")
            .set(REPAIRS.UPDATED_AT, now)
            .where(REPAIRS.ID.eq(id))
            .execute()
        return findById(id)
    }

    fun updateAiFields(id: Long, aiCategory: String?, aiPriorityHint: String?, aiVisionStatus: String? = null) {
        if (aiCategory == null && aiPriorityHint == null && aiVisionStatus == null) return
        val step = dsl.update(REPAIRS)
        aiCategory?.let { step.set(REPAIRS.AI_CATEGORY, it) }
        aiPriorityHint?.let { step.set(REPAIRS.AI_PRIORITY_HINT, it) }
        aiVisionStatus?.let { step.set(REPAIRS.AI_VISION_STATUS, it) }
        step.set(REPAIRS.UPDATED_AT, LocalDateTime.now()).where(REPAIRS.ID.eq(id)).execute()
    }

    fun updateAiVisionStatus(id: Long, status: String) {
        dsl.update(REPAIRS)
            .set(REPAIRS.AI_VISION_STATUS, status)
            .set(REPAIRS.UPDATED_AT, LocalDateTime.now())
            .where(REPAIRS.ID.eq(id))
            .execute()
    }

    fun delete(id: Long): Boolean =
        dsl.deleteFrom(REPAIRS).where(REPAIRS.ID.eq(id)).execute() > 0

    fun count(): Long =
        dsl.selectCount().from(REPAIRS).fetchOne(0, Long::class.java) ?: 0L

    fun countByStatus(status: String): Long =
        dsl.selectCount().from(REPAIRS).where(REPAIRS.STATUS.eq(status))
            .fetchOne(0, Long::class.java) ?: 0L
}
