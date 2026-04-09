package me.tq.property_system.repository

import me.tq.property_system.jooq.tables.Buildings.Companion.BUILDINGS
import me.tq.property_system.jooq.tables.Houses.Companion.HOUSES
import me.tq.property_system.jooq.tables.records.BuildingsRecord
import org.jooq.Condition
import org.jooq.DSLContext
import org.jooq.Record
import org.jooq.impl.DSL
import org.springframework.stereotype.Repository
import java.time.LocalDateTime

data class BuildingWithStats(
    val record: BuildingsRecord,
    val totalFloors: Int,
    val totalHouses: Int
)

@Repository
class BuildingRepository(private val dsl: DSLContext) {

    fun findAll(): List<BuildingWithStats> =
        queryWithStats()
            .orderBy(BUILDINGS.COMMUNITY_NAME.asc(), BUILDINGS.BUILDING_NO.asc())
            .fetch().map { toStats(it) }

    fun findById(id: Long): BuildingWithStats? =
        queryWithStats(BUILDINGS.ID.eq(id))
            .fetchOne()?.let { toStats(it) }

    fun search(keyword: String): List<BuildingWithStats> {
        val pattern = "%$keyword%"
        return queryWithStats(
            BUILDINGS.COMMUNITY_NAME.likeIgnoreCase(pattern)
                .or(BUILDINGS.BUILDING_NO.likeIgnoreCase(pattern))
        )
            .orderBy(BUILDINGS.COMMUNITY_NAME.asc(), BUILDINGS.BUILDING_NO.asc())
            .fetch().map { toStats(it) }
    }

    fun create(
        communityName: String,
        buildingNo: String,
        description: String?
    ): BuildingWithStats {
        val now = LocalDateTime.now()
        val record = dsl.insertInto(BUILDINGS)
            .set(BUILDINGS.COMMUNITY_NAME, communityName)
            .set(BUILDINGS.BUILDING_NO, buildingNo)
            .set(BUILDINGS.DESCRIPTION, description)
            .set(BUILDINGS.CREATED_AT, now)
            .set(BUILDINGS.UPDATED_AT, now)
            .returning()
            .fetchOne()!!
        return BuildingWithStats(record = record, totalFloors = 0, totalHouses = 0)
    }

    fun update(
        id: Long,
        communityName: String?,
        buildingNo: String?,
        description: String?
    ): BuildingWithStats? {
        val now = LocalDateTime.now()
        val updateStep = dsl.update(BUILDINGS)
        communityName?.let { updateStep.set(BUILDINGS.COMMUNITY_NAME, it) }
        buildingNo?.let { updateStep.set(BUILDINGS.BUILDING_NO, it) }
        if (description != null) updateStep.set(BUILDINGS.DESCRIPTION, description)
        updateStep.set(BUILDINGS.UPDATED_AT, now).where(BUILDINGS.ID.eq(id)).execute()
        return findById(id)
    }

    fun delete(id: Long): Boolean =
        dsl.deleteFrom(BUILDINGS).where(BUILDINGS.ID.eq(id)).execute() > 0

    fun existsById(id: Long): Boolean =
        dsl.fetchExists(dsl.selectOne().from(BUILDINGS).where(BUILDINGS.ID.eq(id)))

    fun count(): Long =
        dsl.selectCount().from(BUILDINGS).fetchOne(0, Long::class.java) ?: 0L

    private fun queryWithStats(condition: Condition? = null): org.jooq.SelectHavingStep<Record> {
        val joinStep = dsl.select(
            BUILDINGS.asterisk(),
            DSL.countDistinct(HOUSES.FLOOR_NO).`as`("total_floors"),
            DSL.count(HOUSES.ID).`as`("total_houses")
        )
        .from(BUILDINGS)
        .leftJoin(HOUSES).on(HOUSES.BUILDING_ID.eq(BUILDINGS.ID))

        return if (condition != null) joinStep.where(condition).groupBy(BUILDINGS.ID)
               else joinStep.groupBy(BUILDINGS.ID)
    }

    private fun toStats(r: Record) = BuildingWithStats(
        record = r.into(BuildingsRecord::class.java),
        totalFloors = r.get("total_floors", Int::class.java) ?: 0,
        totalHouses = r.get("total_houses", Int::class.java) ?: 0
    )
}
