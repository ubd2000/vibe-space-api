package com.vibe.space.config

import io.swagger.v3.oas.models.Components
import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.info.Contact
import io.swagger.v3.oas.models.info.Info
import io.swagger.v3.oas.models.info.License
import io.swagger.v3.oas.models.security.SecurityRequirement
import io.swagger.v3.oas.models.security.SecurityScheme
import io.swagger.v3.oas.models.servers.Server
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class OpenApiConfig {

    @Bean
    fun openAPI(): OpenAPI {
        val securitySchemeName = "Bearer Authentication"

        return OpenAPI()
            .addSecurityItem(SecurityRequirement().addList(securitySchemeName))
            .components(
                Components()
                    .addSecuritySchemes(
                        securitySchemeName,
                        SecurityScheme()
                            .name(securitySchemeName)
                            .type(SecurityScheme.Type.HTTP)
                            .scheme("bearer")
                            .bearerFormat("JWT")
                            .description("JWT 인증 토큰을 입력하세요. 'Bearer ' 접두사는 자동으로 추가됩니다.")
                    )
            )
            .info(
                Info()
                    .title("Vibe Space API")
                    .description("""
                        # Vibe Space API Documentation

                        크리에이터 마켓플레이스 플랫폼을 위한 RESTful API입니다.

                        ## 주요 기능
                        - 👤 **사용자 관리**: 회원가입, 로그인, 프로필 관리
                        - 🎨 **크리에이터**: 크리에이터 등록, 인증, 통계 관리
                        - 🛍️ **상품 관리**: 상품 등록, 조회, 재고 관리
                        - 🛒 **장바구니**: 장바구니 추가, 수정, 삭제
                        - 📦 **주문 처리**: 주문 생성, 상태 관리, 결제 처리
                        - ⭐ **리뷰 시스템**: 상품 리뷰, 평점, 도움됨 표시
                        - 📝 **커뮤니티**: 게시글 작성, 조회수, 좋아요

                        ## 아키텍처
                        - **Spring Modulith**: 모듈화된 모놀리스 아키텍처
                        - **Event-Driven**: ApplicationModuleListener 기반 이벤트 처리
                        - **Transactional Outbox Pattern**: 신뢰성 있는 이벤트 발행

                        ## 모듈 구조
                        - `user`: 사용자 관리
                        - `creator`: 크리에이터 프로필
                        - `catalog`: 상품 카탈로그
                        - `order`: 주문 및 장바구니
                        - `community`: 리뷰 및 게시글

                        ## 인증
                        JWT 기반 Bearer 토큰 인증을 사용합니다.

                        ### 사용 방법
                        1. `/api/auth/register` 또는 `/api/auth/login`으로 토큰을 발급받습니다
                        2. 우측 상단의 🔓 Authorize 버튼을 클릭합니다
                        3. 발급받은 JWT 토큰을 입력합니다 (Bearer 접두사 제외)
                        4. Authorize 버튼을 클릭하여 인증을 완료합니다
                        5. 이제 보호된 API를 테스트할 수 있습니다
                    """.trimIndent())
                    .version("1.0.0")
                    .contact(
                        Contact()
                            .name("Vibe Space Team")
                            .email("contact@vibespace.com")
                            .url("https://vibespace.com")
                    )
                    .license(
                        License()
                            .name("MIT License")
                            .url("https://opensource.org/licenses/MIT")
                    )
            )
            .servers(
                listOf(
                    Server()
                        .url("http://localhost:8081")
                        .description("Local Development Server"),
                    Server()
                        .url("https://api.vibespace.com")
                        .description("Production Server (예정)")
                )
            )
    }
}
