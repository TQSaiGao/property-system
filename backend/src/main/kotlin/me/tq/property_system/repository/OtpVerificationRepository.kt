package me.tq.property_system.repository

import me.tq.property_system.jooq.tables.OtpVerifications.Companion.OTP_VERIFICATIONS
import me.tq.property_system.jooq.tables.records.OtpVerificationsRecord
import org.jooq.DSLContext
import org.springframework.stereotype.Repository
import java.time.LocalDateTime

@Repository
class OtpVerificationRepository(private val dsl: DSLContext) {

    fun create(phone: String, otpCode: String, purpose: String, expiresAt: LocalDateTime): Long {
        return dsl.insertInto(OTP_VERIFICATIONS)
            .set(OTP_VERIFICATIONS.PHONE, phone)
            .set(OTP_VERIFICATIONS.OTP_CODE, otpCode)
            .set(OTP_VERIFICATIONS.PURPOSE, purpose)
            .set(OTP_VERIFICATIONS.EXPIRES_AT, expiresAt)
            .returning(OTP_VERIFICATIONS.ID)
            .fetchOne()!!
            .id!!
    }

    fun findActiveByPhoneAndPurpose(phone: String, purpose: String): OtpVerificationsRecord? {
        return dsl.selectFrom(OTP_VERIFICATIONS)
            .where(OTP_VERIFICATIONS.PHONE.eq(phone))
            .and(OTP_VERIFICATIONS.PURPOSE.eq(purpose))
            .and(OTP_VERIFICATIONS.USED.eq(false))
            .and(OTP_VERIFICATIONS.EXPIRES_AT.gt(LocalDateTime.now()))
            .orderBy(OTP_VERIFICATIONS.ID.desc())
            .limit(1)
            .fetchOne()
    }

    fun findVerifiedById(id: Long): OtpVerificationsRecord? {
        return dsl.selectFrom(OTP_VERIFICATIONS)
            .where(OTP_VERIFICATIONS.ID.eq(id))
            .and(OTP_VERIFICATIONS.VERIFIED.eq(true))
            .and(OTP_VERIFICATIONS.USED.eq(false))
            .and(OTP_VERIFICATIONS.EXPIRES_AT.gt(LocalDateTime.now()))
            .fetchOne()
    }

    fun markVerified(id: Long): Boolean =
        dsl.update(OTP_VERIFICATIONS)
            .set(OTP_VERIFICATIONS.VERIFIED, true)
            .where(OTP_VERIFICATIONS.ID.eq(id))
            .execute() > 0

    fun markUsed(id: Long): Boolean =
        dsl.update(OTP_VERIFICATIONS)
            .set(OTP_VERIFICATIONS.USED, true)
            .where(OTP_VERIFICATIONS.ID.eq(id))
            .execute() > 0

    /** Invalidate all previous unused OTPs for the same phone + purpose */
    fun invalidatePrevious(phone: String, purpose: String) {
        dsl.update(OTP_VERIFICATIONS)
            .set(OTP_VERIFICATIONS.USED, true)
            .where(OTP_VERIFICATIONS.PHONE.eq(phone))
            .and(OTP_VERIFICATIONS.PURPOSE.eq(purpose))
            .and(OTP_VERIFICATIONS.USED.eq(false))
            .execute()
    }

    fun findRecent(limit: Int): List<OtpVerificationsRecord> {
        return dsl.selectFrom(OTP_VERIFICATIONS)
            .orderBy(OTP_VERIFICATIONS.ID.desc())
            .limit(limit)
            .fetch()
    }
}
