package me.tq.property_system.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import me.tq.property_system.dto.OwnerResponse
import me.tq.property_system.service.OwnerService
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*

@Tag(name = "Owner Management", description = "业主信息管理接口")
@RestController
@RequestMapping("/owners")
@SecurityRequirement(name = "bearerAuth")
class OwnerController(private val ownerService: OwnerService) {

    @Operation(summary = "Get All Owners")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    fun getAllOwners(@RequestParam(required = false) keyword: String?): ResponseEntity<List<OwnerResponse>> =
        ResponseEntity.ok(
            if (!keyword.isNullOrBlank()) ownerService.searchOwners(keyword)
            else ownerService.getAllOwners()
        )

    @Operation(summary = "Get Owner by ID")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    fun getOwnerById(@PathVariable id: Long): ResponseEntity<OwnerResponse> =
        ResponseEntity.ok(ownerService.getOwnerById(id))

    @Operation(summary = "Create Owner")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    fun createOwner(@RequestBody req: CreateOwnerRequest): ResponseEntity<OwnerResponse> =
        ResponseEntity.ok(ownerService.createOwner(req.name, req.phone, req.email, req.buildingId, req.houseId, req.idCard))

    @Operation(summary = "Update Owner")
    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    fun updateOwner(@PathVariable id: Long, @RequestBody req: UpdateOwnerRequest): ResponseEntity<OwnerResponse> =
        ResponseEntity.ok(ownerService.updateOwner(id, req.name, req.phone, req.email, req.buildingId, req.houseId, req.idCard))

    @Operation(summary = "Delete Owner")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    fun deleteOwner(@PathVariable id: Long): ResponseEntity<Void> {
        ownerService.deleteOwner(id)
        return ResponseEntity.noContent().build()
    }

    @Operation(summary = "Bind Owner to User")
    @PutMapping("/{id}/user/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    fun bindOwnerToUser(@PathVariable id: Long, @PathVariable userId: Long): ResponseEntity<OwnerResponse> =
        ResponseEntity.ok(ownerService.bindOwnerToUser(id, userId))

    @Operation(summary = "Unbind Owner from User")
    @DeleteMapping("/{id}/user")
    @PreAuthorize("hasRole('ADMIN')")
    fun unbindOwner(@PathVariable id: Long): ResponseEntity<OwnerResponse> =
        ResponseEntity.ok(ownerService.unbindOwner(id))
}

data class CreateOwnerRequest(
    val name: String,
    val phone: String? = null,
    val email: String? = null,
    val buildingId: Long? = null,
    val houseId: Long? = null,
    val idCard: String? = null
)

data class UpdateOwnerRequest(
    val name: String? = null,
    val phone: String? = null,
    val email: String? = null,
    val buildingId: Long? = null,
    val houseId: Long? = null,
    val idCard: String? = null
)
