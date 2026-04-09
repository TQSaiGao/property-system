package me.tq.property_system.repository

import java.time.LocalDateTime
import me.tq.property_system.jooq.tables.Users.Companion.USERS
import me.tq.property_system.jooq.tables.records.UsersRecord
import org.jooq.DSLContext
import org.jooq.impl.DSL
import org.springframework.stereotype.Repository

/** jOOQ-based User Repository Using generated type-safe jOOQ DSL */
@Repository
class UserRepositoryJooq(private val dsl: DSLContext) {

    /** Find user by ID */
    fun findById(id: Long): UsersRecord? {
        return dsl.selectFrom(USERS).where(USERS.ID.eq(id)).fetchOne()
    }

    /** Find user by username */
    fun findByUsername(username: String): UsersRecord? {
        return dsl.selectFrom(USERS).where(USERS.USERNAME.eq(username)).fetchOne()
    }

    /** Find user by email */
    fun findByEmail(email: String): UsersRecord? {
        return dsl.selectFrom(USERS).where(USERS.EMAIL.eq(email)).fetchOne()
    }

    /** Check if username exists */
    fun existsByUsername(username: String): Boolean {
        return dsl.fetchExists(dsl.selectOne().from(USERS).where(USERS.USERNAME.eq(username)))
    }

    /** Check if email exists */
    fun existsByEmail(email: String): Boolean {
        return dsl.fetchExists(dsl.selectOne().from(USERS).where(USERS.EMAIL.eq(email)))
    }

    /** Find all users */
    fun findAll(): List<UsersRecord> {
        return dsl.selectFrom(USERS).orderBy(USERS.CREATED_AT.desc()).fetch()
    }

    /** Find users by role */
    fun findByRole(role: String): List<UsersRecord> {
        return dsl.selectFrom(USERS)
                .where(USERS.ROLE.eq(role))
                .orderBy(USERS.CREATED_AT.desc())
                .fetch()
    }

    /** Find enabled users */
    fun findByEnabled(enabled: Boolean): List<UsersRecord> {
        return dsl.selectFrom(USERS)
                .where(USERS.ENABLED.eq(enabled))
                .orderBy(USERS.CREATED_AT.desc())
                .fetch()
    }

    /** Search users by username or email */
    fun searchUsers(keyword: String): List<UsersRecord> {
        val pattern = "%$keyword%"
        return dsl.selectFrom(USERS)
                .where(
                        USERS.USERNAME
                                .likeIgnoreCase(pattern)
                                .or(USERS.EMAIL.likeIgnoreCase(pattern))
                )
                .orderBy(USERS.CREATED_AT.desc())
                .fetch()
    }

    /** Create a new user */
    fun create(
            username: String,
            email: String,
            hashedPassword: String,
            firstName: String?,
            lastName: String?,
            role: String
    ): UsersRecord {
        val now = LocalDateTime.now()

        return dsl.insertInto(USERS)
                .set(USERS.USERNAME, username)
                .set(USERS.EMAIL, email)
                .set(USERS.PASSWORD, hashedPassword)
                .set(USERS.FIRST_NAME, firstName)
                .set(USERS.LAST_NAME, lastName)
                .set(USERS.ENABLED, true)
                .set(USERS.ROLE, role)
                .set(USERS.CREATED_AT, now)
                .set(USERS.UPDATED_AT, now)
                .returning()
                .fetchOne()!!
    }

    /** Update user */
    fun update(
            id: Long,
            email: String? = null,
            firstName: String? = null,
            lastName: String? = null,
            enabled: Boolean? = null,
            role: String? = null
    ): UsersRecord? {
        val now = LocalDateTime.now()
        val updateStep = dsl.update(USERS)

        email?.let { updateStep.set(USERS.EMAIL, it) }
        firstName?.let { updateStep.set(USERS.FIRST_NAME, it) }
        lastName?.let { updateStep.set(USERS.LAST_NAME, it) }
        enabled?.let { updateStep.set(USERS.ENABLED, it) }
        role?.let { updateStep.set(USERS.ROLE, it) }

        updateStep.set(USERS.UPDATED_AT, now).where(USERS.ID.eq(id)).execute()

        return findById(id)
    }

    /** Update user password */
    fun updatePassword(id: Long, hashedPassword: String): Boolean {
        val affected =
                dsl.update(USERS)
                        .set(USERS.PASSWORD, hashedPassword)
                        .set(USERS.UPDATED_AT, LocalDateTime.now())
                        .where(USERS.ID.eq(id))
                        .execute()

        return affected > 0
    }

    /** Delete user */
    fun delete(id: Long): Boolean {
        val affected = dsl.deleteFrom(USERS).where(USERS.ID.eq(id)).execute()

        return affected > 0
    }

    /** Count users */
    fun count(): Long {
        return dsl.selectCount().from(USERS).fetchOne(0, Long::class.java) ?: 0L
    }

    /** Count users by role */
    fun countByRole(role: String): Long {
        return dsl.selectCount()
                .from(USERS)
                .where(USERS.ROLE.eq(role))
                .fetchOne(0, Long::class.java)
                ?: 0L
    }

    /** Find recent users */
    fun findRecentUsers(limit: Int): List<UsersRecord> {
        return dsl.selectFrom(USERS).orderBy(USERS.CREATED_AT.desc()).limit(limit).fetch()
    }

    /** Batch enable/disable users */
    fun updateEnabledStatus(userIds: List<Long>, enabled: Boolean): Int {
        if (userIds.isEmpty()) return 0

        return dsl.update(USERS)
                .set(USERS.ENABLED, enabled)
                .set(USERS.UPDATED_AT, LocalDateTime.now())
                .where(USERS.ID.`in`(userIds))
                .execute()
    }

    /** Get user registration trend (monthly) */
    fun getUserRegistrationTrend(months: Int): List<Map<String, Any?>> {
        val monthField = DSL.field("DATE_TRUNC('month', {0})", USERS.CREATED_AT).`as`("month")
        return dsl.select(monthField, DSL.count().`as`("count"))
                .from(USERS)
                .where(USERS.CREATED_AT.ge(DSL.currentLocalDateTime().minus(months)))
                .groupBy(monthField)
                .orderBy(monthField.desc())
                .fetch()
                .intoMaps()
    }

    /** Find user by phone number */
    fun findByPhone(phone: String): UsersRecord? =
            dsl.selectFrom(USERS).where(USERS.PHONE.eq(phone)).fetchOne()

    /** Check if phone number exists */
    fun existsByPhone(phone: String): Boolean =
            dsl.fetchExists(dsl.selectOne().from(USERS).where(USERS.PHONE.eq(phone)))

    /**
     * Create a phone-registered user.
     * Uses a placeholder email (phone@phone.placeholder) since the email column is NOT NULL.
     * The caller can identify phone-only accounts by checking the `phone` column.
     */
    fun createPhoneUser(
        phone: String,
        username: String,
        hashedPassword: String,
        firstName: String? = null,
        lastName: String? = null,
    ): UsersRecord {
        val now = LocalDateTime.now()
        val placeholderEmail = "${phone}@phone.placeholder"
        dsl.insertInto(
                        USERS,
                        USERS.USERNAME,
                        USERS.EMAIL,
                        USERS.PASSWORD,
                        USERS.FIRST_NAME,
                        USERS.LAST_NAME,
                        USERS.ENABLED,
                        USERS.ROLE,
                        USERS.CREATED_AT,
                        USERS.UPDATED_AT,
                        USERS.PHONE
                )
                .values(username, placeholderEmail, hashedPassword, firstName, lastName, true, "USER", now, now, phone)
                .execute()
        return findByPhone(phone)!!
    }

    /** Find user by WeChat openid */
    fun findByWechatOpenid(openid: String): UsersRecord? =
        dsl.selectFrom(USERS).where(USERS.WECHAT_OPENID.eq(openid)).fetchOne()

    /** Check if WeChat openid exists */
    fun existsByWechatOpenid(openid: String): Boolean =
        dsl.fetchExists(dsl.selectOne().from(USERS).where(USERS.WECHAT_OPENID.eq(openid)))

    /**
     * Create a WeChat-registered user.
     * Uses a placeholder email (openid@wechat.placeholder) since the email column is NOT NULL.
     * Password is set to an unusable value since WeChat users don't need password login.
     */
    fun createWechatUser(
        openid: String,
        nickname: String? = null,
    ): UsersRecord {
        val now = LocalDateTime.now()
        val placeholderEmail = "${openid}@wechat.placeholder"
        val username = "wx_${openid.take(8)}"
        val unusablePassword = "{wechat}${openid}"

        dsl.insertInto(
                USERS,
                USERS.USERNAME,
                USERS.EMAIL,
                USERS.PASSWORD,
                USERS.FIRST_NAME,
                USERS.ENABLED,
                USERS.ROLE,
                USERS.CREATED_AT,
                USERS.UPDATED_AT,
                USERS.WECHAT_OPENID
            )
            .values(username, placeholderEmail, unusablePassword, nickname, true, "USER", now, now, openid)
            .execute()
        return findByWechatOpenid(openid)!!
    }

    /** Update WeChat openid for a user */
    fun updateWechatOpenid(id: Long, openid: String): Boolean =
        dsl.update(USERS)
            .set(USERS.WECHAT_OPENID, openid)
            .set(USERS.UPDATED_AT, LocalDateTime.now())
            .where(USERS.ID.eq(id))
            .execute() > 0

    /** Update phone number for a user */
    fun updatePhone(id: Long, phone: String): Boolean =
            dsl.update(USERS)
                    .set(USERS.PHONE, phone)
                    .set(USERS.UPDATED_AT, LocalDateTime.now())
                    .where(USERS.ID.eq(id))
                    .execute() > 0

    /** Update password for account recovery */
    fun updatePasswordById(id: Long, hashedPassword: String): Boolean =
            dsl.update(USERS)
                    .set(USERS.PASSWORD, hashedPassword)
                    .set(USERS.UPDATED_AT, LocalDateTime.now())
                    .where(USERS.ID.eq(id))
                    .execute() > 0

    /** Transaction example: Transfer role between users */
    fun transferUserRole(fromUserId: Long, toUserId: Long, role: String): Boolean {
        return try {
            dsl.transaction { config ->
                val ctx = config.dsl()
                val now = LocalDateTime.now()

                // Demote first user to regular user
                ctx.update(USERS)
                        .set(USERS.ROLE, "USER")
                        .set(USERS.UPDATED_AT, now)
                        .where(USERS.ID.eq(fromUserId))
                        .execute()

                // Promote second user to specified role
                ctx.update(USERS)
                        .set(USERS.ROLE, role)
                        .set(USERS.UPDATED_AT, now)
                        .where(USERS.ID.eq(toUserId))
                        .execute()
            }
            true
        } catch (e: Exception) {
            false
        }
    }
}
