package me.tq.property_system.service

import me.tq.property_system.dto.OtpRecordResponse
import me.tq.property_system.exception.BadRequestException
import me.tq.property_system.repository.OtpVerificationRepository
import org.springframework.stereotype.Service
import java.security.SecureRandom
import java.time.LocalDateTime

@Service
class OtpService(
    private val otpRepository: OtpVerificationRepository,
    private val smsProvider: SmsProvider,
) {

    private val random = SecureRandom()

    companion object {
        const val PURPOSE_REGISTER = "REGISTER"
        const val PURPOSE_RESET_PASSWORD = "RESET_PASSWORD"
        private const val OTP_EXPIRY_MINUTES = 10L
    }

    /**
     * Generate and store a new OTP for the given phone and purpose.
     * Invalidates any previous unused OTPs for the same phone+purpose.
     * Returns the OTP code (caller decides whether to expose it).
     */
    fun sendOtp(phone: String, purpose: String): String {
        val otp = String.format("%06d", random.nextInt(1_000_000))
        val expiresAt = LocalDateTime.now().plusMinutes(OTP_EXPIRY_MINUTES)

        otpRepository.invalidatePrevious(phone, purpose)
        otpRepository.create(phone, otp, purpose, expiresAt)

        smsProvider.sendOtp(phone, otp)

        return otp
    }

    /**
     * Verify OTP code for a given phone and purpose.
     * Returns the OTP record ID for use as a verification token.
     */
    fun verifyOtp(phone: String, otp: String, purpose: String): Long {
        val record = otpRepository.findActiveByPhoneAndPurpose(phone, purpose)
                ?: throw BadRequestException("OTP expired or not found")

        if (record.otpCode != otp) {
            throw BadRequestException("Invalid OTP code")
        }

        otpRepository.markVerified(record.id!!)
        return record.id!!
    }

    fun listRecent(limit: Int = 50): List<OtpRecordResponse> =
            otpRepository.findRecent(limit).map {
                OtpRecordResponse(
                    id = it.id!!,
                    phone = it.phone,
                    otpCode = it.otpCode,
                    purpose = it.purpose,
                    expiresAt = it.expiresAt,
                    verified = it.verified ?: false,
                    used = it.used ?: false,
                    createdAt = it.createdAt,
                )
            }

    /**
     * Consume a previously verified OTP (e.g., after resetting password).
     */
    fun consumeVerifiedOtp(otpId: Long, phone: String, purpose: String) {
        val record = otpRepository.findVerifiedById(otpId)
                ?: throw BadRequestException("Verification token expired or already used")

        if (record.phone != phone || record.purpose != purpose) {
            throw BadRequestException("Invalid verification token")
        }

        otpRepository.markUsed(otpId)
    }
}
