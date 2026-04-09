package me.tq.property_system.repository

import me.tq.property_system.jooq.tables.Houses.Companion.HOUSES
import me.tq.property_system.jooq.tables.records.HousesRecord
import org.jooq.DSLContext
import org.springframework.stereotype.Repository
import java.math.BigDecimal
import java.time.LocalDateTime

@Repository
class HouseRepository(private val dsl: DSLContext) {

    fun findByBuildingId(buildingId: Long): List<HousesRecord> =
        dsl.selectFrom(HOUSES)
            .where(HOUSES.BUILDING_ID.eq(buildingId))
            .orderBy(HOUSES.FLOOR_NO.asc(), HOUSES.HOUSE_NO.asc())
            .fetch()

    fun findById(id: Long): HousesRecord? =
        dsl.selectFrom(HOUSES).where(HOUSES.ID.eq(id)).fetchOne()

    fun findVacantByBuildingId(buildingId: Long): List<HousesRecord> =
        dsl.selectFrom(HOUSES)
            .where(HOUSES.BUILDING_ID.eq(buildingId).and(HOUSES.STATUS.eq("VACANT")))
            .orderBy(HOUSES.FLOOR_NO.asc(), HOUSES.HOUSE_NO.asc())
            .fetch()

    fun create(buildingId: Long, floorNo: Short, houseNo: String, area: BigDecimal?, status: String): HousesRecord {
        val now = LocalDateTime.now()
        return dsl.insertInto(HOUSES)
            .set(HOUSES.BUILDING_ID, buildingId)
            .set(HOUSES.FLOOR_NO, floorNo)
            .set(HOUSES.HOUSE_NO, houseNo)
            .set(HOUSES.AREA, area)
            .set(HOUSES.STATUS, status)
            .set(HOUSES.CREATED_AT, now)
            .set(HOUSES.UPDATED_AT, now)
            .returning()
            .fetchOne()!!
    }

    fun update(id: Long, area: BigDecimal?, status: String?): HousesRecord? {
        val updateStep = dsl.update(HOUSES)
        if (area != null) updateStep.set(HOUSES.AREA, area)
        status?.let { updateStep.set(HOUSES.STATUS, it) }
        updateStep.set(HOUSES.UPDATED_AT, LocalDateTime.now()).where(HOUSES.ID.eq(id)).execute()
        return findById(id)
    }

    fun existsById(id: Long): Boolean =
        dsl.fetchExists(dsl.selectOne().from(HOUSES).where(HOUSES.ID.eq(id)))

    fun bulkCreate(buildingId: Long, floorConfigs: List<Pair<Int, Int>>) {
        val now = LocalDateTime.now()
        for ((floor, unitsPerFloor) in floorConfigs) {
            for (unit in 1..unitsPerFloor) {
                val houseNo = "${floor}0${unit}".padStart(3, '0')
                dsl.insertInto(HOUSES)
                    .set(HOUSES.BUILDING_ID, buildingId)
                    .set(HOUSES.FLOOR_NO, floor.toShort())
                    .set(HOUSES.HOUSE_NO, houseNo)
                    .set(HOUSES.STATUS, "VACANT")
                    .set(HOUSES.CREATED_AT, now)
                    .set(HOUSES.UPDATED_AT, now)
                    .onConflictDoNothing()
                    .execute()
            }
        }
    }

    fun deleteByIds(ids: Collection<Long>) {
        if (ids.isEmpty()) return
        dsl.deleteFrom(HOUSES)
            .where(HOUSES.ID.`in`(ids))
            .execute()
    }

    fun countByBuildingId(buildingId: Long): Long =
        dsl.selectCount().from(HOUSES).where(HOUSES.BUILDING_ID.eq(buildingId))
            .fetchOne(0, Long::class.java) ?: 0L
}
