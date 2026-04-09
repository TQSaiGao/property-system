package me.tq.property_system.service

import me.tq.property_system.dto.BuildingResponse
import me.tq.property_system.exception.ResourceNotFoundException
import me.tq.property_system.repository.BuildingRepository
import me.tq.property_system.repository.BuildingWithStats
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class BuildingService(private val buildingRepository: BuildingRepository) {

    @Transactional(readOnly = true)
    fun getAllBuildings(): List<BuildingResponse> =
        buildingRepository.findAll().map { toResponse(it) }

    @Transactional(readOnly = true)
    fun getBuildingById(id: Long): BuildingResponse =
        buildingRepository.findById(id)?.let { toResponse(it) }
            ?: throw ResourceNotFoundException("Building not found: $id")

    @Transactional(readOnly = true)
    fun searchBuildings(keyword: String): List<BuildingResponse> =
        buildingRepository.search(keyword).map { toResponse(it) }

    @Transactional
    fun createBuilding(
        communityName: String,
        buildingNo: String,
        description: String?
    ): BuildingResponse {
        val record = buildingRepository.create(communityName, buildingNo, description)
        return toResponse(record)
    }

    @Transactional
    fun updateBuilding(
        id: Long,
        communityName: String?,
        buildingNo: String?,
        description: String?
    ): BuildingResponse {
        if (!buildingRepository.existsById(id)) throw ResourceNotFoundException("Building not found: $id")
        val record = buildingRepository.update(id, communityName, buildingNo, description)
            ?: throw ResourceNotFoundException("Update failed: $id")
        return toResponse(record)
    }

    @Transactional
    fun deleteBuilding(id: Long) {
        if (!buildingRepository.delete(id)) throw ResourceNotFoundException("Building not found: $id")
    }

    private fun toResponse(s: BuildingWithStats) = BuildingResponse(
        id = s.record.id!!,
        communityName = s.record.communityName!!,
        buildingNo = s.record.buildingNo!!,
        totalFloors = s.totalFloors,
        totalHouses = s.totalHouses,
        description = s.record.description,
        createdAt = s.record.createdAt!!,
        updatedAt = s.record.updatedAt!!
    )
}
