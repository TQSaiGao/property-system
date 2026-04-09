package me.tq.property_system.service

import me.tq.property_system.dto.VehicleResponse
import me.tq.property_system.jooq.tables.Owners.Companion.OWNERS
import me.tq.property_system.repository.UserRepositoryJooq
import org.jooq.DSLContext
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class UserVehicleService(
    private val dsl: DSLContext,
    private val userRepository: UserRepositoryJooq,
    private val vehicleService: VehicleService
) {

    private fun resolveOwnerId(username: String): Long? {
        val user = userRepository.findByUsername(username) ?: return null
        return dsl.select(OWNERS.ID)
            .from(OWNERS)
            .where(OWNERS.USER_ID.eq(user.id))
            .fetchOne(0, Long::class.java)
    }

    @Transactional(readOnly = true)
    fun getMyVehicles(username: String): List<VehicleResponse> {
        val ownerId = resolveOwnerId(username) ?: return emptyList()
        return vehicleService.getVehiclesByOwner(ownerId)
    }
}
