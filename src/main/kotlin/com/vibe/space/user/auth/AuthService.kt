package com.vibe.space.user.auth

import com.vibe.space.user.api.UserRole
import com.vibe.space.user.api.UserService
import com.vibe.space.user.security.JwtTokenProvider
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/**
 * 인증 서비스
 * 로그인, 회원가입 등 인증 관련 비즈니스 로직을 처리합니다.
 */
@Service
@Transactional(readOnly = true)
class AuthService(
    private val userService: UserService,
    private val passwordEncoder: PasswordEncoder,
    private val authenticationManager: AuthenticationManager,
    private val jwtTokenProvider: JwtTokenProvider
) {

    /**
     * 로그인
     */
    fun login(request: LoginRequest): AuthResponse {
        val authentication = authenticationManager.authenticate(
            UsernamePasswordAuthenticationToken(
                request.usernameOrEmail,
                request.password
            )
        )

        SecurityContextHolder.getContext().authentication = authentication

        val jwt = jwtTokenProvider.generateToken(authentication)

        val user = userService.getUserByUsername(authentication.name)
            ?: userService.getUserByEmail(authentication.name)
            ?: throw IllegalStateException("User not found after authentication")

        return AuthResponse(
            accessToken = jwt,
            username = user.username,
            email = user.email,
            role = user.role.name,
            id = user.id
        )
    }

    /**
     * 회원가입
     */
    @Transactional
    fun register(request: RegisterRequest): AuthResponse {
        // 이메일 중복 확인
        if (userService.existsByEmail(request.email)) {
            throw IllegalArgumentException("Email already exists")
        }

        // 사용자명 중복 확인
        if (userService.existsByUsername(request.username)) {
            throw IllegalArgumentException("Username already exists")
        }

        // 비밀번호 암호화
        val encodedPassword = passwordEncoder.encode(request.password)

        // 사용자 생성
        val user = userService.createUser(
            email = request.email,
            username = request.username,
            passwordHash = encodedPassword,
            nickname = request.nickname,
            role = UserRole.CUSTOMER
        )

        // JWT 토큰 생성
        val jwt = jwtTokenProvider.generateTokenFromUsername(user.username)

        return AuthResponse(
            accessToken = jwt,
            username = user.username,
            email = user.email,
            role = user.role.name,
            id = user.id
        )
    }

    /**
     * 현재 인증된 사용자 정보 조회
     */
    fun getCurrentUser(): AuthResponse? {
        val authentication = SecurityContextHolder.getContext().authentication
            ?: return null

        if (!authentication.isAuthenticated || authentication.principal == "anonymousUser") {
            return null
        }

        val username = authentication.name
        val user = userService.getUserByUsername(username)
            ?: return null

        return AuthResponse(
            accessToken = "", // 토큰은 클라이언트가 이미 가지고 있음
            username = user.username,
            email = user.email,
            role = user.role.name,
            id = user.id
        )
    }
}
