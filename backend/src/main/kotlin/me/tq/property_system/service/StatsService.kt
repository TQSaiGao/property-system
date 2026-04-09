package me.tq.property_system.service

import me.tq.property_system.jooq.tables.Announcements.Companion.ANNOUNCEMENTS
import me.tq.property_system.jooq.tables.Buildings.Companion.BUILDINGS
import me.tq.property_system.jooq.tables.Fees.Companion.FEES
import me.tq.property_system.jooq.tables.Owners.Companion.OWNERS
import me.tq.property_system.jooq.tables.Repairs.Companion.REPAIRS
import org.jooq.DSLContext
import org.jooq.impl.DSL
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

@Service
class StatsService(private val dsl: DSLContext) {

    @Transactional(readOnly = true)
    fun getOverview(): OverviewStats {
        val monthStart = LocalDate.now().withDayOfMonth(1).atStartOfDay()

        val totalOwners = dsl.selectCount().from(OWNERS).fetchOne(0, Long::class.java) ?: 0L
        val totalBuildings = dsl.selectCount().from(BUILDINGS).fetchOne(0, Long::class.java) ?: 0L

        val monthlyFeeTotal = dsl
            .select(DSL.sum(FEES.AMOUNT))
            .from(FEES)
            .where(FEES.STATUS.eq("PAID").and(FEES.PAID_AT.greaterOrEqual(monthStart)))
            .fetchOne(0, BigDecimal::class.java) ?: BigDecimal.ZERO

        val pendingRepairs = dsl.selectCount().from(REPAIRS)
            .where(REPAIRS.STATUS.eq("PENDING"))
            .fetchOne(0, Long::class.java) ?: 0L

        val pendingWorkOrders = dsl.selectCount().from(REPAIRS)
            .where(REPAIRS.STATUS.eq("IN_PROGRESS"))
            .fetchOne(0, Long::class.java) ?: 0L

        val monthlyNewAnnouncements = dsl.selectCount().from(ANNOUNCEMENTS)
            .where(ANNOUNCEMENTS.CREATED_AT.greaterOrEqual(monthStart))
            .fetchOne(0, Long::class.java) ?: 0L

        return OverviewStats(
            totalOwners = totalOwners,
            totalBuildings = totalBuildings,
            monthlyFeeTotal = monthlyFeeTotal,
            pendingRepairs = pendingRepairs,
            pendingWorkOrders = pendingWorkOrders,
            monthlyNewAnnouncements = monthlyNewAnnouncements
        )
    }

    @Transactional(readOnly = true)
    fun getMonthlyFeeStats(): List<MonthlyFeeStats> {
        val today = LocalDate.now()
        return (5 downTo 0).map { offset ->
            val month = today.minusMonths(offset.toLong())
            val monthStart = month.withDayOfMonth(1)
            val monthEnd = monthStart.plusMonths(1)
            val label = "${month.year}-${month.monthValue.toString().padStart(2, '0')}"

            val paid = dsl.select(DSL.sum(FEES.AMOUNT)).from(FEES)
                .where(
                    FEES.STATUS.eq("PAID")
                        .and(FEES.PAID_AT.greaterOrEqual(monthStart.atStartOfDay()))
                        .and(FEES.PAID_AT.lessThan(monthEnd.atStartOfDay()))
                )
                .fetchOne(0, BigDecimal::class.java) ?: BigDecimal.ZERO

            val unpaid = dsl.select(DSL.sum(FEES.AMOUNT)).from(FEES)
                .where(
                    FEES.STATUS.eq("UNPAID")
                        .and(FEES.DUE_DATE.greaterOrEqual(monthStart))
                        .and(FEES.DUE_DATE.lessThan(monthEnd))
                )
                .fetchOne(0, BigDecimal::class.java) ?: BigDecimal.ZERO

            val overdue = dsl.select(DSL.sum(FEES.AMOUNT)).from(FEES)
                .where(
                    FEES.STATUS.eq("OVERDUE")
                        .and(FEES.DUE_DATE.greaterOrEqual(monthStart))
                        .and(FEES.DUE_DATE.lessThan(monthEnd))
                )
                .fetchOne(0, BigDecimal::class.java) ?: BigDecimal.ZERO

            MonthlyFeeStats(label, paid, unpaid, overdue)
        }
    }

    @Transactional(readOnly = true)
    fun getRepairStatusStats(): List<RepairStatusStats> =
        dsl.select(REPAIRS.STATUS, DSL.count())
            .from(REPAIRS)
            .groupBy(REPAIRS.STATUS)
            .orderBy(DSL.count().desc())
            .fetch()
            .map { RepairStatusStats(it.value1()!!, it.value2()!!.toLong()) }
}

data class OverviewStats(
    val totalOwners: Long,
    val totalBuildings: Long,
    val monthlyFeeTotal: BigDecimal,
    val pendingRepairs: Long,
    val pendingWorkOrders: Long,
    val monthlyNewAnnouncements: Long
)

data class MonthlyFeeStats(
    val month: String,
    val paid: BigDecimal,
    val unpaid: BigDecimal,
    val overdue: BigDecimal
)

data class RepairStatusStats(
    val status: String,
    val count: Long
)
