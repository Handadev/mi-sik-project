package org.mesik.review.event;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.review.grpc.RestaurantRatingGrpcClient;
import org.mesik.review.service.RatingAggregationService;
import org.mesik.review.service.ReviewCacheService;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Slf4j
@Component
@RequiredArgsConstructor
public class RatingUpdateEventListener {

    private final RatingAggregationService ratingAggregationService;
    private final ReviewCacheService reviewCacheService;
    private final RestaurantRatingGrpcClient restaurantRatingGrpcClient;

    @Async
    @EventListener
    public void handleReviewCreated(ReviewCreatedEvent event) {
        log.info("리뷰 생성 이벤트 처리: restaurantId={}, reviewId={}",
                event.restaurantId(), event.reviewId());
        evictAllCachesAndSyncRating(event.restaurantId(), "REVIEW_CREATED");
    }

    @Async
    @EventListener
    public void handleReviewUpdated(ReviewUpdatedEvent event) {
        // 리뷰 목록 캐시는 내용 변경 시에도 무효화 필요
        log.info("리뷰 수정 이벤트 처리: restaurantId={}, reviewId={}",
                event.restaurantId(), event.reviewId());

        if (event.isRatingChanged()) {
            log.info("평점 변경 감지: {}→{}", event.oldRating(), event.newRating());
            evictAllCachesAndSyncRating(event.restaurantId(), "REVIEW_UPDATED");
        } else {
            // 평점 미변경 시에도 리뷰 목록 캐시는 무효화
            evictReviewListCacheOnly(event.restaurantId());
        }
    }

    @Async
    @EventListener
    public void handleReviewDeleted(ReviewDeletedEvent event) {
        log.info("리뷰 삭제 이벤트 처리: restaurantId={}, reviewId={}",
                event.restaurantId(), event.reviewId());
        evictAllCachesAndSyncRating(event.restaurantId(), "REVIEW_DELETED");
    }

    private void evictAllCachesAndSyncRating(String restaurantId, String triggeredBy) {
        Mono.when(
                ratingAggregationService.evictCache(restaurantId),
                reviewCacheService.evictReviewCache(restaurantId)
        )
                .then(Mono.defer(() -> syncRatingToRestaurantService(restaurantId, triggeredBy)))
                .doOnSuccess(v -> log.debug("평점 동기화 완료: restaurantId={}", restaurantId))
                .doOnError(e -> log.error("평점 동기화 실패: restaurantId={}", restaurantId, e))
                .subscribe();
    }

    private void evictReviewListCacheOnly(String restaurantId) {
        reviewCacheService.evictReviewCache(restaurantId)
                .doOnSuccess(v -> log.debug("리뷰 목록 캐시 무효화 완료: restaurantId={}", restaurantId))
                .doOnError(e -> log.error("리뷰 목록 캐시 무효화 실패: restaurantId={}", restaurantId, e))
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
