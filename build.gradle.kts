import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    id("org.springframework.boot") version "3.3.6"
    id("io.spring.dependency-management") version "1.1.7"
    kotlin("jvm") version "1.9.25"
    kotlin("plugin.spring") version "1.9.25"
    kotlin("plugin.jpa") version "1.9.25"
}

group = "com.vibe.space"
version = "0.0.1-SNAPSHOT"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

repositories {
    mavenCentral()
}

extra["springModulithVersion"] = "1.3.0"

dependencies {
    // Spring Boot Starters
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-validation")

    // Spring Modulith - Core
    implementation("org.springframework.modulith:spring-modulith-starter-core")

    // Spring Modulith - Observability & Actuator
    implementation("org.springframework.modulith:spring-modulith-starter-insight")
    implementation("org.springframework.modulith:spring-modulith-actuator")
    implementation("org.springframework.boot:spring-boot-starter-actuator")

    // Spring Modulith - Events
    implementation("org.springframework.modulith:spring-modulith-events-api")
    runtimeOnly("org.springframework.modulith:spring-modulith-events-jpa")
    runtimeOnly("org.springframework.modulith:spring-modulith-events-jackson")

    // Observability - Micrometer & Tracing
    implementation("io.micrometer:micrometer-tracing-bridge-otel")
    implementation("io.micrometer:micrometer-registry-prometheus")

    // Database
    runtimeOnly("org.postgresql:postgresql")
    testRuntimeOnly("com.h2database:h2")

    // P6Spy - SQL 로깅 (파라미터 값 포함)
    implementation("com.github.gavlyukovskiy:p6spy-spring-boot-starter:1.9.0")

    // Flyway for database migrations
    implementation("org.flywaydb:flyway-core")
    runtimeOnly("org.flywaydb:flyway-database-postgresql")

    // Kotlin Support
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin")
    implementation("org.jetbrains.kotlin:kotlin-reflect")

    // Security - Spring Security & JWT
    implementation("org.springframework.boot:spring-boot-starter-security")
    implementation("io.jsonwebtoken:jjwt-api:0.12.3")
    runtimeOnly("io.jsonwebtoken:jjwt-impl:0.12.3")
    runtimeOnly("io.jsonwebtoken:jjwt-jackson:0.12.3")

    // OpenAPI/Swagger Documentation
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:2.3.0")

    // Test Dependencies
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.springframework.modulith:spring-modulith-starter-test")
    testImplementation("org.springframework.security:spring-security-test")
    testImplementation("org.jetbrains.kotlin:kotlin-test-junit5")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    // JavaFaker - 더미 데이터 생성
    testImplementation("net.datafaker:datafaker:2.1.0")
}

dependencyManagement {
    imports {
        mavenBom("org.springframework.modulith:spring-modulith-bom:${property("springModulithVersion")}")
    }
}

tasks.withType<KotlinCompile> {
    kotlinOptions {
        freeCompilerArgs += listOf(
            "-Xjsr305=strict",           // Strict null-safety
            "-Xjvm-default=all"           // Java 8+ default methods
        )
        jvmTarget = "21"
    }
}

tasks.withType<Test> {
    useJUnitPlatform()
}

tasks.named<org.springframework.boot.gradle.tasks.bundling.BootJar>("bootJar") {
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
}

// Spring Modulith Documentation Generation (optional)
tasks.register("documentModules") {
    group = "documentation"
    description = "Generate Spring Modulith documentation"

    doLast {
        println("Run tests to generate module documentation in build/spring-modulith-docs/")
    }
}
