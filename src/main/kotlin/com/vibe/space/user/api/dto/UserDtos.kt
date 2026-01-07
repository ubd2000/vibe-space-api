package com.vibe.space.user.api.dto

import com.vibe.space.user.api.UserRole
import com.vibe.space.user.internal.domain.User

/**
 * Request DTOs
 */
data class CreateUserRequest(
    val email: String,
    val username: String,
    val passwordHash: String,
    val nickname: String? = null,
    val role: UserRole? = null
)

data class UpdateUserRequest(
    val nickname: String? = null,
    val introduction: String? = null,
    val profileImageUrl: String? = null
)

data class ChangeRoleRequest(
    val newRole: UserRole
)

data class ChangePasswordRequest(
    val currentPassword: String,
    val newPassword: String
)

/**
 * Response DTOs
 */
data class UserResponse(
    val id: Long,
    val email: String,
    val username: String,
    val nickname: String?,
    val role: UserRole,
    val active: Boolean,
    val emailVerified: Boolean,
    val introduction: String?,
    val profileImageUrl: String?,
    val createdAt: String,
    val lastLoginAt: String?
)

/**
 * Extension function for mapping
 */
fun User.toResponse() = UserResponse(
    id = this.id!!,
    email = this.email,
    username = this.username,
    nickname = this.nickname,
    role = this.role,
    active = this.active,
    emailVerified = this.emailVerified,
    introduction = this.introduction,
    profileImageUrl = this.profileImageUrl,
    createdAt = this.createdAt.toString(),
    lastLoginAt = this.lastLoginAt?.toString()
)
