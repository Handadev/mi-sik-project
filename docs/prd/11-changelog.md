# 11. 변경 이력

| 버전 | 날짜 | 작성자 | 변경 내용 |
|------|------|--------|----------|
| 1.0.0 | 2025-01-24 | Claude | 초기 문서 작성 |
| 1.1.0 | 2025-01-24 | Claude | admin-front-service 추가, AI 자연어 통계 시스템 상세 설계 |
| 1.1.1 | 2025-01-24 | Claude | 기술 스택 버전 확정 (Spring Boot 4.0.2, Next.js 16+, Naver Maps 단독 사용) |
| 1.2.0 | 2025-01-24 | Claude | 서비스 간 통신 gRPC로 변경, Proto 파일 구조 및 예시 추가 |
| 1.2.1 | 2025-01-24 | Claude | 소셜 로그인 Google 단독 사용으로 변경 |
| 1.2.2 | 2025-01-24 | Claude | 프론트엔드 UI 라이브러리 shadcn/ui 추가 |
| 1.2.3 | 2025-01-24 | Claude | crawler-service Playwright 적용 |
| 1.3.0 | 2025-01-24 | Claude | 크롤링 데이터 중복 감지 및 병합 파이프라인 설계 추가 |
| 1.3.1 | 2025-01-24 | Claude | 크롤링 대상 플랫폼 확정 (미슐랭, 블루리본, 식신) |
| 1.4.0 | 2025-01-25 | Claude | 백엔드 WebFlux 기반 Reactive 스택으로 전환 (crawler-service 제외) |
| 1.5.0 | 2025-01-25 | Claude | matZipCollector 구현 반영: 중복감지 알고리즘 변경 (Redis Geo + JaroWinkler + Levenshtein), MongoDB 스키마 업데이트 |
| 1.5.1 | 2025-01-25 | Claude | crawler-service로 통합 (크롤링 + 데이터 처리), Spring MVC 단일 서비스로 변경 |
| 1.5.2 | 2025-01-25 | Claude | 주소 정규화 로직 추가 (도로명+건물번호 추출), 주소 유사도 임계값 0.95→0.90 변경 |
| 1.6.0 | 2025-01-25 | Claude | 관리자 인증 방식 변경: 소셜 로그인 → 이메일 가입 + Google OTP 2차 인증, admins/admin_login_history 테이블 추가 |
| 1.7.0 | 2025-01-25 | Claude | 프론트엔드 성능 최적화 가이드라인 추가 (Vercel React Best Practices 기반): Bundle Size 최적화, Suspense Boundaries, 병렬 데이터 Fetching, Server Actions 인증, React.cache(), Re-render 최적화 |
| 1.8.0 | 2025-01-25 | Claude | 웹 인터페이스 UX 가이드라인 추가 (Web Interface Guidelines 기반): 접근성(aria-label, 시맨틱 HTML), 포커스 상태, 애니메이션(prefers-reduced-motion), 이미지 크기 명시, 리스트 가상화(@tanstack/react-virtual), URL 상태 반영, 국제화(Intl API) |
| 1.9.0 | 2025-01-25 | Claude | PRD 문서 분리 (섹션별 개별 파일로 분리) |
| 1.10.0 | 2025-01-25 | Claude | 08-requirements.md 보안 섹션 대폭 강화: JWT Access/Refresh Token 정책 상세화 (만료시간, 저장위치, 갱신흐름, 무효화정책), 백엔드 보안 (SQL/NoSQL Injection, Rate Limiting, CORS, Bean Validation), 프론트엔드 보안 (XSS/CSRF 방지, CSP, next-auth 설정), 관리자 추가 보안, 데이터 보안 추가 |
| 1.10.1 | 2025-01-25 | Claude | docs/prd/CLAUDE.md 추가: PRD 문서 관리 규칙 및 변경이력 업데이트 가이드라인 명시. 루트 CLAUDE.md에 docs/prd 참조 추가 |
| 1.10.2 | 2025-01-25 | Claude | 08-requirements.md 관리자 보안: "세션 타임아웃" → "비활성 타임아웃(JWT 기반)"으로 용어 수정. 관리자도 JWT 정책 사용하며 30분 비활성 시 Refresh Token 갱신 거부 방식으로 자동 로그아웃 구현 상세 추가 |
| 1.11.0 | 2025-01-25 | Claude | 서비스 명칭 통일: front-service → me-sik-front-service, crawler-service → crawling-service (02-tech-stack.md, 03-architecture.md, 06-frontend.md, 07-phases.md 수정). 9개 서비스 컴포넌트별 CLAUDE.md 파일 생성 (gateway-service, user-service, restaurant-service, review-service, admin-service, admin-statistics-agent-service, crawling-service, me-sik-front-service, admin-front-service) |
| 1.11.1 | 2025-01-25 | Claude | user-service/CLAUDE.md: 기존 회원 Google 계정 연동 기능 명시 (프로덕션 환경 OAuth 승인 후 활성화). 계정 연동/해제 API 추가, 구현 요구사항 상세화 |
| 1.12.0 | 2025-01-25 | Claude | 전체 프로젝트 Enum 관리 방식 변경: DB ENUM 타입 → VARCHAR + Java Enum. 04-data-model.md, user-service, review-service, admin-service CLAUDE.md 스키마 수정 및 Java Enum 정의 섹션 추가. R2DBC Converter 가이드 포함 |
| 1.13.0 | 2026-01-26 | Claude | 05-api.md 공통 응답 규격 추가 (섹션 5.0): ApiResponse, ApiErrorResponse, PageResponse(Offset 기반), CursorPageResponse(Cursor 기반) 정의. 공통 에러 코드 표, Java 구현 예시, 사용 가이드 포함 |
| 1.14.0 | 2026-01-26 | Claude | 07-phases.md Docker Compose 통합 환경 구성 계획 추가: Phase 1.2 세분화 (1.2.1~1.2.6: docker-compose.yml, Valkey, 환경변수, 네트워크, 프로덕션 오버라이드, 사용가이드), 각 서비스 Phase에 Dockerfile Task 추가 (1.8.1, 2.1.1, 2.4.1, 3.1.1, 4.1.1, 5.1.1, 6.1.1, 6.2.1, 7.1.1), 서비스 포트 정의 테이블 및 Docker 네트워크 구성도 추가 |
| 1.15.0 | 2026-01-26 | Claude | 03-architecture.md 백엔드 공통 패턴 섹션 추가 (3.4): ErrorCode + BusinessException 패턴 정의. 개별 Exception 클래스 대신 Enum 기반 통합 예외 처리 방식 표준화. ErrorCode Enum, BusinessException 클래스, GlobalExceptionHandler 구현 가이드 및 서비스별 확장 방법 포함 |
| 1.16.0 | 2026-01-26 | Claude | 06-frontend.md 데스크톱 우선 반응형으로 전환: 디자인 철학 섹션 추가 (6.0), 반응형 브레이크포인트 정의, 레이아웃 구조 변경 (상단 헤더 + 사이드바), 와이어프레임 전면 재설계 (데스크톱 3단 레이아웃 + 모바일 대응), 컴포넌트 구조 업데이트 (MobileNav 추가) |
| 1.17.0 | 2026-01-26 | Claude | 02-tech-stack.md 테스트 및 의존성 버전 섹션 추가: 백엔드/프론트엔드 테스트 스택 (2.5), 주요 의존성 버전 명시 (2.6) - gRPC 1.68.2, Protobuf 4.29.2, Testcontainers 1.20.4, javax.annotation-api 1.3.2, H3 4.1.1. @ServiceConnection 패턴 가이드 포함 |
| 1.17.1 | 2026-01-28 | Claude | 07-phases.md Phase 8에 Task 8.6 추가: Redis Hash 지도 마커 조회 성능 개선. 현재 구조 문제점 및 대안(단일 Hash, H3 그룹화, 프론트 클러스터링) 정리 |
| 1.17.2 | 2026-01-28 | Claude | 02-tech-stack.md Valkey 성능 최적화 섹션 추가 (2.3.1): 고트래픽 대응을 위한 멀티스레드 I/O 설정 가이드 (io-threads, io-threads-do-reads), 활성화 조건, CPU 코어별 권장값, 기대 효과 포함 |
| 1.18.0 | 2026-02-20 | Claude | CLAUDE.md 계층 관리 체계 도입: doc-worker 에이전트 필수 호출 규칙 추가, 루트 CLAUDE.md 표준 구조 재작성 (저장소 구조, 아키텍처, 에이전트 규칙 섹션 추가), 9개 서비스 컴포넌트 CLAUDE.md 표준 구조화 (빌드 명령, 환경 변수, 코딩 규칙 추가, 미래 예정 사항 제거), 8개 디렉토리 레벨 CLAUDE.md 신규 생성 (restaurant-service/cache, restaurant-service/domain, review-service/event, admin-statistics-agent-service/tool, crawling-service/crawler, crawling-service/batch, me-sik-front-service/components/map, me-sik-front-service/src/lib) |
