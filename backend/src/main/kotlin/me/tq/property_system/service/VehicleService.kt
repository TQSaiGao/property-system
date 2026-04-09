package me.tq.property_system.service

import me.tq.property_system.dto.VehicleResponse
import me.tq.property_system.exception.ResourceNotFoundException
import me.tq.property_system.jooq.tables.Owners.Companion.OWNERS
import me.tq.property_system.jooq.tables.Vehicles.Companion.VEHICLES
import me.tq.property_system.repository.VehicleRepository
import org.jooq.Record
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class VehicleService(private val vehicleRepository: VehicleRepository) {

    @Transactional(readOnly = true)
    fun getAllVehicles(): List<VehicleResponse> =
        vehicleRepository.findAll().map { toResponse(it) }

    @Transactional(readOnly = true)
    fun searchVehicles(keyword: String): List<VehicleResponse> =
        vehicleRepository.search(keyword).map { toResponse(it) }

    @Transactional(readOnly = true)
    fun getVehicleById(id: Long): VehicleResponse =
        vehicleRepository.findById(id)?.let { toResponse(it) }
            ?: throw ResourceNotFoundException("Vehicle not found: $id")

    @Transactional(readOnly = true)
    fun getVehiclesByOwner(ownerId: Long): List<VehicleResponse> =
        vehicleRepository.findByOwnerId(ownerId).map { toResponse(it) }

    @Transactional
    fun createVehicle(ownerId: Long, plateNo: String, brand: String?, color: String?, parkingNo: String?): VehicleResponse {
        val id = vehicleRepository.create(ownerId, plateNo, brand, color, parkingNo)
        val record = vehicleRepository.findById(id) ?: throw ResourceNotFoundException("Vehicle not found after create: $id")
        return toResponse(record)
    }

    @Transactional
    fun updateVehicle(id: Long, ownerId: Long?, plateNo: String?, brand: String?, color: String?, parkingNo: String?): VehicleResponse {
        if (!vehicleRepository.existsById(id)) throw ResourceNotFoundException("Vehicle not found: $id")
        val record = vehicleRepository.update(id, ownerId, plateNo, brand, color, parkingNo)
            ?: throw ResourceNotFoundException("Update failed: $id")
        return toResponse(record)
    }

    @Transactional
    fun deleteVehicle(id: Long) {
        if (!vehicleRepository.delete(id)) throw ResourceNotFoundException("Vehicle not found: $id")
    }

    private fun toResponse(r: Record) = VehicleResponse(
        id = r.get(VEHICLES.ID)!!,
        ownerId = r.get(VEHICLES.OWNER_ID)!!,
        ownerName = r.get(OWNERS.NAME),
        plateNo = r.get(VEHICLES.PLATE_NO)!!,
        brand = r.get(VEHICLES.BRAND),
        color = r.get(VEHICLES.COLOR),
        parkingNo = r.get(VEHICLES.PARKING_NO),
        createdAt = r.get(VEHICLES.CREATED_AT)!!,
        updatedAt = r.get(VEHICLES.UPDATED_AT)!!
    )
}
