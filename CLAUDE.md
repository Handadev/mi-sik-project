# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## 프로젝트 개요

**claude-mat-zip**은 마이크로서비스 아키텍처 기반의 맛집 추천/리뷰 서비스입니다.

| 항목 | 내용 |
|------|------|
| **서비스 유형** | 위치 기반 맛집 검색 + 리뷰 플랫폼 |
| **아키텍처** | 마이크로서비스 (7개 서비스) |
| **프론트엔드** | Next.js 16+, TypeScript, Tailwind CSS |
| **백엔드** | Spring Boot 4.0.2, WebFlux, gRPC |
| **데이터베이스** | MariaDB, MongoDB, Valkey |
| **인증** | JWT (Access/Refresh Token), Google OAuth, OTP (관리자) |

## 서비스 구성

```
┌─────────────────────────────────────────────────────────────────┐
│ me-sik-front-service (사용자) │ admin-front-service (관리자)     │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                      gateway-service                             │
│            JWT 인증 · 라우팅 · Rate Limiting                      │
└─────────────────────────────────────────────────────────────────┘
                              │
        ┌─────────────────────┼─────────────────────┐
        ▼                     ▼                     ▼
┌──────────────┐  ┌────────────────┐  ┌──────────────┐
│ user-service │  │restaurant-svc  │  │review-service│
└──────────────┘  └────────────────┘  └──────────────┘
        │                     │                     │
        ▼                     ▼                     ▼
┌──────────────┐  ┌────────────────┐  ┌──────────────┐
│admin-service │  │admin-stats-agt │  │crawling-svc  │
└──────────────┘  └────────────────┘  └──────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│         MariaDB  │  MongoDB  │  Valkey (Redis)                  │
└─────────────────────────────────────────────────────────────────┘
```

> **상세 설계는 `docs/prd/` 디렉토리를 참조하세요.**

---

## 프로젝트 문서 (중요)

프로젝트의 모든 상세 설계는 **`docs/prd/`** 에 있습니다.

| 문서 | 경로 | 내용 |
|------|------|------|
| **목차** | `docs/PRD.md` | 전체 문서 목차 |
| 기술 스택 | `docs/prd/02-tech-stack.md` | 프론트엔드, 백엔드, DB, 인프라 |
| 아키텍처 | `docs/prd/03-architecture.md` | 서비스 구조, gRPC, 크롤링 파이프라인 |
| 데이터 모델 | `docs/prd/04-data-model.md` | MariaDB, MongoDB, Valkey 스키마 |
| API 설계 | `docs/prd/05-api.md` | REST API 엔드포인트 |
| 프론트엔드 | `docs/prd/06-frontend.md` | 페이지 구조, 컴포넌트, 성능 최적화 |
| 개발 단계 | `docs/prd/07-phases.md` | Phase 1~8 개발 일정 |
| **보안** | `docs/prd/08-requirements.md` | JWT 정책, 프론트/백엔드 보안, 비활성 타임아웃 |

> **⚠️ 코드 작성 전 반드시 해당 문서를 확인하세요.**
>
> PRD 문서 수정 시 `docs/prd/11-changelog.md` 변경이력을 업데이트하세요.
> 상세 규칙: `docs/prd/CLAUDE.md` 참조

---

## Task 관리

이 프로젝트는 **날짜 + 순번 기반** task 관리 시스템을 사용합니다.

### 파일 명명 규칙

```
task_yyyyMMdd_NN_작업대제목.md
       │       │      │
       │       │      └── 작업 대제목 (예: phase4, hotfix-login)
       │       └── 순번: 같은 날 task 추가 시 01, 02, 03... 증가
       └── 날짜: 20260127 형식
```

**예시:**
- `task_20260127_01_phase4.md` - 1월 27일 첫 번째 task (Phase 4)
- `task_20260127_02_bugfix-auth.md` - 1월 27일 두 번째 task (인증 버그 수정)

### 파일 구조
- `./tasks/task_yyyyMMdd_NN_제목.md`: 루트 task (전체 진행)
- `./{서비스}/tasks/task_yyyyMMdd_NN_제목.md`: 컴포넌트 task (세부 구현)

### 작업 흐름
1. 루트 task 확인 → 진행할 Phase/컴포넌트 파악
2. 컴포넌트 task에서 `[ ]` → `[-]` 변경
3. 코드 작업 수행
4. `qa-validator` 에이전트로 검증
5. 컴포넌트 task `[-]` → `[x]` 변경
6. git commit 수행
7. 루트 task `[x]` 표시 + commit ID 기록

상세 규칙: `.claude/skills/task-management/SKILL.md` 참조

---

## TDD 개발 규칙 (필수)

**모든 task 구현은 TDD(Test-Driven Development) 방식을 따릅니다.**

### TDD 사이클

```
┌─────────────────────────────────────────────────────────┐
│  1. RED    →  2. GREEN  →  3. REFACTOR  →  반복        │
│  (테스트 작성)  (구현)       (리팩토링)                   │
└─────────────────────────────────────────────────────────┘
```

### 작업 순서

1. **테스트 먼저 작성** (Red)
   - 구현할 기능의 테스트 코드를 먼저 작성
   - 테스트 실행 → 실패 확인 (빨간색)

2. **최소 구현** (Green)
   - 테스트를 통과하는 최소한의 코드 작성
   - 테스트 실행 → 성공 확인 (녹색)

3. **리팩토링** (Refactor)
   - 코드 품질 개선 (중복 제거, 네이밍 개선 등)
   - 테스트가 여전히 통과하는지 확인

### 테스트 도구

| 영역 | 도구 |
|------|------|
| **백엔드 (WebFlux)** | JUnit 5, WebTestClient, StepVerifier |
| **백엔드 (MVC)** | JUnit 5, MockMvc, Mockito |
| **프론트엔드** | Jest, React Testing Library |
| **E2E** | Playwright |

### 테스트 커버리지 기준

| 영역 | 최소 커버리지 |
|------|--------------|
| 비즈니스 로직 | 80% 이상 |
| API 엔드포인트 | 100% |
| 유틸리티 함수 | 90% 이상 |

### 예외 사항

다음의 경우에만 TDD 순서를 생략할 수 있습니다:
- 설정 파일 (application.yml, next.config.js 등)
- 단순 DTO/Entity 클래스 (로직 없는 경우)
- 외부 라이브러리 설정 코드

> **⚠️ TDD를 따르지 않은 코드는 qa-validator 검증에서 실패합니다.**

---

## Claude Code Hooks

qa-validator 실행을 강제하기 위한 hooks가 설정되어 있습니다.

### 설정 파일

| 파일 | 설명 |
|------|------|
| `.claude/settings.json` | Hooks 설정 |
| `.claude/hooks/validate-task-completion.py` | Task 완료 전 qa-validator 검증 확인 |
| `.claude/hooks/mark-qa-validated.py` | qa-validator 실행 완료 플래그 생성 |

### 동작 방식

1. **TaskUpdate 호출 시** (PreToolUse hook)
   - status가 "completed"로 변경되는 경우
   - `.qa-validated` 플래그 파일 존재 여부 확인
   - 플래그가 없으면 **차단** 및 경고 메시지 출력

2. **Task 도구 실행 후** (PostToolUse hook)
   - description/prompt에 "qa-validator" 키워드 포함 시
   - `.qa-validated` 플래그 파일 생성
   - Task 완료가 가능해짐

### 강제 흐름

```
코드 작업 완료 → qa-validator 실행 → 플래그 생성 → TaskUpdate(completed) 허용
```

> **참고**: hooks를 우회하려면 `.claude/.qa-validated` 파일을 수동으로 생성할 수 있습니다.

---

## 에이전트 활용

### qa-validator
작업 완료 후 품질 검증에 사용:
- 코드 구현이 task 요구사항과 일치하는지 확인
- 테스트 존재 여부 및 통과 확인
- 멀티 컴포넌트 시스템 통합 검증

### librarian
오픈소스 라이브러리 조사에 사용:
- 공식 문서 검색 (Context7)
- GitHub 코드 검색 (grep_app)
- 구현 예제 및 베스트 프랙티스 조사

> **⚠️ 의존성/버전 이슈 발생 시 필수 사용**
>
> 의존성 해결 오류, 버전 호환성 문제, 라이브러리 설정 오류가 **3번 이상 반복**될 경우:
> 1. 즉시 librarian 에이전트를 사용하여 공식 문서 확인
> 2. 해당 프레임워크/라이브러리의 최신 버전 변경사항 조사
> 3. Breaking changes, 마이그레이션 가이드 확인
>
> 예시: `spring-boot-starter-aop` → Spring Boot 4.0에서 `spring-boot-starter-aspectj`로 변경됨

---

## Git Commit 규칙

### 커밋 시점
- qa-validator 검증 통과 후
- 컴포넌트 task `[x]` 표시 후

### 커밋 메시지 형식
```
[type](scope) subject
```

예시:
```
[feat](user-service) Phase 1 - 인증 API 구현
[fix](gateway-service) JWT 토큰 검증 오류 수정
[test](restaurant-service) 검색 API 통합 테스트 추가
```

상세 규칙: `.claude/skills/git-commit-convention/SKILL.md` 참조

---

## Stitch MCP (UI 디자인 생성)

Google Stitch MCP를 사용하여 AI 기반 UI 디자인을 생성할 수 있습니다.

### 토큰 만료 오류 발생 시

Stitch MCP 사용 중 다음과 같은 인증 오류가 발생하면:
- `Unauthenticated`
- `401 Unauthorized`
- `Token expired`

**즉시 토큰 갱신 스크립트를 실행하세요:**

```bash
./scripts/refresh-stitch-token.sh
```

스크립트 실행 후 Claude Code를 재시작해야 합니다.

### 사용 가능한 도구

| 도구 | 설명 |
|------|------|
| `create_project` | 새 UI 프로젝트 생성 |
| `list_projects` | 프로젝트 목록 조회 |
| `generate_screen_from_text` | 텍스트 프롬프트로 디자인 생성 |
