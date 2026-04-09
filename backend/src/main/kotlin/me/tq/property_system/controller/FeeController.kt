package me.tq.property_system.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import me.tq.property_system.dto.FeeResponse
import me.tq.property_system.service.FeeService
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

@Tag(name = "Fee Management", description = "收费管理接口")
@RestController
@RequestMapping("/fees")
@SecurityRequirement(name = "bearerAuth")
class FeeController(private val feeService: FeeService) {

    @Operation(summary = "Get All Fees")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    fun getAllFees(@RequestParam(required = false) keyword: String?): ResponseEntity<List<FeeResponse>> =
        ResponseEntity.ok(
            if (!keyword.isNullOrBlank()) feeService.searchFees(keyword)
            else feeService.getAllFees()
        )

    @Operation(summary = "Get Fee by ID")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    fun getFeeById(@PathVariable id: Long): ResponseEntity<FeeResponse> =
        ResponseEntity.ok(feeService.getFeeById(id))

    @Operation(summary = "Create Fee")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    fun createFee(@RequestBody req: CreateFeeRequest): ResponseEntity<FeeResponse> =
        ResponseEntity.ok(feeService.createFee(req.ownerId, req.feeType, req.amount, req.status ?: "UNPAID", req.dueDate, req.description))

    @Operation(summary = "Update Fee")
    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    fun updateFee(@PathVariable id: Long, @RequestBody req: UpdateFeeRequest): ResponseEntity<FeeResponse> =
        ResponseEntity.ok(feeService.updateFee(id, req.ownerId, req.feeType, req.amount, req.status, req.dueDate, req.paidAt, req.description))

    @Operation(summary = "Delete Fee")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    fun deleteFee(@PathVariable id: Long): ResponseEntity<Void> {
        feeService.deleteFee(id)
        return ResponseEntity.noContent().build()
    }
}

data class CreateFeeRequest(
    val ownerId: Long? = null,
    val feeType: String,
    val amount: BigDecimal,
    val status: String? = null,
    val dueDate: LocalDate? = null,
    val description: String? = null
)

data class UpdateFeeRequest(
    val ownerId: Long? = null,
    val feeType: String? = null,
    val amount: BigDecimal? = null,
    val status: String? = null,
    val dueDate: LocalDate? = null,
    val paidAt: LocalDateTime? = null,
    val description: String? = null
)
