package org.mesik.restaurant.cache;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.restaurant.config.CacheProperties;
import org.mesik.restaurant.domain.document.Restaurant;
import org.mesik.restaurant.domain.enums.MainCategory;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.data.redis.core.ReactiveValueOperations;
import reactor.core.publisher.Flux;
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
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
@DisplayName("MarkerCacheService 테스트")
class MarkerCacheServiceTest {

    @Mock
    private ReactiveRedisTemplate<String, H3MarkerCache> redisTemplate;

    @Mock
    private ReactiveValueOperations<String, H3MarkerCache> valueOps;

    private MarkerCacheServiceImpl cacheService;
    private CacheProperties cacheProperties;

    private static final String H3_INDEX = "8530e1d9fffffff";
    private static final int RESOLUTION = 5;
    private static final double LAT = 37.5665;
    private static final double LNG = 126.978;

    @BeforeEach
    void setUp() {
        cacheProperties = new CacheProperties();
        cacheProperties.getTtl().setHot(Duration.ofMinutes(5));

        cacheService = new MarkerCacheServiceImpl(redisTemplate, cacheProperties);
    }

    private Restaurant createSampleRestaurant(String id, String name, double lat, double lng) {
        return Restaurant.builder()
                .id(id)
                .name(name)
                .coordinates(new GeoJsonPoint(lng, lat))
                .foodTypes(List.of("한식"))
                .mainCategory(MainCategory.KOREAN)
                .build();
    }

    private H3MarkerCache createSampleCache() {
        List<MarkerCacheEntry> markers = List.of(
                new MarkerCacheEntry("rest-001", "맛집1", LAT, LNG, List.of("한식"), MainCategory.KOREAN),
                new MarkerCacheEntry("rest-002", "맛집2", LAT + 0.001, LNG + 0.001, List.of("양식"), MainCategory.WESTERN)
        );
        return H3MarkerCache.of(H3_INDEX, RESOLUTION, markers);
    }

    @Nested
    @DisplayName("getCachedOrFetch 메서드")
    class GetCachedOrFetchTests {

        @Test
        @DisplayName("캐시 히트 시 캐시에서 반환")
        void getCachedOrFetch_cacheHit_returnsCachedData() {
            // given
            String cacheKey = RestaurantCacheKeys.markerH3(RESOLUTION, H3_INDEX);
            H3MarkerCache cachedData = createSampleCache();

            given(redisTemplate.opsForValue()).willReturn(valueOps);
            given(valueOps.get(cacheKey)).willReturn(Mono.just(cachedData));

            // when
            Mono<H3MarkerCache> result = cacheService.getCachedOrFetch(
                    H3_INDEX,
                    RESOLUTION,
                    () -> Mono.just(List.of(
                            createSampleRestaurant("rest-001", "맛집1", LAT, LNG)
                    ))
            );

            // then
            StepVerifier.create(result)
                    .assertNext(cache -> {
                        assertThat(cache.markers()).hasSize(2);
                        assertThat(cache.h3Index()).isEqualTo(H3_INDEX);
                        assertThat(cache.resolution()).isEqualTo(RESOLUTION);
                    })
                    .verifyComplete();

            verify(valueOps).get(cacheKey);
            verify(valueOps, never()).set(anyString(), any(), any(Duration.class));
        }

        @Test
        @DisplayName("캐시 미스 시 DB 조회 후 캐시 저장")
        void getCachedOrFetch_cacheMiss_fetchesAndCaches() {
            // given
            String cacheKey = RestaurantCacheKeys.markerH3(RESOLUTION, H3_INDEX);
            List<Restaurant> dbResult = List.of(
                    createSampleRestaurant("rest-001", "맛집1", LAT, LNG),
                    createSampleRestaurant("rest-002", "맛집2", LAT + 0.001, LNG + 0.001)
            );

            given(redisTemplate.opsForValue()).willReturn(valueOps);
            given(valueOps.get(cacheKey)).willReturn(Mono.empty());
            given(valueOps.set(eq(cacheKey), any(H3MarkerCache.class), eq(Duration.ofMinutes(5))))
                    .willReturn(Mono.just(true));

            // when
            Mono<H3MarkerCache> result = cacheService.getCachedOrFetch(
                    H3_INDEX,
                    RESOLUTION,
                    () -> Mono.just(dbResult)
            );

            // then
            StepVerifier.create(result)
                    .assertNext(cache -> {
                        assertThat(cache.markers()).hasSize(2);
                        assertThat(cache.markers().get(0).id()).isEqualTo("rest-001");
                        assertThat(cache.markers().get(0).name()).isEqualTo("맛집1");
                    })
                    .verifyComplete();

            verify(valueOps).get(cacheKey);
            verify(valueOps).set(eq(cacheKey), any(H3MarkerCache.class), eq(Duration.ofMinutes(5)));
        }

        @Test
        @DisplayName("DB 조회 결과가 비어있어도 캐시 저장")
        void getCachedOrFetch_emptyResult_stillCaches() {
            // given
            String cacheKey = RestaurantCacheKeys.markerH3(RESOLUTION, H3_INDEX);

            given(redisTemplate.opsForValue()).willReturn(valueOps);
            given(valueOps.get(cacheKey)).willReturn(Mono.empty());
            given(valueOps.set(eq(cacheKey), any(H3MarkerCache.class), eq(Duration.ofMinutes(5))))
                    .willReturn(Mono.just(true));

            // when
            Mono<H3MarkerCache> result = cacheService.getCachedOrFetch(
                    H3_INDEX,
                    RESOLUTION,
                    () -> Mono.just(List.of())
            );

            // then
            StepVerifier.create(result)
                    .assertNext(cache -> {
                        assertThat(cache.markers()).isEmpty();
                        assertThat(cache.h3Index()).isEqualTo(H3_INDEX);
                    })
                    .verifyComplete();

            verify(valueOps).set(eq(cacheKey), any(H3MarkerCache.class), eq(Duration.ofMinutes(5)));
        }
    }

    @Nested
    @DisplayName("getMarkersForMultipleH3 메서드")
    class GetMarkersForMultipleH3Tests {

        @Test
        @DisplayName("여러 H3 인덱스의 마커를 병렬 조회")
        void getMarkersForMultipleH3_fetchesMultiple() {
            // given
            String h3Index1 = "8530e1d9fffffff";
            String h3Index2 = "8530e1dafffffff";
            String cacheKey1 = RestaurantCacheKeys.markerH3(RESOLUTION, h3Index1);
            String cacheKey2 = RestaurantCacheKeys.markerH3(RESOLUTION, h3Index2);

            H3MarkerCache cache1 = H3MarkerCache.of(h3Index1, RESOLUTION, List.of(
                    new MarkerCacheEntry("rest-001", "맛집1", LAT, LNG, List.of("한식"), MainCategory.KOREAN)
            ));
            H3MarkerCache cache2 = H3MarkerCache.of(h3Index2, RESOLUTION, List.of(
                    new MarkerCacheEntry("rest-002", "맛집2", LAT + 0.01, LNG + 0.01, List.of("양식"), MainCategory.WESTERN)
            ));

            given(redisTemplate.opsForValue()).willReturn(valueOps);
            given(valueOps.get(cacheKey1)).willReturn(Mono.just(cache1));
            given(valueOps.get(cacheKey2)).willReturn(Mono.just(cache2));

            // when
            Flux<H3MarkerCache> result = cacheService.getMarkersForMultipleH3(
                    List.of(h3Index1, h3Index2),
                    RESOLUTION,
                    h3Index -> Mono.just(List.of())  // 캐시 히트이므로 호출되지 않음
            );

            // then
            StepVerifier.create(result)
                    .assertNext(cache -> assertThat(cache.h3Index()).isEqualTo(h3Index1))
                    .assertNext(cache -> assertThat(cache.h3Index()).isEqualTo(h3Index2))
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("evictByH3Index 메서드")
    class EvictByH3IndexTests {

        @Test
        @DisplayName("특정 H3 인덱스의 모든 해상도 마커 캐시 삭제")
        void evictByH3Index_deletesAllResolutions() {
            // given
            String pattern = RestaurantCacheKeys.markerH3Pattern(H3_INDEX);
            List<String> matchingKeys = List.of(
                    RestaurantCacheKeys.markerH3(5, H3_INDEX),
                    RestaurantCacheKeys.markerH3(6, H3_INDEX),
                    RestaurantCacheKeys.markerH3(7, H3_INDEX)
            );

            given(redisTemplate.keys(pattern)).willReturn(Flux.fromIterable(matchingKeys));
            given(redisTemplate.delete(matchingKeys.get(0))).willReturn(Mono.just(1L));
            given(redisTemplate.delete(matchingKeys.get(1))).willReturn(Mono.just(1L));
            given(redisTemplate.delete(matchingKeys.get(2))).willReturn(Mono.just(1L));

            // when
            Mono<Long> result = cacheService.evictByH3Index(H3_INDEX);

            // then
            StepVerifier.create(result)
                    .expectNext(3L)
                    .verifyComplete();

            verify(redisTemplate).keys(pattern);
            verify(redisTemplate, times(3)).delete(anyString());
        }

        @Test
        @DisplayName("매칭 키가 없으면 0 반환")
        void evictByH3Index_noMatchingKeys_returnsZero() {
            // given
            String pattern = RestaurantCacheKeys.markerH3Pattern(H3_INDEX);

            given(redisTemplate.keys(pattern)).willReturn(Flux.empty());

            // when
            Mono<Long> result = cacheService.evictByH3Index(H3_INDEX);

            // then
            StepVerifier.create(result)
                    .expectNext(0L)
                    .verifyComplete();

            verify(redisTemplate).keys(pattern);
            verify(redisTemplate, never()).delete(anyString());
        }
    }

    @Nested
    @DisplayName("zoomToResolution 메서드")
    class ZoomToResolutionTests {

        @Test
        @DisplayName("줌 레벨 7-9는 해상도 5 반환")
        void zoomToResolution_lowZoom_returnsRes5() {
            assertThat(MarkerCacheServiceImpl.zoomToResolution(7)).isEqualTo(5);
            assertThat(MarkerCacheServiceImpl.zoomToResolution(8)).isEqualTo(5);
            assertThat(MarkerCacheServiceImpl.zoomToResolution(9)).isEqualTo(5);
        }

        @Test
        @DisplayName("줌 레벨 10-12는 해상도 6 반환")
        void zoomToResolution_mediumZoom_returnsRes6() {
            assertThat(MarkerCacheServiceImpl.zoomToResolution(10)).isEqualTo(6);
            assertThat(MarkerCacheServiceImpl.zoomToResolution(11)).isEqualTo(6);
            assertThat(MarkerCacheServiceImpl.zoomToResolution(12)).isEqualTo(6);
        }

        @Test
        @DisplayName("줌 레벨 13-14는 해상도 7 반환")
        void zoomToResolution_highZoom_returnsRes7() {
            assertThat(MarkerCacheServiceImpl.zoomToResolution(13)).isEqualTo(7);
            assertThat(MarkerCacheServiceImpl.zoomToResolution(14)).isEqualTo(7);
        }

        @Test
        @DisplayName("줌 레벨 15 이상은 해상도 8 반환")
        void zoomToResolution_veryHighZoom_returnsRes8() {
            assertThat(MarkerCacheServiceImpl.zoomToResolution(15)).isEqualTo(8);
            assertThat(MarkerCacheServiceImpl.zoomToResolution(16)).isEqualTo(8);
            assertThat(MarkerCacheServiceImpl.zoomToResolution(20)).isEqualTo(8);
        }

        @Test
        @DisplayName("줌 레벨 7 미만은 해상도 5 반환")
        void zoomToResolution_veryLowZoom_returnsRes5() {
            assertThat(MarkerCacheServiceImpl.zoomToResolution(5)).isEqualTo(5);
            assertThat(MarkerCacheServiceImpl.zoomToResolution(6)).isEqualTo(5);
        }
    }
}
