package me.tq.property_system.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import me.tq.property_system.dto.OtpRecordResponse
import me.tq.property_system.service.OtpService
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@Tag(name = "OTP", description = "OTP verification records (admin only)")
@RestController
@RequestMapping("/otp")
@PreAuthorize("hasRole('ADMIN')")
class OtpController(private val otpService: OtpService) {

    @Operation(
        summary = "List recent OTP records",
        description = "Returns the most recent OTP records. Useful for testing when SMS provider is set to console."
    )
    @GetMapping("/records")
    fun listOtpRecords(
        @RequestParam(defaultValue = "50") limit: Int
    ): ResponseEntity<List<OtpRecordResponse>> =
        ResponseEntity.ok(otpService.listRecent(limit.coerceIn(1, 200)))
}
