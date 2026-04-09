package me.tq.property_system.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import me.tq.property_system.dto.HouseResponse
import me.tq.property_system.service.FloorConfig
import me.tq.property_system.service.HouseService
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*
import java.math.BigDecimal

@Tag(name = "House Management", description = "房屋信息管理接口")
@RestController
@SecurityRequirement(name = "bearerAuth")
class HouseController(private val houseService: HouseService) {

    @Operation(summary = "Get Houses by Building")
    @GetMapping("/buildings/{buildingId}/houses")
    @PreAuthorize("hasRole('ADMIN')")
    fun getHousesByBuilding(
        @PathVariable buildingId: Long,
        @RequestParam(required = false) vacantOnly: Boolean?
    ): ResponseEntity<List<HouseResponse>> =
        ResponseEntity.ok(
            if (vacantOnly == true) houseService.getVacantHousesByBuilding(buildingId)
            else houseService.getHousesByBuilding(buildingId)
        )

    @Operation(summary = "Update House")
    @PutMapping("/houses/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    fun updateHouse(@PathVariable id: Long, @RequestBody req: UpdateHouseRequest): ResponseEntity<HouseResponse> =
        ResponseEntity.ok(houseService.updateHouse(id, req.area, req.status))

    @Operation(summary = "Generate Houses for Building")
    @PostMapping("/buildings/{buildingId}/houses/generate")
    @PreAuthorize("hasRole('ADMIN')")
    fun generateHouses(
        @PathVariable buildingId: Long,
        @RequestBody req: GenerateHousesRequest
    ): ResponseEntity<Void> {
        houseService.generateHouses(
            buildingId,
            req.floors.map { FloorConfig(floorNo = it.floorNo, units = it.units) }
        )
        return ResponseEntity.ok().build()
    }
}

data class UpdateHouseRequest(
    val area: BigDecimal? = null,
    val status: String? = null
)

data class GenerateHousesRequest(
    val floors: List<FloorUnitsRequest>
)

data class FloorUnitsRequest(
    val floorNo: Int,
    val units: Int
)
