package me.tq.property_system.service

import me.tq.property_system.ai.service.EmbeddingService
import me.tq.property_system.dto.AnnouncementResponse
import me.tq.property_system.exception.ResourceNotFoundException
import me.tq.property_system.jooq.tables.Announcements.Companion.ANNOUNCEMENTS
import me.tq.property_system.repository.AnnouncementRepository
import org.jooq.Record
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime
import java.util.concurrent.Executor

@Service
class AnnouncementService(
    private val announcementRepository: AnnouncementRepository,
    private val embeddingService: EmbeddingService,
    @Qualifier("aiStreamExecutor") private val executor: Executor,
) {
    private val logger = LoggerFactory.getLogger(AnnouncementService::class.java)

    @Transactional(readOnly = true)
    fun getAllAnnouncements(): List<AnnouncementResponse> =
        announcementRepository.findAll().map { toResponse(it) }

    @Transactional(readOnly = true)
    fun getAnnouncementById(id: Long): AnnouncementResponse =
        announcementRepository.findById(id)?.let { toResponse(it) }
            ?: throw ResourceNotFoundException("Announcement not found: $id")

    @Transactional(readOnly = true)
    fun getAnnouncementsByType(type: String): List<AnnouncementResponse> =
        announcementRepository.findByType(type).map { toResponse(it) }

    @Transactional(readOnly = true)
    fun searchAnnouncements(keyword: String): List<AnnouncementResponse> =
        announcementRepository.search(keyword).map { toResponse(it) }

    @Transactional(readOnly = true)
    fun semanticSearchAnnouncements(query: String): List<AnnouncementResponse> {
        val vector = embeddingService.embed(query)
            ?: return searchAnnouncements(query) // fallback to keyword search
        val ids = announcementRepository.semanticSearchIds(vector)
        return ids.mapNotNull { announcementRepository.findById(it)?.let { r -> toResponse(r) } }
    }

    @Transactional
    fun createAnnouncement(
        title: String,
        content: String,
        type: String,
        publishedAt: LocalDateTime?,
        expiresAt: LocalDateTime?,
        authorId: Long?
    ): AnnouncementResponse {
        val id = announcementRepository.create(title, content, type, publishedAt, expiresAt, authorId)
        val record = announcementRepository.findById(id)
            ?: throw ResourceNotFoundException("Announcement not found after create: $id")
        embedAsync(id, title, content)
        return toResponse(record)
    }

    @Transactional
    fun updateAnnouncement(
        id: Long,
        title: String?,
        content: String?,
        type: String?,
        publishedAt: LocalDateTime?,
        expiresAt: LocalDateTime?,
        authorId: Long?
    ): AnnouncementResponse {
        announcementRepository.findById(id) ?: throw ResourceNotFoundException("Announcement not found: $id")
        val record = announcementRepository.update(id, title, content, type, publishedAt, expiresAt, authorId)
            ?: throw ResourceNotFoundException("Update failed: $id")
        // Re-embed when title or content changes
        if (title != null || content != null) {
            val newTitle = title ?: record.get(ANNOUNCEMENTS.TITLE)!!
            val newContent = content ?: record.get(ANNOUNCEMENTS.CONTENT)!!
            embedAsync(id, newTitle, newContent)
        }
        return toResponse(record)
    }

    @Transactional
    fun deleteAnnouncement(id: Long) {
        if (!announcementRepository.delete(id)) throw ResourceNotFoundException("Announcement not found: $id")
    }

    /** Re-embed all announcements asynchronously. Returns the number of records submitted. */
    fun backfillEmbeddings(): Int {
        val all = announcementRepository.findAll()
        all.forEach { r ->
            val id = r.get(ANNOUNCEMENTS.ID)!!
            val title = r.get(ANNOUNCEMENTS.TITLE)!!
            val content = r.get(ANNOUNCEMENTS.CONTENT)!!
            embedAsync(id, title, content)
        }
        logger.info("Embedding backfill submitted: count={}", all.size)
        return all.size
    }

    private fun embedAsync(id: Long, title: String, content: String) {
        executor.execute {
            runCatching {
                val vector = embeddingService.embed("$title\n$content") ?: return@runCatching
                announcementRepository.saveEmbedding(id, vector)
                logger.info("Embedding saved: announcementId={}", id)
            }.onFailure { logger.warn("Embedding failed: announcementId={}, error={}", id, it.message) }
        }
    }

    private fun toResponse(r: Record) = AnnouncementResponse(
        id = r.get(ANNOUNCEMENTS.ID)!!,
        title = r.get(ANNOUNCEMENTS.TITLE)!!,
        content = r.get(ANNOUNCEMENTS.CONTENT)!!,
        type = r.get(ANNOUNCEMENTS.TYPE)!!,
        publishedAt = r.get(ANNOUNCEMENTS.PUBLISHED_AT),
        expiresAt = r.get(ANNOUNCEMENTS.EXPIRES_AT),
        authorId = r.get(ANNOUNCEMENTS.AUTHOR_ID),
        authorName = r.get("author_name", String::class.java),
        createdAt = r.get(ANNOUNCEMENTS.CREATED_AT)!!,
        updatedAt = r.get(ANNOUNCEMENTS.UPDATED_AT)!!
    )
}
