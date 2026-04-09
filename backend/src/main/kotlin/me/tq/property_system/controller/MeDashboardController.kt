package me.tq.property_system.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import me.tq.property_system.dto.AnnouncementResponse
import me.tq.property_system.dto.FeeResponse
import me.tq.property_system.dto.RepairResponse
import me.tq.property_system.dto.VehicleResponse
import me.tq.property_system.service.AnnouncementService
import me.tq.property_system.service.UserDashboardService
import me.tq.property_system.service.UserDashboardSummary
import me.tq.property_system.service.UserFeeService
import me.tq.property_system.service.UserRepairService
import me.tq.property_system.service.UserServiceJooq
import me.tq.property_system.service.UserVehicleService
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
import jakarta.validation.Valid
import jakarta.validation.constraints.Size
import me.tq.property_system.dto.UserResponse
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@Tag(name = "Me", description = "当前用户仪表盘")
@RestController
@RequestMapping("/me")
@SecurityRequirement(name = "bearerAuth")
class MeDashboardController(
    private val userDashboardService: UserDashboardService,
    private val userFeeService: UserFeeService,
    private val userRepairService: UserRepairService,
    private val userVehicleService: UserVehicleService,
    private val userService: UserServiceJooq,
    private val announcementService: AnnouncementService,
) {

    @Operation(summary = "Get My Profile")
    @GetMapping("/profile")
    fun getMyProfile(@AuthenticationPrincipal principal: UserDetails): ResponseEntity<UserResponse> =
        ResponseEntity.ok(userService.getUserByUsername(principal.username))

    @Operation(summary = "Update My Profile")
    @PatchMapping("/profile")
    fun updateMyProfile(
        @Valid @RequestBody body: UpdateMyProfileRequest,
        @AuthenticationPrincipal principal: UserDetails,
    ): ResponseEntity<UserResponse> {
        val me = userService.getUserByUsername(principal.username)
        return ResponseEntity.ok(
            userService.updateUser(
                id = me.id,
                email = body.email,
                firstName = body.firstName,
                lastName = body.lastName,
            )
        )
    }

    @Operation(summary = "Get My Dashboard Summary")
    @GetMapping("/dashboard")
    fun getDashboard(@AuthenticationPrincipal principal: UserDetails): ResponseEntity<UserDashboardSummary> =
        ResponseEntity.ok(userDashboardService.getDashboard(principal.username))

    @Operation(summary = "Get My Fees")
    @GetMapping("/fees")
    fun getMyFees(@AuthenticationPrincipal principal: UserDetails): ResponseEntity<List<FeeResponse>> =
        ResponseEntity.ok(userFeeService.getMyFees(principal.username))

    @Operation(summary = "Pay My Fee")
    @PostMapping("/fees/{id}/pay")
    fun payMyFee(
        @PathVariable id: Long,
        @AuthenticationPrincipal principal: UserDetails
    ): ResponseEntity<FeeResponse> =
        ResponseEntity.ok(userFeeService.payMyFee(principal.username, id))

    @Operation(summary = "Get My Repairs")
    @GetMapping("/repairs")
    fun getMyRepairs(@AuthenticationPrincipal principal: UserDetails): ResponseEntity<List<RepairResponse>> =
        ResponseEntity.ok(userRepairService.getMyRepairs(principal.username))

    @Operation(summary = "Submit Repair Request", description = "提交报修工单，可附带图片 URL 触发 AI 图片识别")
    @PostMapping("/repairs")
    fun submitMyRepair(
        @RequestBody req: SubmitRepairRequest,
        @AuthenticationPrincipal principal: UserDetails,
    ): ResponseEntity<RepairResponse> =
        ResponseEntity.ok(userRepairService.createMyRepair(principal.username, req.title, req.description, req.imageId))

    @Operation(summary = "Get My Vehicles")
    @GetMapping("/vehicles")
    fun getMyVehicles(@AuthenticationPrincipal principal: UserDetails): ResponseEntity<List<VehicleResponse>> =
        ResponseEntity.ok(userVehicleService.getMyVehicles(principal.username))

    @Operation(summary = "Search Announcements", description = "搜索公告，支持语义搜索（semantic=true）")
    @GetMapping("/announcements")
    fun searchAnnouncements(
        @RequestParam(required = false) q: String?,
        @RequestParam(required = false, defaultValue = "false") semantic: Boolean,
    ): ResponseEntity<List<AnnouncementResponse>> =
        ResponseEntity.ok(
            when {
                !q.isNullOrBlank() && semantic -> announcementService.semanticSearchAnnouncements(q)
                !q.isNullOrBlank() -> announcementService.searchAnnouncements(q)
                else -> announcementService.getAllAnnouncements()
            }
        )

    @Operation(summary = "Change My Password")
    @PostMapping("/change-password")
    fun changePassword(
        @Valid @RequestBody req: ChangePasswordRequest,
        @AuthenticationPrincipal principal: UserDetails,
    ): ResponseEntity<Void> {
        userService.changePassword(principal.username, req.currentPassword, req.newPassword)
        return ResponseEntity.noContent().build()
    }

    @Operation(summary = "Rate My Repair")
    @PostMapping("/repairs/{id}/rate")
    fun rateMyRepair(
        @PathVariable id: Long,
        @RequestBody req: RateRepairRequest,
        @AuthenticationPrincipal principal: UserDetails
    ): ResponseEntity<RepairResponse> =
        ResponseEntity.ok(userRepairService.rateMyRepair(principal.username, id, req.rating, req.comment))
}

data class SubmitRepairRequest(
    val title: String,
    val description: String? = null,
    val imageId: Long? = null,
)

data class RateRepairRequest(
    val rating: Short,
    val comment: String? = null
)

data class UpdateMyProfileRequest(
    val email: String? = null,
    val firstName: String? = null,
    val lastName: String? = null,
)

data class ChangePasswordRequest(
    @field:Size(min = 1) val currentPassword: String,
    @field:Size(min = 6, max = 100) val newPassword: String,
)
