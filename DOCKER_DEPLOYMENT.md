# Docker Deployment Guide - Vibe Space API

## 📋 목차
- [환경별 설정 개요](#환경별-설정-개요)
- [빠른 시작](#빠른-시작)
- [환경별 상세 가이드](#환경별-상세-가이드)
- [환경 변수 설정](#환경-변수-설정)
- [모니터링 및 로깅](#모니터링-및-로깅)
- [프로덕션 배포 체크리스트](#프로덕션-배포-체크리스트)

---

## 🎯 환경별 설정 개요

| 환경 | Profile | P6Spy Threshold | JVM Memory | DB Port | 용도 |
|------|---------|-----------------|------------|---------|------|
| **Local** | `local` | 0ms (모든 쿼리) | 512MB-1GB | 5432 | 로컬 개발 |
| **Dev** | `dev` | 0ms (모든 쿼리) | 512MB-1GB | 5433 | 개발 서버 |
| **Prod** | `prod` | 100ms (느린 쿼리) | 1GB-2GB | - | 프로덕션 |

---

## 🚀 빠른 시작

### 1. 환경 파일 설정
```bash
# .env 파일 생성
cp .env.example .env

# 환경에 맞게 .env 파일 수정
nano .env
```

### 2. Local 환경 실행
```bash
# 빌드 및 실행
docker-compose -f docker-compose.yml -f docker-compose.local.yml up -d

# 로그 확인
docker-compose logs -f app

# 중지
docker-compose -f docker-compose.yml -f docker-compose.local.yml down
```

### 3. 상태 확인
```bash
# Health check
curl http://localhost:8081/actuator/health

# API 문서
open http://localhost:8081/swagger-ui.html
```

---

## 📁 환경별 상세 가이드

### 🏠 Local Environment

**파일**: `docker-compose.local.yml`

**특징**:
- P6Spy로 모든 SQL 쿼리 로그 (executionThreshold=0)
- 디버그 포트 활성화 (5005)
- Hot reload 지원 (선택적)
- 로컬 PostgreSQL 사용

**실행**:
```bash
# .env 파일 설정
cat > .env << EOF
SPRING_PROFILE=local
DB_HOST=localhost
DB_NAME=vibespace
DB_USERNAME=admin
DB_PASSWORD=dosel2
JWT_SECRET=local-dev-secret
EOF

# 실행
docker-compose -f docker-compose.yml -f docker-compose.local.yml up -d

# 디버그 모드로 실행 (IntelliJ/VS Code 연결 가능)
# docker-compose.local.yml의 entrypoint 주석 해제 필요
```

**로그 확인**:
```bash
# 애플리케이션 로그
docker-compose logs -f app

# SQL 쿼리 로그 확인 (P6Spy)
docker-compose logs app | grep "p6spy"
```

---

### 🔧 Development Environment

**파일**: `docker-compose.dev.yml`

**특징**:
- 개발 서버용 설정
- P6Spy로 모든 SQL 쿼리 로그
- 별도 데이터베이스 볼륨 (postgres-dev-data)
- 메모리 제한: 1.5GB
- DB 포트: 5433 (로컬과 충돌 방지)

**실행**:
```bash
# .env 파일 설정
cat > .env << EOF
SPRING_PROFILE=dev
DB_HOST=postgres
DB_NAME=vibespace_dev
DB_USERNAME=dev_admin
DB_PASSWORD=secure_dev_password
JWT_SECRET=dev-jwt-secret-minimum-512-bits
EOF

# 실행
docker-compose -f docker-compose.yml -f docker-compose.dev.yml up -d

# 외부 DB 사용 시 (postgres 서비스 제외)
docker-compose -f docker-compose.yml -f docker-compose.dev.yml up -d app
```

**모니터링**:
```bash
# 리소스 사용량 확인
docker stats vibe-space-api-dev

# 메트릭 확인
curl http://localhost:8081/actuator/metrics
```

---

### 🚀 Production Environment

**파일**: `docker-compose.prod.yml`

**특징**:
- P6Spy로 느린 쿼리만 로그 (executionThreshold=100ms)
- 고성능 JVM 설정 (1GB-2GB)
- PostgreSQL 최적화 설정
- 리소스 제한 및 예약
- 재시작 정책 설정
- Health check 강화

**필수 환경 변수**:
```bash
# .env 파일 (프로덕션)
cat > .env << EOF
SPRING_PROFILE=prod

# Database (MUST CHANGE)
DB_HOST=prod-db-server.example.com
DB_PORT=5432
DB_NAME=vibespace_prod
DB_USERNAME=prod_admin
DB_PASSWORD=STRONG_PRODUCTION_PASSWORD

# JWT Secret (MUST BE STRONG - 512 bits minimum)
JWT_SECRET=PRODUCTION_JWT_SECRET_CHANGE_THIS_TO_RANDOM_512_BIT_STRING
EOF
```

**실행**:
```bash
# 1. 환경 변수 확인
cat .env

# 2. 빌드 및 실행
docker-compose -f docker-compose.yml -f docker-compose.prod.yml up -d

# 3. 로그 확인 (초기 시작 확인)
docker-compose logs -f app

# 4. Health check
curl http://localhost:8081/actuator/health
```

**프로덕션 모니터링**:
```bash
# 느린 쿼리 모니터링 (100ms 이상)
docker-compose logs app | grep "took.*ms.*statement" | grep -E "took [1-9][0-9]{2,}ms"

# 메트릭 확인
curl http://localhost:8081/actuator/metrics/jvm.memory.used
curl http://localhost:8081/actuator/metrics/hikaricp.connections.active

# Prometheus 메트릭
curl http://localhost:8081/actuator/prometheus
```

---

## 🔐 환경 변수 설정

### 필수 변수

| 변수 | Local | Dev | Prod | 설명 |
|------|-------|-----|------|------|
| `SPRING_PROFILE` | local | dev | prod | 활성 프로파일 |
| `DB_HOST` | localhost | postgres | **변경필수** | DB 호스트 |
| `DB_NAME` | vibespace | vibespace_dev | **변경필수** | DB 이름 |
| `DB_USERNAME` | admin | dev_admin | **변경필수** | DB 사용자 |
| `DB_PASSWORD` | dosel2 | secure_pass | **변경필수** | DB 비밀번호 |
| `JWT_SECRET` | dev-key | dev-key | **변경필수** | JWT 시크릿 (512bit) |

### 선택적 변수

```bash
# 서버 포트 (기본: 8081)
SERVER_PORT=8081

# 로깅 레벨
LOGGING_LEVEL_ROOT=INFO
LOGGING_LEVEL_VIBE_SPACE=DEBUG

# HikariCP 설정 (프로덕션 최적화)
HIKARI_MAXIMUM_POOL_SIZE=50
HIKARI_MINIMUM_IDLE=10
```

---

## 📊 모니터링 및 로깅

### Health Check
```bash
# Basic health
curl http://localhost:8081/actuator/health

# Detailed health (dev/local)
curl http://localhost:8081/actuator/health | jq

# Database health
curl http://localhost:8081/actuator/health/db
```

### SQL 쿼리 모니터링 (P6Spy)

**Local/Dev (모든 쿼리)**:
```bash
# 실시간 SQL 로그
docker-compose logs -f app | grep "p6spy"

# 특정 테이블 쿼리만
docker-compose logs app | grep "p6spy" | grep "users"
```

**Production (느린 쿼리만)**:
```bash
# 100ms 이상 쿼리 확인
docker-compose logs app | grep "took.*ms" | awk '$4 ~ /took/ && $5+0 >= 100'

# 가장 느린 쿼리 Top 10
docker-compose logs app | grep "took.*ms" | sort -t'|' -k2 -rn | head -10
```

### 로그 파일 위치
```
./logs/
├── application.log      # 애플리케이션 로그
├── sql.log             # SQL 쿼리 로그 (P6Spy)
└── error.log           # 에러 로그
```

### 메트릭 수집
```bash
# JVM 메모리
curl http://localhost:8081/actuator/metrics/jvm.memory.used

# HTTP 요청 통계
curl http://localhost:8081/actuator/metrics/http.server.requests

# 데이터베이스 커넥션 풀
curl http://localhost:8081/actuator/metrics/hikaricp.connections.active
curl http://localhost:8081/actuator/metrics/hikaricp.connections.idle
```

---

## ✅ 프로덕션 배포 체크리스트

### 보안
- [ ] `JWT_SECRET` 변경 (512 bits 이상의 랜덤 문자열)
- [ ] `DB_PASSWORD` 강력한 비밀번호로 변경
- [ ] `.env` 파일 버전 관리에서 제외 확인
- [ ] Database 포트 외부 노출 차단
- [ ] SSL/TLS 인증서 설정
- [ ] 방화벽 규칙 설정

### 성능
- [ ] JVM 메모리 설정 확인 (1GB-2GB)
- [ ] HikariCP 커넥션 풀 크기 조정
- [ ] PostgreSQL 설정 최적화
- [ ] P6Spy executionThreshold 확인 (100ms)
- [ ] 리소스 제한 설정 확인

### 모니터링
- [ ] Health check 엔드포인트 확인
- [ ] 로그 수집 설정 (ELK, CloudWatch 등)
- [ ] 메트릭 수집 설정 (Prometheus + Grafana)
- [ ] 알림 설정 (health check 실패 시)
- [ ] 백업 전략 수립

### 데이터베이스
- [ ] 데이터베이스 백업 설정
- [ ] WAL 아카이빙 설정 (선택)
- [ ] 복제 설정 (HA 구성 시)
- [ ] 인덱스 최적화 확인
- [ ] Flyway 마이그레이션 검증

### 인프라
- [ ] Reverse proxy 설정 (nginx/traefik)
- [ ] 로드 밸런서 설정 (필요 시)
- [ ] Auto-scaling 정책 설정
- [ ] 재시작 정책 확인
- [ ] 볼륨 백업 전략

---

## 🛠️ 유용한 명령어

### 빌드 및 실행
```bash
# 이미지 다시 빌드
docker-compose -f docker-compose.yml -f docker-compose.prod.yml build --no-cache

# 백그라운드 실행
docker-compose -f docker-compose.yml -f docker-compose.prod.yml up -d

# 특정 서비스만 재시작
docker-compose -f docker-compose.yml -f docker-compose.prod.yml restart app
```

### 디버깅
```bash
# 컨테이너 접속
docker exec -it vibe-space-api-prod sh

# 실시간 로그
docker-compose logs -f --tail=100 app

# 특정 시간대 로그
docker-compose logs --since="2024-01-01T00:00:00" app
```

### 정리
```bash
# 중지 및 제거
docker-compose -f docker-compose.yml -f docker-compose.prod.yml down

# 볼륨까지 제거 (데이터 삭제 주의!)
docker-compose -f docker-compose.yml -f docker-compose.prod.yml down -v

# 이미지까지 제거
docker-compose -f docker-compose.yml -f docker-compose.prod.yml down --rmi all
```

---

## 📞 문제 해결

### 컨테이너가 시작되지 않음
```bash
# 로그 확인
docker-compose logs app

# 환경 변수 확인
docker-compose config

# Health check 상태
docker inspect vibe-space-api-prod | grep Health -A 20
```

### 데이터베이스 연결 실패
```bash
# PostgreSQL 상태 확인
docker-compose ps postgres

# 네트워크 확인
docker network inspect vibe-space-network

# DB 연결 테스트
docker exec -it vibe-space-postgres psql -U admin -d vibespace
```

### 메모리 부족
```bash
# 현재 리소스 사용량
docker stats vibe-space-api-prod

# JVM 힙 덤프 생성 (OOM 발생 시)
docker exec vibe-space-api-prod ls -lh /app/logs/*.hprof
```

---

## 📚 추가 자료

- [Spring Boot Docker Guide](https://spring.io/guides/gs/spring-boot-docker/)
- [PostgreSQL Performance Tuning](https://wiki.postgresql.org/wiki/Performance_Optimization)
- [HikariCP Configuration](https://github.com/brettwooldridge/HikariCP#configuration-knobs-baby)
- [P6Spy Documentation](http://p6spy.github.io/p6spy/)

---

**Generated with**: Vibe Space API Docker Configuration
**Last Updated**: 2025-12-29
