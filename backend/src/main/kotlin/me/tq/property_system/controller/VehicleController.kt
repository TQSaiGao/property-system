package me.tq.property_system.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import me.tq.property_system.dto.VehicleResponse
import me.tq.property_system.service.VehicleService
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*

@Tag(name = "Vehicle Management", description = "车辆管理接口")
@RestController
@RequestMapping("/vehicles")
@SecurityRequirement(name = "bearerAuth")
class VehicleController(private val vehicleService: VehicleService) {

    @Operation(summary = "Get All Vehicles")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    fun getAllVehicles(@RequestParam(required = false) keyword: String?): ResponseEntity<List<VehicleResponse>> =
        ResponseEntity.ok(
            if (!keyword.isNullOrBlank()) vehicleService.searchVehicles(keyword)
            else vehicleService.getAllVehicles()
        )

    @Operation(summary = "Get Vehicle by ID")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    fun getVehicleById(@PathVariable id: Long): ResponseEntity<VehicleResponse> =
        ResponseEntity.ok(vehicleService.getVehicleById(id))

    @Operation(summary = "Create Vehicle")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    fun createVehicle(@RequestBody req: CreateVehicleRequest): ResponseEntity<VehicleResponse> =
        ResponseEntity.ok(vehicleService.createVehicle(req.ownerId, req.plateNo, req.brand, req.color, req.parkingNo))

    @Operation(summary = "Update Vehicle")
    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    fun updateVehicle(@PathVariable id: Long, @RequestBody req: UpdateVehicleRequest): ResponseEntity<VehicleResponse> =
        ResponseEntity.ok(vehicleService.updateVehicle(id, req.ownerId, req.plateNo, req.brand, req.color, req.parkingNo))

    @Operation(summary = "Delete Vehicle")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    fun deleteVehicle(@PathVariable id: Long): ResponseEntity<Void> {
        vehicleService.deleteVehicle(id)
        return ResponseEntity.noContent().build()
    }
}

data class CreateVehicleRequest(
    val ownerId: Long,
    val plateNo: String,
    val brand: String? = null,
    val color: String? = null,
    val parkingNo: String? = null
)

data class UpdateVehicleRequest(
    val ownerId: Long? = null,
    val plateNo: String? = null,
    val brand: String? = null,
    val color: String? = null,
    val parkingNo: String? = null
)
