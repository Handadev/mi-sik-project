package org.mesik.review.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.review.cache.ReviewCacheKeys;
import org.mesik.review.cache.ReviewListCache;
import org.mesik.review.domain.Review;
import org.mesik.review.domain.ReviewImage;
import org.mesik.review.domain.enums.ReviewStatus;
import org.mesik.review.dto.response.PageInfo;
import org.mesik.review.dto.response.ReviewDTO;
import org.mesik.review.dto.response.ReviewListResponse;
import org.mesik.review.repository.ReviewImageRepository;
import org.mesik.review.repository.ReviewRepository;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.data.redis.core.ReactiveValueOperations;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ReviewCacheService 테스트")
class ReviewCacheServiceTest {

    @Mock
    private ReviewRepository reviewRepository;

    @Mock
    private ReviewImageRepository reviewImageRepository;

    @Mock
    private ReactiveRedisTemplate<String, ReviewListCache> redisTemplate;

    @Mock
    private ReactiveValueOperations<String, ReviewListCache> valueOperations;

    private ReviewCacheServiceImpl reviewCacheService;

    private static final String RESTAURANT_ID = "restaurant-123";
    private static final int PAGE = 0;
    private static final int SIZE = 20;
    private static final Duration CACHE_TTL = Duration.ofMinutes(5);
    private static final String CACHE_KEY = "review:restaurant:restaurant-123:reviews:page:0";

    @BeforeEach
    void setUp() {
        reviewCacheService = new ReviewCacheServiceImpl(
                reviewRepository, reviewImageRepository, redisTemplate, CACHE_TTL);
        lenient().when(redisTemplate.opsForValue()).thenReturn(valueOperations);
    }

    @Nested
    @DisplayName("getCachedReviews 메서드")
    class GetCachedReviewsTest {

        @Test
        @DisplayName("캐시 히트 시 DB 조회 없이 캐시에서 반환한다")
        void shouldReturnFromCacheWhenCacheHit() {
            // given
            List<ReviewDTO> cachedReviews = List.of(
                    createReviewDTO(1L, RESTAURANT_ID, 5, "맛있어요!"),
                    createReviewDTO(2L, RESTAURANT_ID, 4, "좋아요")
            );
            PageInfo pageInfo = PageInfo.of(PAGE, SIZE, 2);
            ReviewListCache cachedData = ReviewListCache.of(RESTAURANT_ID, PAGE, cachedReviews, pageInfo);

            when(valueOperations.get(CACHE_KEY)).thenReturn(Mono.just(cachedData));

            // when & then
            StepVerifier.create(reviewCacheService.getCachedReviews(RESTAURANT_ID, PAGE, SIZE))
                    .assertNext(response -> {
                        assertThat(response.reviews()).hasSize(2);
                        assertThat(response.reviews().get(0).content()).isEqualTo("맛있어요!");
                    })
                    .verifyComplete();

            verify(reviewRepository, never()).findByRestaurantIdAndStatusFirstPage(anyString(), any(), anyInt());
        }

        @Test
        @DisplayName("캐시 미스 시 DB에서 조회하고 캐시에 저장한다")
        void shouldFetchFromDbAndCacheWhenCacheMiss() {
            // given
            List<Review> dbReviews = List.of(
                    createReview(1L, RESTAURANT_ID, 5, "맛있어요!"),
                    createReview(2L, RESTAURANT_ID, 4, "좋아요")
            );

            when(valueOperations.get(CACHE_KEY)).thenReturn(Mono.empty());
            when(reviewRepository.findByRestaurantIdAndStatusFirstPage(RESTAURANT_ID, ReviewStatus.ACTIVE, SIZE))
                    .thenReturn(Flux.fromIterable(dbReviews));
            when(reviewRepository.countByRestaurantIdAndStatus(RESTAURANT_ID, ReviewStatus.ACTIVE))
                    .thenReturn(Mono.just(2L));
            when(reviewImageRepository.findByReviewIdInOrderByImageOrder(List.of(1L, 2L)))
                    .thenReturn(Flux.empty());
            when(valueOperations.set(eq(CACHE_KEY), any(ReviewListCache.class), eq(CACHE_TTL)))
                    .thenReturn(Mono.just(true));

            // when & then
            StepVerifier.create(reviewCacheService.getCachedReviews(RESTAURANT_ID, PAGE, SIZE))
                    .assertNext(response -> {
                        assertThat(response.reviews()).hasSize(2);
                        assertThat(response.pageInfo().totalElements()).isEqualTo(2);
                    })
                    .verifyComplete();

            verify(valueOperations).set(eq(CACHE_KEY), any(ReviewListCache.class), eq(CACHE_TTL));
        }

        @Test
        @DisplayName("리뷰가 없을 경우 빈 응답을 반환하고 캐시에 저장한다")
        void shouldReturnEmptyResponseWhenNoReviews() {
            // given
            when(valueOperations.get(CACHE_KEY)).thenReturn(Mono.empty());
            when(reviewRepository.findByRestaurantIdAndStatusFirstPage(RESTAURANT_ID, ReviewStatus.ACTIVE, SIZE))
                    .thenReturn(Flux.empty());
            when(reviewRepository.countByRestaurantIdAndStatus(RESTAURANT_ID, ReviewStatus.ACTIVE))
                    .thenReturn(Mono.just(0L));
            when(valueOperations.set(eq(CACHE_KEY), any(ReviewListCache.class), eq(CACHE_TTL)))
                    .thenReturn(Mono.just(true));

            // when & then
            StepVerifier.create(reviewCacheService.getCachedReviews(RESTAURANT_ID, PAGE, SIZE))
                    .assertNext(response -> {
                        assertThat(response.reviews()).isEmpty();
                        assertThat(response.pageInfo().totalElements()).isZero();
                    })
                    .verifyComplete();
        }

        @Test
        @DisplayName("이미지가 있는 리뷰를 조회할 때 이미지 URL을 포함한다")
        void shouldIncludeImageUrlsWhenReviewsHaveImages() {
            // given
            List<Review> dbReviews = List.of(createReview(1L, RESTAURANT_ID, 5, "사진 첨부!"));
            List<ReviewImage> images = List.of(
                    createReviewImage(1L, 1L, "http://image1.jpg", 0),
                    createReviewImage(2L, 1L, "http://image2.jpg", 1)
            );

            when(valueOperations.get(CACHE_KEY)).thenReturn(Mono.empty());
            when(reviewRepository.findByRestaurantIdAndStatusFirstPage(RESTAURANT_ID, ReviewStatus.ACTIVE, SIZE))
                    .thenReturn(Flux.fromIterable(dbReviews));
            when(reviewRepository.countByRestaurantIdAndStatus(RESTAURANT_ID, ReviewStatus.ACTIVE))
                    .thenReturn(Mono.just(1L));
            when(reviewImageRepository.findByReviewIdInOrderByImageOrder(List.of(1L)))
                    .thenReturn(Flux.fromIterable(images));
            when(valueOperations.set(eq(CACHE_KEY), any(ReviewListCache.class), eq(CACHE_TTL)))
                    .thenReturn(Mono.just(true));

            // when & then
            StepVerifier.create(reviewCacheService.getCachedReviews(RESTAURANT_ID, PAGE, SIZE))
                    .assertNext(response -> {
                        assertThat(response.reviews()).hasSize(1);
                        assertThat(response.reviews().get(0).imageUrls()).containsExactly(
                                "http://image1.jpg", "http://image2.jpg");
                    })
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("evictReviewCache 메서드")
    class EvictReviewCacheTest {

        @Test
        @DisplayName("패턴 기반으로 캐시를 삭제한다")
        void shouldEvictCacheByPattern() {
            // given
            String pattern = ReviewCacheKeys.restaurantReviewsPattern(RESTAURANT_ID);
            when(redisTemplate.keys(pattern)).thenReturn(Flux.just(
                    "review:restaurant:restaurant-123:reviews:page:0",
                    "review:restaurant:restaurant-123:reviews:page:1"
            ));
            when(redisTemplate.delete(anyString())).thenReturn(Mono.just(1L));

            // when & then
            StepVerifier.create(reviewCacheService.evictReviewCache(RESTAURANT_ID))
                    .verifyComplete();

            verify(redisTemplate).keys(pattern);
        }

        @Test
        @DisplayName("캐시가 없어도 오류 없이 완료된다")
        void shouldCompleteEvenWhenNoCacheExists() {
            // given
            String pattern = ReviewCacheKeys.restaurantReviewsPattern(RESTAURANT_ID);
            when(redisTemplate.keys(pattern)).thenReturn(Flux.empty());

            // when & then
            StepVerifier.create(reviewCacheService.evictReviewCache(RESTAURANT_ID))
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("캐시 키 테스트")
    class CacheKeyTest {

        @Test
        @DisplayName("restaurantReviews 캐시 키가 올바르게 생성된다")
        void shouldGenerateCorrectReviewsCacheKey() {
            String key = ReviewCacheKeys.restaurantReviews(RESTAURANT_ID, PAGE);
            assertThat(key).isEqualTo("review:restaurant:restaurant-123:reviews:page:0");
        }

        @Test
        @DisplayName("restaurantReviewsPattern 패턴이 올바르게 생성된다")
        void shouldGenerateCorrectReviewsPattern() {
            String pattern = ReviewCacheKeys.restaurantReviewsPattern(RESTAURANT_ID);
            assertThat(pattern).isEqualTo("review:restaurant:restaurant-123:reviews:*");
        }
    }

    // Helper methods
    private Review createReview(Long id, String restaurantId, Integer rating, String content) {
        return Review.builder()
                .id(id)
                .userId(1L)
                .restaurantId(restaurantId)
                .rating(rating)
                .content(content)
                .visitDate(LocalDate.now())
                .likeCount(0)
                .status(ReviewStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .build();
    }

    private ReviewDTO createReviewDTO(Long id, String restaurantId, Integer rating, String content) {
        return new ReviewDTO(
                id, 1L, null, restaurantId, rating, content,
                LocalDate.now(), 0, ReviewStatus.ACTIVE, List.of(), false, LocalDateTime.now()
        );
    }

    private ReviewImage createReviewImage(Long id, Long reviewId, String imageUrl, Integer imageOrder) {
        return ReviewImage.builder()
                .id(id)
                .reviewId(reviewId)
                .imageUrl(imageUrl)
                .thumbnailUrl(imageUrl.replace(".jpg", "_thumb.jpg"))
                .imageOrder(imageOrder)
                .createdAt(LocalDateTime.now())
                .build();
    }
}
