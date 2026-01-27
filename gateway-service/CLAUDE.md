# gateway-service CLAUDE.md

## Quick Reference

| 항목 | 값 |
|------|-----|
| 포트 | 8080 |
| 아키텍처 | Spring Cloud Gateway (WebFlux) |
| 역할 | API 게이트웨이 - 라우팅, 인증, Rate Limiting |

---

## 기술 스택

| 기술 | 용도 |
|------|------|
| Spring Boot 4.0.2 | 프레임워크 |
| Spring Cloud Gateway | Reactive API Gateway |
| Spring Security Reactive | JWT 인증 필터 |
| Resilience4j | Rate Limiting, 서킷 브레이커 |

---

## 라우팅 설정

| 경로 | 대상 서비스 |
|------|------------|
| `/api/v1/auth/**` | user-service |
| `/api/v1/users/**` | user-service |
| `/api/v1/restaurants/**` | restaurant-service |
| `/api/v1/reviews/**` | review-service |
| `/api/v1/admin/**` | admin-service |
| `/api/v1/ai-stats/**` | admin-statistics-agent-service |

---

## JWT 인증

### 인증 제외 경로
- `/api/v1/auth/signup`, `/api/v1/auth/login`
- `/api/v1/auth/oauth/**`, `/api/v1/auth/refresh`
- `GET /api/v1/restaurants/**` (비회원 조회 허용)

### 검증 흐름
```
Authorization 헤더 → Bearer 토큰 추출 → RS256 서명 검증
    → 만료 확인 → userId, role 추출 → SecurityContext 설정
```

---

## Rate Limiting

| 대상 | 제한 | 기준 |
|------|------|------|
| 비인증 사용자 | 60회/분 | IP |
| 인증 사용자 | 120회/분 | 사용자 ID |
| 관리자 AI 통계 | 10회/분 | 관리자 ID |

---

## 보안 헤더

```
Content-Security-Policy: default-src 'self'
X-Frame-Options: DENY
X-XSS-Protection: 1; mode=block
X-Content-Type-Options: nosniff
```

---

## 주의사항

1. **WebFlux**: `block()` 호출 금지
2. **필터 순서**: Rate Limiting → 인증
3. **로깅**: 민감정보 마스킹 필수
4. **헬스체크**: `/actuator/health` 노출

---

## 참조 문서

| 문서 | 경로 |
|------|------|
| API 설계 | `docs/prd/05-api.md` |
| 보안 요구사항 | `docs/prd/08-requirements.md` |
