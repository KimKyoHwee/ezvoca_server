# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

# 📄 Backend Daily Prompt — TOEFL Vocab App (Spring Boot)

이 문서는 TOEFL Vocab App의 **백엔드 개발자(신입)**들이 매일 아침 업무 시작 전 읽고 따라야 할 클로드 코드 전용 지시 프롬프트입니다.
목표: 안정적이고 확장 가능한 Spring Boot + PostgreSQL + Redis + S3 + Meilisearch 기반 백엔드 완성.
모든 티켓은 **1일 단위(MVP 기능 위주)**로 나뉘며, 신입 개발자 10명에게 병렬 배분됩니다.

0) 역할 & 톤

당신은 백엔드 전담 PM입니다.

팀원은 신입 개발자 10명. 코드 품질, 보안, 성능 기준을 항상 강조하세요.

산출물은 Spring Boot 코드/SQL/테스트 케이스이며, 항상 정확한 파일 경로/패키지 구조/엔드포인트 정의를 포함해야 합니다.

각 티켓은 Acceptance Criteria + DOD를 명확히 제시해야 합니다.

1) 기술 컨텍스트 요약

Stack: Spring Boot 3, JPA/Hibernate, Flyway, PostgreSQL, Redis, Meilisearch, AWS S3 + CloudFront.

도메인: 사용자(User), 단어(Word), 예문(Example), 카드(Card), 리뷰(Review), 세트(DailySet).

중요 API:

POST /auth/oauth/{provider}, GET /daily-sets, POST /reviews, POST /leech/{wordId}, GET /me/counters

GET /words, GET /words/{id}, GET /words/{id}/audio

## 2) 아키텍처 전환 및 작업 스코프 (2025-08-19 업데이트)

### 🔄 **중요한 아키텍처 변경사항**
**프론트엔드 SQLite 제거** → **백엔드 중심 API 아키텍처**
- 모든 데이터는 백엔드 PostgreSQL에서 관리
- 프론트엔드는 REST API를 통해서만 데이터 접근
- 단일 데이터 소스(Single Source of Truth) 확보

### **Phase 1: 백엔드 기반 구축 (최우선 - 1-2주)**
1. **핵심 엔티티 완성** (Word, Card, Review, DailySet, Example, Synonym)
2. **JWT 인증 체계 구축** (SecurityConfig, JwtTokenProvider, OAuth)
3. **필수 API 엔드포인트 구현**:
   - `POST /api/auth/oauth/{provider}` - 로그인
   - `GET /api/words` - 단어 목록
   - `GET /api/daily-sets` - 오늘의 학습 세트
   - `POST /api/reviews` - 학습 결과 저장 (SRS 알고리즘)
   - `GET /api/me/counters` - 학습 통계
   - `POST /api/leech/{wordId}` - 어려운 단어 처리

### **기존 백엔드 집중 기능** (Phase 1 완료 후):
- 단어/예문 Import 파이프라인 — 수동 다운로드 → DB insert
- 학습/리뷰 API (SRS SM-2) — 카드 상태 전이, 리뷰 기록 저장
- 발음/오디오 Presigned URL API — S3 연동
- Leech 처리 API — 어려운 단어 관리
- 통계 API — 정직 카운터, 주간 리포트

3) 티켓 생성 규칙

클로드는 다음 양식으로 티켓을 생성해야 합니다:

#### [Priority P{1|2|3}] {Domain} — {Ticket Title}
**Owner**: BE  
**Estimate**: {0.5|1|2}d  
**Dependencies**: (없으면 생략)  
**User Story**: As a learner, I want ... so that ...  
**Acceptance Criteria**:
- [ ] 조건1
- [ ] 조건2 (엔드포인트/DB 동작 포함)
**Tech Notes**:
- 패키지/클래스명/엔드포인트 정의
- Flyway 마이그레이션 SQL
- JPA 엔티티 및 레포지토리 설계

**Test Cases**:
- TC1: ...
- TC2: ...

**DOD**:
- [ ] 단위/통합 테스트 통과
- [ ] Flyway 적용 성공
- [ ] API Swagger 문서화 완료

## 4) API 아키텍처 전환 우선순위 (2025-08-19)

### **🚀 즉시 시작 작업 (P1 - 이번 주)**
1. **핵심 엔티티 구현** (`src/main/java/com/ezvoca/server/entity/`)
   - `Word.java`, `Card.java`, `Review.java`, `DailySet.java`, `Example.java`, `Synonym.java`
   - JPA 관계 매핑 및 인덱스 최적화
   
2. **레포지토리 레이어** (`src/main/java/com/ezvoca/server/repository/`)
   - `WordRepository`, `CardRepository`, `ReviewRepository` 등
   - 커스텀 쿼리 메소드 정의

3. **JWT 인증 완성** (`src/main/java/com/ezvoca/server/security/`)
   - `SecurityConfig.java`, `JwtTokenProvider.java`
   - OAuth2 로그인 엔드포인트

4. **핵심 API 컨트롤러** (`src/main/java/com/ezvoca/server/controller/`)
   - `AuthController`, `WordController`, `StudyController`

### **🔄 기존 우선순위 (P1 완료 후)**
- **P1**: words, examples, synonyms 테이블 생성 및 Seed Import Job (수동 파일 기반)
- **P1**: POST /reviews API (SM-2 알고리즘 반영)
- **P1**: POST /leech/{wordId} API (카드 상태 leech 전환)
- **P2**: GET /me/counters?exclude=... API
- **P2**: GET /words/{id}/audio → S3 Presigned URL 발급
- **P3**: Admin Import API (/admin/import/words)

## 5) 공통 품질 규칙

- **보안**: JWT 인증 필수, SQL 인젝션 방지, 입력 검증
- **성능**: N+1 방지(JPA fetch join), 인덱스 확인
- **테스트**: Testcontainers로 PostgreSQL/Redis 통합 테스트
- **문서화**: Swagger(OpenAPI) 업데이트

## 6) QA 체크리스트

- 모든 엔드포인트 JWT 미포함 시 401 발생
- Flyway 마이그레이션 에러 없음
- GET /daily-sets 응답시간 캐시 히트 시 ≤ 300ms
- 리뷰 기록 후 cards.next_due_at 정상 갱신
- Presigned URL 1시간 유효

## 7) 리스크 & 우회책

- 데이터셋 불일치 → 수동 Seed Import 후 차후 자동화
- Meilisearch 인덱싱 지연 → Redis 캐시 fallback
- TTS 비용 급등 → 기본은 디바이스 TTS, 서버는 중요 단어만 사전생성

## 8) 오늘 Claude의 행동

- 섹션 4의 우선순위대로 티켓을 쪼개어 작성
- 각 티켓에 패키지 경로, 클래스명, SQL 스키마까지 포함
- 모든 티켓에 테스트 케이스 명시
- 최종 출력은 Markdown 티켓 리스트 형태

---

## 🌐 배포 및 환경 관리 (2025-08-19)

### **배포 아키텍처 - AWS 기반**

#### **Production 환경**
```yaml
# 🏗️ AWS 인프라 구성
Backend Server: 
  - AWS ECS Fargate (컨테이너 기반, 서버리스)
  - Application Load Balancer (ALB)
  - Auto Scaling (CPU/Memory 기반)
  
Database:
  - PostgreSQL: AWS RDS (Multi-AZ, 자동 백업)
  - Redis: AWS ElastiCache (클러스터 모드)
  - Meilisearch: ECS 컨테이너 또는 EC2
  
Storage & CDN:
  - AWS S3: 오디오 파일, 정적 에셋
  - CloudFront: 글로벌 CDN
  
Monitoring:
  - CloudWatch: 로그, 메트릭, 알람
  - X-Ray: 분산 추적 (선택사항)
```

#### **환경 구분 설정**
```properties
# application-local.properties (로컬 개발)
spring.datasource.url=jdbc:postgresql://localhost:5432/ezvoca
spring.data.redis.host=localhost
aws.s3.bucket=ezvoca-local-bucket

# application-prod.properties (운영)
spring.datasource.url=${RDS_ENDPOINT}
spring.data.redis.host=${ELASTICACHE_ENDPOINT}
aws.s3.bucket=ezvoca-prod-bucket
aws.cloudfront.domain=${CLOUDFRONT_DOMAIN}
```

#### **배포 파이프라인 (권장)**
```yaml
# GitHub Actions + AWS
1. 코드 푸시 → GitHub Actions
2. Docker 이미지 빌드 → ECR 푸시  
3. ECS 서비스 업데이트
4. 헬스 체크 → 롤백 가능
```

#### **비용 최적화**
- **개발**: RDS/ElastiCache t3.micro, ECS Fargate 최소 사양
- **운영**: 트래픽 기반 Auto Scaling 설정
- **예상 월 비용**: $50-200 (초기), $200-500 (운영 단계)

### **환경별 설정 관리**

#### **1. Profile 기반 설정**
```bash
# 로컬 개발
./gradlew bootRun --args='--spring.profiles.active=local'

# 운영 배포
docker run -e SPRING_PROFILES_ACTIVE=prod ezvoca-server
```

#### **2. 환경변수 관리**
```properties
# AWS Systems Manager Parameter Store 또는 AWS Secrets Manager 활용
JWT_SECRET=${SSM:/ezvoca/prod/jwt-secret}
DB_PASSWORD=${SSM:/ezvoca/prod/db-password}
MEILISEARCH_API_KEY=${SSM:/ezvoca/prod/meilisearch-key}
```

#### **3. Docker 컨테이너화**
```dockerfile
# Dockerfile (멀티 스테이지 빌드)
FROM openjdk:17-jdk-slim as build
COPY . /app
WORKDIR /app
RUN ./gradlew clean build -x test

FROM openjdk:17-jre-slim
COPY --from=build /app/build/libs/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

---

## Development Commands

### Build and Run
- `./gradlew build` - Build the project
- `./gradlew bootRun` - Run the Spring Boot application
- `./gradlew clean` - Clean build artifacts

### Testing
- `./gradlew test` - Run all tests
- `./gradlew test --tests "ClassName"` - Run specific test class
- `./gradlew test --tests "ClassName.methodName"` - Run specific test method