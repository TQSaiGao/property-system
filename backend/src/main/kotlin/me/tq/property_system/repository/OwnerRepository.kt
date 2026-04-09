package me.tq.property_system.repository

import me.tq.property_system.jooq.tables.Buildings.Companion.BUILDINGS
import me.tq.property_system.jooq.tables.Houses.Companion.HOUSES
import me.tq.property_system.jooq.tables.Owners.Companion.OWNERS
import me.tq.property_system.jooq.tables.Users.Companion.USERS
import me.tq.property_system.jooq.tables.records.OwnersRecord
import org.jooq.DSLContext
import org.jooq.Record
import org.springframework.stereotype.Repository
import java.time.LocalDateTime

@Repository
class OwnerRepository(private val dsl: DSLContext) {

    private fun baseSelect() = dsl.select(
        OWNERS.ID,
        OWNERS.NAME,
        OWNERS.PHONE,
        OWNERS.EMAIL,
        OWNERS.BUILDING_ID,
        BUILDINGS.BUILDING_NO,
        BUILDINGS.COMMUNITY_NAME,
        OWNERS.HOUSE_ID,
        HOUSES.HOUSE_NO,
        OWNERS.ID_CARD,
        OWNERS.USER_ID,
        USERS.USERNAME,
        OWNERS.CREATED_AT,
        OWNERS.UPDATED_AT
    ).from(OWNERS)
        .leftJoin(BUILDINGS).on(OWNERS.BUILDING_ID.eq(BUILDINGS.ID))
        .leftJoin(HOUSES).on(OWNERS.HOUSE_ID.eq(HOUSES.ID))
        .leftJoin(USERS).on(OWNERS.USER_ID.eq(USERS.ID))

    fun findAll(): List<Record> =
        baseSelect().orderBy(OWNERS.CREATED_AT.desc()).fetch()

    fun findById(id: Long): Record? =
        baseSelect().where(OWNERS.ID.eq(id)).fetchOne()

    fun findByBuildingId(buildingId: Long): List<Record> =
        baseSelect().where(OWNERS.BUILDING_ID.eq(buildingId)).orderBy(OWNERS.ID.asc()).fetch()

    fun findByHouseIds(houseIds: Collection<Long>): List<Record> {
        if (houseIds.isEmpty()) return emptyList()
        return baseSelect()
            .where(OWNERS.HOUSE_ID.`in`(houseIds))
            .orderBy(OWNERS.ID.asc())
            .fetch()
    }

    fun findByHouseId(houseId: Long): Record? =
        baseSelect()
            .where(OWNERS.HOUSE_ID.eq(houseId))
            .orderBy(OWNERS.UPDATED_AT.desc(), OWNERS.ID.desc())
            .fetchOne()

    fun search(keyword: String): List<Record> {
        val pattern = "%$keyword%"
        return baseSelect()
            .where(
                OWNERS.NAME.likeIgnoreCase(pattern)
                    .or(OWNERS.PHONE.likeIgnoreCase(pattern))

            )
            .orderBy(OWNERS.CREATED_AT.desc())
            .fetch()
    }

    fun create(
        name: String,
        phone: String?,
        email: String?,
        buildingId: Long?,
        houseId: Long?,
        idCard: String?
    ): Long {
        val now = LocalDateTime.now()
        return dsl.insertInto(OWNERS)
            .set(OWNERS.NAME, name)
            .set(OWNERS.PHONE, phone)
            .set(OWNERS.EMAIL, email)
            .set(OWNERS.BUILDING_ID, buildingId)
            .set(OWNERS.HOUSE_ID, houseId)
            .set(OWNERS.ID_CARD, idCard)
            .set(OWNERS.CREATED_AT, now)
            .set(OWNERS.UPDATED_AT, now)
            .returning(OWNERS.ID)
            .fetchOne()!!
            .get(OWNERS.ID)!!
    }

    fun update(
        id: Long,
        name: String?,
        phone: String?,
        email: String?,
        buildingId: Long?,
        houseId: Long?,
        idCard: String?
    ): Record? {
        val updateStep = dsl.update(OWNERS)
        name?.let { updateStep.set(OWNERS.NAME, it) }
        phone?.let { updateStep.set(OWNERS.PHONE, it) }
        email?.let { updateStep.set(OWNERS.EMAIL, it) }
        buildingId?.let { updateStep.set(OWNERS.BUILDING_ID, it) }
        updateStep.set(OWNERS.HOUSE_ID, houseId)
        idCard?.let { updateStep.set(OWNERS.ID_CARD, it) }
        updateStep.set(OWNERS.UPDATED_AT, LocalDateTime.now()).where(OWNERS.ID.eq(id)).execute()
        return findById(id)
    }

    fun delete(id: Long): Boolean =
        dsl.deleteFrom(OWNERS).where(OWNERS.ID.eq(id)).execute() > 0

    fun existsById(id: Long): Boolean =
        dsl.fetchExists(dsl.selectOne().from(OWNERS).where(OWNERS.ID.eq(id)))

    fun count(): Long =
        dsl.selectCount().from(OWNERS).fetchOne(0, Long::class.java) ?: 0L

    fun bindUser(id: Long, userId: Long): Boolean =
        dsl.update(OWNERS)
            .set(OWNERS.USER_ID, userId)
            .set(OWNERS.UPDATED_AT, LocalDateTime.now())
            .where(OWNERS.ID.eq(id))
            .execute() > 0

    fun unbindUser(id: Long): Boolean =
        dsl.update(OWNERS)
            .setNull(OWNERS.USER_ID)
            .set(OWNERS.UPDATED_AT, LocalDateTime.now())
            .where(OWNERS.ID.eq(id))
            .execute() > 0

    fun findByUserId(userId: Long): List<Record> =
        baseSelect().where(OWNERS.USER_ID.eq(userId)).orderBy(OWNERS.CREATED_AT.desc()).fetch()
}
