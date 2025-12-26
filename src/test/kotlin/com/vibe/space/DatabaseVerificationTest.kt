package com.vibe.space

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Disabled
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.context.ActiveProfiles

/**
 * 데이터베이스 검증 테스트
 *
 * Note: 이 테스트는 실제 PostgreSQL 데이터베이스가 필요합니다.
 * 로컬 개발 환경에서만 실행하려면 @Disabled 제거하고 프로파일을 'local'로 변경하세요.
 */
@SpringBootTest
@ActiveProfiles("test")
@Disabled("Requires PostgreSQL - Enable manually for local verification")
class DatabaseVerificationTest {

    @Autowired
    private lateinit var jdbcTemplate: JdbcTemplate

    @Test
    fun `데이터베이스 테이블 목록 확인`() {
        println("\n========================================")
        println("DATABASE TABLE VERIFICATION")
        println("========================================\n")

        // PostgreSQL에서 모든 테이블 조회
        val tables = jdbcTemplate.queryForList(
            """
            SELECT table_name
            FROM information_schema.tables
            WHERE table_schema = 'public'
            ORDER BY table_name
            """,
            String::class.java
        )

        println("총 ${tables.size}개의 테이블이 생성되었습니다:\n")
        tables.forEach { tableName ->
            println("  ✓ $tableName")
        }

        println("\n========================================")
        println("TABLE DETAILS")
        println("========================================\n")

        // 각 테이블의 레코드 수 확인
        tables.forEach { tableName ->
            try {
                val count = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM $tableName",
                    Long::class.java
                ) ?: 0
                println("  $tableName: $count rows")
            } catch (e: Exception) {
                println("  $tableName: Error - ${e.message}")
            }
        }

        println("\n========================================")
        println("FLYWAY MIGRATION HISTORY")
        println("========================================\n")

        // Flyway 마이그레이션 이력 확인
        try {
            val migrations = jdbcTemplate.queryForList(
                """
                SELECT version, description, installed_on, success
                FROM flyway_schema_history
                ORDER BY installed_rank
                """
            )

            migrations.forEach { migration ->
                val version = migration["version"]
                val description = migration["description"]
                val installedOn = migration["installed_on"]
                val success = migration["success"]
                println("  Version $version: $description")
                println("    Installed: $installedOn")
                println("    Success: $success\n")
            }
        } catch (e: Exception) {
            println("  Flyway history table not found or error: ${e.message}")
        }

        println("========================================\n")

        // 기본 검증
        assertThat(tables).isNotEmpty
        assertThat(tables).contains(
            "users",
            "creators",
            "categories",
            "products",
            "orders",
            "order_items",
            "cart_items",
            "reviews",
            "posts",
            "comments"
        )
    }

    @Test
    fun `주요 테이블 구조 확인`() {
        println("\n========================================")
        println("TABLE STRUCTURE VERIFICATION")
        println("========================================\n")

        val tablesToCheck = listOf("users", "products", "orders")

        tablesToCheck.forEach { tableName ->
            println("Table: $tableName")
            println("----------------------------------------")

            val columns = jdbcTemplate.queryForList(
                """
                SELECT column_name, data_type, is_nullable, column_default
                FROM information_schema.columns
                WHERE table_schema = 'public' AND table_name = ?
                ORDER BY ordinal_position
                """,
                tableName
            )

            columns.forEach { column ->
                val name = column["column_name"]
                val type = column["data_type"]
                val nullable = column["is_nullable"]
                val default = column["column_default"] ?: "none"
                println("  $name ($type) - Nullable: $nullable, Default: $default")
            }
            println()
        }

        println("========================================\n")
    }
}
