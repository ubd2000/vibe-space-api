package com.vibe.space.creator.internal.domain

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(
    name = "creators",
    indexes = [
        Index(name = "idx_creators_user_id", columnList = "user_id", unique = true),
        Index(name = "idx_creators_verified", columnList = "verified"),
        Index(name = "idx_creators_rating", columnList = "rating")
    ]
)
class Creator(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(nullable = false, unique = true, name = "user_id")
    var userId: Long, // Reference to User.id - loose coupling via ID

    @Column(nullable = false, length = 200)
    var displayName: String,

    @Column(length = 500)
    var avatarUrl: String? = null,

    @Column(length = 2000)
    var description: String? = null,

    @Embedded
    var stats: CreatorStats = CreatorStats(),

    @Column(nullable = false)
    var verified: Boolean = false,

    @Column
    var verifiedAt: LocalDateTime? = null,

    @Column(nullable = false)
    var active: Boolean = true,

    @Column(nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),

    @Column(nullable = false)
    var updatedAt: LocalDateTime = LocalDateTime.now()
) {
    @PreUpdate
    fun preUpdate() {
        updatedAt = LocalDateTime.now()
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Creator) return false
        return id != null && id == other.id
    }

    override fun hashCode(): Int = javaClass.hashCode()

    override fun toString(): String {
        return "Creator(id=$id, displayName='$displayName', verified=$verified)"
    }
}

@Embeddable
data class CreatorStats(
    @Column(nullable = false)
    var followers: Int = 0,

    @Column(nullable = false)
    var totalSales: Int = 0,

    @Column(nullable = false)
    var rating: Double = 0.0,

    @Column(nullable = false)
    var totalReviews: Int = 0
)
