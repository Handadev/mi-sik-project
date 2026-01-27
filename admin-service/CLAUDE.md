# admin-service CLAUDE.md

## Quick Reference

| 항목 | 값 |
|------|-----|
| 포트 | 8084 |
| 아키텍처 | Spring WebFlux (Reactive) |
| DB | MariaDB (R2DBC) |
| 역할 | 관리자 인증 (OTP 2차), 사용자/콘텐츠 관리 |

---

## 기술 스택

| 기술 | 용도 |
|------|------|
| Spring Boot 4.0.2 | 프레임워크 |
| Spring Security Reactive | 인증/인가 |
| GoogleAuth (Java) | TOTP 생성/검증 |
| ZXing | QR코드 생성 |

---

## 주요 API

### 관리자 인증 (OTP 2단계)

| Method | Endpoint | 설명 |
|--------|----------|------|
| POST | /api/v1/admin/auth/login | 1차 로그인 (이메일+비밀번호) |
| POST | /api/v1/admin/auth/login/otp | 2차 로그인 (OTP → JWT) |
| POST | /api/v1/admin/auth/otp/setup | OTP 등록 (QR코드) |

### 관리 기능

| Method | Endpoint | 설명 |
|--------|----------|------|
| GET | /api/v1/admin/users | 사용자 목록 |
| PUT | /api/v1/admin/users/{id}/status | 상태 변경 |
| GET | /api/v1/admin/reports | 신고 목록 |
| PUT | /api/v1/admin/reports/{id} | 신고 처리 |

---

## 인증 흐름

### 로그인 프로세스
```
Step 1: 이메일 + 비밀번호 → tempToken (5분 유효)
Step 2: tempToken + OTP 6자리 → Access + Refresh Token
```

### JWT 정책 (관리자)

| 항목 | 설정 |
|------|------|
| Access Token | 30분 |
| Refresh Token | 1일 |
| 비활성 타임아웃 | 30분 |

---

## 보안

| 항목 | 정책 |
|------|------|
| 비밀번호 5회 실패 | 30분 계정 잠금 |
| OTP 3회 실패 | 세션 무효화 |
| 비활성 30분 | Refresh 거부 |

---

## 주의사항

1. **WebFlux**: `block()` 호출 금지
2. **OTP Secret**: DB 저장 시 암호화 권장
3. **감사 로그**: 모든 관리 작업 기록
4. **권한 검증**: SUPER_ADMIN, ADMIN, VIEWER 구분

---

## 참조 문서

| 문서 | 경로 |
|------|------|
| API 설계 | `docs/prd/05-api.md` - 5.5 |
| 보안 요구사항 | `docs/prd/08-requirements.md` - 8.2.4 |
