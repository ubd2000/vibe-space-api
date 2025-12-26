package com.vibe.space.user.internal.domain

import com.vibe.space.user.api.UserRole
import jakarta.persistence.*
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.Size
import java.time.LocalDateTime

@Entity
@Table(
    name = "users",
    indexes = [
        Index(name = "idx_users_email", columnList = "email", unique = true),
        Index(name = "idx_users_username", columnList = "username", unique = true),
        Index(name = "idx_users_created_at", columnList = "created_at")
    ]
)
class User(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(nullable = false, unique = true, length = 100)
    @Email
    var email: String,

    @Column(nullable = false, unique = true, length = 50)
    @Size(min = 3, max = 50)
    var username: String,

    @Column(nullable = false, length = 255)
    var passwordHash: String,

    @Column(length = 200)
    var fullName: String? = null,

    @Column(length = 500)
    var avatarUrl: String? = null,

    @Column(length = 1000)
    var bio: String? = null,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    var role: UserRole = UserRole.CUSTOMER,

    @Column(nullable = false)
    var active: Boolean = true,

    @Column(nullable = false)
    var emailVerified: Boolean = false,

    @Column
    var lastLoginAt: LocalDateTime? = null,

    @Column(nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),

    @Column(nullable = false)
    var updatedAt: LocalDateTime = LocalDateTime.now(),

    @Column
    var deletedAt: LocalDateTime? = null // Soft delete support
) {
    @PreUpdate
    fun preUpdate() {
        updatedAt = LocalDateTime.now()
    }

    fun isDeleted(): Boolean = deletedAt != null

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is User) return false
        return id != null && id == other.id
    }

    override fun hashCode(): Int = javaClass.hashCode()

    override fun toString(): String {
        return "User(id=$id, username='$username', email='$email')"
    }
}
