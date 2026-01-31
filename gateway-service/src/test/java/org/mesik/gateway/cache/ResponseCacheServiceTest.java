package org.mesik.gateway.cache;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.gateway.config.CacheProperties;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.data.redis.core.ReactiveValueOperations;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

/**
 * ResponseCacheService 단위 테스트
 */
@ExtendWith(MockitoExtension.class)
class ResponseCacheServiceTest {

    @Mock
    private ReactiveRedisTemplate<String, String> redisTemplate;

    @Mock
    private ReactiveValueOperations<String, String> valueOperations;

    private CacheProperties cacheProperties;
    private ResponseCacheService cacheService;

    @BeforeEach
    void setUp() {
        cacheProperties = new CacheProperties();
        cacheProperties.setTtl(new CacheProperties.TtlProperties());
        cacheProperties.getTtl().setWarm(Duration.ofMinutes(30));

        cacheService = new ResponseCacheService(redisTemplate, cacheProperties);
    }

    @Nested
    @DisplayName("캐시 조회")
    class GetCacheTests {

        @Test
        @DisplayName("캐시된 응답이 있으면 반환")
        void get_shouldReturnCachedResponse() {
            String cacheKey = "gateway:response:GET:/api/v1/restaurants";
            String cachedBody = "{\"success\":true,\"data\":[]}";

            when(redisTemplate.opsForValue()).thenReturn(valueOperations);
            when(valueOperations.get(cacheKey)).thenReturn(Mono.just(cachedBody));

            StepVerifier.create(cacheService.get(cacheKey))
                    .expectNext(cachedBody)
                    .verifyComplete();
        }

        @Test
        @DisplayName("캐시가 없으면 empty 반환")
        void get_shouldReturnEmptyWhenNotCached() {
            String cacheKey = "gateway:response:GET:/api/v1/restaurants/999";

            when(redisTemplate.opsForValue()).thenReturn(valueOperations);
            when(valueOperations.get(cacheKey)).thenReturn(Mono.empty());

            StepVerifier.create(cacheService.get(cacheKey))
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("캐시 저장")
    class SetCacheTests {

        @Test
        @DisplayName("응답을 TTL과 함께 저장")
        void set_shouldStoreResponseWithTtl() {
            String cacheKey = "gateway:response:GET:/api/v1/restaurants";
            String body = "{\"success\":true,\"data\":[]}";
            Duration ttl = Duration.ofMinutes(30);

            when(redisTemplate.opsForValue()).thenReturn(valueOperations);
            when(valueOperations.set(eq(cacheKey), eq(body), eq(ttl))).thenReturn(Mono.just(true));

            StepVerifier.create(cacheService.set(cacheKey, body, ttl))
                    .expectNext(true)
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("캐시 무효화")
    class InvalidateCacheTests {

        @Test
        @DisplayName("단일 키 캐시 삭제")
        void invalidate_shouldDeleteKey() {
            String cacheKey = "gateway:response:GET:/api/v1/restaurants/123";

            when(redisTemplate.delete(cacheKey)).thenReturn(Mono.just(1L));

            StepVerifier.create(cacheService.invalidate(cacheKey))
                    .expectNext(1L)
                    .verifyComplete();
        }

        @Test
        @DisplayName("패턴 기반 캐시 무효화")
        void invalidateByPattern_shouldDeleteMatchingKeys() {
            String pattern = "gateway:response:*:/api/v1/restaurants/*";

            when(redisTemplate.keys(pattern)).thenReturn(reactor.core.publisher.Flux.just(
                    "gateway:response:GET:/api/v1/restaurants/1",
                    "gateway:response:GET:/api/v1/restaurants/2"
            ));
            when(redisTemplate.delete(any(String.class))).thenReturn(Mono.just(1L));

            StepVerifier.create(cacheService.invalidateByPattern(pattern))
                    .expectNext(2L)
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("캐시 키 생성")
    class CacheKeyTests {

        @Test
        @DisplayName("경로만으로 캐시 키 생성")
        void buildKey_shouldGenerateKeyFromPath() {
            String key = ResponseCacheService.buildCacheKey("GET", "/api/v1/restaurants", null);
            assertThat(key).isEqualTo("gateway:response:GET:/api/v1/restaurants");
        }

        @Test
        @DisplayName("경로와 쿼리 파라미터로 캐시 키 생성")
        void buildKey_shouldGenerateKeyWithQueryParams() {
            String key = ResponseCacheService.buildCacheKey("GET", "/api/v1/restaurants", "page=1&size=20");
            assertThat(key).isEqualTo("gateway:response:GET:/api/v1/restaurants?page=1&size=20");
        }

        @Test
        @DisplayName("쿼리 파라미터가 빈 문자열이면 경로만 사용")
        void buildKey_shouldIgnoreEmptyQueryParams() {
            String key = ResponseCacheService.buildCacheKey("GET", "/api/v1/restaurants", "");
            assertThat(key).isEqualTo("gateway:response:GET:/api/v1/restaurants");
        }
    }

    @Nested
    @DisplayName("ETag 생성")
    class ETagTests {

        @Test
        @DisplayName("응답 본문으로 ETag 생성")
        void generateETag_shouldCreateHashFromBody() {
            String body = "{\"success\":true,\"data\":[]}";
            String etag = ResponseCacheService.generateETag(body);

            assertThat(etag).isNotNull();
            assertThat(etag).startsWith("\"");
            assertThat(etag).endsWith("\"");
        }

        @Test
        @DisplayName("같은 본문은 같은 ETag 생성")
        void generateETag_shouldBeConsistent() {
            String body = "{\"success\":true,\"data\":[]}";
            String etag1 = ResponseCacheService.generateETag(body);
            String etag2 = ResponseCacheService.generateETag(body);

            assertThat(etag1).isEqualTo(etag2);
        }

        @Test
        @DisplayName("다른 본문은 다른 ETag 생성")
        void generateETag_shouldDifferForDifferentBodies() {
            String etag1 = ResponseCacheService.generateETag("{\"data\":1}");
            String etag2 = ResponseCacheService.generateETag("{\"data\":2}");

            assertThat(etag1).isNotEqualTo(etag2);
        }
    }
}
