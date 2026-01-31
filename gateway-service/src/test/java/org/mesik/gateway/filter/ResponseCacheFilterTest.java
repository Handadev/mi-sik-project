package org.mesik.gateway.filter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.gateway.cache.ResponseCacheService;
import org.mesik.gateway.config.CacheProperties;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.core.Ordered;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * ResponseCacheFilter 단위 테스트
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ResponseCacheFilterTest {

    @Mock
    private ResponseCacheService cacheService;

    @Mock
    private CacheProperties cacheProperties;

    @Mock
    private CacheProperties.TtlProperties ttlProperties;

    private ResponseCacheFilter filter;

    @BeforeEach
    void setUp() {
        when(cacheProperties.getTtl()).thenReturn(ttlProperties);
        when(ttlProperties.getWarm()).thenReturn(Duration.ofMinutes(30));
        when(ttlProperties.getHot()).thenReturn(Duration.ofMinutes(5));

        filter = new ResponseCacheFilter(cacheService, cacheProperties);
    }

    private WebFilterChain mockChain() {
        return exchange -> Mono.empty();
    }

    @Nested
    @DisplayName("캐시 대상 경로 테스트")
    class CacheablePathTests {

        @Test
        @DisplayName("GET /api/v1/restaurants는 캐시 대상")
        void restaurantsList_shouldBeCacheable() {
            assertThat(filter.isCacheablePath("/api/v1/restaurants")).isTrue();
        }

        @Test
        @DisplayName("GET /api/v1/restaurants/{id}는 캐시 대상")
        void restaurantDetail_shouldBeCacheable() {
            assertThat(filter.isCacheablePath("/api/v1/restaurants/123")).isTrue();
        }

        @Test
        @DisplayName("GET /api/v1/restaurants/nearby는 캐시 대상")
        void restaurantsNearby_shouldBeCacheable() {
            assertThat(filter.isCacheablePath("/api/v1/restaurants/nearby")).isTrue();
        }

        @Test
        @DisplayName("GET /api/v1/reviews/restaurant/{id}는 캐시 대상")
        void restaurantReviews_shouldBeCacheable() {
            assertThat(filter.isCacheablePath("/api/v1/reviews/restaurant/123")).isTrue();
        }

        @Test
        @DisplayName("/api/v1/users/**는 캐시 대상 아님")
        void userPaths_shouldNotBeCacheable() {
            assertThat(filter.isCacheablePath("/api/v1/users/me")).isFalse();
            assertThat(filter.isCacheablePath("/api/v1/users/123")).isFalse();
        }

        @Test
        @DisplayName("/api/v1/auth/**는 캐시 대상 아님")
        void authPaths_shouldNotBeCacheable() {
            assertThat(filter.isCacheablePath("/api/v1/auth/login")).isFalse();
            assertThat(filter.isCacheablePath("/api/v1/auth/refresh")).isFalse();
        }
    }

    @Nested
    @DisplayName("캐시 대상 메서드 테스트")
    class CacheableMethodTests {

        @Test
        @DisplayName("GET 요청만 캐시 대상")
        void get_shouldBeCacheable() {
            assertThat(filter.isCacheableMethod(HttpMethod.GET)).isTrue();
        }

        @Test
        @DisplayName("POST 요청은 캐시 대상 아님")
        void post_shouldNotBeCacheable() {
            assertThat(filter.isCacheableMethod(HttpMethod.POST)).isFalse();
        }

        @Test
        @DisplayName("PUT 요청은 캐시 대상 아님")
        void put_shouldNotBeCacheable() {
            assertThat(filter.isCacheableMethod(HttpMethod.PUT)).isFalse();
        }

        @Test
        @DisplayName("DELETE 요청은 캐시 대상 아님")
        void delete_shouldNotBeCacheable() {
            assertThat(filter.isCacheableMethod(HttpMethod.DELETE)).isFalse();
        }
    }

    @Nested
    @DisplayName("캐시 히트 테스트")
    class CacheHitTests {

        @Test
        @DisplayName("캐시 히트 시 캐시된 응답 반환")
        void cacheHit_shouldReturnCachedResponse() {
            String cachedBody = "{\"success\":true,\"data\":[]}";

            // anyString()으로 캐시 키 매칭
            when(cacheService.get(anyString())).thenReturn(Mono.just(cachedBody));
            when(cacheService.getTtlForPath(anyString())).thenReturn(Duration.ofMinutes(30));

            MockServerHttpRequest request = MockServerHttpRequest
                    .get("/api/v1/restaurants")
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            StepVerifier.create(filter.filter(exchange, mockChain()))
                    .verifyComplete();

            assertThat(exchange.getResponse().getHeaders().getFirst("X-Cache")).isEqualTo("HIT");
        }

        @Test
        @DisplayName("캐시 히트 시 Cache-Control 헤더 포함")
        void cacheHit_shouldIncludeCacheControlHeader() {
            String cachedBody = "{\"success\":true,\"data\":[]}";

            when(cacheService.get(anyString())).thenReturn(Mono.just(cachedBody));
            when(cacheService.getTtlForPath(anyString())).thenReturn(Duration.ofMinutes(30));

            MockServerHttpRequest request = MockServerHttpRequest
                    .get("/api/v1/restaurants")
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            StepVerifier.create(filter.filter(exchange, mockChain()))
                    .verifyComplete();

            String cacheControl = exchange.getResponse().getHeaders().getCacheControl();
            assertThat(cacheControl).contains("max-age=");
        }

        @Test
        @DisplayName("캐시 히트 시 ETag 헤더 포함")
        void cacheHit_shouldIncludeETagHeader() {
            String cachedBody = "{\"success\":true,\"data\":[]}";

            when(cacheService.get(anyString())).thenReturn(Mono.just(cachedBody));
            when(cacheService.getTtlForPath(anyString())).thenReturn(Duration.ofMinutes(30));

            MockServerHttpRequest request = MockServerHttpRequest
                    .get("/api/v1/restaurants")
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            StepVerifier.create(filter.filter(exchange, mockChain()))
                    .verifyComplete();

            String etag = exchange.getResponse().getHeaders().getETag();
            assertThat(etag).isNotNull();
            assertThat(etag).startsWith("\"");
        }
    }

    @Nested
    @DisplayName("If-None-Match 처리 테스트")
    class IfNoneMatchTests {

        @Test
        @DisplayName("ETag 일치 시 304 Not Modified 반환")
        void matchingETag_shouldReturn304() {
            String cachedBody = "{\"success\":true,\"data\":[]}";
            String etag = ResponseCacheService.generateETag(cachedBody);

            when(cacheService.get(anyString())).thenReturn(Mono.just(cachedBody));
            when(cacheService.getTtlForPath(anyString())).thenReturn(Duration.ofMinutes(30));

            MockServerHttpRequest request = MockServerHttpRequest
                    .get("/api/v1/restaurants")
                    .header("If-None-Match", etag)
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            StepVerifier.create(filter.filter(exchange, mockChain()))
                    .verifyComplete();

            assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.NOT_MODIFIED);
        }

        @Test
        @DisplayName("ETag 불일치 시 전체 응답 반환")
        void nonMatchingETag_shouldReturnFullResponse() {
            String cachedBody = "{\"success\":true,\"data\":[]}";

            when(cacheService.get(anyString())).thenReturn(Mono.just(cachedBody));
            when(cacheService.getTtlForPath(anyString())).thenReturn(Duration.ofMinutes(30));

            MockServerHttpRequest request = MockServerHttpRequest
                    .get("/api/v1/restaurants")
                    .header("If-None-Match", "\"different-etag\"")
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            StepVerifier.create(filter.filter(exchange, mockChain()))
                    .verifyComplete();

            assertThat(exchange.getResponse().getStatusCode()).isNotEqualTo(HttpStatus.NOT_MODIFIED);
        }
    }

    @Nested
    @DisplayName("캐시 미스 테스트")
    class CacheMissTests {

        @Test
        @DisplayName("캐시 미스 시 체인 진행")
        void cacheMiss_shouldProceedWithChain() {
            when(cacheService.get(anyString())).thenReturn(Mono.empty());
            when(cacheService.getTtlForPath(anyString())).thenReturn(Duration.ofMinutes(30));

            MockServerHttpRequest request = MockServerHttpRequest
                    .get("/api/v1/restaurants")
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            StepVerifier.create(filter.filter(exchange, mockChain()))
                    .verifyComplete();

            assertThat(exchange.getResponse().getHeaders().getFirst("X-Cache")).isEqualTo("MISS");
        }
    }

    @Nested
    @DisplayName("POST/PUT/DELETE 캐시 무효화 테스트")
    class CacheInvalidationTests {

        @Test
        @DisplayName("POST 요청 시 관련 캐시 무효화")
        void postRequest_shouldInvalidateCache() {
            when(cacheService.invalidateByPattern(anyString())).thenReturn(Mono.just(1L));

            MockServerHttpRequest request = MockServerHttpRequest
                    .post("/api/v1/restaurants")
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            StepVerifier.create(filter.filter(exchange, mockChain()))
                    .verifyComplete();

            verify(cacheService).invalidateByPattern(contains("/api/v1/restaurants"));
        }

        @Test
        @DisplayName("PUT 요청 시 관련 캐시 무효화")
        void putRequest_shouldInvalidateCache() {
            when(cacheService.invalidateByPattern(anyString())).thenReturn(Mono.just(1L));

            MockServerHttpRequest request = MockServerHttpRequest
                    .put("/api/v1/restaurants/123")
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            StepVerifier.create(filter.filter(exchange, mockChain()))
                    .verifyComplete();

            verify(cacheService).invalidateByPattern(contains("/api/v1/restaurants"));
        }

        @Test
        @DisplayName("DELETE 요청 시 관련 캐시 무효화")
        void deleteRequest_shouldInvalidateCache() {
            when(cacheService.invalidateByPattern(anyString())).thenReturn(Mono.just(1L));

            MockServerHttpRequest request = MockServerHttpRequest
                    .delete("/api/v1/restaurants/123")
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            StepVerifier.create(filter.filter(exchange, mockChain()))
                    .verifyComplete();

            verify(cacheService).invalidateByPattern(contains("/api/v1/restaurants"));
        }
    }

    @Nested
    @DisplayName("필터 순서 테스트")
    class FilterOrderTests {

        @Test
        @DisplayName("인증 필터 이후 실행")
        void filterOrder_shouldBeAfterAuthentication() {
            int order = filter.getOrder();
            // HIGHEST_PRECEDENCE + 15 = 인증 필터(+10) 이후
            assertThat(order).isEqualTo(Ordered.HIGHEST_PRECEDENCE + 15);
        }
    }
}
