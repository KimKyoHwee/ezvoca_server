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

### **✅ Phase 1: 백엔드 기반 구축 완료 (2025-08-21)**
1. **핵심 엔티티 완성** ✅ (Word, Card, Review, DailySet, Example, Synonym)
2. **JWT 인증 체계 구축** ✅ (SecurityConfig, JwtTokenProvider, OAuth)
3. **필수 API 엔드포인트 구현** ✅:
   - `POST /api/auth/oauth/{provider}` - 로그인 ✅
   - `GET /api/words` - 단어 목록 ✅
   - `GET /api/daily-sets` - 오늘의 학습 세트 ✅
   - `POST /api/reviews` - 학습 결과 저장 (SRS 알고리즘) ✅
   - `GET /api/me/counters` - 학습 통계 ✅
   - `POST /api/leech/{wordId}` - 어려운 단어 처리 ✅

**🚀 커밋**: `347facb - feat: implement Phase 1 backend foundation`  
**⏱️ 완료일**: 2025-08-21 22:40 KST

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

## 🤝 프론트엔드 팀 진행 상황 공유 (2025-08-20 업데이트)

### **✅ 프론트엔드 완료 상태**
**Flutter 앱의 API 아키텍처 전환이 100% 완료됨** - 백엔드 API 연동 대기 중

#### **완료된 작업들**
1. **SQLite 로컬 DB 완전 제거** ✅
   - `lib/database/` 폴더 전체 삭제 완료
   - sqflite, path 의존성 제거 완료
   - 모든 SQLite 관련 코드 정리 완료

2. **HTTP 클라이언트 인프라 구축** ✅
   - Dio ^5.3.2 + flutter_secure_storage ^9.0.0 설치 완료
   - JWT 토큰 관리 시스템 구축 완료
   - API 인터셉터 및 에러 핸들링 완료

3. **API 서비스 레이어 구현** ✅
   ```dart
   lib/config/api_config.dart      # API 엔드포인트 설정
   lib/services/api_client.dart    # HTTP 클라이언트
   lib/services/word_service.dart  # 단어 API 서비스  
   lib/services/study_service.dart # 학습 API 서비스
   ```

4. **상태 관리 API 기반 전환** ✅
   ```dart
   lib/providers/api_provider.dart
   ├── apiClientProvider          # API 클라이언트 싱글톤
   ├── authStateProvider         # 인증 상태 관리 (현재 false)
   ├── learningCountersProvider  # GET /api/me/counters 대응
   ├── dailyStudyCardsProvider   # GET /api/daily-sets 대응
   └── ApiMutations             # POST /api/reviews, POST /api/leech 대응
   ```

5. **UI 레이어 API 연동 준비** ✅
   - 인증 상태별 조건부 렌더링 구현
   - "백엔드 API 연동 대기 중" 화면 표시
   - 네트워크 상태 표시기 추가

6. **테스트 코드 API 기반 업데이트** ✅
   - 모든 테스트를 API 프로바이더 모킹으로 전환
   - 테스트 통과 확인 완료

### **✅ 백엔드 API 서버 구현 완료 및 사용 가능**

#### **🔗 서버 정보**
- **Base URL**: `http://localhost:8080` (로컬 개발)
- **상태**: ✅ 실행 가능 (`./gradlew bootRun`)
- **Swagger UI**: `http://localhost:8080/swagger-ui.html`
- **Health Check**: `http://localhost:8080/api/health`

#### **🛡️ 인증 방식**
- **JWT Bearer Token** 필요 (Authorization: Bearer {token})
- **제외 경로**: `/api/auth/**`, `/api/health`

#### **📡 구현된 API 엔드포인트**

##### **1. 인증 (Authentication)**
```bash
# OAuth 로그인
POST /api/auth/oauth/{provider}
# provider: google, apple, kakao
Content-Type: application/json
Body: {
  "email": "user@example.com",
  "name": "User Name", 
  "id": "oauth_provider_id",
  "picture": "profile_image_url"
}
Response: {
  "token": "jwt_token",
  "user": { "id": 1, "email": "...", "name": "..." }
}

# 현재 사용자 정보
GET /api/auth/me
Authorization: Bearer {jwt_token}
Response: { "user": { "id": 1, "email": "...", "name": "..." } }

# 토큰 갱신
POST /api/auth/refresh
Authorization: Bearer {jwt_token}
Response: { "token": "new_jwt_token" }
```

##### **2. 단어 (Words)**
```bash
# 단어 목록 조회
GET /api/words?page=0&size=20&difficultyLevel=1&keyword=search
Authorization: Bearer {jwt_token}
Response: {
  "words": [{ "id": 1, "word": "example", "definition": "...", ... }],
  "page": 0, "size": 20, "total": 1000
}

# 단어 상세 조회
GET /api/words/{id}
Authorization: Bearer {jwt_token}  
Response: {
  "id": 1, "word": "example", "definition": "...",
  "examples": [{ "sentence": "...", "translation": "..." }],
  "synonyms": [{ "synonym": "sample" }]
}

# 단어 오디오 URL
GET /api/words/{id}/audio
Authorization: Bearer {jwt_token}
Response: {
  "audioUrl": "presigned_s3_url", 
  "word": "example", 
  "expiresIn": 3600
}
```

##### **3. 학습 (Study)**
```bash
# 오늘의 학습 세트
GET /api/daily-sets
Authorization: Bearer {jwt_token}
Response: {
  "dailySet": {
    "id": 1, "name": "Daily Set 2025-08-21", 
    "words": [{ "id": 1, "word": "example", "cardStatus": "NEW", "isDue": true }]
  }
}

# 학습 결과 제출
POST /api/reviews
Authorization: Bearer {jwt_token}
Content-Type: application/json
Body: {
  "wordId": 1,
  "rating": 3,  // 1=again, 2=hard, 3=good, 4=easy
  "responseTimeMs": 2500
}
Response: {
  "success": true,
  "card": { "id": 1, "status": "LEARNING", "nextDueAt": "2025-08-22T10:00:00" },
  "review": { "id": 1, "rating": 3, "reviewedAt": "2025-08-21T22:00:00" }
}

# 어려운 단어 마킹
POST /api/leech/{wordId}  
Authorization: Bearer {jwt_token}
Response: {
  "success": true,
  "card": { "id": 1, "status": "LEECH", "wordId": 1 },
  "message": "Card marked as leech"
}
```

##### **4. 통계 (Statistics)**
```bash
# 학습 통계 조회
GET /api/me/counters?exclude=reviewsToday,averageRating
Authorization: Bearer {jwt_token}
Response: {
  "counters": {
    "totalCards": 150,
    "newCards": 20,
    "learningCards": 45, 
    "reviewCards": 80,
    "leechCards": 5,
    "dueCards": 25,
    "correctReviews": 1200,
    "incorrectReviews": 300
  }
}
```

### **🔄 프론트엔드 연동 가이드**

#### **1. 개발 환경 설정**
```dart
// lib/config/api_config.dart
class ApiConfig {
  static const String baseUrl = 'http://localhost:8080';
  static const String apiPrefix = '/api';
}
```

#### **2. 인증 토큰 관리**
```dart
// JWT 토큰을 모든 API 요청 헤더에 포함
final token = await SecureStorage.getToken();
final headers = {
  'Authorization': 'Bearer $token',
  'Content-Type': 'application/json',
};
```

#### **3. 에러 처리**
- **401 Unauthorized**: 토큰 만료 → 자동 로그아웃
- **403 Forbidden**: 권한 없음
- **404 Not Found**: 리소스 없음 
- **500 Internal Server Error**: 서버 오류

### **📋 프론트엔드 팀 연동 체크리스트**
- [ ] **로컬 백엔드 서버 실행**: `./gradlew bootRun`
- [ ] **Health Check 확인**: GET `http://localhost:8080/api/health`
- [ ] **OAuth 테스트**: 구글 로그인 플로우 구현
- [ ] **JWT 토큰 저장**: flutter_secure_storage 활용
- [ ] **API 호출 테스트**: 6개 핵심 엔드포인트 검증
- [ ] **에러 핸들링**: 401, 403, 500 상태코드 처리
- [ ] **CORS 설정**: 필요시 SecurityConfig 수정 요청

---

## 🌐 배포 및 환경 관리 (2025-08-19)

### **배포 아키텍처 - AWS 기반**

#### **Production 환경 (초기 저비용 구성)**
```yaml
# 💰 최저 비용 AWS 인프라 구성 (사용자 적은 초기 단계)
Backend Server: 
  - AWS EC2 t3.micro (1 vCPU, 1GB RAM) - 프리티어 활용
  - 또는 Lightsail $5/월 (더 저렴한 대안)
  - 단일 인스턴스 배포 (Auto Scaling 없음)
  
Database:
  - PostgreSQL: AWS RDS t3.micro (프리티어 20GB)
  - Redis: ElastiCache t3.micro (대안: 메모리 내 Redis)
  - Meilisearch: EC2 인스턴스 내 도커 컨테이너로 실행
  
Storage & CDN:
  - AWS S3: Standard 스토리지 (CDN 없이 직접 액세스)
  - CloudFront: 제외 (트래픽 적을 때는 비용 절약)
  
Monitoring:
  - CloudWatch: 기본 모니터링만 (상세 모니터링 비활성화)
  - 로그는 EC2 로컬 파일로 관리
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

#### **배포 파이프라인 (간소화)**
```yaml
# 초기 저비용 배포 방식
1. 코드 푸시 → GitHub Actions
2. JAR 파일 빌드
3. EC2 인스턴스로 직접 배포 (rsync 또는 S3)
4. 애플리케이션 재시작
```

#### **초기 단계 비용 최적화**
- **EC2**: t3.micro (프리티어 750시간/월)
- **RDS**: t3.micro PostgreSQL (프리티어 750시간/월)
- **ElastiCache**: t3.micro Redis 또는 인메모리 Redis 사용
- **S3**: Standard 스토리지 (5GB 프리티어)
- **예상 월 비용**: **$10-30** (프리티어 활용 시), **$30-80** (프리티어 종료 후)

#### **비용 절약 전략**
```yaml
프리티어 최대 활용:
  - EC2 t3.micro: 첫 12개월 무료
  - RDS t3.micro: 첫 12개월 무료  
  - S3 5GB: 첫 12개월 무료
  - Lambda: 매월 100만 요청 무료 (향후 고려)

추가 절약:
  - Reserved Instance: 1년 약정 시 30-50% 할인
  - Spot Instance: 필요시 70-90% 할인 (불안정)
  - CloudFront 제외: 트래픽 적을 때는 S3 직접 액세스
  - 상세 모니터링 비활성화: CloudWatch 비용 절약
```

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

#### **3. 간단한 JAR 배포 (Docker 대신 비용 절약)**
```bash
# 로컬 빌드 후 EC2 배포
./gradlew clean build -x test
scp build/libs/*.jar ec2-user@your-ec2-ip:~/app.jar

# EC2에서 애플리케이션 실행
ssh ec2-user@your-ec2-ip
nohup java -jar app.jar --spring.profiles.active=prod > app.log 2>&1 &
```

#### **4. 대안: Docker 사용시 (선택사항)**
```dockerfile
# 단일 스테이지 빌드 (빌드 시간 단축)
FROM openjdk:17-jdk-slim
COPY . /app
WORKDIR /app
RUN ./gradlew clean build -x test
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "build/libs/ezvoca-server-0.0.1-SNAPSHOT.jar"]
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