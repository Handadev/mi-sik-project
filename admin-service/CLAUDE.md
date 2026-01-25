# admin-service CLAUDE.md

## 1. 서비스 개요

| 항목   | 내용                                |
|------|-----------------------------------|
| 서비스명 | admin-service                     |
| 역할   | 관리자 인증/관리 - OTP 2차 인증, 사용자/콘텐츠 관리 |
| 아키텍처 | Spring WebFlux (Reactive)         |
| 포트   | 8084 (기본)                         |

## 2. 기술 스택

| 기술                       | 버전    | 용도                  |
|--------------------------|-------|---------------------|
| Java                     | 21+   | 메인 언어               |
| Spring Boot              | 4.0.2 | 애플리케이션 프레임워크        |
| Spring WebFlux           | -     | Reactive 웹 프레임워크    |
| Spring Security Reactive | -     | 인증/인가               |
| Spring Data R2DBC        | -     | MariaDB Reactive 연동 |
| GoogleAuth (Java)        | -     | TOTP 생성/검증          |
| java-otp                 | -     | OTP Secret 생성       |
| ZXing                    | -     | QR코드 생성             |
| Project Reactor          | -     | Mono/Flux           |

## 3. 디렉토리 구조

```
admin-service/
├── src/main/java/com/matzip/admin/
│   ├── AdminApplication.java
│   ├── controller/
│   │   ├── AdminAuthController.java    # 관리자 인증 API
│   │   ├── UserManagementController.java
│   │   ├── RestaurantManagementController.java
│   │   ├── ReviewManagementController.java
│   │   └── ReportController.java
│   ├── service/
│   │   ├── AdminAuthService.java       # 인증 로직
│   │   ├── OtpService.java             # OTP 관리
│   │   ├── EmailService.java           # 이메일 발송
│   │   ├── UserManagementService.java
│   │   └── ContentManagementService.java
│   ├── repository/
│   │   ├── AdminRepository.java
│   │   ├── AdminRefreshTokenRepository.java
│   │   └── AdminLoginHistoryRepository.java
│   ├── domain/
│   │   ├── Admin.java
│   │   ├── AdminRefreshToken.java
│   │   └── AdminLoginHistory.java
│   ├── dto/
│   │   ├── request/
│   │   └── response/
│   └── config/
│       └── SecurityConfig.java
├── src/main/resources/
│   └── application.yml
└── src/test/java/
```

## 4. 주요 API

### 4.1 관리자 인증 API

| Method | Endpoint                        | 설명                       |
|--------|---------------------------------|--------------------------|
| POST   | /api/v1/admin/auth/signup       | 관리자 회원가입                 |
| POST   | /api/v1/admin/auth/verify-email | 이메일 인증 확인                |
| POST   | /api/v1/admin/auth/otp/setup    | OTP 등록 (QR코드 반환)         |
| POST   | /api/v1/admin/auth/otp/verify   | OTP 코드 검증 (등록 완료)        |
| POST   | /api/v1/admin/auth/login        | 1차 로그인 (이메일 + 비밀번호)      |
| POST   | /api/v1/admin/auth/login/otp    | 2차 로그인 (OTP 검증 → JWT 발급) |
| POST   | /api/v1/admin/auth/logout       | 로그아웃                     |
| POST   | /api/v1/admin/auth/refresh      | 토큰 갱신                    |
| POST   | /api/v1/admin/auth/otp/recovery | OTP 복구 요청                |
| POST   | /api/v1/admin/auth/otp/reset    | OTP 재등록                  |

### 4.2 관리 기능 API

| Method | Endpoint                              | 설명         |
|--------|---------------------------------------|------------|
| GET    | /api/v1/admin/dashboard               | 대시보드 데이터   |
| GET    | /api/v1/admin/users                   | 사용자 목록     |
| PUT    | /api/v1/admin/users/{id}/status       | 사용자 상태 변경  |
| GET    | /api/v1/admin/restaurants             | 레스토랑 관리 목록 |
| PUT    | /api/v1/admin/restaurants/{id}/status | 레스토랑 상태 변경 |
| GET    | /api/v1/admin/reviews                 | 리뷰 관리 목록   |
| PUT    | /api/v1/admin/reviews/{id}/status     | 리뷰 상태 변경   |
| GET    | /api/v1/admin/reports                 | 신고 목록      |
| PUT    | /api/v1/admin/reports/{id}            | 신고 처리      |

## 5. 데이터베이스 스키마 (MariaDB)

### 5.1 admins 테이블

```sql
CREATE TABLE admins (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    name VARCHAR(50) NOT NULL,
    otp_secret VARCHAR(32),              -- TOTP Secret Key (Base32)
    otp_enabled BOOLEAN DEFAULT FALSE,   -- OTP 등록 완료 여부
    email_verified BOOLEAN DEFAULT FALSE,
    email_verify_token VARCHAR(255),
    email_verify_expires_at TIMESTAMP,
    role VARCHAR(20) DEFAULT 'ADMIN',               -- Java Enum: AdminRole
    status VARCHAR(20) DEFAULT 'ACTIVE',            -- Java Enum: AdminStatus
    last_login_at TIMESTAMP,
    login_fail_count INT DEFAULT 0,      -- 로그인 실패 횟수
    locked_until TIMESTAMP,              -- 계정 잠금 해제 시간
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    INDEX idx_email (email),
    INDEX idx_status (status)
);
```

### 5.2 admin_login_history 테이블

```sql
CREATE TABLE admin_login_history (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    admin_id BIGINT NOT NULL,
    login_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    ip_address VARCHAR(45),              -- IPv6 지원
    user_agent VARCHAR(500),
    login_result VARCHAR(20) NOT NULL,              -- Java Enum: LoginResult

    FOREIGN KEY (admin_id) REFERENCES admins(id),
    INDEX idx_admin (admin_id),
    INDEX idx_login_at (login_at)
);
```

### 5.3 admin_refresh_tokens 테이블

```sql
CREATE TABLE admin_refresh_tokens (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    admin_id BIGINT NOT NULL,
    token VARCHAR(500) NOT NULL,
    expires_at TIMESTAMP NOT NULL,
    last_activity_at TIMESTAMP,          -- 비활성 타임아웃용
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (admin_id) REFERENCES admins(id),
    UNIQUE KEY uk_token (token),
    INDEX idx_admin (admin_id)
);
```

### 5.4 Java Enum 정의

```java
// 관리자 역할
public enum AdminRole {
    SUPER_ADMIN,     // 최고 관리자
    ADMIN,           // 일반 관리자
    VIEWER           // 조회 전용
}

// 관리자 상태
public enum AdminStatus {
    ACTIVE,          // 활성
    SUSPENDED,       // 정지
    DELETED          // 탈퇴
}

// 로그인 결과
public enum LoginResult {
    SUCCESS,         // 성공
    FAIL_PASSWORD,   // 비밀번호 오류
    FAIL_OTP,        // OTP 오류
    LOCKED           // 계정 잠금
}
```

> **참고**: DB에는 VARCHAR로 저장되며, R2DBC Converter를 통해 Java Enum으로 자동 변환됩니다.

## 6. 관리자 인증 흐름

### 6.1 회원가입 프로세스

```
1. 이메일 + 비밀번호 입력
2. 이메일 인증 링크 발송
3. 이메일 인증 확인
4. OTP 등록 (QR코드 스캔 → Google Authenticator 등록)
5. OTP 코드 검증 (등록 완료)
```

### 6.2 로그인 프로세스 (2단계)

```
Step 1: POST /api/v1/admin/auth/login
        → 이메일 + 비밀번호 검증
        → tempToken 발급 (5분 유효)

Step 2: POST /api/v1/admin/auth/login/otp
        → tempToken + OTP 6자리 검증
        → Access Token + Refresh Token 발급
```

## 7. 보안 요구사항

### 7.1 JWT 정책 (관리자)

| 항목               | 설정                      |
|------------------|-------------------------|
| Access Token 만료  | 30분                     |
| Refresh Token 만료 | 1일                      |
| 비활성 타임아웃         | 30분 (활동 없으면 Refresh 거부) |

### 7.2 로그인 잠금

| 조건         | 동작                  |
|------------|---------------------|
| 비밀번호 5회 실패 | 30분 계정 잠금           |
| OTP 3회 실패  | 현재 세션 무효화 (재로그인 필요) |

### 7.3 비활성 타임아웃 흐름

```
1. 관리자 API 요청
   → last_activity_at 갱신

2. Access Token 만료 → Refresh 요청
   → last_activity_at 확인
   → 30분 이내: 새 토큰 발급
   → 30분 초과: 401 INACTIVE_TIMEOUT 반환

3. 프론트엔드
   → "30분간 활동이 없어 자동 로그아웃되었습니다" 표시
   → 로그인 페이지로 리다이렉트
```

### 7.4 감사 로그

모든 관리 작업은 로그로 기록:

- 로그인 시도 (성공/실패)
- 사용자 상태 변경
- 콘텐츠 상태 변경
- 신고 처리

## 8. OTP 구현

### 8.1 사용 라이브러리

| 라이브러리             | 용도            |
|-------------------|---------------|
| GoogleAuth (Java) | TOTP 생성/검증    |
| java-otp          | OTP Secret 생성 |
| ZXing             | QR코드 생성       |

### 8.2 OTP 등록 응답

```json
{
  "secret": "JBSWY3DPEHPK3PXP",
  "qrCodeUrl": "data:image/png;base64,..."
}
```

## 9. 테스트 규칙

### 9.1 테스트 항목

- [ ] 관리자 회원가입 - 이메일 인증 링크 발송
- [ ] 이메일 인증 - 유효한 토큰으로 인증 성공
- [ ] OTP 등록 - QR코드 생성 및 검증
- [ ] 1차 로그인 - 올바른 자격증명으로 tempToken 발급
- [ ] 2차 로그인 - 유효한 OTP로 JWT 발급
- [ ] 로그인 실패 - 5회 실패 시 계정 잠금
- [ ] 비활성 타임아웃 - 30분 비활동 후 Refresh 거부
- [ ] OTP 복구 - 이메일로 복구 링크 발송

### 9.2 테스트 도구

| 도구             | 용도               |
|----------------|------------------|
| JUnit 5        | 단위 테스트           |
| WebTestClient  | 통합 테스트           |
| StepVerifier   | Reactive 스트림 테스트 |
| Testcontainers | MariaDB 테스트 컨테이너 |

## 10. 개발 시 주의사항

1. **WebFlux 기반**: 블로킹 코드 사용 금지
2. **OTP Secret 보안**: DB에 저장 시 암호화 권장
3. **로그인 이력**: 모든 로그인 시도 기록
4. **권한 검증**: 역할별 API 접근 제어 (SUPER_ADMIN, ADMIN, VIEWER)
5. **비밀번호 정책**: BCrypt (cost factor: 12)

## 11. 환경 변수

| 변수명                | 설명                |
|--------------------|-------------------|
| `JWT_PRIVATE_KEY`  | JWT 서명용 개인키       |
| `JWT_PUBLIC_KEY`   | JWT 검증용 공개키       |
| `MARIADB_URL`      | MariaDB R2DBC URL |
| `MARIADB_USERNAME` | DB 사용자명           |
| `MARIADB_PASSWORD` | DB 비밀번호           |
| `MAIL_HOST`        | SMTP 호스트          |
| `MAIL_USERNAME`    | SMTP 사용자명         |
| `MAIL_PASSWORD`    | SMTP 비밀번호         |
| `OTP_ISSUER`       | OTP 발급자명 (앱에 표시)  |

## 12. 참조 문서

| 문서       | 경로                                    |
|----------|---------------------------------------|
| API 설계   | `docs/prd/05-api.md` - 5.5            |
| 데이터 모델   | `docs/prd/04-data-model.md` - 4.1     |
| 보안 요구사항  | `docs/prd/08-requirements.md` - 8.2.4 |
| 시스템 아키텍처 | `docs/prd/03-architecture.md` - 3.3.5 |
