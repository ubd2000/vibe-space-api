package com.vibe.space.catalog.web

import com.vibe.space.catalog.api.ProductService
import com.vibe.space.catalog.api.dto.CreateProductRequest
import com.vibe.space.catalog.api.dto.ProductResponse
import com.vibe.space.catalog.api.dto.UpdateStockRequest
import com.vibe.space.shared.storage.FileStorageService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import io.swagger.v3.oas.annotations.responses.ApiResponse
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile

@Tag(name = "Product", description = "상품 카탈로그 API")
@RestController
@RequestMapping("/api/products")
class ProductController(
    private val productService: ProductService,
    private val fileStorageService: FileStorageService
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
     * 크리에이터별 상품 조회
     */
    @GetMapping("/creator/{creatorId}")
    fun getProductsByCreator(@PathVariable creatorId: Long): ResponseEntity<List<ProductResponse>> {
        // Service needs to expose this.
        // Assuming productService.getProductsByCreator(creatorId) exists or I need to add it.
        // Let's check ProductService interface.
        // If not, I will add it to Service first.
        // For now, I'll assume I'll add it to Service in the next step.
        val products = productService.getProductsByCreator(creatorId)
        return ResponseEntity.ok(products)
    }

    /**
     * 제품 검색
     */
    @GetMapping("/search")
    @Operation(summary = "상품 검색", description = "검색어, 카테고리, 가격 범위로 상품을 검색합니다")
    fun searchProducts(
        @RequestParam(required = false) q: String?,
        @RequestParam(required = false) category: String?,
        @RequestParam(required = false) minPrice: java.math.BigDecimal?,
        @RequestParam(required = false) maxPrice: java.math.BigDecimal?
    ): ResponseEntity<List<ProductResponse>> {
        val products = productService.searchProducts(q, category, minPrice, maxPrice)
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

    /**
     * 제품 이미지 업로드
     */
    @Operation(summary = "상품 이미지 업로드", description = "상품에 이미지를 업로드합니다 (최대 10개)")
    @ApiResponse(responseCode = "200", description = "업로드 성공")
    @ApiResponse(responseCode = "404", description = "상품을 찾을 수 없음")
    @PostMapping("/{productId}/images", consumes = [MediaType.MULTIPART_FORM_DATA_VALUE])
    fun uploadProductImages(
        @PathVariable productId: Long,
        @RequestParam("files") files: List<MultipartFile>
    ): ResponseEntity<ProductResponse> {
        // 파일 개수 제한
        if (files.size > 10) {
            return ResponseEntity.badRequest().build()
        }

        // 파일 저장
        val imageUrls = fileStorageService.storeFiles(files, "products")

        // DB에 이미지 URL 저장
        val product = productService.addProductImages(productId, imageUrls)
            ?: return ResponseEntity.notFound().build()

        return ResponseEntity.ok(product)
    }

    /**
     * 제품 이미지 삭제
     */
    @Operation(summary = "상품 이미지 삭제", description = "상품에서 특정 이미지를 삭제합니다")
    @ApiResponse(responseCode = "200", description = "삭제 성공")
    @ApiResponse(responseCode = "404", description = "상품을 찾을 수 없음")
    @DeleteMapping("/{productId}/images")
    fun deleteProductImage(
        @PathVariable productId: Long,
        @RequestParam imageUrl: String
    ): ResponseEntity<ProductResponse> {
        // 로컬 파일 삭제
        fileStorageService.deleteFileByUrl(imageUrl)

        // DB에서 이미지 URL 삭제
        val product = productService.removeProductImage(productId, imageUrl)
            ?: return ResponseEntity.notFound().build()

        return ResponseEntity.ok(product)
    }
}
