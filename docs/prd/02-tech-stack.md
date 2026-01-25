# 2. 기술 스택

## 2.1 프론트엔드

### 2.1.1 사용자 서비스 (front-service)
| 기술 | 용도 |
|------|------|
| Next.js 16+ | React 기반 풀스택 프레임워크 |
| TypeScript | 타입 안정성 |
| Tailwind CSS | 스타일링 |
| shadcn/ui | UI 컴포넌트 라이브러리 |
| React Query (TanStack Query) | 서버 상태 관리 |
| Zustand | 클라이언트 상태 관리 |
| @tanstack/react-virtual | 리스트 가상화 (50개 이상 목록) |
| Naver Maps API | 지도 렌더링 |
| next-auth | 인증 관리 |

### 2.1.2 관리자 서비스 (admin-front-service)
| 기술 | 용도 |
|------|------|
| Next.js 16+ | React 기반 풀스택 프레임워크 |
| TypeScript | 타입 안정성 |
| Tailwind CSS | 스타일링 |
| shadcn/ui | UI 컴포넌트 라이브러리 |
| React Query (TanStack Query) | 서버 상태 관리 |
| @tanstack/react-virtual | 리스트 가상화 (사용자/리뷰 목록) |
| Recharts / ECharts | 동적 차트 렌더링 |
| Monaco Editor | 고급 텍스트 입력 (선택) |

> **Note**: 관리자 인증은 소셜 로그인 대신 **이메일 가입 + Google OTP 2차 인증** 방식을 사용합니다. 프론트엔드에서 QR코드 표시 및 OTP 입력 UI를 구현합니다.

## 2.2 백엔드 (마이크로서비스)

### 2.2.1 공통 기술 스택 (WebFlux 기반)
| 기술 | 용도 |
|------|------|
| Java 21+ | 메인 언어 |
| Spring Boot 4.0.2 | 애플리케이션 프레임워크 |
| Spring WebFlux | Reactive 웹 프레임워크 |
| Spring Cloud Gateway | API 게이트웨이 (Reactive 기반) |
| Spring Security Reactive + JWT | 인증/인가 |
| Spring Data R2DBC | MariaDB Reactive 연동 |
| Spring Data MongoDB Reactive | MongoDB Reactive 연동 |
| Spring Data Redis Reactive (Valkey) | 캐시 Reactive 연동 |
| Resilience4j | 서킷 브레이커, 재시도 |
| gRPC + Protocol Buffers | 서비스 간 통신 |
| grpc-spring-boot-starter | Spring gRPC 통합 |
| Project Reactor | Reactive Streams 구현체 (Mono/Flux) |

### 2.2.2 crawling-service 전용 (MVC 기반)
| 기술 | 용도 |
|------|------|
| Spring Web MVC | 동기식 웹 프레임워크 |
| Spring Data MongoDB | MongoDB 연동 (크롤링 데이터 저장) |
| Spring Data Redis | Redis Geospatial 연동 (중복 감지) |
| Spring Batch | 배치 작업 스케줄링 |
| Playwright (Java) | 웹 크롤링 |
| java-string-similarity | 문자열 유사도 비교 (JaroWinkler, NormalizedLevenshtein) |
| Uber H3 | 지리공간 Hexagonal 인덱싱 |

> **Note**: crawling-service는 Playwright 크롤링부터 데이터 변환, 중복 감지, 병합까지 모든 데이터 수집/처리 기능을 담당합니다. Playwright의 동기적 API 특성과 배치 작업의 순차적 처리 요구사항으로 Spring MVC 방식을 사용합니다.

## 2.3 데이터베이스
| DB | 용도 | 저장 데이터 |
|----|------|------------|
| MariaDB | RDBMS | 사용자, 리뷰, 즐겨찾기, 인증 정보 |
| MongoDB | Document DB | 레스토랑 상세 정보, 메뉴, 크롤링 정제 데이터 |
| Valkey | In-Memory Cache | 세션, 캐시, 크롤링 원본 데이터, 실시간 검색어 |

## 2.4 인프라
| 기술 | 용도 |
|------|------|
| Docker & Docker Compose | 컨테이너화 |
| Kubernetes (선택) | 오케스트레이션 |
| Nginx | 리버스 프록시, 로드 밸런서 |
| GitHub Actions | CI/CD |

## 2.5 모니터링 & 로깅
| 기술 | 용도 |
|------|------|
| Prometheus | 메트릭 수집 |
| Grafana | 시각화 대시보드 |
| Loki | 로그 집계 |
| Jaeger / Zipkin | 분산 추적 |
