package me.tq.property_system.service

import me.tq.property_system.dto.FeeResponse
import me.tq.property_system.exception.BadRequestException
import me.tq.property_system.exception.ForbiddenException
import me.tq.property_system.exception.ResourceNotFoundException
import me.tq.property_system.jooq.tables.Fees.Companion.FEES
import me.tq.property_system.jooq.tables.Owners.Companion.OWNERS
import me.tq.property_system.repository.FeeRepository
import org.jooq.Record
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

@Service
class FeeService(private val feeRepository: FeeRepository) {

    @Transactional(readOnly = true)
    fun getAllFees(): List<FeeResponse> =
        feeRepository.findAll().map { toResponse(it) }

    @Transactional(readOnly = true)
    fun getFeeById(id: Long): FeeResponse =
        feeRepository.findById(id)?.let { toResponse(it) }
            ?: throw ResourceNotFoundException("Fee not found: $id")

    @Transactional(readOnly = true)
    fun getFeesByOwner(ownerId: Long): List<FeeResponse> =
        feeRepository.findByOwnerId(ownerId).map { toResponse(it) }

    @Transactional(readOnly = true)
    fun getFeesByStatus(status: String): List<FeeResponse> =
        feeRepository.findByStatus(status).map { toResponse(it) }

    @Transactional(readOnly = true)
    fun searchFees(keyword: String): List<FeeResponse> =
        feeRepository.search(keyword).map { toResponse(it) }

    @Transactional
    fun createFee(
        ownerId: Long?,
        feeType: String,
        amount: BigDecimal,
        status: String = "UNPAID",
        dueDate: LocalDate?,
        description: String?
    ): FeeResponse {
        val id = feeRepository.create(ownerId, feeType, amount, status, dueDate, description)
        val record = feeRepository.findById(id) ?: throw ResourceNotFoundException("Fee not found after create: $id")
        return toResponse(record)
    }

    @Transactional
    fun updateFee(
        id: Long,
        ownerId: Long?,
        feeType: String?,
        amount: BigDecimal?,
        status: String?,
        dueDate: LocalDate?,
        paidAt: LocalDateTime?,
        description: String?
    ): FeeResponse {
        feeRepository.findById(id) ?: throw ResourceNotFoundException("Fee not found: $id")
        val record = feeRepository.update(id, ownerId, feeType, amount, status, dueDate, paidAt, description)
            ?: throw ResourceNotFoundException("Update failed: $id")
        return toResponse(record)
    }

    @Transactional
    fun deleteFee(id: Long) {
        if (!feeRepository.delete(id)) throw ResourceNotFoundException("Fee not found: $id")
    }

    @Transactional
    fun payFee(feeId: Long, ownerId: Long): FeeResponse {
        val fee = feeRepository.findById(feeId) ?: throw ResourceNotFoundException("Fee not found: $feeId")
        if (fee.get(FEES.OWNER_ID) != ownerId) throw ForbiddenException("Fee does not belong to current user")
        val status = fee.get(FEES.STATUS)!!
        if (status != "UNPAID" && status != "OVERDUE") throw BadRequestException("Fee is already $status")
        val updated = feeRepository.update(feeId, null, null, null, "PAID", null, null, null)
            ?: throw ResourceNotFoundException("Fee not found after update: $feeId")
        return toResponse(updated)
    }

    private fun toResponse(r: Record) = FeeResponse(
        id = r.get(FEES.ID)!!,
        ownerId = r.get(FEES.OWNER_ID),
        ownerName = r.get("owner_name", String::class.java),
        feeType = r.get(FEES.FEE_TYPE)!!,
        amount = r.get(FEES.AMOUNT)!!,
        status = r.get(FEES.STATUS)!!,
        dueDate = r.get(FEES.DUE_DATE),
        paidAt = r.get(FEES.PAID_AT),
        description = r.get(FEES.DESCRIPTION),
        createdAt = r.get(FEES.CREATED_AT)!!,
        updatedAt = r.get(FEES.UPDATED_AT)!!
    )
}
