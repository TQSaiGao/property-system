package me.tq.property_system.service

import me.tq.property_system.dto.FeeResponse
import me.tq.property_system.exception.ResourceNotFoundException
import me.tq.property_system.jooq.tables.Owners.Companion.OWNERS
import me.tq.property_system.repository.UserRepositoryJooq
import org.jooq.DSLContext
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class UserFeeService(
    private val dsl: DSLContext,
    private val userRepository: UserRepositoryJooq,
    private val feeService: FeeService
) {

    private fun resolveOwnerId(username: String): Long? {
        val user = userRepository.findByUsername(username) ?: return null
        return dsl.select(OWNERS.ID)
            .from(OWNERS)
            .where(OWNERS.USER_ID.eq(user.id))
            .fetchOne(0, Long::class.java)
    }

    @Transactional(readOnly = true)
    fun getMyFees(username: String): List<FeeResponse> {
        val ownerId = resolveOwnerId(username) ?: return emptyList()
        return feeService.getFeesByOwner(ownerId)
    }

    @Transactional
    fun payMyFee(username: String, feeId: Long): FeeResponse {
        val ownerId = resolveOwnerId(username)
            ?: throw ResourceNotFoundException("No owner record linked to this account")
        return feeService.payFee(feeId, ownerId)
    }
}
