# 작업 일지 - 2026-02-06

## 작업 목표
- admin-front 401 비활성 타임아웃 시 UX 개선 (토스트 → 인증 정리 → 로그인 리다이렉트)

## 작업 내역

### [x] Phase 1: admin-front-service 401 글로벌 핸들링 구현
- [x] types/api.ts 에러 코드 정렬 (SESSION_INACTIVE 추가) | fd18f45
- [x] handle401.ts 테스트 작성 및 구현 | fd18f45
- [x] client.ts 401 핸들러 테스트 작성 및 수정 | fd18f45
- [x] 기존 테스트 회귀 확인 | fd18f45

## 메모
- 백엔드 `SESSION_INACTIVE` vs 프론트 `INACTIVE_TIMEOUT` 코드 불일치 해결
- gateway와 admin-service 두 가지 응답 포맷 모두 처리
