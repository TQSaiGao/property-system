package me.tq.property_system.service

import me.tq.property_system.dto.UserResponse
import me.tq.property_system.exception.BadRequestException
import me.tq.property_system.exception.ConflictException
import me.tq.property_system.exception.ResourceNotFoundException
import me.tq.property_system.jooq.tables.records.UsersRecord
import me.tq.property_system.repository.UserRepositoryJooq
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/** User service using jOOQ for database operations Using generated type-safe jOOQ DSL */
@Service
class UserServiceJooq(
        private val userRepository: UserRepositoryJooq,
        private val passwordEncoder: PasswordEncoder
) {

    @Transactional(readOnly = true)
    fun getAllUsers(): List<UserResponse> {
        return userRepository.findAll().map { toUserResponse(it) }
    }

    @Transactional(readOnly = true)
    fun getUserById(id: Long): UserResponse {
        val user =
                userRepository.findById(id)
                        ?: throw ResourceNotFoundException("User not found: $id")
        return toUserResponse(user)
    }

    @Transactional(readOnly = true)
    fun getUserByUsername(username: String): UserResponse {
        val user =
                userRepository.findByUsername(username)
                        ?: throw ResourceNotFoundException("User not found: $username")
        return toUserResponse(user)
    }

    @Transactional(readOnly = true)
    fun getUserByEmail(email: String): UserResponse {
        val user =
                userRepository.findByEmail(email)
                        ?: throw ResourceNotFoundException("User not found: $email")
        return toUserResponse(user)
    }

    @Transactional(readOnly = true)
    fun getUsersByRole(role: String): List<UserResponse> {
        return userRepository.findByRole(role).map { toUserResponse(it) }
    }

    @Transactional(readOnly = true)
    fun getEnabledUsers(): List<UserResponse> {
        return userRepository.findByEnabled(true).map { toUserResponse(it) }
    }

    @Transactional(readOnly = true)
    fun searchUsers(keyword: String): List<UserResponse> {
        return userRepository.searchUsers(keyword).map { toUserResponse(it) }
    }

    @Transactional(readOnly = true)
    fun getRecentUsers(limit: Int): List<UserResponse> {
        return userRepository.findRecentUsers(limit).map { toUserResponse(it) }
    }

    @Transactional(readOnly = true)
    fun getUserCount(): Long {
        return userRepository.count()
    }

    @Transactional(readOnly = true)
    fun getUserCountByRole(role: String): Long {
        return userRepository.countByRole(role)
    }

    @Transactional
    fun createUser(
            username: String,
            email: String,
            password: String,
            firstName: String? = null,
            lastName: String? = null,
            role: String = "USER"
    ): UserResponse {
        // Validate username uniqueness
        if (userRepository.existsByUsername(username)) {
            throw ConflictException("Username already exists: $username")
        }

        // Validate email uniqueness
        if (userRepository.existsByEmail(email)) {
            throw ConflictException("Email already registered: $email")
        }

        // Hash password
        val hashedPassword =
                passwordEncoder.encode(password)
                        ?: throw IllegalStateException("Password encoding failed")

        // Create user
        val user = userRepository.create(username, email, hashedPassword, firstName, lastName, role)
        return toUserResponse(user)
    }

    @Transactional
    fun updateUser(
            id: Long,
            email: String? = null,
            firstName: String? = null,
            lastName: String? = null,
            enabled: Boolean? = null,
            role: String? = null
    ): UserResponse {
        // Check if user exists
        userRepository.findById(id) ?: throw ResourceNotFoundException("User not found: $id")

        // Validate email uniqueness if email is being updated
        email?.let {
            val existingUser = userRepository.findByEmail(it)
            if (existingUser != null && existingUser.id != id) {
                throw ConflictException("Email already used by another user: $it")
            }
        }

        // Update user
        val updatedUser =
                userRepository.update(id, email, firstName, lastName, enabled, role)
                        ?: throw ResourceNotFoundException("Update failed: $id")

        return toUserResponse(updatedUser)
    }

    @Transactional
    fun updateUserPassword(id: Long, newPassword: String): Boolean {
        // Check if user exists
        userRepository.findById(id) ?: throw ResourceNotFoundException("User not found: $id")

        // Hash new password
        val hashedPassword =
                passwordEncoder.encode(newPassword)
                        ?: throw IllegalStateException("Password encoding failed")

        // Update password
        return userRepository.updatePassword(id, hashedPassword)
    }

    @Transactional
    fun changePassword(username: String, currentPassword: String, newPassword: String) {
        val user = userRepository.findByUsername(username)
            ?: throw ResourceNotFoundException("User not found: $username")
        if (!passwordEncoder.matches(currentPassword, user.password)) {
            throw BadRequestException("Current password is incorrect")
        }
        userRepository.updatePassword(user.id!!, passwordEncoder.encode(newPassword)!!)
    }

    @Transactional
    fun enableUser(id: Long): UserResponse {
        return updateUser(id, enabled = true)
    }

    @Transactional
    fun disableUser(id: Long): UserResponse {
        return updateUser(id, enabled = false)
    }

    @Transactional
    fun updateUserRole(id: Long, role: String): UserResponse {
        return updateUser(id, role = role)
    }

    @Transactional
    fun deleteUser(id: Long) {
        val deleted = userRepository.delete(id)
        if (!deleted) {
            throw ResourceNotFoundException("User not found or delete failed: $id")
        }
    }

    @Transactional
    fun batchUpdateEnabledStatus(userIds: List<Long>, enabled: Boolean): Int {
        return userRepository.updateEnabledStatus(userIds, enabled)
    }

    @Transactional
    fun transferUserRole(fromUserId: Long, toUserId: Long, role: String): Boolean {
        // Validate both users exist
        userRepository.findById(fromUserId)
                ?: throw ResourceNotFoundException("User not found: $fromUserId")
        userRepository.findById(toUserId)
                ?: throw ResourceNotFoundException("User not found: $toUserId")

        return userRepository.transferUserRole(fromUserId, toUserId, role)
    }

    @Transactional(readOnly = true)
    fun getUserRegistrationTrend(months: Int): List<Map<String, Any?>> {
        return userRepository.getUserRegistrationTrend(months)
    }

    /** Convert UsersRecord to UserResponse DTO */
    private fun toUserResponse(user: UsersRecord): UserResponse {
        return UserResponse(
                id = user.id!!,
                username = user.username,
                email = user.email,
                firstName = user.firstName,
                lastName = user.lastName,
                enabled = user.enabled ?: true,
                role = user.role ?: "USER",
                createdAt = user.createdAt!!,
                updatedAt = user.updatedAt!!
        )
    }
}
