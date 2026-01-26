# user-service CLAUDE.md

## 1. 서비스 개요

| 항목   | 내용                               |
|------|----------------------------------|
| 서비스명 | user-service                     |
| 역할   | 사용자 인증/관리 - 회원가입, 로그인, 프로필, 즐겨찾기 |
| 아키텍처 | Spring WebFlux (Reactive)        |
| 포트   | 8081 (기본)                        |

## 2. 기술 스택

| 기술                       | 버전    | 용도                  |
|--------------------------|-------|---------------------|
| Java                     | 21+   | 메인 언어               |
| Spring Boot              | 4.0.2 | 애플리케이션 프레임워크        |
| Spring WebFlux           | -     | Reactive 웹 프레임워크    |
| Spring Security Reactive | -     | 인증/인가               |
| Spring Data R2DBC        | -     | MariaDB Reactive 연동 |
| Project Reactor          | -     | Mono/Flux           |
| gRPC                     | -     | 서비스 간 통신            |

## 3. 디렉토리 구조

```
user-service/
├── src/main/java/org/mesik/
│   ├── UserServiceApplication.java
│   └── user/
│       ├── controller/
│       │   ├── AuthController.java           # 인증 API
│       │   └── UserController.java           # 사용자 API
│       ├── service/
│       │   ├── AuthService.java              # 인증 로직
│       │   ├── UserService.java              # 사용자 관리
│       │   ├── JwtService.java               # JWT 생성/검증
│       │   ├── OAuthService.java             # Google OAuth
│       │   └── RefreshTokenService.java      # Refresh Token 관리
│       ├── repository/
│       │   ├── UserRepository.java
│       │   └── RefreshTokenRepository.java
│       ├── domain/
│       │   ├── entity/
│       │   │   ├── User.java
│       │   │   └── RefreshToken.java
│       │   └── enums/
│       │       ├── AuthProvider.java
│       │       └── UserStatus.java
│       ├── dto/
│       │   ├── request/
│       │   │   ├── SignupRequest.java
│       │   │   ├── LoginRequest.java
│       │   │   ├── UserUpdateRequest.java
│       │   │   ├── PasswordChangeRequest.java
│       │   │   └── DeleteAccountRequest.java
│       │   ├── response/
│       │   │   ├── TokenResponse.java
│       │   │   ├── UserResponse.java
│       │   │   ├── AuthResponse.java
│       │   │   ├── OAuthUrlResponse.java
│       │   │   ├── ApiResponse.java
│       │   │   └── ApiErrorResponse.java
│       │   └── oauth/
│       │       ├── GoogleTokenResponse.java
│       │       └── GoogleUserInfo.java
│       ├── exception/
│       │   ├── ErrorCode.java                # 에러 코드 정의
│       │   ├── BusinessException.java        # 비즈니스 예외
│       │   └── GlobalExceptionHandler.java   # 전역 예외 처리
│       └── config/
│           ├── SecurityConfig.java
│           ├── R2dbcConfig.java
│           ├── JwtProperties.java
│           ├── JwtKeyConfig.java
│           ├── OAuthProperties.java
│           ├── WebClientConfig.java
│           ├── AuthProviderReadConverter.java
│           ├── AuthProviderWriteConverter.java
│           ├── UserStatusReadConverter.java
│           └── UserStatusWriteConverter.java
├── src/main/resources/
│   └── application.yml
├── src/test/java/org/mesik/user/
│   ├── domain/entity/
│   ├── domain/enums/
│   ├── dto/request/
│   └── config/
└── src/test/resources/
    └── schema.sql
```

## 4. 주요 API

### 4.1 인증 API

| Method | Endpoint                    | 설명            |
|--------|-----------------------------|---------------|
| POST   | /api/v1/auth/signup         | 회원가입          |
| POST   | /api/v1/auth/login          | 로그인           |
| POST   | /api/v1/auth/logout         | 로그아웃          |
| POST   | /api/v1/auth/refresh        | 토큰 갱신         |
| POST   | /api/v1/auth/oauth/google   | Google 소셜 로그인 |
| POST   | /api/v1/auth/password/reset | 비밀번호 재설정      |

### 4.2 사용자 API

| Method | Endpoint                                  | 설명                     |
|--------|-------------------------------------------|------------------------|
| GET    | /api/v1/users/me                          | 내 정보 조회                |
| PUT    | /api/v1/users/me                          | 내 정보 수정                |
| DELETE | /api/v1/users/me                          | 회원 탈퇴                  |
| GET    | /api/v1/users/{userId}                    | 사용자 조회                 |
| POST   | /api/v1/users/me/oauth/google             | 기존 회원 Google 계정 연동 ⚠️ |
| DELETE | /api/v1/users/me/oauth/google             | Google 계정 연동 해제 ⚠️    |
| GET    | /api/v1/users/me/favorites                | 즐겨찾기 목록                |
| POST   | /api/v1/users/me/favorites/{restaurantId} | 즐겨찾기 추가                |
| DELETE | /api/v1/users/me/favorites/{restaurantId} | 즐겨찾기 삭제                |
| GET    | /api/v1/users/me/reviews                  | 내 리뷰 목록                |

> ⚠️ **프로덕션 환경 의존**: Google OAuth 프로덕션 승인 후 활성화

## 5. 데이터베이스 스키마 (MariaDB)

### 5.1 users 테이블

```sql
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255),
    nickname VARCHAR(50) NOT NULL,
    profile_image_url VARCHAR(500),
    provider VARCHAR(20) DEFAULT 'LOCAL',           -- Java Enum: AuthProvider
    provider_id VARCHAR(255),
    status VARCHAR(20) DEFAULT 'ACTIVE',            -- Java Enum: UserStatus
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    INDEX idx_email (email),
    INDEX idx_provider (provider, provider_id)
);
```

### 5.4 Java Enum 정의

```java
// 인증 제공자
public enum AuthProvider {
    LOCAL,           // 이메일 가입
    GOOGLE,          // Google OAuth 전용
    LOCAL_GOOGLE     // 이메일 가입 후 Google 연동
}

// 사용자 상태
public enum UserStatus {
    ACTIVE,          // 활성
    SUSPENDED,       // 정지
    DELETED          // 탈퇴
}
```

> **참고**: DB에는 VARCHAR로 저장되며, R2DBC Converter를 통해 Java Enum으로 자동 변환됩니다.

### 5.2 refresh_tokens 테이블

```sql
CREATE TABLE refresh_tokens (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    token VARCHAR(500) NOT NULL,
    expires_at TIMESTAMP NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (user_id) REFERENCES users(id),
    UNIQUE KEY uk_token (token),
    INDEX idx_user (user_id),
    INDEX idx_expires (expires_at)
);
```

### 5.3 favorites 테이블

```sql
CREATE TABLE favorites (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    restaurant_id VARCHAR(50) NOT NULL,  -- MongoDB ObjectId 참조
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (user_id) REFERENCES users(id),
    UNIQUE KEY uk_user_restaurant (user_id, restaurant_id),
    INDEX idx_user (user_id)
);
```

## 6. JWT 정책

### 6.1 Access Token

| 항목      | 설정                            |
|---------|-------------------------------|
| 만료 시간   | 15분                           |
| 알고리즘    | RS256 (비대칭키)                  |
| Payload | userId, email, role, iat, exp |
| 저장 위치   | 프론트엔드 메모리                     |

### 6.2 Refresh Token

| 항목    | 설정                                         |
|-------|--------------------------------------------|
| 만료 시간 | 7일                                         |
| 저장 위치 | httpOnly + Secure + SameSite=Strict Cookie |
| DB 저장 | refresh_tokens 테이블                         |
| 정책    | Token Rotation (갱신 시 새 토큰 발급)              |

### 6.3 토큰 무효화

| 상황       | 처리                    |
|----------|-----------------------|
| 로그아웃     | Refresh Token DB에서 삭제 |
| 비밀번호 변경  | 모든 Refresh Token 무효화  |
| 계정 정지/삭제 | 모든 Refresh Token 무효화  |

## 7. 서비스 간 통신 (gRPC)

```protobuf
service UserService {
  rpc GetUserById(UserIdRequest) returns (UserResponse);
  rpc GetUsersByIds(UserIdsRequest) returns (UsersResponse);
  rpc ValidateUser(ValidateUserRequest) returns (ValidateUserResponse);
}
```

## 8. 보안 요구사항

| 항목       | 구현                                      |
|----------|-----------------------------------------|
| 비밀번호 암호화 | BCrypt (cost factor: 12)                |
| 이메일 검증   | 회원가입 시 이메일 인증 링크 발송                     |
| 요청 검증    | Bean Validation (@Valid, @Email, @Size) |

## 9. 테스트 규칙

### 9.1 테스트 항목

- [ ] 회원가입 - 유효한 데이터로 가입 성공
- [ ] 회원가입 - 중복 이메일 시 409 Conflict
- [ ] 로그인 - 올바른 자격증명으로 토큰 발급
- [ ] 로그인 - 잘못된 비밀번호로 401 Unauthorized
- [ ] 토큰 갱신 - 유효한 Refresh Token으로 새 Access Token 발급
- [ ] 토큰 갱신 - 만료된 Refresh Token으로 401 Unauthorized
- [ ] Google OAuth - 새 사용자 자동 가입
- [ ] 즐겨찾기 추가/삭제 동작 검증

### 9.2 테스트 도구

| 도구             | 용도               |
|----------------|------------------|
| JUnit 5        | 단위 테스트           |
| WebTestClient  | 통합 테스트           |
| StepVerifier   | Reactive 스트림 테스트 |
| Testcontainers | MariaDB 테스트 컨테이너 |

## 10. 개발 시 주의사항

1. **WebFlux 기반**: 블로킹 코드 사용 금지 (block() 호출 금지)
2. **R2DBC 사용**: JPA가 아닌 R2DBC 레포지토리 사용
3. **비밀번호 정책**: 최소 8자, 영문/숫자/특수문자 조합 권장
4. **민감정보 로깅**: 비밀번호, 토큰 로깅 금지
5. **예외 처리**: ErrorCode + BusinessException 패턴 사용 (아래 참조)

### 10.1 예외 처리 패턴

`ErrorCode` enum과 `BusinessException`을 사용하여 일관된 예외 처리를 구현합니다.

```java
// 1. ErrorCode 정의 (exception/ErrorCode.java)
public enum ErrorCode {
    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "사용자를 찾을 수 없습니다"),
    DUPLICATE_EMAIL(HttpStatus.CONFLICT, "이미 사용 중인 이메일입니다"),
    INVALID_CREDENTIALS(HttpStatus.UNAUTHORIZED, "이메일 또는 비밀번호가 올바르지 않습니다");

    private final HttpStatus status;
    private final String message;
}

// 2. BusinessException 발생 (Service 레이어)
return userRepository.findById(userId)
    .switchIfEmpty(Mono.error(new BusinessException(ErrorCode.USER_NOT_FOUND)));

// 3. GlobalExceptionHandler에서 자동 처리
// → ApiErrorResponse로 변환되어 클라이언트에 반환
```

**현재 정의된 ErrorCode:**

| 코드 | HTTP 상태 | 메시지 |
|------|----------|-------|
| `USER_NOT_FOUND` | 404 | 사용자를 찾을 수 없습니다 |
| `DUPLICATE_EMAIL` | 409 | 이미 사용 중인 이메일입니다 |
| `USER_NOT_ACTIVE` | 403 | 비활성화된 계정입니다 |
| `INVALID_CREDENTIALS` | 401 | 이메일 또는 비밀번호가 올바르지 않습니다 |
| `INVALID_TOKEN` | 401 | 유효하지 않은 토큰입니다 |
| `TOKEN_EXPIRED` | 401 | 토큰이 만료되었습니다 |
| `INVALID_PASSWORD` | 400 | 현재 비밀번호가 올바르지 않습니다 |

### 10.2 프로덕션 환경 의존 기능

### Google 계정 연동 (기존 회원용)

| 항목     | 내용                                              |
|--------|--------------------------------------------------|
| 활성화 조건 | Google OAuth 프로덕션 환경 승인 완료 후                    |
| 대상     | 이메일(LOCAL)로 가입한 기존 회원                          |
| 목적     | 기존 회원이 Google 계정을 연동하여 소셜 로그인 사용 가능           |

**구현 요구사항:**
1. **계정 연동 API** (`POST /api/v1/users/me/oauth/google`)
   - 로그인된 사용자가 Google OAuth 인증 후 계정 연동
   - 이미 다른 계정에 연동된 Google 계정이면 409 Conflict
   - 성공 시 `users.provider`를 `GOOGLE`으로 업데이트, `provider_id` 저장

2. **연동 해제 API** (`DELETE /api/v1/users/me/oauth/google`)
   - 비밀번호가 설정되어 있는 경우에만 해제 가능 (로그인 수단 보장)
   - 해제 시 `provider`를 `LOCAL`로 복원, `provider_id` null 처리

3. **데이터 모델 변경**
   - `users.provider`: `ENUM('LOCAL', 'GOOGLE', 'LOCAL_GOOGLE')` 확장 고려
   - `LOCAL_GOOGLE`: 이메일 가입 후 Google 연동한 계정 (두 방식 모두 로그인 가능)

4. **로그인 동작**
   - 연동된 계정은 이메일/비밀번호 또는 Google OAuth 모두 로그인 가능
   - Google 전용 계정(비밀번호 없음)은 Google OAuth로만 로그인

> ⚠️ **개발 환경에서는 Google OAuth Test 모드로 개발/테스트 가능**
> 프로덕션 배포 전 Google Cloud Console에서 OAuth 동의 화면 승인 필요

## 11. 환경 변수

| 변수명                    | 설명                    |
|------------------------|-----------------------|
| `JWT_PRIVATE_KEY`      | JWT 서명용 개인키           |
| `JWT_PUBLIC_KEY`       | JWT 검증용 공개키           |
| `GOOGLE_CLIENT_ID`     | Google OAuth 클라이언트 ID |
| `GOOGLE_CLIENT_SECRET` | Google OAuth 시크릿      |
| `MARIADB_URL`          | MariaDB R2DBC URL     |
| `MARIADB_USERNAME`     | DB 사용자명               |
| `MARIADB_PASSWORD`     | DB 비밀번호               |

## 12. 참조 문서

| 문서      | 경로                                  |
|---------|-------------------------------------|
| API 설계  | `docs/prd/05-api.md` - 5.1, 5.2     |
| 데이터 모델  | `docs/prd/04-data-model.md` - 4.1   |
| 보안 요구사항 | `docs/prd/08-requirements.md` - 8.2 |
