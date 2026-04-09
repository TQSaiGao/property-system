package me.tq.property_system.service

import me.tq.property_system.repository.UserRepositoryJooq
import me.tq.property_system.security.UserDetailsImpl
import org.springframework.context.annotation.Primary
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/** UserDetailsService implementation using jOOQ This completely replaces UserDetailsServiceImpl */
@Service
@Primary
class UserDetailsServiceJooqImpl(private val userRepository: UserRepositoryJooq) :
        UserDetailsService {

    @Transactional(readOnly = true)
    override fun loadUserByUsername(username: String): UserDetails {
        val user = userRepository.findByUsername(username)
            ?: userRepository.findByPhone(username)
            ?: throw UsernameNotFoundException("User not found: $username")

        return UserDetailsImpl.fromUsersRecord(user)
    }
}
