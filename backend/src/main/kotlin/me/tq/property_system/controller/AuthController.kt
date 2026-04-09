package me.tq.property_system.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import me.tq.property_system.dto.*
import me.tq.property_system.service.AuthServiceJooq
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@Tag(name = "Authentication", description = "Authentication related interfaces")
@RestController
@RequestMapping("/auth")
class AuthController(private val authService: AuthServiceJooq) {

    @Operation(summary = "Register", description = "Register new user with username, email and password")
    @PostMapping("/register")
    fun register(
            @Valid @RequestBody request: RegisterRequest
    ): ResponseEntity<AuthResponse> {
        val response = authService.register(request)
        return ResponseEntity.status(HttpStatus.CREATED).body(response)
    }

    @Operation(summary = "Send registration OTP", description = "Send OTP to phone for registration")
    @PostMapping("/phone/send-otp")
    fun phoneSendOtp(
            @Valid @RequestBody request: PhoneSendOtpRequest
    ): ResponseEntity<PhoneSendOtpResponse> {
        val response = authService.phoneSendOtp(request)
        return ResponseEntity.ok(response)
    }

    @Operation(summary = "Register via phone", description = "Verify OTP and create account")
    @PostMapping("/phone/register")
    fun phoneRegister(
            @Valid @RequestBody request: PhoneRegisterRequest
    ): ResponseEntity<AuthResponse> {
        val response = authService.phoneRegister(request)
        return ResponseEntity.status(HttpStatus.CREATED).body(response)
    }

    @Operation(summary = "Login", description = "Login with username (or phone) and password")
    @PostMapping("/login")
    fun login(
            @Valid @RequestBody request: LoginRequest
    ): ResponseEntity<AuthResponse> {
        val response = authService.login(request)
        return ResponseEntity.ok(response)
    }

    @Operation(summary = "Refresh Token", description = "Refresh token to get new access token")
    @PostMapping("/refresh")
    fun refreshToken(
            @Valid @RequestBody request: RefreshTokenRequest
    ): ResponseEntity<TokenRefreshResponse> {
        val response = authService.refreshToken(request)
        return ResponseEntity.ok(response)
    }

    @Operation(summary = "Logout", description = "Logout current user (client clears token)")
    @PostMapping("/logout")
    fun logout(): ResponseEntity<Void> = ResponseEntity.noContent().build()

    @Operation(summary = "Forgot password: send OTP", description = "Send OTP to registered phone for password reset")
    @PostMapping("/forgot-password/send-otp")
    fun forgotPasswordSendOtp(
            @Valid @RequestBody request: ForgotPasswordSendOtpRequest
    ): ResponseEntity<PhoneSendOtpResponse> {
        val response = authService.forgotPasswordSendOtp(request)
        return ResponseEntity.ok(response)
    }

    @Operation(summary = "Forgot password: verify OTP", description = "Verify OTP and receive a reset token")
    @PostMapping("/forgot-password/verify-otp")
    fun forgotPasswordVerifyOtp(
            @Valid @RequestBody request: ForgotPasswordVerifyOtpRequest
    ): ResponseEntity<ForgotPasswordVerifyOtpResponse> {
        val response = authService.forgotPasswordVerifyOtp(request)
        return ResponseEntity.ok(response)
    }

    @Operation(summary = "Forgot password: reset", description = "Set new password using the reset token")
    @PostMapping("/forgot-password/reset")
    fun resetPassword(
            @Valid @RequestBody request: ResetPasswordRequest
    ): ResponseEntity<Void> {
        authService.resetPassword(request)
        return ResponseEntity.noContent().build()
    }
}
