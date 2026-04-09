package me.tq.property_system.service

import me.tq.property_system.jooq.tables.Announcements.Companion.ANNOUNCEMENTS
import me.tq.property_system.jooq.tables.Buildings.Companion.BUILDINGS
import me.tq.property_system.jooq.tables.Fees.Companion.FEES
import me.tq.property_system.jooq.tables.Owners.Companion.OWNERS
import me.tq.property_system.jooq.tables.Repairs.Companion.REPAIRS
import me.tq.property_system.jooq.tables.Users.Companion.USERS
import me.tq.property_system.repository.UserRepositoryJooq
import org.jooq.DSLContext
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

@Service
class UserDashboardService(
    private val dsl: DSLContext,
    private val userRepository: UserRepositoryJooq
) {

    @Transactional(readOnly = true)
    fun getDashboard(username: String): UserDashboardSummary {
        val user = userRepository.findByUsername(username)

        val owner = user?.let { u ->
            dsl.select(
                OWNERS.ID,
                OWNERS.NAME,
                OWNERS.PHONE,
                OWNERS.BUILDING_ID,
                BUILDINGS.BUILDING_NO,
                BUILDINGS.COMMUNITY_NAME
            ).from(OWNERS)
                .leftJoin(BUILDINGS).on(OWNERS.BUILDING_ID.eq(BUILDINGS.ID))
                .where(OWNERS.USER_ID.eq(u.id))
                .fetchOne()
        }

        val ownerInfo = owner?.let { r ->
            OwnerDashboardInfo(
                id = r.get(OWNERS.ID)!!,
                name = r.get(OWNERS.NAME)!!,
                phone = r.get(OWNERS.PHONE),
                buildingNo = r.get(BUILDINGS.BUILDING_NO),
                communityName = r.get(BUILDINGS.COMMUNITY_NAME)
            )
        }

        val ownerId = owner?.get(OWNERS.ID)

        val recentFees = if (ownerId != null) {
            dsl.select(
                FEES.ID,
                FEES.FEE_TYPE,
                FEES.AMOUNT,
                FEES.STATUS,
                FEES.DUE_DATE,
                FEES.PAID_AT
            ).from(FEES)
                .where(FEES.OWNER_ID.eq(ownerId))
                .orderBy(FEES.CREATED_AT.desc())
                .limit(3)
                .fetch()
                .map { r ->
                    FeeDashboardInfo(
                        id = r.get(FEES.ID)!!,
                        feeType = r.get(FEES.FEE_TYPE)!!,
                        amount = r.get(FEES.AMOUNT)!!,
                        status = r.get(FEES.STATUS)!!,
                        dueDate = r.get(FEES.DUE_DATE),
                        paidAt = r.get(FEES.PAID_AT)
                    )
                }
        } else emptyList()

        val recentRepairs = if (user != null) {
            dsl.select(
                REPAIRS.ID,
                REPAIRS.TITLE,
                REPAIRS.STATUS,
                REPAIRS.PRIORITY,
                REPAIRS.CREATED_AT
            ).from(REPAIRS)
                .where(REPAIRS.USER_ID.eq(user.id))
                .orderBy(REPAIRS.CREATED_AT.desc())
                .limit(3)
                .fetch()
                .map { r ->
                    RepairDashboardInfo(
                        id = r.get(REPAIRS.ID)!!,
                        title = r.get(REPAIRS.TITLE)!!,
                        status = r.get(REPAIRS.STATUS)!!,
                        priority = r.get(REPAIRS.PRIORITY)!!,
                        createdAt = r.get(REPAIRS.CREATED_AT)!!
                    )
                }
        } else emptyList()

        val latestAnnouncements = dsl.select(
            ANNOUNCEMENTS.ID,
            ANNOUNCEMENTS.TITLE,
            ANNOUNCEMENTS.CONTENT,
            ANNOUNCEMENTS.TYPE,
            ANNOUNCEMENTS.PUBLISHED_AT,
            ANNOUNCEMENTS.CREATED_AT
        ).from(ANNOUNCEMENTS)
            .orderBy(ANNOUNCEMENTS.CREATED_AT.desc())
            .limit(3)
            .fetch()
            .map { r ->
                AnnouncementDashboardInfo(
                    id = r.get(ANNOUNCEMENTS.ID)!!,
                    title = r.get(ANNOUNCEMENTS.TITLE)!!,
                    content = r.get(ANNOUNCEMENTS.CONTENT)!!,
                    type = r.get(ANNOUNCEMENTS.TYPE)!!,
                    publishedAt = r.get(ANNOUNCEMENTS.PUBLISHED_AT),
                    createdAt = r.get(ANNOUNCEMENTS.CREATED_AT)!!
                )
            }

        return UserDashboardSummary(
            owner = ownerInfo,
            recentFees = recentFees,
            recentRepairs = recentRepairs,
            latestAnnouncements = latestAnnouncements
        )
    }
}

data class UserDashboardSummary(
    val owner: OwnerDashboardInfo?,
    val recentFees: List<FeeDashboardInfo>,
    val recentRepairs: List<RepairDashboardInfo>,
    val latestAnnouncements: List<AnnouncementDashboardInfo>
)

data class OwnerDashboardInfo(
    val id: Long,
    val name: String,
    val phone: String?,
    val buildingNo: String?,
    val communityName: String?
)

data class FeeDashboardInfo(
    val id: Long,
    val feeType: String,
    val amount: BigDecimal,
    val status: String,
    val dueDate: LocalDate?,
    val paidAt: LocalDateTime?
)

data class RepairDashboardInfo(
    val id: Long,
    val title: String,
    val status: String,
    val priority: String,
    val createdAt: LocalDateTime
)

data class AnnouncementDashboardInfo(
    val id: Long,
    val title: String,
    val content: String,
    val type: String,
    val publishedAt: LocalDateTime?,
    val createdAt: LocalDateTime
)
