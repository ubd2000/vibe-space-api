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
    val fullName: String? = null,
    val role: UserRole? = null
)

data class UpdateUserRequest(
    val fullName: String? = null,
    val bio: String? = null,
    val avatarUrl: String? = null
)

data class ChangeRoleRequest(
    val newRole: UserRole
)

/**
 * Response DTOs
 */
data class UserResponse(
    val id: Long,
    val email: String,
    val username: String,
    val fullName: String?,
    val role: UserRole,
    val active: Boolean,
    val emailVerified: Boolean,
    val bio: String?,
    val avatarUrl: String?,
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
    fullName = this.fullName,
    role = this.role,
    active = this.active,
    emailVerified = this.emailVerified,
    bio = this.bio,
    avatarUrl = this.avatarUrl,
    createdAt = this.createdAt.toString(),
    lastLoginAt = this.lastLoginAt?.toString()
)
