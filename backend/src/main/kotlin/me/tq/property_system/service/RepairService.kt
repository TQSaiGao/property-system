package me.tq.property_system.service

import me.tq.property_system.dto.RepairResponse
import me.tq.property_system.exception.ResourceNotFoundException
import me.tq.property_system.jooq.tables.Repairs.Companion.REPAIRS
import me.tq.property_system.repository.ImageRepository
import me.tq.property_system.repository.RepairRepository
import org.jooq.Record
import org.springframework.context.ApplicationContext
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
class RepairService(
    private val repairRepository: RepairRepository,
    private val imageRepository: ImageRepository,
    private val applicationContext: ApplicationContext,
) {
    // Lazy to avoid circular dependency with AI services
    private val classifyService by lazy {
        runCatching { applicationContext.getBean("aiRepairClassifyService") as me.tq.property_system.ai.service.AiRepairClassifyService }.getOrNull()
    }

    @Transactional(readOnly = true)
    fun getAllRepairs(): List<RepairResponse> =
        repairRepository.findAll().map { toResponse(it) }

    @Transactional(readOnly = true)
    fun getRepairById(id: Long): RepairResponse =
        repairRepository.findById(id)?.let { toResponse(it) }
            ?: throw ResourceNotFoundException("Repair not found: $id")

    @Transactional(readOnly = true)
    fun getRepairsByStatus(status: String): List<RepairResponse> =
        repairRepository.findByStatus(status).map { toResponse(it) }

    @Transactional(readOnly = true)
    fun searchRepairs(keyword: String): List<RepairResponse> =
        repairRepository.search(keyword).map { toResponse(it) }

    @Transactional
    fun createRepair(
        title: String,
        description: String?,
        status: String = "PENDING",
        priority: String = "NORMAL",
        handlerId: Long?,
        imageId: Long? = null,
        userId: Long? = null,
    ): RepairResponse {
        val id = repairRepository.create(title, description, status, priority, handlerId, imageId, userId)
        val record = repairRepository.findById(id) ?: throw ResourceNotFoundException("Repair not found after create: $id")
        val imageUrl = imageId?.let { imageRepository.findUrlById(it) }
        classifyService?.classifyAsync(id, title, description, imageUrl)
        return toResponse(record)
    }

    @Transactional
    fun updateRepair(
        id: Long,
        title: String?,
        description: String?,
        status: String?,
        priority: String?,
        handlerId: Long?,
        resolvedAt: LocalDateTime?
    ): RepairResponse {
        repairRepository.findById(id) ?: throw ResourceNotFoundException("Repair not found: $id")
        val record = repairRepository.update(id, title, description, status, priority, handlerId, resolvedAt)
            ?: throw ResourceNotFoundException("Update failed: $id")
        return toResponse(record)
    }

    @Transactional
    fun deleteRepair(id: Long) {
        if (!repairRepository.delete(id)) throw ResourceNotFoundException("Repair not found: $id")
    }

    @Transactional
    fun rateRepair(id: Long, userId: Long, rating: Short, comment: String?): RepairResponse {
        val existing = repairRepository.findById(id) ?: throw ResourceNotFoundException("Repair not found: $id")
        if (existing.get(REPAIRS.USER_ID) != userId)
            throw me.tq.property_system.exception.ForbiddenException("You can only rate your own repairs")
        if (existing.get(REPAIRS.STATUS) != "RESOLVED")
            throw me.tq.property_system.exception.BadRequestException("Only RESOLVED repairs can be rated")
        val record = repairRepository.rate(id, rating, comment)
            ?: throw ResourceNotFoundException("Rate failed: $id")
        return toResponse(record)
    }

    fun toResponse(r: Record) = RepairResponse(
        id = r.get(REPAIRS.ID)!!,
        userId = r.get(REPAIRS.USER_ID),
        ownerName = r.get("owner_name", String::class.java),
        title = r.get(REPAIRS.TITLE)!!,
        description = r.get(REPAIRS.DESCRIPTION),
        status = r.get(REPAIRS.STATUS)!!,
        priority = r.get(REPAIRS.PRIORITY)!!,
        handlerId = r.get(REPAIRS.HANDLER_ID),
        handlerName = r.get("handler_name", String::class.java),
        resolvedAt = r.get(REPAIRS.RESOLVED_AT),
        rating = r.get(REPAIRS.RATING),
        ratingComment = r.get(REPAIRS.RATING_COMMENT),
        ratedAt = r.get(REPAIRS.RATED_AT),
        createdAt = r.get(REPAIRS.CREATED_AT)!!,
        updatedAt = r.get(REPAIRS.UPDATED_AT)!!,
        imageId = r.get(REPAIRS.IMAGE_ID),
        imageUrl = r.get("image_url", String::class.java),
        aiCategory = r.get(REPAIRS.AI_CATEGORY),
        aiPriorityHint = r.get(REPAIRS.AI_PRIORITY_HINT),
        aiVisionStatus = r.get(REPAIRS.AI_VISION_STATUS),
    )
}
