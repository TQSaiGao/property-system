package me.tq.property_system.service

import me.tq.property_system.dto.RepairResponse
import me.tq.property_system.exception.ResourceNotFoundException
import me.tq.property_system.repository.RepairRepository
import me.tq.property_system.repository.UserRepositoryJooq
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class UserRepairService(
    private val userRepository: UserRepositoryJooq,
    private val repairService: RepairService,
    private val repairRepository: RepairRepository,
) {

    @Transactional(readOnly = true)
    fun getMyRepairs(username: String): List<RepairResponse> {
        val user = userRepository.findByUsername(username) ?: return emptyList()
        return repairRepository.findByUserId(user.id!!).map { repairService.toResponse(it) }
    }

    @Transactional
    fun createMyRepair(
        username: String,
        title: String,
        description: String?,
        imageId: Long?,
    ): RepairResponse {
        val userId = userRepository.findByUsername(username)?.id
        return repairService.createRepair(
            title = title,
            description = description,
            handlerId = null,
            imageId = imageId,
            userId = userId,
        )
    }

    @Transactional
    fun rateMyRepair(username: String, repairId: Long, rating: Short, comment: String?): RepairResponse {
        val userId = userRepository.findByUsername(username)?.id
            ?: throw ResourceNotFoundException("User not found")
        return repairService.rateRepair(repairId, userId, rating, comment)
    }
}
