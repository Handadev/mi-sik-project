---
name: git-commit-convention
description: Git 커밋 메시지 작성 규칙을 안내합니다. Conventional Commits 기반의 커밋 타입, 메시지 형식, 본문 작성법, Phase 기반 프로젝트에서의 커밋 규칙을 설명합니다. 커밋 메시지 작성법이나 커밋 컨벤션을 알고 싶을 때 사용합니다.
---

# Git Commit Convention

이 프로젝트는 **Conventional Commits** 스타일을 기반으로 한 커밋 컨벤션을 사용합니다.

## 커밋 메시지 형식

```
[type](scope) subject

[body]

[footer]
```

### 구성 요소

| 요소 | 필수 여부 | 설명 |
|------|----------|------|
| `[type]` | **필수** | 커밋의 종류 (대괄호로 감싸기) |
| `(scope)` | 선택 | 변경 범위 - 컴포넌트/서비스명 (소괄호로 감싸기) |
| `subject` | **필수** | 변경 사항 요약 (50자 이내) |
| `body` | 선택 | 상세 설명 (72자 줄바꿈) |
| `footer` | 선택 | Breaking Changes, 이슈 참조 등 |

---

## 커밋 타입 (Type)

### 주요 타입

| 타입 | 설명 | 예시 |
|------|------|------|
| `feat` | 새로운 기능 추가 | 새 API 엔드포인트, 새 UI 컴포넌트 |
| `fix` | 버그 수정 | 오류 수정, 예외 처리 추가 |
| `docs` | 문서 변경 | README, API 문서, 주석 수정 |
| `style` | 코드 스타일 변경 | 포맷팅, 세미콜론, 공백 (로직 변경 없음) |
| `refactor` | 리팩토링 | 기능 변경 없는 코드 개선 |
| `test` | 테스트 관련 | 테스트 추가, 수정, 삭제 |
| `chore` | 빌드/설정 변경 | 의존성 업데이트, CI/CD 설정 |
| `perf` | 성능 개선 | 쿼리 최적화, 캐싱 적용 |

### 기타 타입

| 타입 | 설명 |
|------|------|
| `build` | 빌드 시스템 변경 (Gradle, npm 등) |
| `ci` | CI 설정 변경 (GitHub Actions 등) |
| `revert` | 이전 커밋 되돌리기 |
| `wip` | 작업 진행 중 (임시 커밋, 권장하지 않음) |

---

## Scope (범위)

scope는 변경이 발생한 컴포넌트나 모듈을 명시합니다.

### 이 프로젝트의 주요 Scope

| Scope | 설명 |
|-------|------|
| `user-service` | 사용자 서비스 |
| `restaurant-service` | 맛집 서비스 |
| `review-service` | 리뷰 서비스 |
| `gateway-service` | API 게이트웨이 |
| `admin-service` | 관리자 서비스 |
| `front-service` | 사용자 프론트엔드 |
| `admin-front-service` | 관리자 프론트엔드 |
| `crawler-service` | 크롤러 서비스 |
| `common` | 공통 모듈/라이브러리 |
| `infra` | 인프라/Docker 설정 |
| `docs` | 문서 |

### Scope 작성 규칙

```bash
# scope 포함
[feat](user-service) 회원가입 API 구현
[fix](gateway-service) JWT 토큰 검증 오류 수정

# scope 생략 (전역 변경)
[chore] Gradle 버전 업그레이드
[docs] README 업데이트
```

---

## Subject (제목)

### 작성 규칙

1. **50자 이내**로 작성
2. **마침표(.) 사용 금지**
3. **명령형(imperative)** 어투 사용
4. **첫 글자 소문자** (한글은 예외)

### 올바른 예시

```bash
[feat](user-service) 회원가입 API 구현
[fix](review-service) 리뷰 삭제 시 이미지 미삭제 버그 수정
[refactor](gateway-service) 라우팅 로직 분리
[test](restaurant-service) 검색 API 통합 테스트 추가
```

### 잘못된 예시

```bash
# 마침표 사용 (X)
[feat](user-service) 회원가입 API 구현.

# 과거형 사용 (X)
[feat](user-service) 회원가입 API를 구현했음

# 너무 모호함 (X)
[fix] 버그 수정

# 50자 초과 (X)
[feat](user-service) 사용자 회원가입 API를 구현하고 이메일 인증 기능도 함께 추가함

# 대괄호/소괄호 형식 오류 (X)
feat(user-service) 회원가입 API 구현
[feat] user-service 회원가입 API 구현
```

---

## Body (본문)

### 작성 규칙

1. **72자마다 줄바꿈**
2. **"무엇을"**과 **"왜"**를 설명 (how는 코드에서 확인)
3. 제목과 본문 사이에 **빈 줄** 추가

### 예시

```bash
[fix](user-service) 회원가입 시 중복 이메일 체크 오류 수정

이메일 중복 체크 시 대소문자를 구분하지 않도록 수정.
기존에는 "User@example.com"과 "user@example.com"이
다른 이메일로 처리되어 중복 가입이 가능했음.

- 이메일 비교 시 toLowerCase() 적용
- 기존 데이터 정리를 위한 마이그레이션 스크립트 추가
```

---

## Footer (바닥글)

### Breaking Changes

호환성을 깨는 변경 사항이 있을 때 명시합니다.

```bash
[feat](gateway-service) API 버전 v2 도입

BREAKING CHANGE: /api/v1/* 엔드포인트가 /api/v2/*로 변경됨.
v1 API는 3개월 후 지원 중단 예정.
```

### 이슈 참조

```bash
[fix](review-service) 리뷰 작성 시 500 에러 수정

Closes #123
Related to #456
```

### 참조 키워드

| 키워드 | 동작 |
|--------|------|
| `Closes #N` | 이슈 자동 닫기 |
| `Fixes #N` | 이슈 자동 닫기 |
| `Resolves #N` | 이슈 자동 닫기 |
| `Related to #N` | 이슈 연결 (닫지 않음) |
| `See #N` | 이슈 참조 |

---

## Phase 기반 프로젝트에서의 커밋 규칙

이 프로젝트는 Phase 기반 개발을 사용하므로, Phase 정보를 포함할 수 있습니다.

### 형식

```bash
[type](scope) Phase N - subject
```

### 예시

```bash
[feat](user-service) Phase 1 - 인증 API 구현
[test](user-service) Phase 1 - 인증 API 단위 테스트 추가
[feat](gateway-service) Phase 2 - JWT 검증 필터 적용
```

### 커밋 시점 (필수 순서)

> ⚠️ **CRITICAL**: 아래 순서를 반드시 따라야 합니다. qa-validator 검증 없이 커밋하면 안 됩니다.

```
1. 코드 구현 완료
2. 테스트 작성 및 통과 확인 (./gradlew test)
3. ⭐ qa-validator 에이전트 실행 및 PASS 확인 ⭐
4. 컴포넌트 task 파일 [-] → [x] 표시
5. git commit 수행
6. 루트 task에 commit ID 기록
```

### qa-validator 호출 방법

Task 도구를 사용하여 qa-validator 에이전트를 호출합니다:

```
Task 도구 사용:
- subagent_type: "general-purpose"
- prompt: "Task X.X에 대한 QA 검증 수행..."
```

**qa-validator 검증 항목:**
- Task 요구사항 충족 여부
- 테스트 존재 및 통과 확인
- PRD 문서와 구현 일치
- 보안 요구사항 충족

---

## 커밋 분리 원칙

### 하나의 커밋에 하나의 논리적 변경

```bash
# 잘못된 예시: 여러 변경을 하나의 커밋에
[feat](user-service) 회원가입, 로그인, 비밀번호 변경 API 구현

# 올바른 예시: 각 기능별로 분리
[feat](user-service) 회원가입 API 구현
[feat](user-service) 로그인 API 구현
[feat](user-service) 비밀번호 변경 API 구현
```

### 테스트와 구현 분리 (선택)

```bash
# 방법 1: TDD 사이클마다 커밋
[test](user-service) 회원가입 API 테스트 작성
[feat](user-service) 회원가입 API 구현

# 방법 2: 기능 단위로 통합 커밋 (권장)
[feat](user-service) 회원가입 API 구현 및 테스트 추가
```

---

## 커밋 메시지 예시 모음

### 기능 개발

```bash
[feat](user-service) Phase 1 - 사용자 등록 API 구현
[feat](restaurant-service) 맛집 검색 필터 기능 추가
[feat](front-service) 리뷰 작성 폼 컴포넌트 구현
```

### 버그 수정

```bash
[fix](gateway-service) 토큰 만료 시 500 에러 대신 401 반환
[fix](review-service) 별점 소수점 반올림 오류 수정
[fix](front-service) 무한 스크롤 중복 요청 방지
```

### 리팩토링

```bash
[refactor](user-service) 인증 로직을 AuthService로 분리
[refactor](common) 예외 처리 공통 모듈화
[refactor](gateway-service) 라우팅 설정 YAML 외부화
```

### 테스트

```bash
[test](user-service) 회원가입 유효성 검증 테스트 추가
[test](restaurant-service) 맛집 검색 통합 테스트 작성
[test](e2e) 사용자 플로우 E2E 테스트 추가
```

### 문서

```bash
[docs] API 스펙 문서 업데이트
[docs](user-service) 인증 플로우 다이어그램 추가
[docs] README에 로컬 개발 환경 설정 추가
```

### 설정/빌드

```bash
[chore] Spring Boot 4.0.3으로 업그레이드
[chore](infra) Docker Compose 설정 최적화
[ci] GitHub Actions 캐싱 설정 추가
[build] Gradle 멀티모듈 설정 추가
```

---

## 금지 사항

| 금지 | 이유 |
|------|------|
| 모호한 메시지 (`[fix] 버그 수정`, `[chore] 업데이트`) | 변경 내용 파악 불가 |
| 여러 변경을 하나의 커밋에 포함 | 히스토리 추적 어려움 |
| 커밋 메시지 없는 커밋 | 코드 리뷰/추적 불가 |
| WIP 커밋을 main에 머지 | 불완전한 코드 유입 |
| 커밋 메시지에 민감 정보 포함 | 보안 위험 |

---

## 커밋 전 체크리스트

- [ ] 커밋 타입이 올바른가?
- [ ] scope가 변경 범위를 정확히 반영하는가?
- [ ] subject가 50자 이내인가?
- [ ] subject가 명령형으로 작성되었는가?
- [ ] 하나의 논리적 변경만 포함하는가?
- [ ] Breaking Change가 있다면 footer에 명시했는가?
- [ ] 관련 이슈가 있다면 참조했는가?
