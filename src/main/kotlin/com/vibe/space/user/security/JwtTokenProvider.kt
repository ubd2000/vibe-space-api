package com.vibe.space.user.security

import io.jsonwebtoken.*
import io.jsonwebtoken.security.Keys
import org.springframework.beans.factory.annotation.Value
import org.springframework.security.core.Authentication
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.stereotype.Component
import java.security.Key
import java.util.*

/**
 * JWT 토큰 생성 및 검증을 담당하는 Provider
 */
@Component
class JwtTokenProvider(
    @Value("\${jwt.secret}")
    private val jwtSecret: String,

    @Value("\${jwt.expiration:86400000}") // 24시간 (밀리초)
    private val jwtExpiration: Long
) {

    private val key: Key by lazy {
        Keys.hmacShaKeyFor(jwtSecret.toByteArray())
    }

    /**
     * JWT 토큰 생성
     */
    fun generateToken(authentication: Authentication): String {
        val userPrincipal = authentication.principal as UserDetails
        val now = Date()
        val expiryDate = Date(now.time + jwtExpiration)

        return Jwts.builder()
            .setSubject(userPrincipal.username)
            .setIssuedAt(now)
            .setExpiration(expiryDate)
            .signWith(key, SignatureAlgorithm.HS512)
            .compact()
    }

    /**
     * Username으로 JWT 토큰 생성 (간편 메서드)
     */
    fun generateTokenFromUsername(username: String): String {
        val now = Date()
        val expiryDate = Date(now.time + jwtExpiration)

        return Jwts.builder()
            .setSubject(username)
            .setIssuedAt(now)
            .setExpiration(expiryDate)
            .signWith(key, SignatureAlgorithm.HS512)
            .compact()
    }

    /**
     * JWT 토큰에서 사용자명 추출
     */
    fun getUsernameFromToken(token: String): String {
        val claims = Jwts.parser()
            .verifyWith(key as javax.crypto.SecretKey)
            .build()
            .parseSignedClaims(token)
            .payload

        return claims.subject
    }

    /**
     * JWT 토큰 유효성 검증
     */
    fun validateToken(authToken: String): Boolean {
        try {
            Jwts.parser()
                .verifyWith(key as javax.crypto.SecretKey)
                .build()
                .parseSignedClaims(authToken)
            return true
        } catch (ex: SecurityException) {
            // Invalid JWT signature
            return false
        } catch (ex: MalformedJwtException) {
            // Invalid JWT token
            return false
        } catch (ex: ExpiredJwtException) {
            // Expired JWT token
            return false
        } catch (ex: UnsupportedJwtException) {
            // Unsupported JWT token
            return false
        } catch (ex: IllegalArgumentException) {
            // JWT claims string is empty
            return false
        }
    }
}
