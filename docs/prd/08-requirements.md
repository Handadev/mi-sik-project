# 8. 비기능 요구사항

## 8.1 성능
| 항목 | 목표 |
|------|------|
| API 응답 시간 | p95 < 200ms |
| 페이지 로드 | FCP < 1.5s, LCP < 2.5s |
| 지도 렌더링 | < 1s |
| 동시 접속자 | 1,000명 이상 |

## 8.2 보안

### 8.2.1 인증 토큰 정책 (JWT)

#### Access Token
| 항목 | 설정 |
|------|------|
| 용도 | API 요청 인증 |
| 저장 위치 | 프론트엔드 메모리 (권장) 또는 httpOnly Cookie |
| 만료 시간 | 15분 (사용자) / 30분 (관리자) |
| 알고리즘 | RS256 (비대칭키) |
| Payload | userId, email, role, iat, exp |

#### Refresh Token
| 항목 | 설정 |
|------|------|
| 용도 | Access Token 갱신 |
| 저장 위치 | httpOnly + Secure + SameSite=Strict Cookie |
| 만료 시간 | 7일 (사용자) / 1일 (관리자) |
| 저장소 | MariaDB `refresh_tokens` 테이블 |
| 정책 | 단일 디바이스당 1개 (기존 토큰 무효화) |

#### 토큰 갱신 흐름
```
┌─────────────────────────────────────────────────────────────────────────┐
│                         Token Refresh Flow                               │
│                                                                          │
│  1. Access Token 만료 감지 (401 Unauthorized)                            │
│                    │                                                     │
│                    ▼                                                     │
│  2. POST /api/v1/auth/refresh                                           │
│     Cookie: refreshToken=xxx (httpOnly)                                 │
│                    │                                                     │
│                    ▼                                                     │
│  3. 서버: Refresh Token 검증                                             │
│     - DB에 존재하는지 확인                                                │
│     - 만료 여부 확인                                                      │
│     - 사용자 상태 확인 (ACTIVE)                                           │
│                    │                                                     │
│                    ▼                                                     │
│  4. 새 Access Token 발급 + Refresh Token 갱신 (Rotation)                 │
│     - 기존 Refresh Token 무효화                                          │
│     - 새 Refresh Token 발급 및 DB 저장                                   │
│                    │                                                     │
│                    ▼                                                     │
│  5. 응답: { accessToken: "new_xxx" }                                    │
│     Set-Cookie: refreshToken=new_yyy; HttpOnly; Secure; SameSite=Strict │
└─────────────────────────────────────────────────────────────────────────┘
```

#### 토큰 무효화 정책
| 상황 | 처리 |
|------|------|
| 로그아웃 | Refresh Token DB에서 삭제, Cookie 제거 |
| 비밀번호 변경 | 모든 Refresh Token 무효화 |
| 계정 정지/삭제 | 모든 Refresh Token 무효화 |
| Refresh Token 탈취 의심 | Token Rotation으로 재사용 감지 시 모든 토큰 무효화 |

### 8.2.2 백엔드 보안

| 항목 | 구현 |
|------|------|
| 인증 | Spring Security Reactive + JWT (RS256) |
| 비밀번호 암호화 | BCrypt (cost factor: 12) |
| 통신 암호화 | HTTPS (TLS 1.3) |
| SQL Injection | Spring Data R2DBC/JPA 파라미터 바인딩 |
| NoSQL Injection | Spring Data MongoDB 쿼리 빌더 사용 |
| Rate Limiting | Resilience4j RateLimiter (IP/사용자 기반) |
| CORS | 화이트리스트 (front-service, admin-front-service 도메인만) |
| 요청 검증 | Bean Validation (@Valid, @NotBlank, @Size 등) |
| 민감정보 로깅 | 비밀번호, 토큰 등 마스킹 처리 |
| 의존성 취약점 | Dependabot 자동 스캔 |

#### API 보안 헤더
```java
// Gateway Security Config
@Bean
public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
    return http
        .csrf(csrf -> csrf.disable())  // REST API이므로 비활성화
        .headers(headers -> headers
            .contentSecurityPolicy(csp -> csp.policyDirectives("default-src 'self'"))
            .frameOptions(frame -> frame.deny())
            .xssProtection(xss -> xss.headerValue(XXssProtectionServerHttpHeadersWriter.HeaderValue.ENABLED_MODE_BLOCK))
            .contentTypeOptions(contentType -> {})  // X-Content-Type-Options: nosniff
        )
        .build();
}
```

### 8.2.3 프론트엔드 보안

| 항목 | 구현 |
|------|------|
| XSS 방지 | React 기본 이스케이프 + DOMPurify (사용자 입력 HTML) |
| CSRF 방지 | SameSite Cookie + Origin 헤더 검증 |
| Access Token 저장 | 메모리 저장 (XSS 공격 시 탈취 방지) |
| Refresh Token 저장 | httpOnly Cookie (JavaScript 접근 불가) |
| 민감 정보 노출 | 환경변수 NEXT_PUBLIC_ 접두사 주의 |
| 의존성 취약점 | npm audit / Snyk 자동 스캔 |

#### next-auth 보안 설정
```typescript
// auth.config.ts
export const authOptions: NextAuthOptions = {
  session: {
    strategy: "jwt",
    maxAge: 15 * 60,  // 15분 (Access Token과 동기화)
  },
  cookies: {
    sessionToken: {
      name: `__Secure-next-auth.session-token`,
      options: {
        httpOnly: true,
        secure: true,
        sameSite: "strict",
        path: "/",
      },
    },
  },
  callbacks: {
    async jwt({ token, user }) {
      // Access Token 만료 확인 및 갱신 로직
      if (Date.now() >= token.accessTokenExpires) {
        return await refreshAccessToken(token);
      }
      return token;
    },
  },
};
```

#### CSP (Content Security Policy)
```typescript
// next.config.js
const ContentSecurityPolicy = `
  default-src 'self';
  script-src 'self' 'unsafe-eval' 'unsafe-inline' https://openapi.map.naver.com;
  style-src 'self' 'unsafe-inline';
  img-src 'self' data: https: blob:;
  font-src 'self';
  connect-src 'self' https://api.matzip.com https://openapi.map.naver.com;
  frame-ancestors 'none';
`;

module.exports = {
  async headers() {
    return [
      {
        source: "/:path*",
        headers: [
          { key: "Content-Security-Policy", value: ContentSecurityPolicy.replace(/\n/g, "") },
          { key: "X-Frame-Options", value: "DENY" },
          { key: "X-Content-Type-Options", value: "nosniff" },
          { key: "Referrer-Policy", value: "strict-origin-when-cross-origin" },
        ],
      },
    ];
  },
};
```

### 8.2.4 관리자 추가 보안

| 항목 | 구현 |
|------|------|
| 2차 인증 | Google OTP (TOTP) 필수 |
| 비활성 타임아웃 | 30분 비활동 시 자동 로그아웃 (JWT 기반) |
| IP 제한 | 허용된 IP 대역만 접근 (선택) |
| 로그인 이력 | admin_login_history 테이블 기록 |
| 실패 잠금 | 5회 실패 시 30분 계정 잠금 |
| 감사 로그 | 관리 작업 전체 기록 |

#### 관리자 비활성 타임아웃 (JWT 기반)

관리자도 JWT Access/Refresh Token 정책을 사용하되, 30분 비활성 시 자동 로그아웃됩니다.

**구현 방식 (서버 기반)**
```sql
-- refresh_tokens 테이블에 활동 시간 추가
ALTER TABLE refresh_tokens ADD COLUMN last_activity_at TIMESTAMP;
```

```
┌─────────────────────────────────────────────────────────────────────────┐
│                    관리자 비활성 타임아웃 흐름                            │
│                                                                          │
│  1. 관리자 API 요청                                                      │
│     - Gateway에서 JWT 검증                                               │
│     - last_activity_at 갱신 (현재 시간)                                  │
│                                                                          │
│  2. Access Token 만료 → Refresh 요청                                    │
│     - 서버: last_activity_at 확인                                        │
│     - 30분 이내 → 새 토큰 발급                                           │
│     - 30분 초과 → 401 Unauthorized + INACTIVE_TIMEOUT 코드 반환         │
│                                                                          │
│  3. 프론트엔드                                                           │
│     - INACTIVE_TIMEOUT 응답 시 로그인 페이지로 리다이렉트                 │
│     - "30분간 활동이 없어 자동 로그아웃되었습니다" 메시지 표시            │
└─────────────────────────────────────────────────────────────────────────┘
```

**Refresh Token 갱신 로직**
```java
public Mono<TokenResponse> refreshToken(String refreshToken) {
    return refreshTokenRepository.findByToken(refreshToken)
        .flatMap(token -> {
            // 만료 확인
            if (token.isExpired()) {
                return Mono.error(new TokenExpiredException());
            }

            // 관리자인 경우 비활성 타임아웃 확인 (30분)
            if (token.isAdmin() && token.isInactive(Duration.ofMinutes(30))) {
                refreshTokenRepository.delete(token);
                return Mono.error(new InactiveTimeoutException());
            }

            // 새 토큰 발급 + 활동 시간 갱신
            return issueNewTokens(token.getUserId());
        });
}
```

### 8.2.5 데이터 보안

| 항목 | 구현 |
|------|------|
| 개인정보 암호화 | AES-256 (이메일, 전화번호) |
| DB 접속 암호화 | TLS 연결 |
| 백업 암호화 | 암호화된 백업 저장 |
| 로그 보관 | 90일 보관 후 자동 삭제 |

## 8.3 가용성
| 항목 | 목표 |
|------|------|
| 서비스 가용성 | 99.9% |
| 장애 복구 | < 5분 |
| 데이터 백업 | 일간 자동 백업 |

## 8.4 확장성
| 항목 | 구현 |
|------|------|
| 수평 확장 | 컨테이너 기반 스케일링 |
| DB 확장 | 읽기 복제본, 샤딩 준비 |
| 캐시 | 분산 캐시 (Valkey Cluster) |
