package org.mesik.review.event;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.review.grpc.RestaurantRatingGrpcClient;
import org.mesik.review.service.RatingAggregationService;
import org.mesik.review.service.ReviewCacheService;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;

import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("RatingUpdateEventListener 테스트")
class RatingUpdateEventListenerTest {

    @Mock
    private RatingAggregationService ratingAggregationService;

    @Mock
    private ReviewCacheService reviewCacheService;

    @Mock
    private RestaurantRatingGrpcClient restaurantRatingGrpcClient;

    @InjectMocks
    private RatingUpdateEventListener listener;

    @Test
    @DisplayName("리뷰 생성 이벤트 수신 시 캐시를 무효화한다")
    void shouldEvictCacheOnReviewCreated() {
        // given
        String restaurantId = "restaurant-1";
        ReviewCreatedEvent event = new ReviewCreatedEvent(restaurantId, 100L, 5);
        when(ratingAggregationService.evictCache(restaurantId)).thenReturn(Mono.empty());
        when(reviewCacheService.evictReviewCache(restaurantId)).thenReturn(Mono.empty());
        lenient().when(ratingAggregationService.calculateAverageRating(restaurantId))
                .thenReturn(Mono.just(4.5));
        lenient().when(ratingAggregationService.getReviewCount(restaurantId))
                .thenReturn(Mono.just(10L));
        lenient().when(restaurantRatingGrpcClient.updateRestaurantRating(anyString(), anyDouble(), anyLong(), anyString()))
                .thenReturn(Mono.just(true));

        // when
        listener.handleReviewCreated(event);

        // then
        verify(ratingAggregationService).evictCache(restaurantId);
        verify(reviewCacheService).evictReviewCache(restaurantId);
    }

    @Test
    @DisplayName("리뷰 수정 이벤트 수신 시 (평점 변경된 경우) 캐시를 무효화한다")
    void shouldEvictCacheOnReviewUpdatedWithRatingChange() {
        // given
        String restaurantId = "restaurant-1";
        ReviewUpdatedEvent event = new ReviewUpdatedEvent(restaurantId, 100L, 3, 5);
        when(ratingAggregationService.evictCache(restaurantId)).thenReturn(Mono.empty());
        when(reviewCacheService.evictReviewCache(restaurantId)).thenReturn(Mono.empty());
        lenient().when(ratingAggregationService.calculateAverageRating(restaurantId))
                .thenReturn(Mono.just(4.5));
        lenient().when(ratingAggregationService.getReviewCount(restaurantId))
                .thenReturn(Mono.just(10L));
        lenient().when(restaurantRatingGrpcClient.updateRestaurantRating(anyString(), anyDouble(), anyLong(), anyString()))
                .thenReturn(Mono.just(true));

        // when
        listener.handleReviewUpdated(event);

        // then
        verify(ratingAggregationService).evictCache(restaurantId);
        verify(reviewCacheService).evictReviewCache(restaurantId);
    }

    @Test
    @DisplayName("리뷰 삭제 이벤트 수신 시 캐시를 무효화한다")
    void shouldEvictCacheOnReviewDeleted() {
        // given
        String restaurantId = "restaurant-1";
        ReviewDeletedEvent event = new ReviewDeletedEvent(restaurantId, 100L, 4);
        when(ratingAggregationService.evictCache(restaurantId)).thenReturn(Mono.empty());
        when(reviewCacheService.evictReviewCache(restaurantId)).thenReturn(Mono.empty());
        lenient().when(ratingAggregationService.calculateAverageRating(restaurantId))
                .thenReturn(Mono.just(4.0));
        lenient().when(ratingAggregationService.getReviewCount(restaurantId))
                .thenReturn(Mono.just(9L));
        lenient().when(restaurantRatingGrpcClient.updateRestaurantRating(anyString(), anyDouble(), anyLong(), anyString()))
                .thenReturn(Mono.just(true));

        // when
        listener.handleReviewDeleted(event);

        // then
        verify(ratingAggregationService).evictCache(restaurantId);
        verify(reviewCacheService).evictReviewCache(restaurantId);
    }
}
