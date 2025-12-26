package com.vibe.space.user.internal.repository

import com.vibe.space.user.api.UserRole
import com.vibe.space.user.internal.domain.User
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository

@Repository
interface UserRepository : JpaRepository<User, Long> {

    fun findByEmail(email: String): User?

    fun findByUsername(username: String): User?

    fun findByActiveTrue(): List<User>

    @Query("SELECT u FROM User u WHERE u.deletedAt IS NULL")
    fun findAllActive(): List<User>

    @Query("SELECT u FROM User u WHERE u.active = true AND u.role = :role")
    fun findByRole(role: UserRole): List<User>

    fun existsByEmail(email: String): Boolean

    fun existsByUsername(username: String): Boolean
}
