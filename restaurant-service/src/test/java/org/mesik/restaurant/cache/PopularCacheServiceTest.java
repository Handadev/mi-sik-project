package org.mesik.restaurant.cache;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.restaurant.config.CacheProperties;
import org.mesik.restaurant.dto.response.RestaurantResponse;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.data.redis.core.ReactiveValueOperations;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Duration;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
@DisplayName("PopularCacheService 테스트")
class PopularCacheServiceTest {

    @Mock
    private ReactiveRedisTemplate<String, PopularRestaurantCache> redisTemplate;

    @Mock
    private ReactiveValueOperations<String, PopularRestaurantCache> valueOps;

    private PopularCacheServiceImpl cacheService;
    private CacheProperties cacheProperties;

    private static final String CATEGORY_KOREAN = "한식";
    private static final String CATEGORY_ALL = "ALL";
    private static final int LIMIT = 100;

    @BeforeEach
    void setUp() {
        cacheProperties = new CacheProperties();
        cacheProperties.getTtl().setCold(Duration.ofHours(1));

        cacheService = new PopularCacheServiceImpl(redisTemplate, cacheProperties);
    }

    private List<RestaurantResponse> createSampleRestaurants(int count) {
        return java.util.stream.IntStream.range(0, count)
                .mapToObj(i -> new RestaurantResponse(
                        "rest-" + String.format("%03d", i),
                        "맛집" + i,
                        "서울시 강남구",
                        null,
                        "02-1234-5678",
                        List.of(CATEGORY_KOREAN),
                        null,
                        "한식",
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        4.5 - (i * 0.01),
                        (long) (1000 - i * 10),
                        null,
                        null
                ))
                .toList();
    }

    private PopularRestaurantCache createSampleCache(String category, int count) {
        return PopularRestaurantCache.of(category, createSampleRestaurants(count));
    }

    @Nested
    @DisplayName("getPopularByCategory 메서드")
    class GetPopularByCategoryTests {

        @Test
        @DisplayName("캐시 히트 시 캐시에서 반환")
        void getPopularByCategory_cacheHit_returnsCachedData() {
            // given
            String cacheKey = RestaurantCacheKeys.popularByCategory(CATEGORY_KOREAN);
            PopularRestaurantCache cachedData = createSampleCache(CATEGORY_KOREAN, 10);

            given(redisTemplate.opsForValue()).willReturn(valueOps);
            given(valueOps.get(cacheKey)).willReturn(Mono.just(cachedData));

            // when
            Mono<List<RestaurantResponse>> result = cacheService.getPopularByCategory(
                    CATEGORY_KOREAN,
                    LIMIT,
                    () -> Mono.just(createSampleRestaurants(10))
            );

            // then
            StepVerifier.create(result)
                    .assertNext(restaurants -> {
                        assertThat(restaurants).hasSize(10);
                        assertThat(restaurants.getFirst().id()).isEqualTo("rest-000");
                    })
                    .verifyComplete();

            verify(valueOps).get(cacheKey);
            verify(valueOps, never()).set(anyString(), any(), any(Duration.class));
        }

        @Test
        @DisplayName("캐시 미스 시 DB 조회 후 캐시 저장")
        void getPopularByCategory_cacheMiss_fetchesAndCaches() {
            // given
            String cacheKey = RestaurantCacheKeys.popularByCategory(CATEGORY_KOREAN);
            List<RestaurantResponse> dbData = createSampleRestaurants(100);

            given(redisTemplate.opsForValue()).willReturn(valueOps);
            given(valueOps.get(cacheKey)).willReturn(Mono.empty());
            given(valueOps.set(eq(cacheKey), any(PopularRestaurantCache.class), eq(Duration.ofHours(1))))
                    .willReturn(Mono.just(true));

            // when
            Mono<List<RestaurantResponse>> result = cacheService.getPopularByCategory(
                    CATEGORY_KOREAN,
                    LIMIT,
                    () -> Mono.just(dbData)
            );

            // then
            StepVerifier.create(result)
                    .assertNext(restaurants -> {
                        assertThat(restaurants).hasSize(100);
                    })
                    .verifyComplete();

            verify(valueOps).get(cacheKey);
            verify(valueOps).set(eq(cacheKey), any(PopularRestaurantCache.class), eq(Duration.ofHours(1)));
        }

        @Test
        @DisplayName("ALL 카테고리 조회")
        void getPopularByCategory_allCategory_returnsAllPopular() {
            // given
            String cacheKey = RestaurantCacheKeys.popularByCategory(CATEGORY_ALL);
            List<RestaurantResponse> allData = createSampleRestaurants(100);

            given(redisTemplate.opsForValue()).willReturn(valueOps);
            given(valueOps.get(cacheKey)).willReturn(Mono.empty());
            given(valueOps.set(eq(cacheKey), any(PopularRestaurantCache.class), eq(Duration.ofHours(1))))
                    .willReturn(Mono.just(true));

            // when
            Mono<List<RestaurantResponse>> result = cacheService.getPopularByCategory(
                    CATEGORY_ALL,
                    LIMIT,
                    () -> Mono.just(allData)
            );

            // then
            StepVerifier.create(result)
                    .assertNext(restaurants -> {
                        assertThat(restaurants).hasSize(100);
                    })
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("refreshAllCategories 메서드")
    class RefreshAllCategoriesTests {

        @Test
        @DisplayName("모든 카테고리 캐시 갱신")
        void refreshAllCategories_refreshesAll() {
            // given
            List<String> categories = List.of(CATEGORY_ALL, CATEGORY_KOREAN, "양식");

            given(redisTemplate.opsForValue()).willReturn(valueOps);
            given(valueOps.set(anyString(), any(PopularRestaurantCache.class), eq(Duration.ofHours(1))))
                    .willReturn(Mono.just(true));

            // when
            Mono<Long> result = cacheService.refreshAllCategories(
                    categories,
                    category -> Mono.just(createSampleRestaurants(10))
            );

            // then
            StepVerifier.create(result)
                    .expectNext(3L)
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("evictByCategory 메서드")
    class EvictByCategoryTests {

        @Test
        @DisplayName("카테고리 캐시 삭제")
        void evictByCategory_deletesCache() {
            // given
            String cacheKey = RestaurantCacheKeys.popularByCategory(CATEGORY_KOREAN);

            given(redisTemplate.delete(cacheKey)).willReturn(Mono.just(1L));

            // when
            Mono<Boolean> result = cacheService.evictByCategory(CATEGORY_KOREAN);

            // then
            StepVerifier.create(result)
                    .expectNext(true)
                    .verifyComplete();

            verify(redisTemplate).delete(cacheKey);
        }

        @Test
        @DisplayName("존재하지 않는 캐시 삭제 시 false 반환")
        void evictByCategory_nonExistent_returnsFalse() {
            // given
            String cacheKey = RestaurantCacheKeys.popularByCategory(CATEGORY_KOREAN);

            given(redisTemplate.delete(cacheKey)).willReturn(Mono.just(0L));

            // when
            Mono<Boolean> result = cacheService.evictByCategory(CATEGORY_KOREAN);

            // then
            StepVerifier.create(result)
                    .expectNext(false)
                    .verifyComplete();
        }
    }
}
