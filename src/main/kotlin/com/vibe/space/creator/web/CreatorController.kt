package com.vibe.space.creator.web

import com.vibe.space.creator.api.CreatorService
import com.vibe.space.creator.api.dto.*
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@Tag(name = "Creator", description = "크리에이터 관리 API")
@RestController
@RequestMapping("/api/creators")
class CreatorController(
    private val creatorService: CreatorService
) {

    /**
     * 크리에이터 등록
     */
    @PostMapping
    fun createCreator(@RequestBody request: CreateCreatorRequest): ResponseEntity<CreatorResponse> {
        val creator = creatorService.createCreator(
            userId = request.userId,
            displayName = request.displayName,
            description = request.description,
            avatarUrl = request.avatarUrl
        )
        return ResponseEntity.status(HttpStatus.CREATED).body(creator)
    }

    /**
     * 모든 크리에이터 조회
     */
    @GetMapping
    fun getAllCreators(): ResponseEntity<List<CreatorResponse>> {
        val creators = creatorService.getAllCreators()
        return ResponseEntity.ok(creators)
    }

    /**
     * 인증된 크리에이터만 조회
     */
    @GetMapping("/verified")
    fun getVerifiedCreators(): ResponseEntity<List<CreatorResponse>> {
        val creators = creatorService.getVerifiedCreators()
        return ResponseEntity.ok(creators)
    }

    /**
     * 크리에이터 ID로 조회
     */
    @GetMapping("/{creatorId}")
    fun getCreator(@PathVariable creatorId: Long): ResponseEntity<CreatorResponse> {
        val creator = creatorService.getCreatorById(creatorId)
            ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(creator)
    }

    /**
     * User ID로 크리에이터 조회
     */
    @GetMapping("/user/{userId}")
    fun getCreatorByUserId(@PathVariable userId: Long): ResponseEntity<CreatorResponse> {
        val creator = creatorService.getCreatorByUserId(userId)
            ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(creator)
    }

    /**
     * 팔로워 많은 순으로 조회
     */
    @GetMapping("/top-followers")
    fun getTopCreatorsByFollowers(): ResponseEntity<List<CreatorResponse>> {
        val creators = creatorService.getTopCreatorsByFollowers()
        return ResponseEntity.ok(creators)
    }

    /**
     * 평점 높은 순으로 조회
     */
    @GetMapping("/top-rated")
    fun getTopRatedCreators(): ResponseEntity<List<CreatorResponse>> {
        val creators = creatorService.getTopRatedCreators()
        return ResponseEntity.ok(creators)
    }

    /**
     * 크리에이터 정보 수정
     */
    @PatchMapping("/{creatorId}")
    fun updateCreator(
        @PathVariable creatorId: Long,
        @RequestBody request: UpdateCreatorRequest
    ): ResponseEntity<CreatorResponse> {
        val creator = creatorService.updateCreator(
            creatorId,
            request.displayName,
            request.description,
            request.avatarUrl
        ) ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(creator)
    }

    /**
     * 크리에이터 인증 (관리자)
     */
    @PostMapping("/{creatorId}/verify")
    fun verifyCreator(@PathVariable creatorId: Long): ResponseEntity<CreatorResponse> {
        val creator = creatorService.verifyCreator(creatorId)
            ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(creator)
    }

    /**
     * 크리에이터 비활성화
     */
    @DeleteMapping("/{creatorId}")
    fun deactivateCreator(@PathVariable creatorId: Long): ResponseEntity<Void> {
        val deactivated = creatorService.deactivateCreator(creatorId)
        return if (deactivated) {
            ResponseEntity.noContent().build()
        } else {
            ResponseEntity.notFound().build()
        }
    }
}
