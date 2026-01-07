package com.vibe.space.user.internal.domain

import com.vibe.space.user.api.UserRole
import jakarta.persistence.*
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.Size
import org.hibernate.annotations.Comment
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
    @Comment("사용자 ID")
    val id: Long? = null,

    @Column(nullable = false, unique = true, length = 100)
    @Email
    @Comment("이메일 주소")
    var email: String,

    @Column(nullable = false, unique = true, length = 50)
    @Size(min = 3, max = 50)
    @Comment("사용자명")
    var username: String,

    @Column(nullable = false, length = 255)
    @Comment("비밀번호 해시")
    var passwordHash: String,

    @Column(length = 200)
    @Comment("화면 표시용 닉네임 (사용자가 자유롭게 변경 가능)")
    var nickname: String? = null,

    @Column(name = "profile_image_url", length = 500)
    @Comment("프로필 이미지 URL")
    var profileImageUrl: String? = null,

    @Column(length = 1000)
    @Comment("자기소개")
    var introduction: String? = null,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Comment("사용자 역할 (CUSTOMER, ADMIN)")
    var role: UserRole = UserRole.CUSTOMER,

    @Column(nullable = false)
    @Comment("계정 활성화 상태")
    var active: Boolean = true,

    @Column(nullable = false)
    @Comment("이메일 인증 여부")
    var emailVerified: Boolean = false,

    @Column
    @Comment("마지막 로그인 시간")
    var lastLoginAt: LocalDateTime? = null,

    @Column(nullable = false, updatable = false)
    @Comment("생성 시간")
    val createdAt: LocalDateTime = LocalDateTime.now(),

    @Column(nullable = false)
    @Comment("수정 시간")
    var updatedAt: LocalDateTime = LocalDateTime.now(),

    @Column
    @Comment("삭제 시간 (소프트 삭제)")
    var deletedAt: LocalDateTime? = null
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
