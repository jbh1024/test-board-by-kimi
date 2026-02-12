package com.example.board.security

import io.jsonwebtoken.Claims
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.SignatureAlgorithm
import io.jsonwebtoken.security.Keys
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import java.util.Date
import javax.crypto.SecretKey

@Component
class JwtUtil {

    @Value("\${jwt.secret}")
    private lateinit var secret: String

    @Value("\${jwt.access-token-validity}")
    private var accessTokenValidity: Long = 1800000 // 30분

    @Value("\${jwt.refresh-token-validity}")
    private var refreshTokenValidity: Long = 604800000 // 7일

    private val key: SecretKey by lazy {
        Keys.hmacShaKeyFor(secret.toByteArray())
    }

    fun generateAccessToken(userId: Long, email: String, role: String): String {
        return generateToken(userId, email, role, accessTokenValidity, "access")
    }

    fun generateRefreshToken(userId: Long, email: String, role: String): String {
        return generateToken(userId, email, role, refreshTokenValidity, "refresh")
    }

    private fun generateToken(
        userId: Long,
        email: String,
        role: String,
        validity: Long,
        tokenType: String
    ): String {
        val now = Date()
        val expiryDate = Date(now.time + validity)

        return Jwts.builder()
            .subject(userId.toString())
            .claim("email", email)
            .claim("role", role)
            .claim("type", tokenType)
            .issuedAt(now)
            .expiration(expiryDate)
            .signWith(key, Jwts.SIG.HS256)
            .compact()
    }

    fun getUserIdFromToken(token: String): Long? {
        return try {
            val claims = parseClaims(token)
            claims.subject.toLong()
        } catch (e: Exception) {
            null
        }
    }

    fun getEmailFromToken(token: String): String? {
        return try {
            val claims = parseClaims(token)
            claims["email"] as? String
        } catch (e: Exception) {
            null
        }
    }

    fun getRoleFromToken(token: String): String? {
        return try {
            val claims = parseClaims(token)
            claims["role"] as? String
        } catch (e: Exception) {
            null
        }
    }

    fun validateToken(token: String): Boolean {
        return try {
            val claims = parseClaims(token)
            !claims.expiration.before(Date())
        } catch (e: Exception) {
            false
        }
    }

    fun isRefreshToken(token: String): Boolean {
        return try {
            val claims = parseClaims(token)
            claims["type"] == "refresh"
        } catch (e: Exception) {
            false
        }
    }

    private fun parseClaims(token: String): Claims {
        return Jwts.parser()
            .verifyWith(key)
            .build()
            .parseSignedClaims(token)
            .payload
    }

    fun getExpirationDateFromToken(token: String): Date? {
        return try {
            val claims = parseClaims(token)
            claims.expiration
        } catch (e: Exception) {
            null
        }
    }
}
