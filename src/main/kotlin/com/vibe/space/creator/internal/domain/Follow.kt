package com.vibe.space.creator.internal.domain

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(
    name = "follows",
    indexes = [
        Index(name = "idx_follows_follower_id", columnList = "follower_id"),
        Index(name = "idx_follows_creator_id", columnList = "creator_id")
    ],
    uniqueConstraints = [
        UniqueConstraint(name = "uk_follow_follower_creator", columnNames = ["follower_id", "creator_id"])
    ]
)
internal class Follow(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(name = "follower_id", nullable = false)
    var followerId: Long,

    @Column(name = "creator_id", nullable = false)
    var creatorId: Long,

    @Column(nullable = false, updatable = false)
    val followedAt: LocalDateTime = LocalDateTime.now()
)
