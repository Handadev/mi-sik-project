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
│  front-service (사용자)  │  admin-front-service (관리자)        │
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
│admin-service │  │admin-stats-agt │  │crawler-svc   │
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

이 프로젝트는 Phase 기반 task 관리 시스템을 사용합니다.

### 파일 구조
- `./tasks/task_yyyyMMdd.md`: 루트 task (전체 Phase 진행)
- `./{서비스}/tasks/task_yyyyMMdd.md`: 컴포넌트 task (세부 구현)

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

---

## Git Commit 규칙

### 커밋 시점
- qa-validator 검증 통과 후
- 컴포넌트 task `[x]` 표시 후

### 커밋 메시지 형식
```
Phase N: {컴포넌트명} - {작업 요약}
```

예시:
```
Phase 1: spring-app - Actuator 및 Prometheus 메트릭 설정
Phase 3: monitor-agent - collectors, filters 모듈 구현
```
