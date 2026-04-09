package me.tq.property_system.repository

import me.tq.property_system.jooq.tables.Fees.Companion.FEES
import me.tq.property_system.jooq.tables.Owners.Companion.OWNERS
import org.jooq.DSLContext
import org.jooq.Record
import org.springframework.stereotype.Repository
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

@Repository
class FeeRepository(private val dsl: DSLContext) {

    private fun baseSelect() = dsl.select(
        FEES.ID,
        FEES.OWNER_ID,
        OWNERS.NAME.`as`("owner_name"),
        FEES.FEE_TYPE,
        FEES.AMOUNT,
        FEES.STATUS,
        FEES.DUE_DATE,
        FEES.PAID_AT,
        FEES.DESCRIPTION,
        FEES.CREATED_AT,
        FEES.UPDATED_AT
    ).from(FEES)
        .leftJoin(OWNERS).on(FEES.OWNER_ID.eq(OWNERS.ID))

    fun findAll(): List<Record> =
        baseSelect().orderBy(FEES.CREATED_AT.desc()).fetch()

    fun findById(id: Long): Record? =
        baseSelect().where(FEES.ID.eq(id)).fetchOne()

    fun findByOwnerId(ownerId: Long): List<Record> =
        baseSelect().where(FEES.OWNER_ID.eq(ownerId)).orderBy(FEES.CREATED_AT.desc()).fetch()

    fun findByStatus(status: String): List<Record> =
        baseSelect().where(FEES.STATUS.eq(status)).orderBy(FEES.DUE_DATE.asc()).fetch()

    fun search(keyword: String): List<Record> {
        val pattern = "%$keyword%"
        return baseSelect()
            .where(FEES.FEE_TYPE.likeIgnoreCase(pattern).or(OWNERS.NAME.likeIgnoreCase(pattern)))
            .orderBy(FEES.CREATED_AT.desc())
            .fetch()
    }

    fun create(
        ownerId: Long?,
        feeType: String,
        amount: BigDecimal,
        status: String,
        dueDate: LocalDate?,
        description: String?
    ): Long {
        val now = LocalDateTime.now()
        return dsl.insertInto(FEES)
            .set(FEES.OWNER_ID, ownerId)
            .set(FEES.FEE_TYPE, feeType)
            .set(FEES.AMOUNT, amount)
            .set(FEES.STATUS, status)
            .set(FEES.DUE_DATE, dueDate)
            .set(FEES.DESCRIPTION, description)
            .set(FEES.CREATED_AT, now)
            .set(FEES.UPDATED_AT, now)
            .returning(FEES.ID)
            .fetchOne()!!
            .get(FEES.ID)!!
    }

    fun update(
        id: Long,
        ownerId: Long?,
        feeType: String?,
        amount: BigDecimal?,
        status: String?,
        dueDate: LocalDate?,
        paidAt: LocalDateTime?,
        description: String?
    ): Record? {
        val now = LocalDateTime.now()
        val updateStep = dsl.update(FEES)
        ownerId?.let { updateStep.set(FEES.OWNER_ID, it) }
        feeType?.let { updateStep.set(FEES.FEE_TYPE, it) }
        amount?.let { updateStep.set(FEES.AMOUNT, it) }
        status?.let {
            updateStep.set(FEES.STATUS, it)
            if (it == "PAID" && paidAt == null) updateStep.set(FEES.PAID_AT, now)
        }
        dueDate?.let { updateStep.set(FEES.DUE_DATE, it) }
        paidAt?.let { updateStep.set(FEES.PAID_AT, it) }
        if (description != null) updateStep.set(FEES.DESCRIPTION, description)
        updateStep.set(FEES.UPDATED_AT, now).where(FEES.ID.eq(id)).execute()
        return findById(id)
    }

    fun delete(id: Long): Boolean =
        dsl.deleteFrom(FEES).where(FEES.ID.eq(id)).execute() > 0

    fun count(): Long =
        dsl.selectCount().from(FEES).fetchOne(0, Long::class.java) ?: 0L

    fun countByStatus(status: String): Long =
        dsl.selectCount().from(FEES).where(FEES.STATUS.eq(status)).fetchOne(0, Long::class.java) ?: 0L
}
