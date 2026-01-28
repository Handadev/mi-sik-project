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
| javax.annotation-api | gRPC 생성 코드 @Generated 어노테이션 |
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

### 2.3.1 Valkey 성능 최적화 (고트래픽 대응)

Valkey 8.0은 향상된 비동기 I/O 스레딩을 지원합니다. 트래픽 증가 시 아래 설정을 적용하여 성능을 개선할 수 있습니다.

#### 멀티스레드 I/O 활성화 조건

| 조건 | 기준 |
|------|------|
| 동시 연결 수 | 1,000개 이상 |
| 초당 요청 수 | 10,000+ RPS |
| CPU 코어 | 4개 이상 |

> **Note**: 개발 환경(256MB)에서는 효과가 미미합니다. 프로덕션 환경에서 트래픽 모니터링 후 네트워크 I/O 병목 발생 시 활성화를 권장합니다.

#### 설정 방법

```yaml
# docker-compose.yml
valkey:
  image: valkey/valkey:8.0-alpine
  command: >
    valkey-server
    --io-threads 4                # I/O 스레드 수
    --io-threads-do-reads yes     # 읽기 작업 멀티스레딩
    # ... 기존 설정
```

#### 권장 io-threads 값

| CPU 코어 | io-threads | 예상 환경 |
|----------|------------|-----------|
| 4 코어 | 2~3 | 소규모 프로덕션 |
| 8 코어 | 4 | 중규모 프로덕션 |
| 16 코어 | 6~8 | 대규모 프로덕션 |

#### 기대 효과 (Valkey 8.0 벤치마크)

- 처리량: 360K → 1.19M RPS (230% 향상)
- 평균 지연: 1.792ms → 0.542ms (69.8% 감소)

> **참고**: 명령어 실행은 여전히 싱글 스레드로 처리되며, I/O 작업(네트워크 읽기/쓰기)만 병렬화됩니다. 이는 Redis/Valkey의 원자성 보장을 위한 설계입니다.

## 2.4 인프라
| 기술 | 용도 |
|------|------|
| Docker & Docker Compose | 컨테이너화 |
| Kubernetes (선택) | 오케스트레이션 |
| Nginx | 리버스 프록시, 로드 밸런서 |
| GitHub Actions | CI/CD |

## 2.5 테스트

### 2.5.1 백엔드 테스트 (Java)
| 기술 | 버전 | 용도 |
|------|------|------|
| JUnit 5 | - | 단위 테스트 프레임워크 |
| WebTestClient | - | WebFlux 통합 테스트 |
| StepVerifier | - | Reactive 스트림 테스트 |
| Testcontainers | 1.20.4 | 컨테이너 기반 통합 테스트 |
| spring-boot-testcontainers | - | Spring Boot + Testcontainers 자동 연동 |

> **Note**: Testcontainers 사용 시 `@ServiceConnection` 어노테이션으로 컨테이너와 Spring Boot를 자동 연동합니다. `@DynamicPropertySource` 대신 권장됩니다.

### 2.5.2 프론트엔드 테스트 (TypeScript)
| 기술 | 용도 |
|------|------|
| Jest | 단위 테스트 프레임워크 |
| React Testing Library | 컴포넌트 테스트 |
| Playwright | E2E 테스트 |

## 2.6 주요 의존성 버전

### 2.6.1 백엔드 (build.gradle)
```groovy
ext {
    grpcVersion = '1.68.2'
    protobufVersion = '4.29.2'
    testcontainersVersion = '1.20.4'
}

dependencies {
    // gRPC
    implementation "io.grpc:grpc-netty-shaded:${grpcVersion}"
    implementation "io.grpc:grpc-protobuf:${grpcVersion}"
    implementation "io.grpc:grpc-stub:${grpcVersion}"
    implementation 'net.devh:grpc-spring-boot-starter:3.1.0.RELEASE'

    // gRPC 생성 코드용 (javax.annotation.Generated)
    implementation 'javax.annotation:javax.annotation-api:1.3.2'

    // Protobuf
    implementation "com.google.protobuf:protobuf-java:${protobufVersion}"

    // H3 (지리공간 인덱싱)
    implementation 'com.uber:h3:4.1.1'

    // Test
    testImplementation 'org.springframework.boot:spring-boot-starter-test'
    testImplementation 'org.springframework.boot:spring-boot-testcontainers'
    testImplementation 'io.projectreactor:reactor-test'
    testImplementation "org.testcontainers:testcontainers:${testcontainersVersion}"
    testImplementation "org.testcontainers:junit-jupiter:${testcontainersVersion}"

    // DB별 Testcontainers
    testImplementation "org.testcontainers:mariadb:${testcontainersVersion}"   // user-service, review-service
    testImplementation "org.testcontainers:mongodb:${testcontainersVersion}"   // restaurant-service
}
```

### 2.6.2 Testcontainers 사용 패턴

```java
// Spring Boot 4.x 권장 패턴: @ServiceConnection
@SpringBootTest
@Testcontainers
class RepositoryTest {

    @Container
    @ServiceConnection
    static MongoDBContainer mongoDBContainer = new MongoDBContainer("mongo:7.0");

    // @DynamicPropertySource 불필요 - @ServiceConnection이 자동 처리
}
```

> **Note**: `@ServiceConnection`은 Spring Boot 3.1+에서 지원되며, Testcontainers와 Spring Boot의 자동 연결을 제공합니다. 기존 `@DynamicPropertySource` 방식보다 간결하고 오류 발생 가능성이 낮습니다.

## 2.7 모니터링 & 로깅
| 기술 | 용도 |
|------|------|
| Prometheus | 메트릭 수집 |
| Grafana | 시각화 대시보드 |
| Loki | 로그 집계 |
| Jaeger / Zipkin | 분산 추적 |
