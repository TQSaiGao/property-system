package me.tq.property_system.repository

import me.tq.property_system.jooq.tables.Owners.Companion.OWNERS
import me.tq.property_system.jooq.tables.Vehicles.Companion.VEHICLES
import org.jooq.DSLContext
import org.jooq.Record
import org.springframework.stereotype.Repository
import java.time.LocalDateTime

@Repository
class VehicleRepository(private val dsl: DSLContext) {

    private fun baseSelect() = dsl.select(
        VEHICLES.ID,
        VEHICLES.OWNER_ID,
        OWNERS.NAME,
        VEHICLES.PLATE_NO,
        VEHICLES.BRAND,
        VEHICLES.COLOR,
        VEHICLES.PARKING_NO,
        VEHICLES.CREATED_AT,
        VEHICLES.UPDATED_AT
    ).from(VEHICLES)
        .leftJoin(OWNERS).on(VEHICLES.OWNER_ID.eq(OWNERS.ID))

    fun findAll(): List<Record> =
        baseSelect().orderBy(VEHICLES.CREATED_AT.desc()).fetch()

    fun findById(id: Long): Record? =
        baseSelect().where(VEHICLES.ID.eq(id)).fetchOne()

    fun findByOwnerId(ownerId: Long): List<Record> =
        baseSelect().where(VEHICLES.OWNER_ID.eq(ownerId)).orderBy(VEHICLES.CREATED_AT.desc()).fetch()

    fun search(keyword: String): List<Record> {
        val pattern = "%$keyword%"
        return baseSelect()
            .where(
                VEHICLES.PLATE_NO.likeIgnoreCase(pattern)
                    .or(OWNERS.NAME.likeIgnoreCase(pattern))
            )
            .orderBy(VEHICLES.CREATED_AT.desc())
            .fetch()
    }

    fun create(ownerId: Long, plateNo: String, brand: String?, color: String?, parkingNo: String?): Long {
        val now = LocalDateTime.now()
        return dsl.insertInto(VEHICLES)
            .set(VEHICLES.OWNER_ID, ownerId)
            .set(VEHICLES.PLATE_NO, plateNo)
            .set(VEHICLES.BRAND, brand)
            .set(VEHICLES.COLOR, color)
            .set(VEHICLES.PARKING_NO, parkingNo)
            .set(VEHICLES.CREATED_AT, now)
            .set(VEHICLES.UPDATED_AT, now)
            .returning(VEHICLES.ID)
            .fetchOne()!!
            .get(VEHICLES.ID)!!
    }

    fun update(id: Long, ownerId: Long?, plateNo: String?, brand: String?, color: String?, parkingNo: String?): Record? {
        val updateStep = dsl.update(VEHICLES)
        ownerId?.let { updateStep.set(VEHICLES.OWNER_ID, it) }
        plateNo?.let { updateStep.set(VEHICLES.PLATE_NO, it) }
        brand?.let { updateStep.set(VEHICLES.BRAND, it) }
        color?.let { updateStep.set(VEHICLES.COLOR, it) }
        parkingNo?.let { updateStep.set(VEHICLES.PARKING_NO, it) }
        updateStep.set(VEHICLES.UPDATED_AT, LocalDateTime.now()).where(VEHICLES.ID.eq(id)).execute()
        return findById(id)
    }

    fun delete(id: Long): Boolean =
        dsl.deleteFrom(VEHICLES).where(VEHICLES.ID.eq(id)).execute() > 0

    fun existsById(id: Long): Boolean =
        dsl.fetchExists(dsl.selectOne().from(VEHICLES).where(VEHICLES.ID.eq(id)))

    fun count(): Long =
        dsl.selectCount().from(VEHICLES).fetchOne(0, Long::class.java) ?: 0L
}
