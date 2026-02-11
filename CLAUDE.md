# CLAUDE.md

Claude Code 프로젝트 가이드 문서

---

## Quick Reference

| 항목 | 값 |
|------|-----|
| Task 파일 | `./tasks/task_yyyyMMdd_NN_제목.md` |
| 컴포넌트 Task | `./{서비스}/tasks/task_yyyyMMdd_NN_제목.md` |
| PRD 문서 | `docs/prd/` |
| 커밋 형식 | `[type](scope) subject` |

### 작업 흐름

```
Task 확인 → [ ]→[-] → TDD 구현 → qa-validator → [-]→[x] → 커밋
```

### 필수 에이전트

| 에이전트 | 용도 |
|----------|------|
| **qa-validator** | task 완료 전 품질 검증 (필수) |
| **librarian** | 의존성/버전 오류 3회 이상 시 공식 문서 조사 |

---

## 프로젝트 개요

**claude-mat-zip** - 마이크로서비스 기반 맛집 추천/리뷰 서비스

| 항목 | 내용 |
|------|------|
| 프론트엔드 | Next.js 16+, TypeScript, Tailwind CSS |
| 백엔드 | Spring Boot 4.0.2, WebFlux, gRPC |
| 데이터베이스 | MariaDB, MongoDB, Valkey |
| 인증 | JWT, Google OAuth, OTP (관리자) |

### 서비스 구성

```
Frontend: me-sik-front-service, admin-front-service
    ↓
Gateway: gateway-service (JWT, 라우팅, Rate Limiting)
    ↓
Backend: user-service, restaurant-service, review-service
         admin-service, admin-stats-agent, crawling-service
    ↓
Storage: MariaDB, MongoDB, Valkey
```

---

## 핵심 규칙

### 1. TDD 필수

```
RED (테스트 작성) → GREEN (최소 구현) → REFACTOR
```

- 모든 코드는 테스트 먼저 작성
- TDD 미준수 시 qa-validator 검증 실패
- 예외: 설정 파일, 단순 DTO, 라이브러리 설정

### 2. Task 상태 관리

| 상태 | 의미 |
|------|------|
| `[ ]` | 대기 |
| `[-]` | 진행 중 |
| `[x]` | 완료 |

### 3. qa-validator 필수 실행

Task 완료 전 반드시 qa-validator 에이전트 실행 필요 (Hooks로 강제됨)

```
코드 완료 → qa-validator 실행 → TaskUpdate(completed) 허용
```

### 4. librarian 활용

의존성/버전 오류가 **3회 이상 반복**되면:
1. librarian 에이전트로 공식 문서 확인
2. Breaking changes, 마이그레이션 가이드 조사
3. 최신 버전 변경사항 확인

### 5. Playwright 화면 검증 (프론트엔드)

프론트엔드 작업 완료 후, 화면에 영향을 주는 변경(UI 생성/수정/삭제)이라면 **Playwright MCP**로 실제 화면을 검증한다.

```
코드 수정 → 단위 테스트 통과 → Playwright로 화면 검증 → 완료
```

- `browser_navigate`로 해당 페이지 접근
- `browser_take_screenshot`으로 시각적 확인
- `browser_console_messages`(level: error)로 런타임 에러 확인
- 네비게이션 흐름이 있으면 전체 플로우(이동 → 뒤로가기 등) 테스트
- 스냅샷/스크린샷에서 기대하는 UI 요소가 표시되는지 확인

---

## 상세 문서 참조

| 주제 | 참조 파일 |
|------|----------|
| PRD 전체 | `docs/PRD.md` |
| 기술 스택 | `docs/prd/02-tech-stack.md` |
| 아키텍처 | `docs/prd/03-architecture.md` |
| 데이터 모델 | `docs/prd/04-data-model.md` |
| API 설계 | `docs/prd/05-api.md` |
| 보안 정책 | `docs/prd/08-requirements.md` |
| Task 관리 | `.claude/skills/task-management/SKILL.md` |
| Git 커밋 | `.claude/skills/git-commit-convention/SKILL.md` |
| PRD 수정 규칙 | `docs/prd/CLAUDE.md` |

---

## Git Commit

### 형식
```
[type](scope) subject
```

### 타입
- `feat`: 새 기능
- `fix`: 버그 수정
- `test`: 테스트 추가
- `refactor`: 리팩토링
- `docs`: 문서 수정

### 커밋 시점
1. qa-validator 검증 통과 후
2. 컴포넌트 task `[x]` 표시 후

---

## Stitch MCP (UI 디자인)

토큰 만료 오류 (`Unauthenticated`, `401`, `Token expired`) 발생 시:

```bash
./scripts/refresh-stitch-token.sh
```

스크립트 실행 후 Claude Code 재시작 필요
