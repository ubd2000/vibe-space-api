package com.vibe.space.user.web

import com.vibe.space.user.api.UserRole
import com.vibe.space.user.api.UserService
import com.vibe.space.user.api.dto.*
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@Tag(name = "User", description = "사용자 관리 API")
@RestController
@RequestMapping("/api/users")
class UserController(
    private val userService: UserService
) {

    /**
     * 사용자 생성 (회원가입)
     */
    @Operation(summary = "회원가입", description = "새로운 사용자를 생성합니다")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "201", description = "사용자 생성 성공"),
            ApiResponse(responseCode = "400", description = "잘못된 요청 (이메일/사용자명 중복)")
        ]
    )
    @PostMapping
    fun createUser(@RequestBody request: CreateUserRequest): ResponseEntity<UserResponse> {
        val user = userService.createUser(
            email = request.email,
            username = request.username,
            passwordHash = request.passwordHash,
            fullName = request.fullName,
            role = request.role ?: UserRole.CUSTOMER
        )
        return ResponseEntity.status(HttpStatus.CREATED).body(user)
    }

    /**
     * 사용자 ID로 조회
     */
    @Operation(summary = "사용자 조회", description = "ID로 사용자 정보를 조회합니다")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "조회 성공"),
            ApiResponse(responseCode = "404", description = "사용자를 찾을 수 없음")
        ]
    )
    @GetMapping("/{userId}")
    fun getUser(@PathVariable userId: Long): ResponseEntity<UserResponse> {
        val user = userService.getUserById(userId)
            ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(user)
    }

    /**
     * 이메일로 사용자 조회
     */
    @GetMapping("/email/{email}")
    fun getUserByEmail(@PathVariable email: String): ResponseEntity<UserResponse> {
        val user = userService.getUserByEmail(email)
            ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(user)
    }

    /**
     * 사용자명으로 조회
     */
    @GetMapping("/username/{username}")
    fun getUserByUsername(@PathVariable username: String): ResponseEntity<UserResponse> {
        val user = userService.getUserByUsername(username)
            ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(user)
    }

    /**
     * 활성 사용자 조회
     */
    @GetMapping("/active")
    fun getActiveUsers(): ResponseEntity<List<UserResponse>> {
        val users = userService.getActiveUsers()
        return ResponseEntity.ok(users)
    }

    /**
     * 사용자 정보 업데이트
     */
    @PatchMapping("/{userId}")
    fun updateUser(
        @PathVariable userId: Long,
        @RequestBody request: UpdateUserRequest
    ): ResponseEntity<UserResponse> {
        val user = userService.updateUser(
            userId,
            request.fullName,
            request.bio,
            request.avatarUrl
        ) ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(user)
    }

    /**
     * 사용자 역할 변경 (관리자)
     */
    @PatchMapping("/{userId}/role")
    fun changeUserRole(
        @PathVariable userId: Long,
        @RequestBody request: ChangeRoleRequest
    ): ResponseEntity<UserResponse> {
        val user = userService.changeUserRole(userId, request.newRole)
            ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(user)
    }

    /**
     * 사용자 비활성화
     */
    @PatchMapping("/{userId}/deactivate")
    fun deactivateUser(@PathVariable userId: Long): ResponseEntity<Void> {
        val deactivated = userService.deactivateUser(userId)
        return if (deactivated) {
            ResponseEntity.noContent().build()
        } else {
            ResponseEntity.notFound().build()
        }
    }

    /**
     * 사용자 소프트 삭제
     */
    @DeleteMapping("/{userId}")
    fun deleteUser(@PathVariable userId: Long): ResponseEntity<Void> {
        val deleted = userService.softDeleteUser(userId)
        return if (deleted) {
            ResponseEntity.noContent().build()
        } else {
            ResponseEntity.notFound().build()
        }
    }
}
