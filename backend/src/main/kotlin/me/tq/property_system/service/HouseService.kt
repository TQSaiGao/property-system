package me.tq.property_system.service

import me.tq.property_system.dto.HouseResponse
import me.tq.property_system.exception.BadRequestException
import me.tq.property_system.exception.ResourceNotFoundException
import me.tq.property_system.jooq.tables.Owners.Companion.OWNERS
import me.tq.property_system.repository.BuildingRepository
import me.tq.property_system.jooq.tables.records.HousesRecord
import me.tq.property_system.repository.HouseRepository
import me.tq.property_system.repository.OwnerRepository
import org.jooq.Record
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal

@Service
class HouseService(
    private val buildingRepository: BuildingRepository,
    private val houseRepository: HouseRepository,
    private val ownerRepository: OwnerRepository,
) {

    @Transactional(readOnly = true)
    fun getHousesByBuilding(buildingId: Long): List<HouseResponse> {
        val houses = houseRepository.findByBuildingId(buildingId)
        val ownerByHouseId: Map<Long, Record> = ownerRepository.findByHouseIds(
            houses.mapNotNull { it.id }
        ).associateBy { it.get(OWNERS.HOUSE_ID)!! }
        return houses.map { h -> toResponse(h, ownerByHouseId[h.id!!]) }
    }

    @Transactional(readOnly = true)
    fun getVacantHousesByBuilding(buildingId: Long): List<HouseResponse> =
        houseRepository.findVacantByBuildingId(buildingId).map { toResponse(it, null) }

    @Transactional
    fun updateHouse(id: Long, area: BigDecimal?, status: String?): HouseResponse {
        if (!houseRepository.existsById(id)) throw ResourceNotFoundException("House not found: $id")
        val record = houseRepository.update(id, area, status)
            ?: throw ResourceNotFoundException("Update failed: $id")
        return toResponse(record, null)
    }

    @Transactional
    fun generateHouses(buildingId: Long, floorConfigs: List<FloorConfig>) {
        if (!buildingRepository.existsById(buildingId)) {
            throw ResourceNotFoundException("Building not found: $buildingId")
        }

        val normalizedConfigs = floorConfigs
            .map { it.copy(units = it.units.coerceAtLeast(0)) }
            .sortedBy { it.floorNo }

        val duplicatedFloors = normalizedConfigs
            .groupBy { it.floorNo }
            .filterValues { it.size > 1 }
            .keys
        if (duplicatedFloors.isNotEmpty()) {
            throw BadRequestException("Duplicate floor numbers are not allowed")
        }
        if (normalizedConfigs.any { it.floorNo <= 0 }) {
            throw BadRequestException("Floor number must be greater than 0")
        }
        if (normalizedConfigs.any { it.units !in 0..50 }) {
            throw BadRequestException("Units per floor must be between 0 and 50")
        }

        val desiredHouses = normalizedConfigs.flatMap { config ->
            (1..config.units).map { unit ->
                config.floorNo to "${config.floorNo}0${unit}".padStart(3, '0')
            }
        }.toSet()
        val existingHouses = getHousesByBuilding(buildingId)

        val housesToDelete = existingHouses.filter { house ->
            (house.floorNo to house.houseNo) !in desiredHouses
        }

        val occupiedToDelete = housesToDelete.filter { it.ownerId != null }
        if (occupiedToDelete.isNotEmpty()) {
            val houseNos = occupiedToDelete.joinToString(", ") { it.houseNo }
            throw BadRequestException("Cannot remove houses bound to owners: $houseNos")
        }

        houseRepository.deleteByIds(housesToDelete.map { it.id })

        val existingKeys = existingHouses.map { it.floorNo to it.houseNo }.toSet()
        val floorsToCreate = normalizedConfigs.map { it.floorNo to it.units }
        if (desiredHouses.any { it !in existingKeys }) {
            houseRepository.bulkCreate(buildingId, floorsToCreate)
        }
    }

    private fun toResponse(h: HousesRecord, ownerRec: Record?) = HouseResponse(
        id = h.id!!,
        buildingId = h.buildingId!!,
        floorNo = h.floorNo!!.toInt(),
        houseNo = h.houseNo!!,
        area = h.area,
        status = h.status!!,
        ownerId = ownerRec?.get(OWNERS.ID),
        ownerName = ownerRec?.get(OWNERS.NAME),
        ownerPhone = ownerRec?.get(OWNERS.PHONE),
        createdAt = h.createdAt!!,
        updatedAt = h.updatedAt!!
    )
}

data class FloorConfig(
    val floorNo: Int,
    val units: Int
)
