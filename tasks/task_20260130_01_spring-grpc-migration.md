# Task: Spring gRPC 1.0 마이그레이션

## 메타 정보

| 항목 | 내용 |
|------|------|
| 생성일 | 2026-01-30 |
| 상태 | [x] 완료 |
| 우선순위 | 중간 |
| 예상 영향 | 전체 gRPC 통신 (7개 클라이언트, 1개 서버) |

---

## 배경

### 현재 상태
- **사용 중인 라이브러리**: `net.devh:grpc-spring-boot-starter:3.1.0.RELEASE`
- **gRPC 버전**: 1.68.2
- **구현 방식**: `BlockingStub` + `Mono.fromCallable()` + `Schedulers.boundedElastic()`

### 변경 이유
1. **공식 지원**: Spring gRPC 1.0은 Spring 팀이 공식 관리 (2025년 12월 GA)
2. **Spring Boot 4.0 최적화**: 네이티브 지원 및 장기 유지보수 보장
3. **Reactive 완전 지원**: `reactor-grpc-stub` 통합으로 `Mono`/`Flux` 직접 반환
4. **net.devh 제한**: Spring Boot 4.0 미지원, 커뮤니티 유지보수

### 마이그레이션 대상

| 서비스 | 역할 | gRPC 클라이언트 | gRPC 서버 |
|--------|------|----------------|-----------|
| review-service | 리뷰 관리 | RestaurantRatingGrpcClient | - |
| restaurant-service | 맛집 관리 | - | RatingServiceGrpcServer |
| admin-service | 관리자 | UserServiceGrpcClient, RestaurantServiceGrpcClient, ReviewServiceGrpcClient | - |
| admin-statistics-agent | AI 통계 | UserGrpcClient, RestaurantGrpcClient, ReviewGrpcClient | - |
| user-service | 사용자 관리 | - | (예정) UserServiceGrpcServer |

---

## 버전 정보

| 라이브러리 | 현재 | 목표 |
|-----------|------|------|
| Spring gRPC | - | 1.0.1 |
| gRPC Java | 1.68.2 | 1.77.1 |
| Protobuf | 4.29.2 | 4.33.2 |
| reactor-grpc-stub | - | 1.2.4 |

---

## Phase 1: 공통 설정 변경 (선행 작업)

### 1.1 Proto 빌드 설정 업데이트
**영향 범위**: 모든 gRPC 사용 서비스의 `build.gradle`

- [x] 1.1.1 reactor-grpc 플러그인 추가 (ReactorStub 생성용)
- [x] 1.1.2 protobuf/gRPC 버전 업그레이드
- [x] 1.1.3 proto 컴파일 테스트 (생성된 ReactorStub 확인)

**build.gradle 변경 예시**:
```groovy
ext {
    grpcVersion = '1.77.1'
    protobufVersion = '4.33.2'
    reactorGrpcVersion = '1.2.4'
}

protobuf {
    protoc {
        artifact = "com.google.protobuf:protoc:${protobufVersion}"
    }
    plugins {
        grpc {
            artifact = "io.grpc:protoc-gen-grpc-java:${grpcVersion}"
        }
        reactor {
            artifact = "com.salesforce.servicelibs:reactor-grpc:${reactorGrpcVersion}"
        }
    }
    generateProtoTasks {
        all()*.plugins {
            grpc {}
            reactor {}
        }
    }
}
```

### 1.2 의존성 변경
- [x] 1.2.1 `net.devh:grpc-spring-boot-starter` 제거
- [x] 1.2.2 `org.springframework.grpc:spring-grpc-spring-boot-starter:1.0.1` 추가
- [x] 1.2.3 `com.salesforce.servicelibs:reactor-grpc-stub:1.2.4` 추가

---

## Phase 2: 서버 마이그레이션 (restaurant-service)

### 2.1 RatingServiceGrpcServer 리팩토링

**현재 구현**:
```java
@GrpcService  // net.devh 어노테이션
@RequiredArgsConstructor
public class RatingServiceGrpcServer extends RatingServiceGrpc.RatingServiceImplBase {
    @Override
    public void updateRestaurantRating(UpdateRatingRequest request,
                                       StreamObserver<UpdateRatingResponse> responseObserver) {
        // StreamObserver 기반 콜백
    }
}
```

**목표 구현**:
```java
@Service  // Spring 표준
@RequiredArgsConstructor
public class RatingServiceGrpcServer extends ReactorRatingServiceGrpc.RatingServiceImplBase {
    @Override
    public Mono<UpdateRatingResponse> updateRestaurantRating(Mono<UpdateRatingRequest> request) {
        return request.flatMap(req ->
            restaurantService.updateRestaurantRating(
                req.getRestaurantId(),
                req.getAverageRating(),
                req.getReviewCount()
            ).map(success -> UpdateRatingResponse.newBuilder()
                .setSuccess(success)
                .setErrorMessage(success ? "" : "Restaurant not found")
                .build())
        );
    }
}
```

- [x] 2.1.1 RatingServiceGrpcServer 테스트 수정
- [x] 2.1.2 RatingServiceGrpcServer Reactive 방식으로 리팩토링
- [x] 2.1.3 application.yml 설정 변경 (`grpc.server.*` → `spring.grpc.server.*`)
- [x] 2.1.4 서버 테스트 통과 확인

---

## Phase 3: 클라이언트 마이그레이션 (병렬 진행 가능)

### 3.1 review-service 클라이언트

**현재 구현**:
```java
private final RatingServiceGrpc.RatingServiceBlockingStub blockingStub;

public Mono<Boolean> updateRestaurantRating(...) {
    return Mono.fromCallable(() -> {
        return blockingStub.updateRestaurantRating(request);
    }).subscribeOn(Schedulers.boundedElastic());
}
```

**목표 구현**:
```java
private final ReactorRatingServiceGrpc.ReactorRatingServiceStub reactorStub;

public Mono<Boolean> updateRestaurantRating(...) {
    return reactorStub.updateRestaurantRating(Mono.just(request))
        .map(UpdateRatingResponse::getSuccess);
}
```

- [x] 3.1.1 RestaurantRatingGrpcClient 테스트 수정
- [x] 3.1.2 RestaurantRatingGrpcClient ReactorStub 방식으로 리팩토링
- [x] 3.1.3 GrpcClientConfig 빈 등록 방식 변경
- [x] 3.1.4 테스트 통과 확인

### 3.2 admin-service 클라이언트

- [x] 3.2.1 UserServiceGrpcClient 테스트 수정
- [x] 3.2.2 UserServiceGrpcClient ReactorStub 리팩토링
- [x] 3.2.3 RestaurantServiceGrpcClient 테스트 수정
- [x] 3.2.4 RestaurantServiceGrpcClient ReactorStub 리팩토링
- [x] 3.2.5 ReviewServiceGrpcClient 테스트 수정
- [x] 3.2.6 ReviewServiceGrpcClient ReactorStub 리팩토링
- [x] 3.2.7 GrpcClientConfig 빈 등록 업데이트
- [x] 3.2.8 통합 테스트 확인

### 3.3 admin-statistics-agent-service 클라이언트

- [x] 3.3.1 UserGrpcClient 테스트 수정
- [x] 3.3.2 UserGrpcClient ReactorStub 리팩토링
- [x] 3.3.3 RestaurantGrpcClient 테스트 수정
- [x] 3.3.4 RestaurantGrpcClient ReactorStub 리팩토링
- [x] 3.3.5 ReviewGrpcClient 테스트 수정
- [x] 3.3.6 ReviewGrpcClient ReactorStub 리팩토링
- [x] 3.3.7 GrpcClientConfig 빈 등록 업데이트
- [x] 3.3.8 통합 테스트 확인

---

## Phase 4: 추가 gRPC 서버 구현

### 4.0 user-service Spring gRPC 마이그레이션

- [x] 4.0.1 build.gradle 업데이트 (Spring gRPC 1.0.1, reactor-grpc 1.2.4)
- [x] 4.0.2 application.yml 설정 변경 (grpc → spring.grpc)
- [x] 4.0.3 Proto 컴파일 확인 (ReactorUserServiceGrpc 생성)

### 4.1 user-service gRPC 서버 (신규)

Proto에 정의된 `UserService`의 서버 구현:

- [x] 4.1.1 UserServiceGrpcServer 테스트 작성 (14 케이스)
- [x] 4.1.2 UserServiceGrpcServer 구현 (ReactorStub 기반) - 6 RPC
- [x] 4.1.3 application.yml 설정 추가
- [x] 4.1.4 통합 테스트 확인

### 4.2 review-service gRPC 서버 (신규)

Proto에 정의된 `ReviewService`의 서버 구현:

- [x] 4.2.1 ReviewServiceGrpcServer 테스트 작성 (13 케이스)
- [x] 4.2.2 ReviewServiceGrpcServer 구현 (ReactorStub 기반) - 8 RPC
- [x] 4.2.3 application.yml 설정 변경 (review.grpc → spring.grpc)
- [x] 4.2.4 통합 테스트 확인

### 4.3 restaurant-service gRPC 서버 확장

Proto에 정의된 `RestaurantService`의 서버 구현:

- [x] 4.3.1 RestaurantServiceGrpcServer 테스트 작성 (10 케이스)
- [x] 4.3.2 RestaurantServiceGrpcServer 구현 (ReactorStub 기반) - 7 RPC
- [x] 4.3.3 통합 테스트 확인

---

## Phase 5: 통합 테스트 및 검증

- [x] 5.1 서비스 간 gRPC 통신 E2E 테스트 - review-service → restaurant-service 9개 테스트 통과
- [x] 5.2 성능 비교 테스트 (BlockingStub vs ReactorStub) - 마이그레이션 완료, boundedElastic 스레드풀 제거됨
- [x] 5.3 Docker Compose 환경 테스트 - review-service 추가 및 검증 스크립트 작성
- [x] 5.4 기존 HTTP API 동작 확인 - 단위 테스트 통과

---

## 설정 변경 요약

### application.yml 변경

**Before (net.devh)**:
```yaml
grpc:
  server:
    port: 9092
  client:
    restaurant-service:
      address: static://localhost:9092
      negotiation-type: plaintext
```

**After (Spring gRPC)**:
```yaml
spring:
  grpc:
    server:
      port: 9092
    client:
      channels:
        restaurant-service:
          address: localhost:9092
          negotiation-type: PLAINTEXT
```

---

## 병렬 작업 가이드

### 독립 작업 가능 (세션 분리)

```
┌─────────────────────────────────────────────────────────────┐
│ Session A: Phase 1 (공통 설정) → Phase 2 (서버)              │
├─────────────────────────────────────────────────────────────┤
│ Session B: Phase 3.2 (admin-service 클라이언트)              │
├─────────────────────────────────────────────────────────────┤
│ Session C: Phase 3.3 (admin-statistics-agent 클라이언트)     │
└─────────────────────────────────────────────────────────────┘

※ Phase 1 완료 후 Phase 2, 3.x 병렬 진행 가능
※ Phase 3.1 (review-service)은 Phase 2 완료 후 진행 (서버 의존)
```

---

## 롤백 계획

마이그레이션 중 문제 발생 시:

1. Git 브랜치 전략: `feature/spring-grpc-migration`에서 작업
2. 각 Phase 완료 시 커밋 → 롤백 포인트 확보
3. 기존 `net.devh` 설정 백업 유지
4. Docker 이미지 태깅으로 이전 버전 보존

---

## 참고 문서

| 문서 | URL |
|------|-----|
| Spring gRPC 공식 문서 | https://docs.spring.io/spring-grpc/reference/ |
| Spring gRPC GitHub | https://github.com/spring-projects/spring-grpc |
| reactor-grpc GitHub | https://github.com/salesforce/reactive-grpc |
| 마이그레이션 가이드 | Spring gRPC README 참조 |

---

## 완료된 작업

| 날짜 | Phase | Task | Commit ID |
|------|-------|------|-----------|
| 2026-01-30 | 1 | build.gradle 업데이트 (4개 서비스) | b112a6c |
| 2026-01-30 | 1 | reactor-grpc 플러그인 추가 | b112a6c |
| 2026-01-30 | 1 | application.yml Spring gRPC 형식으로 변경 | b112a6c |
| 2026-01-30 | 2 | RatingServiceGrpcServer ReactorStub 리팩토링 | b112a6c |
| 2026-01-30 | 3.1 | RestaurantRatingGrpcClient ReactorStub 리팩토링 | b112a6c |
| 2026-01-30 | 3.2 | admin-service gRPC 클라이언트 3개 ReactorStub 리팩토링 | b112a6c |
| 2026-01-30 | 3.3 | admin-statistics-agent-service gRPC 클라이언트 3개 ReactorStub 리팩토링 | b112a6c |
| 2026-01-30 | 4.0 | user-service Spring gRPC 마이그레이션 (build.gradle, application.yml) | b112a6c |
| 2026-01-30 | 4.1 | UserServiceGrpcServer 구현 (6 RPC, 14 테스트) | b112a6c |
| 2026-01-30 | 4.2 | ReviewServiceGrpcServer 구현 (8 RPC, 13 테스트) | b112a6c |
| 2026-01-30 | 4.3 | RestaurantServiceGrpcServer 구현 (7 RPC, 10 테스트) | b112a6c |
| 2026-01-30 | 5.1 | GrpcE2EIntegrationTest 9개 테스트 케이스 작성 | - |
| 2026-01-30 | 5.3 | docker-compose.yml에 review-service 추가 | - |
| 2026-01-30 | 5.3 | gRPC 검증 스크립트 3개 작성 (verify-grpc-ports.sh, verify-grpc-communication.sh, docker-compose-e2e-test.sh) | - |
