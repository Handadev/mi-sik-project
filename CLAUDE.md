# CLAUDE.md

## 프로젝트 개요

**claude-mat-zip** - 마이크로서비스 기반 맛집 추천/리뷰 서비스

## 기술 스택

| 계층 | 기술 |
|------|------|
| 프론트엔드 | Next.js 16+, TypeScript, Tailwind CSS, shadcn/ui |
| 백엔드 | Spring Boot 4.0.2, WebFlux (Reactive), gRPC |
| 데이터베이스 | MariaDB (R2DBC), MongoDB (Reactive), Valkey |
| 인증 | JWT RS256, Google OAuth, OTP/TOTP (관리자) |

## 저장소 구조

```
claude-mat-zip/
├── gateway-service/                  포트 8080 - API 게이트웨이
├── user-service/                     포트 8081/9091 - 사용자/인증
├── restaurant-service/               포트 8082/9092 - 맛집/위치
├── review-service/                   포트 8083/9093 - 리뷰/평점
├── admin-service/                    포트 8084 - 관리자
├── admin-statistics-agent-service/   포트 8085 - AI 통계
├── crawling-service/                 포트 8086 - 크롤링
├── me-sik-front-service/             포트 3000 - 사용자 웹
├── admin-front-service/              포트 3001 - 관리자 웹
├── tasks/                            루트 Task 파일
└── docs/prd/                         PRD 문서
```

## 아키텍처

### 서비스 흐름

```
Frontend (3000, 3001)
    ↓ HTTP
Gateway (8080) → JWT 검증, Rate Limiting, 라우팅
    ↓ HTTP
Backend Services
    user-service    (8081) → MariaDB, Valkey
    restaurant-svc  (8082) → MongoDB, Valkey
    review-service  (8083) → MariaDB, Valkey
    admin-service   (8084) → MariaDB
    ai-stats-agent  (8085) → MariaDB, Claude API
    crawling-svc    (8086) → MongoDB, Redis
    ↕ gRPC
서비스 간 통신 (gRPC Reactor stubs)
```

### gRPC 통신 패턴

```java
// gRPC 서버: ReactorXxxServiceGrpc.XxxServiceImplBase 확장
@GrpcService
public class XxxGrpcServer extends ReactorXxxServiceGrpc.XxxServiceImplBase {
    public Mono<Response> method(Mono<Request> request) { ... }
}

// gRPC 클라이언트: ReactorXxxServiceGrpc.ReactorXxxServiceStub 주입
stub.method(Mono.just(request)).flatMap(...)
```

### 인증 흐름

```
일반 사용자: 이메일/비밀번호 or Google OAuth
    → Access Token (15분, 메모리) + Refresh Token (7일, httpOnly Cookie)

관리자: 이메일/비밀번호 → tempToken → OTP 6자리
    → Access Token (30분) + Refresh Token (1일)
```

## 작업 관리 규칙

### Task 파일 위치

| 구분 | 경로 |
|------|------|
| 루트 Task | `./tasks/task_yyyyMMdd_NN_제목.md` |
| 서비스 Task | `./{서비스}/tasks/task_yyyyMMdd_NN_제목.md` |

### Task 상태

| 상태 | 의미 |
|------|------|
| `[ ]` | 대기 |
| `[-]` | 진행 중 |
| `[x]` | 완료 |

### 작업 흐름

```
Task [ ]→[-] → TDD 구현 → qa-validator → [-]→[x] → doc-worker → 커밋
```

### TDD 필수

```
RED (테스트 작성) → GREEN (최소 구현) → REFACTOR
```

예외: 설정 파일, 단순 DTO, 라이브러리 설정

## 커밋 컨벤션

```
[type](scope) subject
```

| 타입 | 설명 |
|------|------|
| `feat` | 새 기능 |
| `fix` | 버그 수정 |
| `test` | 테스트 추가 |
| `refactor` | 리팩토링 |
| `docs` | 문서 수정 |

커밋 시점: qa-validator 통과 + doc-worker 실행 후

## 에이전트 호출 규칙

| 에이전트 | 호출 시점 | 역할 |
|----------|----------|------|
| **qa-validator** | task `[-]` → `[x]` 전 (필수) | 코드 품질 검증 |
| **doc-worker** | task `[x]` 완료 후, 커밋 전 (필수) | CLAUDE.md 계층 정리 |
| **librarian** | 의존성/버전 오류 3회 이상 반복 시 | 공식 문서 조사 |

### doc-worker 호출 조건

- 새로운 파일/패키지가 추가되었을 때
- 아키텍처나 패턴이 변경되었을 때
- Phase가 완료되었을 때

### Playwright 화면 검증 (프론트엔드)

프론트엔드 UI 변경 시:
```
코드 수정 → 단위 테스트 통과 → Playwright MCP 화면 검증 → 완료
```

- `browser_navigate` → `browser_take_screenshot` → `browser_console_messages` (level: error)

## 참조 문서

| 주제 | 파일 |
|------|------|
| 서비스별 세부 사항 | `./{서비스}/CLAUDE.md` |
| PRD 전체 | `docs/PRD.md` |
| 기술 스택 | `docs/prd/02-tech-stack.md` |
| 아키텍처 | `docs/prd/03-architecture.md` |
| 데이터 모델 | `docs/prd/04-data-model.md` |
| API 설계 | `docs/prd/05-api.md` |
| PRD 수정 규칙 | `docs/prd/CLAUDE.md` |
| Task 관리 | `.claude/skills/task-management/SKILL.md` |
| Git 커밋 | `.claude/skills/git-commit-convention/SKILL.md` |

### Stitch MCP (UI 디자인)

토큰 만료 오류 발생 시:
```bash
./scripts/refresh-stitch-token.sh
```
