package me.tq.property_system.service

import me.tq.property_system.dto.*
import me.tq.property_system.exception.BadRequestException
import me.tq.property_system.exception.ConflictException
import me.tq.property_system.exception.ResourceNotFoundException
import me.tq.property_system.exception.UnauthorizedException
import me.tq.property_system.repository.UserRepositoryJooq
import me.tq.property_system.security.JwtUtils
import me.tq.property_system.security.UserDetailsImpl
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

private fun String?.visibleEmail(): String? =
        if (this?.endsWith("@phone.placeholder") == true || this?.endsWith("@wechat.placeholder") == true) null else this

/** Authentication service using jOOQ for database operations */
@Service
class AuthServiceJooq(
        private val userRepository: UserRepositoryJooq,
        private val passwordEncoder: PasswordEncoder,
        private val authenticationManager: AuthenticationManager,
        private val jwtUtils: JwtUtils,
        private val userDetailsService: UserDetailsService,
        private val otpService: OtpService,
        private val wechatOAuthService: WechatOAuthService,
) {

    @Transactional
    fun register(request: RegisterRequest): AuthResponse {
        if (userRepository.existsByUsername(request.username)) {
            throw ConflictException("Username already exists: ${request.username}")
        }
        if (userRepository.existsByEmail(request.email)) {
            throw ConflictException("Email already registered: ${request.email}")
        }

        val hashedPassword = passwordEncoder.encode(request.password)
                ?: throw IllegalStateException("Password encoding failed")

        val savedUser =
                userRepository.create(
                        username = request.username,
                        email = request.email,
                        hashedPassword = hashedPassword,
                        firstName = request.firstName,
                        lastName = request.lastName,
                        role = "USER"
                )

        val userDetails = UserDetailsImpl.fromUsersRecord(savedUser)
        return AuthResponse(
                token = jwtUtils.generateToken(userDetails),
                refreshToken = jwtUtils.generateRefreshToken(userDetails),
                username = savedUser.username,
                email = savedUser.email.visibleEmail(),
                role = savedUser.role ?: "USER"
        )
    }

    fun login(request: LoginRequest): AuthResponse {
        val authentication =
                authenticationManager.authenticate(
                        UsernamePasswordAuthenticationToken(request.username, request.password)
                )

        val userDetails = authentication.principal as UserDetailsImpl
        return AuthResponse(
                token = jwtUtils.generateToken(userDetails),
                refreshToken = jwtUtils.generateRefreshToken(userDetails),
                username = userDetails.username,
                email = userDetails.getEmail().visibleEmail(),
                role = userDetails.authorities.firstOrNull()?.authority?.removePrefix("ROLE_")
                                ?: "USER"
        )
    }

    fun refreshToken(request: RefreshTokenRequest): TokenRefreshResponse {
        val username =
                jwtUtils.getUsernameFromToken(request.refreshToken)
                        ?: throw UnauthorizedException("Invalid refresh token")

        val userDetails = userDetailsService.loadUserByUsername(username)

        if (!jwtUtils.validateToken(request.refreshToken, userDetails)) {
            throw UnauthorizedException("Refresh token expired or invalid")
        }

        return TokenRefreshResponse(
                token = jwtUtils.generateToken(userDetails),
                refreshToken = jwtUtils.generateRefreshToken(userDetails)
        )
    }

    @Transactional(readOnly = true)
    fun validateToken(token: String): Boolean {
        return try {
            val username = jwtUtils.getUsernameFromToken(token)
            if (username != null) {
                val userDetails = userDetailsService.loadUserByUsername(username)
                jwtUtils.validateToken(token, userDetails)
            } else {
                false
            }
        } catch (e: Exception) {
            false
        }
    }

    fun phoneSendOtp(request: PhoneSendOtpRequest): PhoneSendOtpResponse {
        // Check if phone already registered
        if (userRepository.existsByPhone(request.phone)) {
            throw ConflictException("Phone number already registered: ${request.phone}")
        }
        val otpCode = otpService.sendOtp(request.phone, OtpService.PURPOSE_REGISTER)
        // Return OTP only in non-production (no Spring profile check here; service logs it)
        return PhoneSendOtpResponse(
                message = "OTP sent to ${request.phone}",
                otpCode = otpCode  // TODO: remove in production, use SMS delivery instead
        )
    }

    @Transactional
    fun phoneRegister(request: PhoneRegisterRequest): AuthResponse {
        if (userRepository.existsByPhone(request.phone)) {
            throw ConflictException("Phone number already registered")
        }

        if (userRepository.existsByUsername(request.username)) {
            throw ConflictException("Username already exists: ${request.username}")
        }

        // Verify and consume OTP
        val otpId = otpService.verifyOtp(request.phone, request.otp, OtpService.PURPOSE_REGISTER)

        val hashedPassword = passwordEncoder.encode(request.password)!!
        val savedUser = userRepository.createPhoneUser(
            phone = request.phone,
            username = request.username,
            hashedPassword = hashedPassword,
            firstName = request.firstName,
            lastName = request.lastName,
        )
        otpService.consumeVerifiedOtp(otpId, request.phone, OtpService.PURPOSE_REGISTER)
        val userDetails = UserDetailsImpl.fromUsersRecord(savedUser)

        return AuthResponse(
                token = jwtUtils.generateToken(userDetails),
                refreshToken = jwtUtils.generateRefreshToken(userDetails),
                username = savedUser.username,
                email = savedUser.email.visibleEmail(),
                phone = request.phone,
                role = savedUser.role ?: "USER"
        )
    }

    fun forgotPasswordSendOtp(request: ForgotPasswordSendOtpRequest): PhoneSendOtpResponse {
        // Phone must be registered
        val user = userRepository.findByPhone(request.phone)
                ?: throw ResourceNotFoundException("No account found for phone: ${request.phone}")

        if (user.enabled != true) {
            throw BadRequestException("Account is disabled")
        }

        val otpCode = otpService.sendOtp(request.phone, OtpService.PURPOSE_RESET_PASSWORD)
        return PhoneSendOtpResponse(
                message = "OTP sent to ${request.phone}",
                otpCode = otpCode  // TODO: remove in production
        )
    }

    fun forgotPasswordVerifyOtp(
            request: ForgotPasswordVerifyOtpRequest
    ): ForgotPasswordVerifyOtpResponse {
        val otpId = otpService.verifyOtp(request.phone, request.otp, OtpService.PURPOSE_RESET_PASSWORD)
        // Use the OTP record ID as a simple reset token
        return ForgotPasswordVerifyOtpResponse(resetToken = "$otpId:${request.phone}")
    }

    @Transactional
    fun wechatLogin(code: String): AuthResponse {
        val tokenResp = wechatOAuthService.getTokenByCode(code)
        val openid = tokenResp.openid ?: throw BadRequestException("Invalid WeChat code")

        val user = userRepository.findByWechatOpenid(openid)
            ?: userRepository.createWechatUser(openid = openid)

        if (user.enabled != true) throw UnauthorizedException("Account is disabled")

        val userDetails = UserDetailsImpl.fromUsersRecord(user)
        return AuthResponse(
            token = jwtUtils.generateToken(userDetails),
            refreshToken = jwtUtils.generateRefreshToken(userDetails),
            username = user.username,
            email = user.email.visibleEmail(),
            role = user.role ?: "USER"
        )
    }

    @Transactional
    fun resetPassword(request: ResetPasswordRequest): Unit {
        val parts = request.resetToken.split(":")
        if (parts.size != 2) throw BadRequestException("Invalid reset token")

        val otpId = parts[0].toLongOrNull() ?: throw BadRequestException("Invalid reset token")
        val phone = parts[1]

        // Consume the verified OTP (validates it's still valid)
        otpService.consumeVerifiedOtp(otpId, phone, OtpService.PURPOSE_RESET_PASSWORD)

        val user = userRepository.findByPhone(phone)
                ?: throw ResourceNotFoundException("Account not found")

        val hashedPassword = passwordEncoder.encode(request.newPassword)
                ?: throw IllegalStateException("Password encoding failed")
        userRepository.updatePasswordById(user.id!!, hashedPassword)
    }
}
