package org.mesik.restaurant.cache;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.restaurant.config.CacheProperties;
import org.mesik.restaurant.dto.response.PageInfo;
import org.mesik.restaurant.dto.response.RestaurantListResponse;
import org.mesik.restaurant.dto.response.RestaurantResponse;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.connection.ReactiveRedisConnection;
import org.springframework.data.redis.connection.ReactiveRedisConnectionFactory;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.data.redis.core.ReactiveValueOperations;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.nio.ByteBuffer;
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
@DisplayName("RegionalCacheService 테스트")
class RegionalCacheServiceTest {

    @Mock
    private ReactiveRedisTemplate<String, RegionalRestaurantCache> redisTemplate;

    @Mock
    private ReactiveValueOperations<String, RegionalRestaurantCache> valueOps;

    @Mock
    private ReactiveRedisConnectionFactory connectionFactory;

    @Mock
    private ReactiveRedisConnection connection;

    private RegionalCacheServiceImpl cacheService;
    private CacheProperties cacheProperties;

    private static final String H3_INDEX = "8730e1d9edfffff";
    private static final int PAGE = 0;
    private static final int SIZE = 20;

    @BeforeEach
    void setUp() {
        cacheProperties = new CacheProperties();
        cacheProperties.getTtl().setHot(Duration.ofMinutes(5));

        cacheService = new RegionalCacheServiceImpl(redisTemplate, cacheProperties);
    }

    private RestaurantListResponse createSampleResponse() {
        RestaurantResponse restaurant = new RestaurantResponse(
                "rest-001",
                "맛집1",
                "서울시 강남구",
                null,
                "02-1234-5678",
                List.of("한식"),
                null,
                "한식",
                null,
                null,
                null,
                null,
                null,
                null,
                4.5,
                100L,
                500.0,
                null
        );
        PageInfo pageInfo = PageInfo.of(PAGE, SIZE, 1L);
        return RestaurantListResponse.of(List.of(restaurant), pageInfo);
    }

    private RegionalRestaurantCache createSampleCache() {
        RestaurantResponse restaurant = new RestaurantResponse(
                "rest-001",
                "맛집1",
                "서울시 강남구",
                null,
                "02-1234-5678",
                List.of("한식"),
                null,
                "한식",
                null,
                null,
                null,
                null,
                null,
                null,
                4.5,
                100L,
                500.0,
                null
        );
        return RegionalRestaurantCache.of(H3_INDEX, PAGE, List.of(restaurant), 1L);
    }

    @Nested
    @DisplayName("getCachedOrFetch 메서드")
    class GetCachedOrFetchTests {

        @Test
        @DisplayName("캐시 히트 시 캐시에서 반환")
        void getCachedOrFetch_cacheHit_returnsCachedData() {
            // given
            String cacheKey = RestaurantCacheKeys.h3RegionWithPage(H3_INDEX, PAGE);
            RegionalRestaurantCache cachedData = createSampleCache();

            given(redisTemplate.opsForValue()).willReturn(valueOps);
            given(valueOps.get(cacheKey)).willReturn(Mono.just(cachedData));

            // when
            Mono<RestaurantListResponse> result = cacheService.getCachedOrFetch(
                    H3_INDEX,
                    PAGE,
                    () -> Mono.just(createSampleResponse())
            );

            // then
            StepVerifier.create(result)
                    .assertNext(response -> {
                        assertThat(response.content()).hasSize(1);
                        assertThat(response.content().getFirst().id()).isEqualTo("rest-001");
                        assertThat(response.page().page()).isEqualTo(PAGE);
                    })
                    .verifyComplete();

            verify(valueOps).get(cacheKey);
            verify(valueOps, never()).set(anyString(), any(), any(Duration.class));
        }

        @Test
        @DisplayName("캐시 미스 시 DB 조회 후 캐시 저장")
        void getCachedOrFetch_cacheMiss_fetchesAndCaches() {
            // given
            String cacheKey = RestaurantCacheKeys.h3RegionWithPage(H3_INDEX, PAGE);
            RestaurantListResponse dbResponse = createSampleResponse();

            given(redisTemplate.opsForValue()).willReturn(valueOps);
            given(valueOps.get(cacheKey)).willReturn(Mono.empty());
            given(valueOps.set(eq(cacheKey), any(RegionalRestaurantCache.class), eq(Duration.ofMinutes(5))))
                    .willReturn(Mono.just(true));

            // when
            Mono<RestaurantListResponse> result = cacheService.getCachedOrFetch(
                    H3_INDEX,
                    PAGE,
                    () -> Mono.just(dbResponse)
            );

            // then
            StepVerifier.create(result)
                    .assertNext(response -> {
                        assertThat(response.content()).hasSize(1);
                        assertThat(response.content().getFirst().name()).isEqualTo("맛집1");
                    })
                    .verifyComplete();

            verify(valueOps).get(cacheKey);
            verify(valueOps).set(eq(cacheKey), any(RegionalRestaurantCache.class), eq(Duration.ofMinutes(5)));
        }

        @Test
        @DisplayName("DB 조회 결과가 비어있어도 캐시 저장")
        void getCachedOrFetch_emptyResult_stillCaches() {
            // given
            String cacheKey = RestaurantCacheKeys.h3RegionWithPage(H3_INDEX, PAGE);
            RestaurantListResponse emptyResponse = RestaurantListResponse.of(
                    List.of(),
                    PageInfo.of(PAGE, SIZE, 0L)
            );

            given(redisTemplate.opsForValue()).willReturn(valueOps);
            given(valueOps.get(cacheKey)).willReturn(Mono.empty());
            given(valueOps.set(eq(cacheKey), any(RegionalRestaurantCache.class), eq(Duration.ofMinutes(5))))
                    .willReturn(Mono.just(true));

            // when
            Mono<RestaurantListResponse> result = cacheService.getCachedOrFetch(
                    H3_INDEX,
                    PAGE,
                    () -> Mono.just(emptyResponse)
            );

            // then
            StepVerifier.create(result)
                    .assertNext(response -> {
                        assertThat(response.content()).isEmpty();
                        assertThat(response.page().totalElements()).isEqualTo(0);
                    })
                    .verifyComplete();

            verify(valueOps).set(eq(cacheKey), any(RegionalRestaurantCache.class), eq(Duration.ofMinutes(5)));
        }
    }

    @Nested
    @DisplayName("evictByH3Index 메서드")
    class EvictByH3IndexTests {

        @Test
        @DisplayName("H3 인덱스 패턴으로 캐시 삭제")
        void evictByH3Index_deletesMatchingKeys() {
            // given
            String pattern = RestaurantCacheKeys.h3RegionPattern(H3_INDEX);
            List<String> matchingKeys = List.of(
                    RestaurantCacheKeys.h3RegionWithPage(H3_INDEX, 0),
                    RestaurantCacheKeys.h3RegionWithPage(H3_INDEX, 1),
                    RestaurantCacheKeys.h3RegionWithPage(H3_INDEX, 2)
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
            String pattern = RestaurantCacheKeys.h3RegionPattern(H3_INDEX);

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
}
