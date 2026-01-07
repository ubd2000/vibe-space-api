package com.vibe.space.user.web

import com.vibe.space.shared.storage.FileStorageService
import com.vibe.space.user.api.UserRole
import com.vibe.space.user.api.UserService
import com.vibe.space.user.api.dto.*
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile

@Tag(name = "User", description = "사용자 관리 API")
@RestController
@RequestMapping("/api/users")
class UserController(
    private val userService: UserService,
    private val fileStorageService: FileStorageService
) {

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
            request.nickname,
            request.introduction,
            request.profileImageUrl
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

    // --- Mock Social Endpoints (until Follow domain is implemented) ---

    @PostMapping("/{userId}/follow")
    fun followUser(@PathVariable userId: Long, @RequestBody request: Map<String, Long>): ResponseEntity<Void> {
        // Mock: just return OK
        return ResponseEntity.ok().build()
    }

    @DeleteMapping("/{userId}/follow")
    fun unfollowUser(@PathVariable userId: Long, @RequestParam followerId: Long): ResponseEntity<Void> {
        // Mock: just return OK
        return ResponseEntity.ok().build()
    }

    @GetMapping("/{userId}/following")
    fun getFollowing(@PathVariable userId: Long): ResponseEntity<List<UserResponse>> {
        // Mock: return empty list or some dummy users
        return ResponseEntity.ok(emptyList()) // Or return userService.getActiveUsers().take(3)
    }
    
    @GetMapping("/{userId}/followers")
    fun getFollowers(@PathVariable userId: Long): ResponseEntity<List<UserResponse>> {
        // Mock: return empty list
        return ResponseEntity.ok(emptyList())
    }

    /**
     * 비밀번호 변경
     */
    @Operation(summary = "비밀번호 변경", description = "사용자의 비밀번호를 변경합니다")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "변경 성공"),
            ApiResponse(responseCode = "400", description = "현재 비밀번호가 일치하지 않음"),
            ApiResponse(responseCode = "404", description = "사용자를 찾을 수 없음")
        ]
    )
    @PatchMapping("/{userId}/password")
    fun changePassword(
        @PathVariable userId: Long,
        @RequestBody request: ChangePasswordRequest
    ): ResponseEntity<Void> {
        val changed = userService.changePassword(userId, request.currentPassword, request.newPassword)
        return if (changed) {
            ResponseEntity.ok().build()
        } else {
            ResponseEntity.badRequest().build()
        }
    }

    /**
     * 프로필 이미지 업로드
     */
    @Operation(summary = "프로필 이미지 업로드", description = "사용자의 프로필 이미지를 업로드합니다")
    @ApiResponse(responseCode = "200", description = "업로드 성공")
    @ApiResponse(responseCode = "404", description = "사용자를 찾을 수 없음")
    @PostMapping("/{userId}/avatar", consumes = [MediaType.MULTIPART_FORM_DATA_VALUE])
    fun uploadAvatar(
        @PathVariable userId: Long,
        @RequestParam("file") file: MultipartFile
    ): ResponseEntity<UserResponse> {
        // 파일 저장
        val profileImageUrl = fileStorageService.storeFile(file, "avatars")

        // 사용자 정보 업데이트
        val user = userService.updateUser(userId, null, null, profileImageUrl)
            ?: return ResponseEntity.notFound().build()

        return ResponseEntity.ok(user)
    }
}
