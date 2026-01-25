# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## 프로젝트 개요

claude-mat-zip은 마이크로서비스 아키텍처 기반의 맛집 추천/리뷰 서비스입니다.

## 프로젝트 문서

프로젝트 상세 설계(PRD)는 `docs/prd/` 디렉토리를 참조하세요.

- **목차**: `docs/PRD.md`
- **기술 스택**: `docs/prd/02-tech-stack.md`
- **시스템 아키텍처**: `docs/prd/03-architecture.md`
- **데이터 모델**: `docs/prd/04-data-model.md`
- **API 설계**: `docs/prd/05-api.md`
- **보안 요구사항**: `docs/prd/08-requirements.md`

> PRD 문서 수정 시 반드시 `docs/prd/11-changelog.md` 변경이력을 업데이트하세요.
> 상세 규칙: `docs/prd/CLAUDE.md` 참조

## 아키텍처

### 서비스 구조

| 서비스 | 역할 | 기술 스택 |
|--------|------|-----------|
| `gateway-service` | API 게이트웨이, 요청 라우팅 | WebFlux |
| `user-service` | 사용자 인증/관리 | WebFlux |
| `restaurant-service` | 레스토랑 정보 관리 | WebFlux |
| `review-service` | 리뷰 CRUD | WebFlux |
| `admin-service` | 관리자 기능 | WebFlux |
| `admin-statistics-agent-service` | AI 기반 통계 분석 | WebFlux |
| `crawler-service` | 크롤링 + 데이터 처리/병합 | MVC |

### 크롤링 파이프라인

```
[crawler-service]
    ├─ Playwright 크롤링 → MongoDB temp 컬렉션
    ├─ 데이터 변환 (CP별 Converter)
    ├─ 중복 감지 (Redis Geo + JaroWinkler + Levenshtein)
    ├─ 데이터 병합 → restaurant 컬렉션
    └─ Redis Geospatial 캐시 갱신
```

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
