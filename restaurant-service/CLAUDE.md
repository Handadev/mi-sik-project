# restaurant-service

## 빌드 및 실행

```bash
./gradlew bootRun                    # 개발 실행
./gradlew test                       # 테스트
./gradlew build                      # 빌드
```

| 항목 | 값 |
|------|-----|
| 포트 | 8082 (HTTP), 9092 (gRPC) |
| DB | MongoDB (Reactive) |
| 캐시 | Valkey (Redis) |

## 주요 의존성

| 의존성 | 용도 |
|--------|------|
| Spring Boot 4.0.2 | 프레임워크 |
| Spring WebFlux | Reactive HTTP |
| Spring Data MongoDB Reactive | MongoDB 연동 |
| Uber H3 | 지리공간 인덱싱 |
| gRPC Reactor stubs | 서비스 간 통신 |

## 패키지 구조

```
org.mesik.restaurant/
├── controller/     RestaurantController
├── service/        RestaurantService, ViewportService
├── repository/     RestaurantRepository, RestaurantCustomRepository(Impl)
├── domain/         document/ (Restaurant, CpId, Score, H3Index ...)
│                   enums/ (MainCategory, MichelinType, Province ...)
├── grpc/           RestaurantServiceGrpcServer, RatingServiceGrpcServer
├── cache/          H3SetCache, PopularCache, RegionalCache, CacheEviction
│                   (세부 사항: cache/CLAUDE.md 참조)
├── scheduler/      PopularCacheRefreshScheduler
├── config/         MongoConfig, RedisConfig, converter/ (Enum ReadConverter)
├── util/           H3Util
└── exception/      ErrorCode, BusinessException, GlobalExceptionHandler
```

세부 사항: `domain/CLAUDE.md`, `cache/CLAUDE.md` 참조

## 환경 변수

| 변수 | 설명 |
|------|------|
| `SPRING_DATA_MONGODB_URI` | MongoDB 연결 URI |
| `SPRING_DATA_REDIS_HOST` | Valkey 호스트 |

## 코딩 규칙

### H3 인덱싱

| 해상도 | 셀 크기 | 용도 |
|--------|---------|------|
| 5 | ~5km | 줌 아웃 |
| 6 | ~1km | 중간 |
| 7 | ~200m | 줌 인 |
| 8 | ~40m | 상세 |

### MongoDB 커스텀 쿼리 패턴

```java
// ReactiveMongoTemplate.aggregate() 사용
// RestaurantCustomRepositoryImpl에서 Aggregation Pipeline 구성
```

### gRPC 서버 패턴 (평점 업데이트 수신)

```java
@GrpcService
public class RatingServiceGrpcServer extends ReactorRatingServiceGrpc.RatingServiceImplBase {
    @Override
    public Mono<RatingUpdateResponse> updateRating(Mono<RatingUpdateRequest> request) {
        return request.flatMap(req -> restaurantService.updateRating(req));
    }
}
```

### 주의사항

1. **WebFlux**: `block()` 호출 금지
2. **GeoSpatial**: `coordinates` 필드에 2dsphere 인덱스 필수 (`RestaurantIndexConfig`)
3. **Enum 변환**: `config/converter/` ReadConverter MongoDB → Java Enum 등록 필수
4. **캐시 계층**: Viewport 조회 → H3SetCache → MongoDB 순서

## 참조 문서

| 문서 | 경로 |
|------|------|
| API 설계 | `docs/prd/05-api.md` - 5.3 |
| 데이터 모델 | `docs/prd/04-data-model.md` - 4.2 |
