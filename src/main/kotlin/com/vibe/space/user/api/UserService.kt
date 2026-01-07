package com.vibe.space.user.api

import com.vibe.space.user.api.dto.UserResponse

/**
 * User 모듈의 공개 API 인터페이스
 * 다른 모듈에서 User 모듈과 상호작용할 때 이 인터페이스를 통해 접근
 */
interface UserService {

    /**
     * 모든 사용자 조회
     */
    fun getAllUsers(): List<UserResponse>

    /**
     * 활성 사용자 조회
     */
    fun getActiveUsers(): List<UserResponse>

    /**
     * ID로 사용자 조회
     */
    fun getUserById(id: Long): UserResponse?

    /**
     * 이메일로 사용자 조회
     */
    fun getUserByEmail(email: String): UserResponse?

    /**
     * 사용자명으로 조회
     */
    fun getUserByUsername(username: String): UserResponse?

    /**
     * 사용자 생성 (회원가입)
     */
    fun createUser(
        email: String,
        username: String,
        passwordHash: String,
        nickname: String? = null,
        role: UserRole = UserRole.CUSTOMER
    ): UserResponse

    /**
     * 사용자 정보 업데이트
     */
    fun updateUser(
        id: Long,
        nickname: String?,
        introduction: String?,
        profileImageUrl: String?
    ): UserResponse?

    /**
     * 사용자 역할 변경 (관리자)
     */
    fun changeUserRole(id: Long, newRole: UserRole): UserResponse?

    /**
     * 사용자 비활성화
     */
    fun deactivateUser(id: Long): Boolean

    /**
     * 사용자 소프트 삭제
     */
    fun softDeleteUser(id: Long): Boolean

    /**
     * 이메일 존재 여부 확인
     */
    fun existsByEmail(email: String): Boolean

    /**
     * 사용자명 존재 여부 확인
     */
    fun existsByUsername(username: String): Boolean

    /**
     * 비밀번호 변경
     */
    fun changePassword(id: Long, currentPassword: String, newPassword: String): Boolean
}
