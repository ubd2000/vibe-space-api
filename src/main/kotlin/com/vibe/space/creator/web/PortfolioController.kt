package com.vibe.space.creator.web

import com.vibe.space.creator.api.PortfolioService
import com.vibe.space.creator.api.dto.CreatePortfolioItemRequest
import com.vibe.space.creator.api.dto.PortfolioItemResponse
import com.vibe.space.creator.api.dto.UpdatePortfolioItemRequest
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@Tag(name = "Portfolio", description = "포트폴리오 API")
@RestController
@RequestMapping("/api/portfolio")
class PortfolioController(
    private val portfolioService: PortfolioService
) {

    @GetMapping("/creator/{creatorId}")
    fun getCreatorPortfolio(@PathVariable creatorId: Long): ResponseEntity<List<PortfolioItemResponse>> {
        val items = portfolioService.getCreatorPortfolio(creatorId)
        return ResponseEntity.ok(items)
    }

    @PostMapping
    fun createPortfolioItem(@RequestBody request: CreatePortfolioItemRequest): ResponseEntity<PortfolioItemResponse> {
        val item = portfolioService.createPortfolioItem(request)
        return ResponseEntity.status(HttpStatus.CREATED).body(item)
    }

    @PatchMapping("/{id}")
    fun updatePortfolioItem(
        @PathVariable id: Long,
        @RequestBody request: UpdatePortfolioItemRequest
    ): ResponseEntity<PortfolioItemResponse> {
        val item = portfolioService.updatePortfolioItem(id, request)
            ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(item)
    }

    @DeleteMapping("/{id}")
    fun deletePortfolioItem(@PathVariable id: Long): ResponseEntity<Void> {
        val deleted = portfolioService.deletePortfolioItem(id)
        return if (deleted) ResponseEntity.noContent().build()
        else ResponseEntity.notFound().build()
    }
}
