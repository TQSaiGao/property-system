package me.tq.property_system.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import me.tq.property_system.dto.BuildingResponse
import me.tq.property_system.service.BuildingService
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*

@Tag(name = "Building Management", description = "小区楼栋管理接口")
@RestController
@RequestMapping("/buildings")
@SecurityRequirement(name = "bearerAuth")
class BuildingController(private val buildingService: BuildingService) {

    @Operation(summary = "Get All Buildings")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    fun getAllBuildings(@RequestParam(required = false) keyword: String?): ResponseEntity<List<BuildingResponse>> =
        ResponseEntity.ok(
            if (!keyword.isNullOrBlank()) buildingService.searchBuildings(keyword)
            else buildingService.getAllBuildings()
        )

    @Operation(summary = "Get Building by ID")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    fun getBuildingById(@PathVariable id: Long): ResponseEntity<BuildingResponse> =
        ResponseEntity.ok(buildingService.getBuildingById(id))

    @Operation(summary = "Create Building")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    fun createBuilding(@RequestBody req: CreateBuildingRequest): ResponseEntity<BuildingResponse> =
        ResponseEntity.ok(buildingService.createBuilding(req.communityName, req.buildingNo, req.description))

    @Operation(summary = "Update Building")
    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    fun updateBuilding(@PathVariable id: Long, @RequestBody req: UpdateBuildingRequest): ResponseEntity<BuildingResponse> =
        ResponseEntity.ok(buildingService.updateBuilding(id, req.communityName, req.buildingNo, req.description))

    @Operation(summary = "Delete Building")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    fun deleteBuilding(@PathVariable id: Long): ResponseEntity<Void> {
        buildingService.deleteBuilding(id)
        return ResponseEntity.noContent().build()
    }
}

data class CreateBuildingRequest(
    val communityName: String,
    val buildingNo: String,
    val description: String? = null
)

data class UpdateBuildingRequest(
    val communityName: String? = null,
    val buildingNo: String? = null,
    val description: String? = null
)
