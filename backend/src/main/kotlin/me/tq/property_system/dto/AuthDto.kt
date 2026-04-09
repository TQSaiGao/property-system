package me.tq.property_system.dto

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size

data class LoginRequest(
        @field:NotBlank(message = "Username cannot be blank")
        @field:Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
        val username: String,
        @field:NotBlank(message = "Password cannot be blank")
        @field:Size(min = 6, max = 100, message = "Password must be between 6 and 100 characters")
        val password: String
)

data class RegisterRequest(
        @field:NotBlank(message = "Username cannot be blank")
        @field:Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
        val username: String,
        @field:NotBlank(message = "Email cannot be blank")
        @field:Email(message = "Email format is incorrect")
        val email: String,
        @field:NotBlank(message = "Password cannot be blank")
        @field:Size(min = 6, max = 100, message = "Password must be between 6 and 100 characters")
        val password: String,
        val firstName: String? = null,
        val lastName: String? = null
)

data class AuthResponse(
        val token: String,
        val refreshToken: String,
        val type: String = "Bearer",
        val username: String,
        val email: String?,
        val phone: String? = null,
        val role: String
)

data class RefreshTokenRequest(
        @field:NotBlank(message = "Refresh token cannot be blank") val refreshToken: String
)

data class TokenRefreshResponse(
        val token: String,
        val refreshToken: String,
        val type: String = "Bearer"
)

data class PhoneSendOtpRequest(
        @field:NotBlank(message = "Phone cannot be blank")
        @field:Pattern(regexp = "^\\+?[0-9]{7,15}$", message = "Invalid phone number format")
        val phone: String
)

data class PhoneSendOtpResponse(
        val message: String,
        /** Exposed only in non-production environments for testing */
        val otpCode: String? = null
)

data class PhoneRegisterRequest(
        @field:NotBlank(message = "Phone cannot be blank")
        @field:Pattern(regexp = "^\\+?[0-9]{7,15}$", message = "Invalid phone number format")
        val phone: String,
        @field:NotBlank(message = "OTP cannot be blank")
        @field:Size(min = 6, max = 6, message = "OTP must be 6 digits")
        val otp: String,
        @field:NotBlank(message = "Username cannot be blank")
        @field:Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
        @field:Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "Username can only contain letters, numbers and underscores")
        val username: String,
        @field:NotBlank(message = "Password cannot be blank")
        @field:Size(min = 6, max = 100, message = "Password must be between 6 and 100 characters")
        val password: String,
        @field:Size(max = 50) val firstName: String? = null,
        @field:Size(max = 50) val lastName: String? = null,
)

data class ForgotPasswordSendOtpRequest(
        @field:NotBlank(message = "Phone cannot be blank")
        @field:Pattern(regexp = "^\\+?[0-9]{7,15}$", message = "Invalid phone number format")
        val phone: String
)

data class ForgotPasswordVerifyOtpRequest(
        @field:NotBlank(message = "Phone cannot be blank")
        @field:Pattern(regexp = "^\\+?[0-9]{7,15}$", message = "Invalid phone number format")
        val phone: String,
        @field:NotBlank(message = "OTP cannot be blank")
        @field:Size(min = 6, max = 6, message = "OTP must be 6 digits")
        val otp: String
)

data class ForgotPasswordVerifyOtpResponse(
        val resetToken: String
)

data class ResetPasswordRequest(
        @field:NotBlank(message = "Reset token cannot be blank")
        val resetToken: String,
        @field:NotBlank(message = "New password cannot be blank")
        @field:Size(min = 6, max = 100, message = "Password must be between 6 and 100 characters")
        val newPassword: String
)
