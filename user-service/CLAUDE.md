# user-service CLAUDE.md

## Quick Reference

| 항목 | 값 |
|------|-----|
| 포트 | 8081 (HTTP), 9091 (gRPC) |
| 아키텍처 | Spring WebFlux (Reactive) |
| DB | MariaDB (R2DBC) |
| 역할 | 사용자 인증/관리, 즐겨찾기 |

---

## 구현 상태 (Phase 4)

| 기능 | 상태 | 비고 |
|------|------|------|
| 4.6.1 Favorite Entity | ⏳ 대기 | Entity, Repository |
| 4.6.2 즐겨찾기 Service | ⏳ 대기 | CRUD 로직 |
| 4.6.3 즐겨찾기 API | ⏳ 대기 | REST 엔드포인트 |

### 다음 작업
- `Favorite` Entity 및 `FavoriteRepository` 구현
- `FavoriteService` - 추가/삭제/목록 조회
- `GET/POST/DELETE /api/v1/users/me/favorites/{restaurantId}`

---

## 기술 스택

| 기술 | 용도 |
|------|------|
| Spring Boot 4.0.2 | 프레임워크 |
| Spring Security Reactive | 인증/인가 |
| Spring Data R2DBC | MariaDB Reactive |
| JWT (RS256) | 토큰 기반 인증 |
| gRPC | 서비스 간 통신 |

---

## 디렉토리 구조

```
src/main/java/org/mesik/user/
├── controller/
│   ├── AuthController.java
│   └── UserController.java
├── service/
│   ├── AuthService.java
│   ├── UserService.java
│   ├── JwtService.java
│   └── OAuthService.java
├── repository/
│   ├── UserRepository.java
│   └── RefreshTokenRepository.java
├── domain/entity/
│   ├── User.java
│   └── RefreshToken.java
└── exception/
    ├── ErrorCode.java
    └── BusinessException.java
```

---

## 주요 API

### 인증 API
| Method | Endpoint | 설명 |
|--------|----------|------|
| POST | /api/v1/auth/signup | 회원가입 |
| POST | /api/v1/auth/login | 로그인 |
| POST | /api/v1/auth/logout | 로그아웃 |
| POST | /api/v1/auth/refresh | 토큰 갱신 |
| POST | /api/v1/auth/oauth/google | Google OAuth |

### 사용자 API
| Method | Endpoint | 설명 | 상태 |
|--------|----------|------|------|
| GET | /api/v1/users/me | 내 정보 | ✅ |
| PUT | /api/v1/users/me | 정보 수정 | ✅ |
| GET | /api/v1/users/me/favorites | 즐겨찾기 목록 | ⏳ |
| POST | /api/v1/users/me/favorites/{id} | 즐겨찾기 추가 | ⏳ |
| DELETE | /api/v1/users/me/favorites/{id} | 즐겨찾기 삭제 | ⏳ |

---

## JWT 정책

| 토큰 | 만료 | 저장 위치 |
|------|------|----------|
| Access Token | 15분 | 프론트엔드 메모리 |
| Refresh Token | 7일 | httpOnly Cookie |

### 토큰 무효화
- 로그아웃 시 Refresh Token DB에서 삭제
- 비밀번호 변경 시 모든 토큰 무효화

---

## 예외 처리 패턴

```java
// ErrorCode + BusinessException 사용
return userRepository.findById(id)
    .switchIfEmpty(Mono.error(
        new BusinessException(ErrorCode.USER_NOT_FOUND)));
```

| 코드 | HTTP | 메시지 |
|------|------|--------|
| USER_NOT_FOUND | 404 | 사용자를 찾을 수 없습니다 |
| DUPLICATE_EMAIL | 409 | 이미 사용 중인 이메일입니다 |
| INVALID_CREDENTIALS | 401 | 이메일/비밀번호가 올바르지 않습니다 |

---

## 주의사항

1. **WebFlux**: `block()` 호출 금지
2. **R2DBC**: JPA가 아닌 R2DBC 레포지토리 사용
3. **민감정보**: 비밀번호, 토큰 로깅 금지
4. **비밀번호**: BCrypt (cost factor: 12)

---

## 참조 문서

| 문서 | 경로 |
|------|------|
| API 설계 | `docs/prd/05-api.md` - 5.1, 5.2 |
| 보안 요구사항 | `docs/prd/08-requirements.md` - 8.2 |
