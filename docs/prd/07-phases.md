# 7. 개발 단계 (Phase)

## Phase 1: 프로젝트 기반 구축
**목표**: 개발 환경 및 기본 인프라 구성

| Task | 설명 | 담당 |
|------|------|------|
| 1.1 | 프로젝트 구조 생성 (모노레포) | 공통 |
| **1.2** | **Docker Compose 환경 구성** | **인프라** |
| 1.2.1 | docker-compose.yml 기본 구조 작성 | 인프라 |
| 1.2.2 | Valkey 서비스 정의 | 인프라 |
| 1.2.3 | 환경 변수 템플릿 (.env.example) | 인프라 |
| 1.2.4 | Docker 네트워크 설정 (matzip-network) | 인프라 |
| 1.2.5 | 프로덕션 오버라이드 (docker-compose.prod.yml) | 인프라 |
| 1.2.6 | Docker 사용 가이드 (README.md) | 인프라 |
| 1.3 | DB 스키마 설계 및 초기화 | 백엔드 |
| 1.4 | Proto 파일 정의 및 공통 모듈 구성 | 백엔드 |
| 1.5 | gRPC 서버/클라이언트 기본 설정 | 백엔드 |
| 1.6 | me-sik-front-service Next.js 프로젝트 초기 설정 | 프론트엔드 |
| 1.7 | admin-front-service Next.js 프로젝트 초기 설정 | 프론트엔드 |
| **1.8** | **Gateway 서비스 기본 구현** | **백엔드** |
| 1.8.1 | gateway-service Dockerfile 작성 + docker-compose 연동 | 인프라 |
| 1.9 | CI/CD 파이프라인 구축 | 인프라 |

### 서비스 포트 정의

| 서비스 | HTTP 포트 | gRPC 포트 |
|--------|-----------|-----------|
| gateway-service | 8080 | - |
| user-service | 8081 | 9091 |
| restaurant-service | 8082 | 9092 |
| review-service | 8083 | 9093 |
| admin-service | 8084 | - |
| admin-statistics-agent-service | 8085 | - |
| crawling-service | 8086 | - |
| me-sik-front-service | 3000 | - |
| admin-front-service | 3001 | - |

### Docker 네트워크 구성

```
matzip-network (bridge)
├── valkey (Docker 내부)
├── gateway-service
├── user-service ─────► host.docker.internal:3306 (MariaDB)
├── restaurant-service ─► host.docker.internal:27017 (MongoDB)
├── review-service ────► host.docker.internal:3306 (MariaDB)
├── admin-service ─────► host.docker.internal:3306 (MariaDB)
├── crawling-service ──► host.docker.internal:27017 (MongoDB)
├── admin-statistics-agent-service
├── me-sik-front-service
└── admin-front-service
```

> **참고**: MariaDB, MongoDB는 Docker 외부에서 별도 실행 (host.docker.internal로 접근)

## Phase 2: 사용자 인증 시스템
**목표**: 회원가입/로그인 기능 완성

| Task | 설명 | 담당 |
|------|------|------|
| **2.1** | **user-service 구현** | **백엔드** |
| 2.1.1 | user-service Dockerfile 작성 + docker-compose 연동 | 인프라 |
| 2.2 | JWT 인증 구현 | 백엔드 |
| 2.3 | OAuth 소셜 로그인 (Google) | 백엔드 |
| **2.4** | **로그인/회원가입 UI** | **프론트엔드** |
| 2.4.1 | me-sik-front-service Dockerfile 작성 + docker-compose 연동 | 인프라 |
| 2.5 | 인증 상태 관리 (next-auth) | 프론트엔드 |
| 2.6 | 프로필 관리 기능 | 풀스택 |

## Phase 3: 레스토랑 핵심 기능
**목표**: 맛집 조회 및 지도 연동

| Task | 설명 | 담당 |
|------|------|------|
| **3.1** | **restaurant-service 구현** | **백엔드** |
| 3.1.1 | restaurant-service Dockerfile 작성 + docker-compose 연동 | 인프라 |
| 3.2 | MongoDB 레스토랑 스키마 | 백엔드 |
| 3.3 | 위치 기반 검색 API | 백엔드 |
| 3.4 | 지도 컴포넌트 구현 | 프론트엔드 |
| 3.5 | 레스토랑 목록/상세 UI | 프론트엔드 |
| 3.6 | 검색 및 필터 기능 | 풀스택 |

## Phase 4: 리뷰 시스템
**목표**: 리뷰 CRUD 및 평점 시스템

| Task | 설명 | 담당 |
|------|------|------|
| **4.1** | **review-service 구현** | **백엔드** |
| 4.1.1 | review-service Dockerfile 작성 + docker-compose 연동 | 인프라 |
| 4.2 | 이미지 업로드 (S3/로컬) | 백엔드 |
| 4.3 | 평점 집계 로직 | 백엔드 |
| 4.4 | 리뷰 작성/목록 UI | 프론트엔드 |
| 4.5 | 좋아요/신고 기능 | 풀스택 |
| 4.6 | 즐겨찾기 기능 | 풀스택 |

## Phase 5: 크롤링 및 데이터 수집
**목표**: Playwright 기반 외부 데이터 수집 + 데이터 처리/병합 (단일 crawling-service, Spring MVC 기반)

| Task | 설명 | 담당 |
|------|------|------|
| **5.1** | **crawling-service 기본 구조 구현 (Spring MVC)** | **백엔드** |
| 5.1.1 | crawling-service Dockerfile 작성 + docker-compose 연동 | 인프라 |
| 5.2 | Playwright 환경 설정 (헤드리스 브라우저) | 백엔드 |
| 5.3 | 크롤링 대상 사이트 분석 및 셀렉터 정의 | 백엔드 |
| 5.4 | 플랫폼별 크롤러 구현 (블루리본, 식신, 미슐랭) | 백엔드 |
| 5.5 | temp 컬렉션 저장 로직 구현 | 백엔드 |
| 5.6 | CP별 DTO 정의 (BlueRibbon, SikSin, Michelin) | 백엔드 |
| 5.7 | Restaurant 통합 엔티티 설계 | 백엔드 |
| 5.8 | CP별 Converter 구현 (데이터 변환) | 백엔드 |
| 5.9 | DataSetService 구현 (컬렉션 동기화) | 백엔드 |
| 5.10 | Redis Geospatial 설정 및 Repository | 백엔드 |
| 5.11 | 중복 감지 알고리즘 (Geo + JaroWinkler + Levenshtein) | 백엔드 |
| 5.12 | MergeDataService 구현 (수동 병합 API) | 백엔드 |
| 5.13 | H3 인덱스 생성 로직 | 백엔드 |
| 5.14 | Bulk Write 배치 처리 (1000개 단위) | 백엔드 |
| 5.15 | 배치 스케줄러 구현 (Spring Batch) | 백엔드 |

## Phase 6: 관리자 시스템
**목표**: 관리자 대시보드 및 관리 기능 (이메일 + OTP 2차 인증)

| Task | 설명 | 담당 |
|------|------|------|
| **6.1** | **admin-service 기본 구조 구현** | **백엔드** |
| 6.1.1 | admin-service Dockerfile 작성 + docker-compose 연동 | 인프라 |
| **6.2** | **admin-front-service 레이아웃 및 라우팅** | **프론트엔드** |
| 6.2.1 | admin-front-service Dockerfile 작성 + docker-compose 연동 | 인프라 |
| 6.3 | 관리자 회원가입 (이메일 + 비밀번호) | 백엔드 |
| 6.4 | 이메일 인증 기능 (인증 링크 발송) | 백엔드 |
| 6.5 | OTP 등록 API (Secret 생성, QR코드 반환) | 백엔드 |
| 6.6 | OTP 검증 API (TOTP 알고리즘) | 백엔드 |
| 6.7 | 2단계 로그인 API (비밀번호 → OTP → JWT) | 백엔드 |
| 6.8 | OTP 복구 기능 (이메일 기반 재등록) | 백엔드 |
| 6.9 | 회원가입/로그인 UI (OTP 입력, QR코드 표시) | 프론트엔드 |
| 6.10 | 대시보드 UI (서비스 현황) | 프론트엔드 |
| 6.11 | 사용자 관리 UI (목록/상세/상태변경) | 풀스택 |
| 6.12 | 레스토랑 관리 UI | 풀스택 |
| 6.13 | 리뷰 관리 UI | 풀스택 |
| 6.14 | 신고 처리 시스템 | 풀스택 |

## Phase 7: AI 통계 및 추천
**목표**: Claude API 기반 자연어 통계 분석 시스템

| Task | 설명 | 담당 |
|------|------|------|
| **7.1** | **admin-statistics-agent-service 기본 구조** | **백엔드** |
| 7.1.1 | admin-statistics-agent-service Dockerfile 작성 + docker-compose 연동 | 인프라 |
| 7.2 | Claude API 연동 (Tool Use 설정) | 백엔드 |
| 7.3 | 통계 Tool 구현 (getRestaurantRanking 등) | 백엔드 |
| 7.4 | 각 서비스 연동 API (gRPC) | 백엔드 |
| 7.5 | 차트 스펙 변환 로직 | 백엔드 |
| 7.6 | AI 통계 질의 UI (QueryInput) | 프론트엔드 |
| 7.7 | 동적 차트 렌더러 (DynamicChart) | 프론트엔드 |
| 7.8 | 질의 히스토리 및 추천 질문 | 프론트엔드 |
| 7.9 | 에러 핸들링 및 로딩 상태 | 풀스택 |
| 7.10 | 개인화 추천 UI (사용자 서비스) | 프론트엔드 |

## Phase 8: 최적화 및 배포
**목표**: 성능 최적화 및 프로덕션 배포

| Task | 설명 | 담당 |
|------|------|------|
| 8.1 | 성능 최적화 (캐싱, 쿼리) | 풀스택 |
| 8.2 | 보안 강화 | 백엔드 |
| 8.3 | 모니터링 시스템 구축 | 인프라 |
| 8.4 | 부하 테스트 | QA |
| 8.5 | 프로덕션 배포 | 인프라 |
| 8.6 | Redis Hash 지도 마커 조회 성능 개선 | 백엔드 |

### 8.6 Redis Hash 지도 마커 조회 성능 개선

**현재 구조**: `restaurant:marker:{id}` 형태로 개별 Hash 키 사용

**문제점**: 지도에서 수천 개 마커를 한 번에 조회 시 비효율적
- Redis Geo로 ID 목록 조회 → 각 ID별 Hash 조회 (Pipeline 사용)
- Pipeline으로 수백 개는 괜찮지만, 수천 개는 성능 저하 가능

**검토할 대안**:
| 방식 | 구조 | 장점 | 단점 |
|------|------|------|------|
| 단일 Hash | `restaurant:markers` → field=id, value=JSON | HMGET 한 번에 조회 | 큰 Hash 성능 저하 |
| H3 그룹화 | `restaurant:markers:h3:{index}` | 영역별 일괄 조회 | 구현 복잡 |
| 프론트 클러스터링 | 현재 유지 + 줌 레벨별 클러스터링 | 조회 수 자체를 줄임 | 프론트 의존 |
