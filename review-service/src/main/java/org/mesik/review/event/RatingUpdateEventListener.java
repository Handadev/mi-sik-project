package org.mesik.review.event;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.review.grpc.RestaurantRatingGrpcClient;
import org.mesik.review.service.RatingAggregationService;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Slf4j
@Component
@RequiredArgsConstructor
public class RatingUpdateEventListener {

    private final RatingAggregationService ratingAggregationService;
    private final RestaurantRatingGrpcClient restaurantRatingGrpcClient;

    @Async
    @EventListener
    public void handleReviewCreated(ReviewCreatedEvent event) {
        log.info("리뷰 생성 이벤트 처리: restaurantId={}, reviewId={}",
                event.restaurantId(), event.reviewId());
        evictCacheAndSyncRating(event.restaurantId(), "REVIEW_CREATED");
    }

    @Async
    @EventListener
    public void handleReviewUpdated(ReviewUpdatedEvent event) {
        if (event.isRatingChanged()) {
            log.info("리뷰 수정 이벤트 처리 (평점 변경): restaurantId={}, reviewId={}, {}→{}",
                    event.restaurantId(), event.reviewId(), event.oldRating(), event.newRating());
            evictCacheAndSyncRating(event.restaurantId(), "REVIEW_UPDATED");
        } else {
            log.debug("리뷰 수정 이벤트 무시 (평점 미변경): restaurantId={}, reviewId={}",
                    event.restaurantId(), event.reviewId());
        }
    }

    @Async
    @EventListener
    public void handleReviewDeleted(ReviewDeletedEvent event) {
        log.info("리뷰 삭제 이벤트 처리: restaurantId={}, reviewId={}",
                event.restaurantId(), event.reviewId());
        evictCacheAndSyncRating(event.restaurantId(), "REVIEW_DELETED");
    }

    private void evictCacheAndSyncRating(String restaurantId, String triggeredBy) {
        ratingAggregationService.evictCache(restaurantId)
                .then(Mono.defer(() -> syncRatingToRestaurantService(restaurantId, triggeredBy)))
                .doOnSuccess(v -> log.debug("평점 동기화 완료: restaurantId={}", restaurantId))
                .doOnError(e -> log.error("평점 동기화 실패: restaurantId={}", restaurantId, e))
                .subscribe();
    }

    private Mono<Void> syncRatingToRestaurantService(String restaurantId, String triggeredBy) {
        return Mono.zip(
                        ratingAggregationService.calculateAverageRating(restaurantId),
                        ratingAggregationService.getReviewCount(restaurantId)
                )
                .flatMap(tuple -> restaurantRatingGrpcClient.updateRestaurantRating(
                        restaurantId,
                        tuple.getT1(),
                        tuple.getT2(),
                        triggeredBy
                ))
                .doOnNext(success -> {
                    if (!success) {
                        log.warn("restaurant-service 평점 업데이트 실패: restaurantId={}", restaurantId);
                    }
                })
                .onErrorResume(e -> {
                    log.error("gRPC 호출 오류: restaurantId={}", restaurantId, e);
                    return Mono.just(false);
                })
                .then();
    }
}
