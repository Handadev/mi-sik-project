# review-service/event

Spring ApplicationEvent 기반 평점 업데이트 이벤트 시스템.

## 파일 목록

| 파일 | 역할 |
|------|------|
| `ReviewEvent.java` | 이벤트 기반 클래스 (restaurantId, rating 포함) |
| `ReviewCreatedEvent.java` | 리뷰 생성 이벤트 |
| `ReviewUpdatedEvent.java` | 리뷰 수정 이벤트 (이전 평점 포함) |
| `ReviewDeletedEvent.java` | 리뷰 삭제 이벤트 |
| `ReviewEventPublisher.java` | 이벤트 발행자 (ApplicationEventPublisher 주입) |
| `RatingUpdateEventListener.java` | 이벤트 수신 → 평점 재계산 → 캐시 저장 |

## 이벤트 흐름

```
ReviewService (리뷰 CUD)
    → ReviewEventPublisher.publish()
    → RatingUpdateEventListener.handleEvent()
        → RatingAggregationService.recalculate()
        → RestaurantRatingCache 저장
        → RestaurantRatingGrpcClient.updateRating() (restaurant-service 전달)
```

## 코딩 패턴

```java
// 발행
@Component
public class ReviewEventPublisher {
    private final ApplicationEventPublisher publisher;
    public void publishCreated(Review review) {
        publisher.publishEvent(new ReviewCreatedEvent(review));
    }
}

// 수신
@EventListener
@Async
public void handleRatingUpdate(ReviewEvent event) { ... }
```

## 주의사항

- `@Async`: 이벤트 처리는 별도 스레드 (비동기), `AsyncConfig` 설정 필요
- 트랜잭션 커밋 후 이벤트 발행 보장 필요 시 `@TransactionalEventListener` 사용
