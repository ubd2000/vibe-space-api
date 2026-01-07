# ============================================
# Vibe Space API - Multi-Environment Dockerfile
# Supports: local, dev, prod profiles
# ============================================

# Stage 1: Build
FROM gradle:8.5-jdk21 AS builder

WORKDIR /app

# Copy Gradle wrapper and build files
COPY gradlew .
COPY gradle gradle
COPY build.gradle.kts .
COPY settings.gradle.kts .
COPY gradle.properties .

# Download dependencies (cached layer)
RUN gradle dependencies --no-daemon || true

# Copy source code
COPY src src

# Build application (skip tests for faster builds)
RUN gradle bootJar --no-daemon -x test

# ============================================
# Stage 2: Runtime
# ============================================
FROM eclipse-temurin:21-jre-jammy

WORKDIR /app

# Install curl for healthcheck
RUN apt-get update && \
    apt-get install -y curl && \
    rm -rf /var/lib/apt/lists/*

# Create non-root user for security
RUN groupadd -r spring && useradd -r -g spring spring

# Copy jar from builder stage
COPY --from=builder /app/build/libs/*.jar app.jar

# Change ownership
RUN chown -R spring:spring /app

# Switch to non-root user
USER spring

# ============================================
# Environment Configuration
# ============================================

# Build argument for environment (default: local)
ARG SPRING_PROFILE=local
ENV SPRING_PROFILES_ACTIVE=${SPRING_PROFILE}

# Database Configuration
ENV DB_HOST=localhost
ENV DB_PORT=5432
ENV DB_NAME=vibespace
ENV DB_USERNAME=admin
ENV DB_PASSWORD=dosel2

# JWT Configuration (MUST be overridden in production!)
ENV JWT_SECRET=vibe-space-secret-key-change-this-in-production-minimum-512-bits-required-for-hs512-algorithm

# JVM Configuration (environment-specific)
# local/dev: 512MB-1GB, prod: 1GB-2GB
ENV JAVA_OPTS_COMMON="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0 -XX:+UseG1GC"
ENV JAVA_OPTS_LOCAL="-Xms512m -Xmx1g ${JAVA_OPTS_COMMON}"
ENV JAVA_OPTS_DEV="-Xms512m -Xmx1g ${JAVA_OPTS_COMMON}"
ENV JAVA_OPTS_PROD="-Xms1g -Xmx2g ${JAVA_OPTS_COMMON} -XX:+HeapDumpOnOutOfMemoryError -XX:HeapDumpPath=/app/logs"

# Application port
EXPOSE 8081

# ============================================
# Health Check
# ============================================
HEALTHCHECK --interval=30s --timeout=3s --start-period=60s --retries=3 \
  CMD curl -f http://localhost:8081/actuator/health || exit 1

# ============================================
# Entrypoint Script
# ============================================
# Select JVM options based on active profile
ENTRYPOINT if [ "$SPRING_PROFILES_ACTIVE" = "prod" ]; then \
             exec java $JAVA_OPTS_PROD -jar app.jar; \
           elif [ "$SPRING_PROFILES_ACTIVE" = "dev" ]; then \
             exec java $JAVA_OPTS_DEV -jar app.jar; \
           else \
             exec java $JAVA_OPTS_LOCAL -jar app.jar; \
           fi

# ============================================
# Build Commands for Different Environments:
# ============================================
# Local:
#   docker build --build-arg SPRING_PROFILE=local -t vibe-space-api:local .
#   docker run -p 8081:8081 --name vibe-space-local vibe-space-api:local
#
# Dev:
#   docker build --build-arg SPRING_PROFILE=dev -t vibe-space-api:dev .
#   docker run -p 8081:8081 \
#     -e DB_HOST=dev-db-host \
#     -e DB_USERNAME=dev_user \
#     -e DB_PASSWORD=dev_password \
#     --name vibe-space-dev vibe-space-api:dev
#
# Production:
#   docker build --build-arg SPRING_PROFILE=prod -t vibe-space-api:prod .
#   docker run -p 8081:8081 \
#     -e DB_HOST=prod-db-host \
#     -e DB_PORT=5432 \
#     -e DB_NAME=vibespace \
#     -e DB_USERNAME=prod_user \
#     -e DB_PASSWORD=secure_password \
#     -e JWT_SECRET=your-production-jwt-secret-minimum-512-bits \
#     --name vibe-space-prod vibe-space-api:prod
# ============================================
