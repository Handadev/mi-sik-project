# gateway-service CLAUDE.md

## 1. 서비스 개요

| 항목   | 내용                                    |
|------|---------------------------------------|
| 서비스명 | gateway-service                       |
| 역할   | API 게이트웨이 - 요청 라우팅, 인증, Rate Limiting |
| 아키텍처 | Spring Cloud Gateway (WebFlux 기반)     |
| 포트   | 8080 (기본)                             |

## 2. 기술 스택

| 기술                       | 버전    | 용도                     |
|--------------------------|-------|------------------------|
| Java                     | 21+   | 메인 언어                  |
| Spring Boot              | 4.0.2 | 애플리케이션 프레임워크           |
| Spring Cloud Gateway     | -     | Reactive API Gateway   |
| Spring Security Reactive | -     | JWT 인증 필터              |
| Spring WebFlux           | -     | Reactive 웹 프레임워크       |
| Resilience4j             | -     | Rate Limiting, 서킷 브레이커 |
| Project Reactor          | -     | Mono/Flux              |

## 3. 디렉토리 구조

```
gateway-service/
├── src/main/java/org/mesik/gateway/
│   ├── GatewayServiceApplication.java
│   ├── config/
│   │   ├── SecurityConfig.java        # 보안 설정
│   │   ├── CorsConfig.java            # CORS 설정
│   │   ├── JwtProperties.java         # JWT 설정 속성
│   │   ├── JwtKeyConfig.java          # JWT 키 설정
│   │   └── RateLimitProperties.java   # Rate Limiting 설정 속성
│   ├── filter/
│   │   ├── JwtAuthenticationFilter.java    # JWT 검증 필터
│   │   ├── LoggingFilter.java              # 요청/응답 로깅
│   │   └── RateLimitingFilter.java         # Rate Limiting 필터
│   └── exception/
│       └── GatewayExceptionHandler.java
├── src/main/resources/
│   └── application.yml
└── src/test/java/org/mesik/gateway/
    ├── filter/
    │   ├── JwtAuthenticationFilterTest.java
    │   └── RateLimitingFilterTest.java
    └── integration/
        └── GatewayIntegrationTest.java
```

## 4. 주요 기능

### 4.1 라우팅 설정

| 경로 패턴                    | 대상 서비스                         | 설명     |
|--------------------------|--------------------------------|--------|
| `/api/v1/auth/**`        | user-service                   | 사용자 인증 |
| `/api/v1/users/**`       | user-service                   | 사용자 관리 |
| `/api/v1/restaurants/**` | restaurant-service             | 맛집 조회  |
| `/api/v1/reviews/**`     | review-service                 | 리뷰 관리  |
| `/api/v1/admin/auth/**`  | admin-service                  | 관리자 인증 |
| `/api/v1/admin/**`       | admin-service                  | 관리자 기능 |
| `/api/v1/ai-stats/**`    | admin-statistics-agent-service | AI 통계  |
| `/api/v1/statistics/**`  | admin-statistics-agent-service | 기본 통계  |

### 4.2 JWT 인증 필터

```java
// JWT 검증 흐름
// 1. Authorization 헤더에서 Bearer 토큰 추출
// 2. JWT 서명 검증 (RS256)
// 3. 토큰 만료 확인
// 4. 사용자 정보 추출 (userId, role)
// 5. SecurityContext에 인증 정보 설정
```

**인증 제외 경로**

- `/api/v1/auth/signup`
- `/api/v1/auth/login`
- `/api/v1/auth/oauth/**`
- `/api/v1/auth/refresh`
- `/api/v1/restaurants` (GET - 비회원 조회 허용)
- `/api/v1/restaurants/{id}` (GET)
- `/api/v1/restaurants/nearby` (GET)
- `/api/v1/restaurants/search` (GET)

### 4.3 Rate Limiting

| 대상        | 제한     | 기준     |
|-----------|--------|--------|
| 비인증 사용자   | 60회/분  | IP 기반  |
| 인증 사용자    | 120회/분 | 사용자 ID |
| 관리자 AI 통계 | 10회/분  | 관리자 ID |

### 4.4 CORS 설정

| 항목          | 설정                                            |
|-------------|-----------------------------------------------|
| 허용 Origin   | me-sik-front-service, admin-front-service 도메인 |
| 허용 Methods  | GET, POST, PUT, DELETE, OPTIONS               |
| 허용 Headers  | Authorization, Content-Type                   |
| Credentials | true                                          |

## 5. 보안 요구사항

### 5.1 보안 헤더

```java
// 필수 적용 보안 헤더
- Content-Security-Policy: default-src 'self'
- X-Frame-Options: DENY
- X-XSS-Protection: 1; mode=block
- X-Content-Type-Options: nosniff
```

### 5.2 JWT 검증

- **알고리즘**: RS256 (비대칭키)
- **공개키**: 환경변수 또는 설정 파일에서 로드
- **검증 항목**: 서명, 만료시간, issuer

## 6. 테스트 규칙

### 6.1 테스트 도구

| 도구            | 용도               |
|---------------|------------------|
| JUnit 5       | 단위 테스트           |
| WebTestClient | 통합 테스트           |
| StepVerifier  | Reactive 스트림 테스트 |

### 6.2 테스트 항목

- [ ] 각 라우팅 경로가 올바른 서비스로 전달되는지
- [ ] JWT 인증 필터가 유효한 토큰을 허용하는지
- [ ] JWT 인증 필터가 만료/위조 토큰을 거부하는지
- [ ] Rate Limiting이 제한 초과 시 429 응답하는지
- [ ] CORS 설정이 허용 도메인만 통과시키는지
- [ ] 인증 제외 경로가 토큰 없이 접근 가능한지

## 7. 개발 시 주의사항

1. **WebFlux 기반**: 블로킹 코드 사용 금지 (block() 호출 금지)
2. **필터 순서**: 인증 필터는 Rate Limiting 필터 다음에 적용
3. **에러 핸들링**: GlobalExceptionHandler로 통일된 에러 응답
4. **로깅**: 요청/응답 로깅 시 민감정보(토큰, 비밀번호) 마스킹
5. **헬스체크**: `/actuator/health` 엔드포인트 노출

## 8. 환경 변수

| 변수명                      | 설명                                 | 기본값                   |
|--------------------------|------------------------------------|-----------------------|
| `JWT_PUBLIC_KEY`         | JWT 검증용 공개키                        | -                     |
| `USER_SERVICE_URL`       | user-service URL                   | http://localhost:8081 |
| `RESTAURANT_SERVICE_URL` | restaurant-service URL             | http://localhost:8082 |
| `REVIEW_SERVICE_URL`     | review-service URL                 | http://localhost:8083 |
| `ADMIN_SERVICE_URL`      | admin-service URL                  | http://localhost:8084 |
| `STATS_SERVICE_URL`      | admin-statistics-agent-service URL | http://localhost:8085 |

## 9. 참조 문서

| 문서       | 경로                            |
|----------|-------------------------------|
| API 설계   | `docs/prd/05-api.md`          |
| 보안 요구사항  | `docs/prd/08-requirements.md` |
| 시스템 아키텍처 | `docs/prd/03-architecture.md` |
