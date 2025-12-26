package com.vibe.space

import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.modulith.core.ApplicationModules
import org.springframework.modulith.docs.Documenter
import org.springframework.test.context.ActiveProfiles

/**
 * Phase 3: 아키텍처 검증 테스트
 * Spring Modulith를 사용하여 모듈 간 의존성 규칙을 검증합니다.
 */
@SpringBootTest
@ActiveProfiles("test")
class ArchitectureTest {

    private val modules = ApplicationModules.of(VibeSpaceApplication::class.java)

    @Test
    fun `모듈 구조가 유효해야 한다`() {
        // 모든 모듈이 올바르게 구성되었는지 검증
        modules.verify()
    }

    @Test
    fun `각 모듈은 명확히 정의되어야 한다`() {
        // 모듈 목록 출력 및 검증
        println("\n========================================")
        println("APPLICATION MODULES")
        println("========================================\n")

        modules.forEach { module ->
            println("Module: ${module.name}")
            println("  Base Package: ${module.basePackage}")
            println("  Display Name: ${module.displayName}")
            println()
        }

        // 최소 5개 모듈 존재 확인
        assert(modules.stream().count() >= 5) {
            "Expected at least 5 modules, but found ${modules.stream().count()}"
        }
    }

    @Test
    fun `internal 패키지는 다른 모듈에서 접근할 수 없어야 한다`() {
        // Spring Modulith는 'internal' 패키지를 자동으로 모듈 내부로 간주
        // verify()가 통과하면 이 규칙이 지켜진 것
        modules.verify()

        println("\n========================================")
        println("INTERNAL PACKAGE VERIFICATION")
        println("========================================\n")
        println("✅ All 'internal' packages are properly encapsulated")
        println("✅ No cross-module access to internal components detected")
    }

    @Test
    fun `모듈 다이어그램을 생성할 수 있어야 한다`() {
        // 모듈 구조 문서화 (선택사항)
        Documenter(modules)
            .writeModulesAsPlantUml()
            .writeIndividualModulesAsPlantUml()

        println("\n========================================")
        println("DOCUMENTATION GENERATED")
        println("========================================\n")
        println("✅ Module diagrams generated in: build/modulith")
        println("   - modules.puml: Overall module structure")
        println("   - Individual module diagrams")
    }

    @Test
    fun `순환 의존성이 없어야 한다`() {
        // Spring Modulith verify()는 순환 의존성도 자동으로 검사
        try {
            modules.verify()

            println("\n========================================")
            println("CIRCULAR DEPENDENCY CHECK")
            println("========================================\n")
            println("✅ No circular dependencies detected")
        } catch (e: Exception) {
            println("\n========================================")
            println("MODULE VERIFICATION FAILED")
            println("========================================\n")
            println("Error: ${e.message}")
            println("\nFull exception:")
            e.printStackTrace()
            throw e
        }
    }
}
