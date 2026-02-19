# review-service

## 빌드 및 실행

```bash
./gradlew bootRun                    # 개발 실행
./gradlew test                       # 테스트
./gradlew build                      # 빌드
```

| 항목 | 값 |
|------|-----|
| 포트 | 8083 (HTTP), 9093 (gRPC) |
| DB | MariaDB (R2DBC) |
| 캐시 | Valkey (Redis) |

## 주요 의존성

| 의존성 | 용도 |
|--------|------|
| Spring Boot 4.0.2 | 프레임워크 |
| Spring WebFlux | Reactive HTTP |
| Spring Data R2DBC | MariaDB Reactive |
| Thumbnailator | 이미지 리사이징 |
| gRPC Reactor stubs | 서비스 간 통신 |

## 패키지 구조

```
org.mesik.review/
├── controller/     ReviewController, RestaurantReviewController, ImageController
├── service/        ReviewService(Impl), RatingAggregationService(Impl),
│                   ImageUploadService(Impl), ReviewLikeService(Impl),
│                   ReportService(Impl), ReviewCacheService(Impl),
│                   ImageStorageService, LocalImageStorageService,
│                   ImageProcessingService, ThumbnailatorImageProcessingService
├── repository/     ReviewRepository, ReviewImageRepository,
│                   ReviewLikeRepository, ReportRepository
├── domain/         Review, ReviewImage, ReviewLike, Report
│                   enums/ (ReviewStatus, ReportReason, ReportStatus ...)
├── grpc/           ReviewServiceGrpcServer, RestaurantRatingGrpcClient
├── event/          이벤트 기반 평점 업데이트 (event/CLAUDE.md 참조)
├── cache/          RestaurantRatingCache, ReviewListCache, ReviewCacheKeys
└── exception/      ErrorCode, BusinessException, GlobalExceptionHandler
```

세부 사항: `event/CLAUDE.md` 참조

## 환경 변수

| 변수 | 설명 |
|------|------|
| `SPRING_R2DBC_URL` | MariaDB R2DBC URL |
| `SPRING_DATA_REDIS_HOST` | Valkey 호스트 |
| `STORAGE_LOCAL_PATH` | 이미지 저장 로컬 경로 |

## 코딩 규칙

### 이미지 업로드 정책

| 항목 | 값 |
|------|-----|
| 허용 형식 | jpg, jpeg, png, webp |
| 최대 크기 | 5MB |
| 리뷰당 최대 | 5개 |
| 저장 위치 | 로컬 (`LocalImageStorageService`) |

### gRPC 클라이언트 패턴 (평점 전달)

```java
// ReactorXxxServiceGrpc.ReactorXxxServiceStub 사용
@Component
public class RestaurantRatingGrpcClient {
    private final ReactorRatingServiceGrpc.ReactorRatingServiceStub stub;
    public Mono<Void> updateRating(String restaurantId, double avgRating) {
        return stub.updateRating(Mono.just(buildRequest(restaurantId, avgRating)))
                   .then();
    }
}
```

### 주의사항

1. **WebFlux**: `block()` 호출 금지
2. **권한 검증**: 리뷰 수정/삭제 시 작성자 본인 확인 필수
3. **Soft Delete**: 리뷰 삭제 시 `status = DELETED`로 처리
4. **이벤트 비동기**: 평점 재계산은 `@Async` 이벤트 리스너에서 처리

## 참조 문서

| 문서 | 경로 |
|------|------|
| API 설계 | `docs/prd/05-api.md` - 5.4 |
| 데이터 모델 | `docs/prd/04-data-model.md` - 4.1 |
