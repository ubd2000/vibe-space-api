package com.vibe.space.user.auth

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

/**
 * 로그인 요청
 */
data class LoginRequest(
    @field:NotBlank(message = "Username or email is required")
    val usernameOrEmail: String,

    @field:NotBlank(message = "Password is required")
    val password: String
)

/**
 * 회원가입 요청
 */
data class RegisterRequest(
    @field:NotBlank(message = "Email is required")
    @field:Email(message = "Invalid email format")
    val email: String,

    @field:NotBlank(message = "Username is required")
    @field:Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
    val username: String,

    @field:NotBlank(message = "Password is required")
    @field:Size(min = 6, max = 100, message = "Password must be between 6 and 100 characters")
    val password: String,

    val nickname: String? = null
)

/**
 * 인증 응답
 */
data class AuthResponse(
    val accessToken: String,
    val tokenType: String = "Bearer",
    val username: String,
    val email: String,
    val role: String,
    val id: Long
)

/**
 * 인증 오류 응답
 */
data class AuthErrorResponse(
    val status: Int,
    val message: String
)
