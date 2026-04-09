package me.tq.property_system.repository

import me.tq.property_system.jooq.tables.Announcements.Companion.ANNOUNCEMENTS
import me.tq.property_system.jooq.tables.Users.Companion.USERS
import org.jooq.DSLContext
import org.jooq.Record
import org.springframework.stereotype.Repository
import java.time.LocalDateTime

@Repository
class AnnouncementRepository(private val dsl: DSLContext) {

    private fun baseSelect() = dsl.select(
        ANNOUNCEMENTS.ID,
        ANNOUNCEMENTS.TITLE,
        ANNOUNCEMENTS.CONTENT,
        ANNOUNCEMENTS.TYPE,
        ANNOUNCEMENTS.PUBLISHED_AT,
        ANNOUNCEMENTS.EXPIRES_AT,
        ANNOUNCEMENTS.AUTHOR_ID,
        USERS.USERNAME.`as`("author_name"),
        ANNOUNCEMENTS.CREATED_AT,
        ANNOUNCEMENTS.UPDATED_AT
    ).from(ANNOUNCEMENTS)
        .leftJoin(USERS).on(ANNOUNCEMENTS.AUTHOR_ID.eq(USERS.ID))

    fun findAll(): List<Record> =
        baseSelect().orderBy(ANNOUNCEMENTS.CREATED_AT.desc()).fetch()

    fun findById(id: Long): Record? =
        baseSelect().where(ANNOUNCEMENTS.ID.eq(id)).fetchOne()

    fun findByType(type: String): List<Record> =
        baseSelect().where(ANNOUNCEMENTS.TYPE.eq(type)).orderBy(ANNOUNCEMENTS.CREATED_AT.desc()).fetch()

    fun search(keyword: String): List<Record> {
        val pattern = "%$keyword%"
        return baseSelect()
            .where(ANNOUNCEMENTS.TITLE.likeIgnoreCase(pattern).or(ANNOUNCEMENTS.CONTENT.likeIgnoreCase(pattern)))
            .orderBy(ANNOUNCEMENTS.CREATED_AT.desc())
            .fetch()
    }

    fun create(
        title: String,
        content: String,
        type: String,
        publishedAt: LocalDateTime?,
        expiresAt: LocalDateTime?,
        authorId: Long?
    ): Long {
        val now = LocalDateTime.now()
        return dsl.insertInto(ANNOUNCEMENTS)
            .set(ANNOUNCEMENTS.TITLE, title)
            .set(ANNOUNCEMENTS.CONTENT, content)
            .set(ANNOUNCEMENTS.TYPE, type)
            .set(ANNOUNCEMENTS.PUBLISHED_AT, publishedAt)
            .set(ANNOUNCEMENTS.EXPIRES_AT, expiresAt)
            .set(ANNOUNCEMENTS.AUTHOR_ID, authorId)
            .set(ANNOUNCEMENTS.CREATED_AT, now)
            .set(ANNOUNCEMENTS.UPDATED_AT, now)
            .returning(ANNOUNCEMENTS.ID)
            .fetchOne()!!
            .get(ANNOUNCEMENTS.ID)!!
    }

    fun update(
        id: Long,
        title: String?,
        content: String?,
        type: String?,
        publishedAt: LocalDateTime?,
        expiresAt: LocalDateTime?,
        authorId: Long?
    ): Record? {
        val updateStep = dsl.update(ANNOUNCEMENTS)
        title?.let { updateStep.set(ANNOUNCEMENTS.TITLE, it) }
        content?.let { updateStep.set(ANNOUNCEMENTS.CONTENT, it) }
        type?.let { updateStep.set(ANNOUNCEMENTS.TYPE, it) }
        publishedAt?.let { updateStep.set(ANNOUNCEMENTS.PUBLISHED_AT, it) }
        expiresAt?.let { updateStep.set(ANNOUNCEMENTS.EXPIRES_AT, it) }
        authorId?.let { updateStep.set(ANNOUNCEMENTS.AUTHOR_ID, it) }
        updateStep.set(ANNOUNCEMENTS.UPDATED_AT, LocalDateTime.now()).where(ANNOUNCEMENTS.ID.eq(id)).execute()
        return findById(id)
    }

    fun delete(id: Long): Boolean =
        dsl.deleteFrom(ANNOUNCEMENTS).where(ANNOUNCEMENTS.ID.eq(id)).execute() > 0

    fun count(): Long =
        dsl.selectCount().from(ANNOUNCEMENTS).fetchOne(0, Long::class.java) ?: 0L

    fun saveEmbedding(id: Long, vector: List<Double>) {
        val vectorStr = vector.joinToString(",", "[", "]")
        dsl.execute("UPDATE announcements SET embedding = ?::vector WHERE id = ?", vectorStr, id)
    }

    /** Returns IDs of announcements nearest to [vector] (cosine similarity, descending). */
    fun semanticSearchIds(vector: List<Double>, limit: Int = 10): List<Long> {
        val vectorStr = vector.joinToString(",", "[", "]")
        return dsl.fetch(
            "SELECT id FROM announcements WHERE embedding IS NOT NULL ORDER BY embedding <=> ?::vector LIMIT ?",
            vectorStr,
            limit,
        ).map { it.get(0, Long::class.java)!! }
    }
}
