package me.tq.property_system.service

import me.tq.property_system.dto.OwnerResponse
import me.tq.property_system.exception.BadRequestException
import me.tq.property_system.exception.ConflictException
import me.tq.property_system.exception.ResourceNotFoundException
import me.tq.property_system.jooq.tables.Buildings.Companion.BUILDINGS
import me.tq.property_system.jooq.tables.Houses.Companion.HOUSES
import me.tq.property_system.jooq.tables.Owners.Companion.OWNERS
import me.tq.property_system.jooq.tables.Users.Companion.USERS
import me.tq.property_system.repository.HouseRepository
import me.tq.property_system.repository.OwnerRepository
import org.jooq.Record
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
class OwnerService(
    private val ownerRepository: OwnerRepository,
    private val houseRepository: HouseRepository,
) {

    @Transactional(readOnly = true)
    fun getAllOwners(): List<OwnerResponse> =
        ownerRepository.findAll().map { toResponse(it) }

    @Transactional(readOnly = true)
    fun getOwnerById(id: Long): OwnerResponse =
        ownerRepository.findById(id)?.let { toResponse(it) }
            ?: throw ResourceNotFoundException("Owner not found: $id")

    @Transactional(readOnly = true)
    fun getOwnersByBuilding(buildingId: Long): List<OwnerResponse> =
        ownerRepository.findByBuildingId(buildingId).map { toResponse(it) }

    @Transactional(readOnly = true)
    fun searchOwners(keyword: String): List<OwnerResponse> =
        ownerRepository.search(keyword).map { toResponse(it) }

    @Transactional
    fun createOwner(
        name: String,
        phone: String?,
        email: String?,
        buildingId: Long?,
        houseId: Long?,
        idCard: String?
    ): OwnerResponse {
        val normalizedBuildingId = resolveBuildingId(buildingId, houseId)
        ensureHouseAvailable(houseId, null)
        val id = ownerRepository.create(name, phone, email, normalizedBuildingId, houseId, idCard)
        if (houseId != null) houseRepository.update(houseId, null, "OCCUPIED")
        val record = ownerRepository.findById(id) ?: throw ResourceNotFoundException("Owner not found after create: $id")
        return toResponse(record)
    }

    @Transactional
    fun updateOwner(
        id: Long,
        name: String?,
        phone: String?,
        email: String?,
        buildingId: Long?,
        houseId: Long?,
        idCard: String?
    ): OwnerResponse {
        val existing = ownerRepository.findById(id) ?: throw ResourceNotFoundException("Owner not found: $id")
        val oldHouseId = existing.get(OWNERS.HOUSE_ID)
        val normalizedBuildingId = resolveBuildingId(
            requestedBuildingId = buildingId ?: existing.get(OWNERS.BUILDING_ID),
            houseId = houseId
        )
        ensureHouseAvailable(houseId, id)
        val record = ownerRepository.update(id, name, phone, email, normalizedBuildingId, houseId, idCard)
            ?: throw ResourceNotFoundException("Update failed: $id")
        if (oldHouseId != houseId) {
            if (oldHouseId != null) houseRepository.update(oldHouseId, null, "VACANT")
            if (houseId != null) houseRepository.update(houseId, null, "OCCUPIED")
        }
        return toResponse(record)
    }

    @Transactional
    fun deleteOwner(id: Long) {
        val existing = ownerRepository.findById(id) ?: throw ResourceNotFoundException("Owner not found: $id")
        val houseId = existing.get(OWNERS.HOUSE_ID)
        if (!ownerRepository.delete(id)) throw ResourceNotFoundException("Owner not found: $id")
        if (houseId != null) houseRepository.update(houseId, null, "VACANT")
    }

    @Transactional
    fun bindOwnerToUser(id: Long, userId: Long): OwnerResponse {
        if (!ownerRepository.existsById(id)) throw ResourceNotFoundException("Owner not found: $id")
        ownerRepository.bindUser(id, userId)
        return ownerRepository.findById(id)?.let { toResponse(it) }
            ?: throw ResourceNotFoundException("Owner not found: $id")
    }

    @Transactional
    fun unbindOwner(id: Long): OwnerResponse {
        if (!ownerRepository.existsById(id)) throw ResourceNotFoundException("Owner not found: $id")
        ownerRepository.unbindUser(id)
        return ownerRepository.findById(id)?.let { toResponse(it) }
            ?: throw ResourceNotFoundException("Owner not found: $id")
    }

    @Transactional(readOnly = true)
    fun getOwnersByUserId(userId: Long): List<OwnerResponse> =
        ownerRepository.findByUserId(userId).map { toResponse(it) }

    private fun resolveBuildingId(requestedBuildingId: Long?, houseId: Long?): Long? {
        if (houseId == null) return requestedBuildingId
        val house = houseRepository.findById(houseId)
            ?: throw ResourceNotFoundException("House not found: $houseId")
        val houseBuildingId = house.buildingId!!
        if (requestedBuildingId != null && requestedBuildingId != houseBuildingId) {
            throw BadRequestException("Selected house does not belong to the specified building")
        }
        return houseBuildingId
    }

    private fun ensureHouseAvailable(houseId: Long?, currentOwnerId: Long?) {
        if (houseId == null) return
        val existingOwner = ownerRepository.findByHouseId(houseId) ?: return
        val existingOwnerId = existingOwner.get(OWNERS.ID)
        if (existingOwnerId != currentOwnerId) {
            throw ConflictException("This house is already bound to another owner")
        }
    }

    private fun toResponse(r: Record) = OwnerResponse(
        id = r.get(OWNERS.ID)!!,
        name = r.get(OWNERS.NAME)!!,
        phone = r.get(OWNERS.PHONE),
        email = r.get(OWNERS.EMAIL),
        buildingId = r.get(OWNERS.BUILDING_ID),
        buildingNo = r.get(BUILDINGS.BUILDING_NO),
        communityName = r.get(BUILDINGS.COMMUNITY_NAME),
        houseId = r.get(OWNERS.HOUSE_ID),
        houseNo = r.get(HOUSES.HOUSE_NO),
        idCard = r.get(OWNERS.ID_CARD),
        userId = r.get(OWNERS.USER_ID),
        username = r.get(USERS.USERNAME),
        createdAt = r.get(OWNERS.CREATED_AT)!!,
        updatedAt = r.get(OWNERS.UPDATED_AT)!!
    )
}
