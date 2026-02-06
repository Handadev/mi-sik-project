# admin-front-service 작업 일지 - 2026-02-06

## 작업 내역

### [x] Phase 1: 401 글로벌 핸들링 구현
- [x] 1. types/api.ts에 SESSION_INACTIVE 에러 코드 추가
- [x] 2. handle401.test.ts 테스트 작성 (TDD Red)
- [x] 3. handle401.ts 구현 (TDD Green)
- [x] 4. client.test.ts 401 파싱 테스트 작성 (TDD Red)
- [x] 5. client.ts 401 핸들러 수정 (TDD Green)
- [x] 6. 기존 테스트 회귀 확인 및 리팩토링

## 메모
- publicApiClient는 변경하지 않음 (로그인/회원가입 플로우 보호)
- window.location.href 사용 (React 컨텍스트 밖 + 풀 리로드 필요)
- 병렬 401 중복 방지를 위한 isHandling401 플래그 사용
- sonner/authStore는 lazy require()로 mock 호환성 확보
