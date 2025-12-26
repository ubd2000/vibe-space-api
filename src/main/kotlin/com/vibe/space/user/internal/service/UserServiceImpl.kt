package com.vibe.space.user.internal.service

import com.vibe.space.user.api.UserRole
import com.vibe.space.user.api.UserService
import com.vibe.space.user.api.dto.UserResponse
import com.vibe.space.user.api.dto.toResponse
import com.vibe.space.user.api.events.*
import com.vibe.space.user.internal.domain.User
import com.vibe.space.user.internal.repository.UserRepository
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/**
 * UserService 구현체
 * internal 패키지에 위치하여 모듈 외부에서 직접 접근 불가
 */
@Service
@Transactional(readOnly = true)
internal class UserServiceImpl(
    private val userRepository: UserRepository,
    private val events: ApplicationEventPublisher
) : UserService {

    override fun getAllUsers(): List<UserResponse> {
        return userRepository.findAll().map { it.toResponse() }
    }

    override fun getActiveUsers(): List<UserResponse> {
        return userRepository.findByActiveTrue().map { it.toResponse() }
    }

    override fun getUserById(id: Long): UserResponse? {
        val user = userRepository.findById(id).orElse(null) ?: return null
        if (user.isDeleted()) return null
        return user.toResponse()
    }

    override fun getUserByEmail(email: String): UserResponse? {
        val user = userRepository.findByEmail(email) ?: return null
        if (user.isDeleted()) return null
        return user.toResponse()
    }

    override fun getUserByUsername(username: String): UserResponse? {
        val user = userRepository.findByUsername(username) ?: return null
        if (user.isDeleted()) return null
        return user.toResponse()
    }

    @Transactional
    override fun createUser(
        email: String,
        username: String,
        passwordHash: String,
        fullName: String?,
        role: UserRole
    ): UserResponse {
        // Check for duplicates
        if (userRepository.existsByEmail(email)) {
            throw IllegalArgumentException("Email already exists: $email")
        }
        if (userRepository.existsByUsername(username)) {
            throw IllegalArgumentException("Username already exists: $username")
        }

        val user = User(
            email = email,
            username = username,
            passwordHash = passwordHash,
            fullName = fullName,
            role = role
        )
        val savedUser = userRepository.save(user)

        // 이벤트 발행
        events.publishEvent(
            UserCreatedEvent(
                userId = savedUser.id!!,
                username = savedUser.username,
                email = savedUser.email,
                role = savedUser.role
            )
        )

        return savedUser.toResponse()
    }

    @Transactional
    override fun updateUser(id: Long, fullName: String?, bio: String?, avatarUrl: String?): UserResponse? {
        val user = userRepository.findById(id).orElse(null) ?: return null

        fullName?.let { user.fullName = it }
        bio?.let { user.bio = it }
        avatarUrl?.let { user.avatarUrl = it }

        val updatedUser = userRepository.save(user)

        // 이벤트 발행
        events.publishEvent(
            UserUpdatedEvent(
                userId = updatedUser.id!!,
                username = updatedUser.username
            )
        )

        return updatedUser.toResponse()
    }

    @Transactional
    override fun changeUserRole(id: Long, newRole: UserRole): UserResponse? {
        val user = userRepository.findById(id).orElse(null) ?: return null
        val previousRole = user.role

        user.role = newRole
        val updatedUser = userRepository.save(user)

        // 역할 변경 이벤트 발행
        events.publishEvent(
            UserRoleChangedEvent(
                userId = updatedUser.id!!,
                previousRole = previousRole,
                newRole = newRole
            )
        )

        return updatedUser.toResponse()
    }

    @Transactional
    override fun deactivateUser(id: Long): Boolean {
        val user = userRepository.findById(id).orElse(null) ?: return false
        user.active = false
        userRepository.save(user)
        return true
    }

    @Transactional
    override fun softDeleteUser(id: Long): Boolean {
        val user = userRepository.findById(id).orElse(null) ?: return false
        user.deletedAt = java.time.LocalDateTime.now()
        userRepository.save(user)

        // 삭제 이벤트 발행
        events.publishEvent(
            UserDeletedEvent(userId = user.id!!)
        )

        return true
    }

    override fun existsByEmail(email: String): Boolean {
        return userRepository.existsByEmail(email)
    }

    override fun existsByUsername(username: String): Boolean {
        return userRepository.existsByUsername(username)
    }
}
