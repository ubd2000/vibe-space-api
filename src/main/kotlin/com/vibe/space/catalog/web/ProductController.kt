package com.vibe.space.catalog.web

import com.vibe.space.catalog.api.ProductService
import com.vibe.space.catalog.api.dto.CreateProductRequest
import com.vibe.space.catalog.api.dto.ProductResponse
import com.vibe.space.catalog.api.dto.UpdateStockRequest
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import io.swagger.v3.oas.annotations.responses.ApiResponse
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@Tag(name = "Product", description = "상품 카탈로그 API")
@RestController
@RequestMapping("/api/products")
class ProductController(
    private val productService: ProductService
) {

    /**
     * 모든 제품 조회
     */
    @Operation(summary = "전체 상품 조회", description = "모든 상품 목록을 조회합니다")
    @ApiResponse(responseCode = "200", description = "조회 성공")
    @GetMapping
    fun getAllProducts(): ResponseEntity<List<ProductResponse>> {
        val products = productService.getAllProducts()
        return ResponseEntity.ok(products)
    }

    /**
     * 활성 제품만 조회
     */
    @GetMapping("/active")
    fun getActiveProducts(): ResponseEntity<List<ProductResponse>> {
        val products = productService.getActiveProducts()
        return ResponseEntity.ok(products)
    }

    /**
     * 제품 ID로 조회
     */
    @GetMapping("/{productId}")
    fun getProduct(@PathVariable productId: Long): ResponseEntity<ProductResponse> {
        val product = productService.getProductById(productId)
            ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(product)
    }

    /**
     * 제품 생성 (관리자)
     */
    @PostMapping
    fun createProduct(@RequestBody request: CreateProductRequest): ResponseEntity<ProductResponse> {
        val product = productService.createProduct(
            name = request.name,
            description = request.description,
            price = request.price,
            stock = request.stock
        )
        return ResponseEntity.status(HttpStatus.CREATED).body(product)
    }

    /**
     * 제품 재고 업데이트 (관리자)
     */
    @PatchMapping("/{productId}/stock")
    fun updateStock(
        @PathVariable productId: Long,
        @RequestBody request: UpdateStockRequest
    ): ResponseEntity<ProductResponse> {
        val product = productService.updateProductStock(productId, request.newStock)
            ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(product)
    }

    /**
     * 제품 비활성화 (관리자)
     */
    @DeleteMapping("/{productId}")
    fun deactivateProduct(@PathVariable productId: Long): ResponseEntity<Void> {
        val deactivated = productService.deactivateProduct(productId)
        return if (deactivated) {
            ResponseEntity.noContent().build()
        } else {
            ResponseEntity.notFound().build()
        }
    }
}
