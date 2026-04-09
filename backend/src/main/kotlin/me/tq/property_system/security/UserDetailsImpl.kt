package me.tq.property_system.security

import me.tq.property_system.jooq.tables.records.UsersRecord
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.UserDetails

class UserDetailsImpl(
        private val id: Long,
        private val username: String,
        private val email: String,
        private val password: String,
        private val enabled: Boolean,
        private val role: String
) : UserDetails {

    override fun getAuthorities(): Collection<GrantedAuthority> {
        return listOf(SimpleGrantedAuthority("ROLE_$role"))
    }

    override fun getPassword(): String = password

    override fun getUsername(): String = username

    override fun isAccountNonExpired(): Boolean = true

    override fun isAccountNonLocked(): Boolean = true

    override fun isCredentialsNonExpired(): Boolean = true

    override fun isEnabled(): Boolean = enabled

    fun getId(): Long = id

    fun getEmail(): String = email

    fun getRole(): String = role

    companion object {
        fun fromUsersRecord(user: UsersRecord): UserDetailsImpl {
            return UserDetailsImpl(
                    id = user.id!!,
                    username = user.username,
                    email = user.email,
                    password = user.password,
                    enabled = user.enabled ?: true,
                    role = user.role ?: "USER"
            )
        }
    }
}
