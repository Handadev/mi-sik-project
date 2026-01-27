package org.mesik.review.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.review.cache.RestaurantRatingCache;
import org.mesik.review.cache.ReviewCacheKeys;
import org.mesik.review.domain.enums.ReviewStatus;
import org.mesik.review.repository.ReviewRepository;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.data.redis.core.ReactiveValueOperations;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("RatingAggregationService 테스트")
class RatingAggregationServiceTest {

    @Mock
    private ReviewRepository reviewRepository;

    @Mock
    private ReactiveRedisTemplate<String, RestaurantRatingCache> redisTemplate;

    @Mock
    private ReactiveValueOperations<String, RestaurantRatingCache> valueOperations;

    private RatingAggregationServiceImpl ratingAggregationService;

    private static final String RESTAURANT_ID = "restaurant-123";
    private static final Duration CACHE_TTL = Duration.ofMinutes(10);
    private static final String CACHE_KEY = "review:restaurant:restaurant-123:rating";

    @BeforeEach
    void setUp() {
        ratingAggregationService = new RatingAggregationServiceImpl(
                reviewRepository, redisTemplate, CACHE_TTL);
        lenient().when(redisTemplate.opsForValue()).thenReturn(valueOperations);
    }

    @Nested
    @DisplayName("calculateAverageRating 메서드")
    class CalculateAverageRatingTest {

        @Test
        @DisplayName("캐시 히트 시 캐시에서 평균 평점을 반환한다")
        void shouldReturnAverageRatingFromCacheWhenCacheHit() {
            // given
            RestaurantRatingCache cachedData = new RestaurantRatingCache(
                    RESTAURANT_ID, 4.5, 10L, Map.of(1, 1L, 2, 1L, 3, 2L, 4, 3L, 5, 3L), LocalDateTime.now());

            when(valueOperations.get(CACHE_KEY)).thenReturn(Mono.just(cachedData));

            // when & then
            StepVerifier.create(ratingAggregationService.calculateAverageRating(RESTAURANT_ID))
                    .expectNext(4.5)
                    .verifyComplete();

            verify(reviewRepository, never()).calculateAverageRatingByRestaurantId(anyString(), any());
        }

        @Test
        @DisplayName("캐시 미스 시 DB에서 조회하고 캐시에 저장한다")
        void shouldCalculateFromDbAndCacheWhenCacheMiss() {
            // given
            when(valueOperations.get(CACHE_KEY)).thenReturn(Mono.empty());
            when(reviewRepository.calculateAverageRatingByRestaurantId(RESTAURANT_ID, ReviewStatus.ACTIVE))
                    .thenReturn(Mono.just(4.2));
            when(reviewRepository.countByRestaurantIdAndStatus(RESTAURANT_ID, ReviewStatus.ACTIVE))
                    .thenReturn(Mono.just(5L));
            when(reviewRepository.getRatingDistribution(RESTAURANT_ID, ReviewStatus.ACTIVE))
                    .thenReturn(Mono.just(Map.of(1, 0L, 2, 1L, 3, 1L, 4, 2L, 5, 1L)));
            when(valueOperations.set(eq(CACHE_KEY), any(RestaurantRatingCache.class), eq(CACHE_TTL)))
                    .thenReturn(Mono.just(true));

            // when & then
            StepVerifier.create(ratingAggregationService.calculateAverageRating(RESTAURANT_ID))
                    .expectNext(4.2)
                    .verifyComplete();

            verify(valueOperations).set(eq(CACHE_KEY), any(RestaurantRatingCache.class), eq(CACHE_TTL));
        }

        @Test
        @DisplayName("리뷰가 없을 경우 0.0을 반환한다")
        void shouldReturnZeroWhenNoReviews() {
            // given
            when(valueOperations.get(CACHE_KEY)).thenReturn(Mono.empty());
            when(reviewRepository.calculateAverageRatingByRestaurantId(RESTAURANT_ID, ReviewStatus.ACTIVE))
                    .thenReturn(Mono.empty());
            when(reviewRepository.countByRestaurantIdAndStatus(RESTAURANT_ID, ReviewStatus.ACTIVE))
                    .thenReturn(Mono.just(0L));
            when(reviewRepository.getRatingDistribution(RESTAURANT_ID, ReviewStatus.ACTIVE))
                    .thenReturn(Mono.just(Map.of()));
            when(valueOperations.set(eq(CACHE_KEY), any(RestaurantRatingCache.class), eq(CACHE_TTL)))
                    .thenReturn(Mono.just(true));

            // when & then
            StepVerifier.create(ratingAggregationService.calculateAverageRating(RESTAURANT_ID))
                    .expectNext(0.0)
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("getReviewCount 메서드")
    class GetReviewCountTest {

        @Test
        @DisplayName("캐시 히트 시 캐시에서 리뷰 개수를 반환한다")
        void shouldReturnReviewCountFromCacheWhenCacheHit() {
            // given
            RestaurantRatingCache cachedData = new RestaurantRatingCache(
                    RESTAURANT_ID, 4.5, 15L, Map.of(), LocalDateTime.now());

            when(valueOperations.get(CACHE_KEY)).thenReturn(Mono.just(cachedData));

            // when & then
            StepVerifier.create(ratingAggregationService.getReviewCount(RESTAURANT_ID))
                    .expectNext(15L)
                    .verifyComplete();
        }

        @Test
        @DisplayName("캐시 미스 시 DB에서 조회한다")
        void shouldGetReviewCountFromDbWhenCacheMiss() {
            // given
            when(valueOperations.get(CACHE_KEY)).thenReturn(Mono.empty());
            when(reviewRepository.calculateAverageRatingByRestaurantId(RESTAURANT_ID, ReviewStatus.ACTIVE))
                    .thenReturn(Mono.just(4.0));
            when(reviewRepository.countByRestaurantIdAndStatus(RESTAURANT_ID, ReviewStatus.ACTIVE))
                    .thenReturn(Mono.just(20L));
            when(reviewRepository.getRatingDistribution(RESTAURANT_ID, ReviewStatus.ACTIVE))
                    .thenReturn(Mono.just(Map.of()));
            when(valueOperations.set(eq(CACHE_KEY), any(RestaurantRatingCache.class), eq(CACHE_TTL)))
                    .thenReturn(Mono.just(true));

            // when & then
            StepVerifier.create(ratingAggregationService.getReviewCount(RESTAURANT_ID))
                    .expectNext(20L)
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("getRatingDistribution 메서드")
    class GetRatingDistributionTest {

        @Test
        @DisplayName("평점 분포를 정상적으로 반환한다")
        void shouldReturnRatingDistribution() {
            // given
            Map<Integer, Long> distribution = Map.of(1, 2L, 2, 3L, 3, 5L, 4, 10L, 5, 15L);
            RestaurantRatingCache cachedData = new RestaurantRatingCache(
                    RESTAURANT_ID, 4.0, 35L, distribution, LocalDateTime.now());

            when(valueOperations.get(CACHE_KEY)).thenReturn(Mono.just(cachedData));

            // when & then
            StepVerifier.create(ratingAggregationService.getRatingDistribution(RESTAURANT_ID))
                    .assertNext(result -> {
                        assertThat(result).containsEntry(1, 2L);
                        assertThat(result).containsEntry(5, 15L);
                        assertThat(result).hasSize(5);
                    })
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("evictCache 메서드")
    class EvictCacheTest {

        @Test
        @DisplayName("캐시를 정상적으로 삭제한다")
        void shouldEvictCacheSuccessfully() {
            // given
            when(redisTemplate.delete(CACHE_KEY)).thenReturn(Mono.just(1L));

            // when & then
            StepVerifier.create(ratingAggregationService.evictCache(RESTAURANT_ID))
                    .verifyComplete();

            verify(redisTemplate).delete(CACHE_KEY);
        }

        @Test
        @DisplayName("캐시가 없어도 오류 없이 완료된다")
        void shouldCompleteEvenWhenNoCacheExists() {
            // given
            when(redisTemplate.delete(CACHE_KEY)).thenReturn(Mono.just(0L));

            // when & then
            StepVerifier.create(ratingAggregationService.evictCache(RESTAURANT_ID))
                    .verifyComplete();
        }
    }
}
