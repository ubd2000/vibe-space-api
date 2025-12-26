package com.vibe.space

import org.junit.jupiter.api.Test
import org.springframework.modulith.core.ApplicationModules
import org.springframework.modulith.docs.Documenter
import org.springframework.modulith.test.ApplicationModuleTest

/**
 * Spring Modulith 모듈 구조 검증 테스트
 */
class ModularityTests {

    private val modules = ApplicationModules.of(VibeSpaceApplication::class.java)

    @Test
    fun `모듈 구조가 유효해야 한다`() {
        // 모듈 의존성 규칙 검증
        modules.verify()
    }

    @Test
    fun `모듈 문서를 생성한다`() {
        // C4 다이어그램 및 모듈 문서 자동 생성
        Documenter(modules)
            .writeDocumentation()
            .writeIndividualModulesAsPlantUml()
            .writeModulesAsPlantUml()
    }

    @Test
    fun `모듈 정보를 출력한다`() {
        modules.forEach { module ->
            println("Module: ${module.name}")
            println("  Base Package: ${module.basePackage}")
            println()
        }
    }
}

/**
 * Catalog 모듈 단위 테스트
 */
@ApplicationModuleTest
@org.springframework.test.context.ActiveProfiles("test")
class CatalogModuleTests {

    @Test
    fun `Catalog 모듈이 독립적으로 동작해야 한다`() {
        // 이 테스트는 catalog 모듈만 로드하여 실행됨
    }
}
