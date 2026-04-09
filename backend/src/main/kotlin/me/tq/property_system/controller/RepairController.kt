package me.tq.property_system.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import me.tq.property_system.dto.RepairResponse
import me.tq.property_system.service.RepairService
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*
import java.time.LocalDateTime

@Tag(name = "Repair Management", description = "报修服务管理接口")
@RestController
@RequestMapping("/repairs")
@SecurityRequirement(name = "bearerAuth")
class RepairController(private val repairService: RepairService) {

    @Operation(summary = "Get All Repairs")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    fun getAllRepairs(@RequestParam(required = false) keyword: String?): ResponseEntity<List<RepairResponse>> =
        ResponseEntity.ok(
            if (!keyword.isNullOrBlank()) repairService.searchRepairs(keyword)
            else repairService.getAllRepairs()
        )

    @Operation(summary = "Get Repair by ID")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    fun getRepairById(@PathVariable id: Long): ResponseEntity<RepairResponse> =
        ResponseEntity.ok(repairService.getRepairById(id))

    @Operation(summary = "Create Repair")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    fun createRepair(@RequestBody req: CreateRepairRequest): ResponseEntity<RepairResponse> =
        ResponseEntity.ok(repairService.createRepair(req.title, req.description, req.status ?: "PENDING", req.priority ?: "NORMAL", req.handlerId, req.imageId))

    @Operation(summary = "Update Repair")
    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    fun updateRepair(@PathVariable id: Long, @RequestBody req: UpdateRepairRequest): ResponseEntity<RepairResponse> =
        ResponseEntity.ok(repairService.updateRepair(id, req.title, req.description, req.status, req.priority, req.handlerId, req.resolvedAt))

    @Operation(summary = "Delete Repair")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    fun deleteRepair(@PathVariable id: Long): ResponseEntity<Void> {
        repairService.deleteRepair(id)
        return ResponseEntity.noContent().build()
    }
}

data class CreateRepairRequest(
    val title: String,
    val description: String? = null,
    val status: String? = null,
    val priority: String? = null,
    val handlerId: Long? = null,
    val imageId: Long? = null,
)

data class UpdateRepairRequest(
    val title: String? = null,
    val description: String? = null,
    val status: String? = null,
    val priority: String? = null,
    val handlerId: Long? = null,
    val resolvedAt: LocalDateTime? = null
)
