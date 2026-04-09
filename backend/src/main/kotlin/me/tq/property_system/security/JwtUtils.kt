package me.tq.property_system.security

import io.jsonwebtoken.Claims
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import java.util.*
import javax.crypto.SecretKey
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.stereotype.Component

@Component
class JwtUtils {

    private val logger = LoggerFactory.getLogger(JwtUtils::class.java)

    @Value("\${jwt.secret}") private lateinit var jwtSecret: String

    @Value("\${jwt.expiration}") private var jwtExpiration: Long = 0

    @Value("\${jwt.refresh-expiration}") private var refreshExpiration: Long = 0

    private fun getSigningKey(): SecretKey {
        return Keys.hmacShaKeyFor(jwtSecret.toByteArray())
    }

    fun generateToken(userDetails: UserDetails): String {
        return generateToken(userDetails, jwtExpiration)
    }

    fun generateRefreshToken(userDetails: UserDetails): String {
        return generateToken(userDetails, refreshExpiration)
    }

    private fun generateToken(userDetails: UserDetails, expiration: Long): String {
        val claims = HashMap<String, Any>()
        claims["roles"] = userDetails.authorities.map { it.authority }

        return Jwts.builder()
                .claims(claims)
                .subject(userDetails.username)
                .issuedAt(Date())
                .expiration(Date(System.currentTimeMillis() + expiration))
                .signWith(getSigningKey())
                .compact()
    }

    fun getUsernameFromToken(token: String): String? {
        return try {
            getAllClaimsFromToken(token).subject
        } catch (e: Exception) {
            logger.error("Error extracting username from token", e)
            null
        }
    }

    fun validateToken(token: String, userDetails: UserDetails): Boolean {
        return try {
            val username = getUsernameFromToken(token)
            username == userDetails.username && !isTokenExpired(token)
        } catch (e: Exception) {
            logger.error("Token validation error", e)
            false
        }
    }

    private fun isTokenExpired(token: String): Boolean {
        return try {
            val expiration = getAllClaimsFromToken(token).expiration
            expiration.before(Date())
        } catch (e: Exception) {
            true
        }
    }

    private fun getAllClaimsFromToken(token: String): Claims {
        return Jwts.parser().verifyWith(getSigningKey()).build().parseSignedClaims(token).payload
    }
}
