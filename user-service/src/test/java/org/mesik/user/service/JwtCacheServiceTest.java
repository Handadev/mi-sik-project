package org.mesik.user.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.user.config.CacheProperties;
import org.mesik.user.dto.cache.JwtValidationResult;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.data.redis.core.ReactiveValueOperations;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@DisplayName("JwtCacheService 테스트")
@ExtendWith(MockitoExtension.class)
class JwtCacheServiceTest {

    @Mock
    private ReactiveRedisTemplate<String, String> redisTemplate;

    @Mock
    private ReactiveValueOperations<String, String> valueOperations;

    private CacheProperties cacheProperties;
    private ObjectMapper objectMapper;
    private JwtCacheService jwtCacheService;

    @BeforeEach
    void setUp() {
        cacheProperties = new CacheProperties();
        cacheProperties.setTtl(new CacheProperties.TtlProperties());
        cacheProperties.getTtl().setHot(Duration.ofMinutes(5));

        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        jwtCacheService = new JwtCacheService(redisTemplate, objectMapper, cacheProperties);
    }

    @Nested
    @DisplayName("토큰 해시 계산 테스트")
    class ComputeTokenHashTest {

        @Test
        @DisplayName("동일한 토큰은 동일한 해시를 반환한다")
        void sameToken_returnsSameHash() {
            String token = "eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9.test.signature";

            String hash1 = jwtCacheService.computeTokenHash(token);
            String hash2 = jwtCacheService.computeTokenHash(token);

            assertThat(hash1).isEqualTo(hash2);
        }

        @Test
        @DisplayName("다른 토큰은 다른 해시를 반환한다")
        void differentTokens_returnDifferentHashes() {
            String token1 = "eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9.test1.signature";
            String token2 = "eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9.test2.signature";

            String hash1 = jwtCacheService.computeTokenHash(token1);
            String hash2 = jwtCacheService.computeTokenHash(token2);

            assertThat(hash1).isNotEqualTo(hash2);
        }

        @Test
        @DisplayName("SHA-256 해시 형식을 반환한다 (64자 hex)")
        void returnsValidSha256Format() {
            String token = "eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9.test.signature";

            String hash = jwtCacheService.computeTokenHash(token);

            assertThat(hash).hasSize(64);
            assertThat(hash).matches("[a-f0-9]+");
        }
    }

    @Nested
    @DisplayName("JWT 검증 결과 캐싱 테스트")
    class CacheJwtValidationTest {

        @Test
        @DisplayName("JWT 검증 결과를 캐싱한다")
        void cachesJwtValidationResult() throws JsonProcessingException {
            String token = "test-token";
            JwtValidationResult result = new JwtValidationResult(1L, "test@example.com", "USER", System.currentTimeMillis() + 900000);

            when(redisTemplate.opsForValue()).thenReturn(valueOperations);
            when(valueOperations.set(anyString(), anyString(), any(Duration.class))).thenReturn(Mono.just(true));

            StepVerifier.create(jwtCacheService.cacheJwtValidation(token, result))
                    .verifyComplete();

            ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);
            ArgumentCaptor<String> valueCaptor = ArgumentCaptor.forClass(String.class);
            ArgumentCaptor<Duration> ttlCaptor = ArgumentCaptor.forClass(Duration.class);

            verify(valueOperations).set(keyCaptor.capture(), valueCaptor.capture(), ttlCaptor.capture());

            assertThat(keyCaptor.getValue()).startsWith("jwt:verify:");
            assertThat(ttlCaptor.getValue()).isEqualTo(Duration.ofMinutes(5));

            JwtValidationResult cached = objectMapper.readValue(valueCaptor.getValue(), JwtValidationResult.class);
            assertThat(cached.userId()).isEqualTo(1L);
            assertThat(cached.email()).isEqualTo("test@example.com");
        }

        @Test
        @DisplayName("캐시 키는 토큰 해시로 생성된다")
        void cacheKeyIsTokenHash() {
            String token = "test-token";
            JwtValidationResult result = new JwtValidationResult(1L, "test@example.com", "USER", System.currentTimeMillis() + 900000);

            when(redisTemplate.opsForValue()).thenReturn(valueOperations);
            when(valueOperations.set(anyString(), anyString(), any(Duration.class))).thenReturn(Mono.just(true));

            StepVerifier.create(jwtCacheService.cacheJwtValidation(token, result))
                    .verifyComplete();

            ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);
            verify(valueOperations).set(keyCaptor.capture(), anyString(), any(Duration.class));

            String expectedHash = jwtCacheService.computeTokenHash(token);
            assertThat(keyCaptor.getValue()).isEqualTo("jwt:verify:" + expectedHash);
        }
    }

    @Nested
    @DisplayName("캐시된 JWT 검증 결과 조회 테스트")
    class GetCachedJwtValidationTest {

        @Test
        @DisplayName("캐시된 결과가 있으면 반환한다")
        void returnsCachedResult() throws JsonProcessingException {
            String token = "test-token";
            JwtValidationResult result = new JwtValidationResult(1L, "test@example.com", "USER", System.currentTimeMillis() + 900000);
            String cachedJson = objectMapper.writeValueAsString(result);

            when(redisTemplate.opsForValue()).thenReturn(valueOperations);
            when(valueOperations.get(anyString())).thenReturn(Mono.just(cachedJson));

            StepVerifier.create(jwtCacheService.getCachedJwtValidation(token))
                    .assertNext(cached -> {
                        assertThat(cached.userId()).isEqualTo(1L);
                        assertThat(cached.email()).isEqualTo("test@example.com");
                        assertThat(cached.role()).isEqualTo("USER");
                    })
                    .verifyComplete();
        }

        @Test
        @DisplayName("캐시가 없으면 빈 Mono를 반환한다")
        void returnsEmptyWhenNotCached() {
            String token = "test-token";

            when(redisTemplate.opsForValue()).thenReturn(valueOperations);
            when(valueOperations.get(anyString())).thenReturn(Mono.empty());

            StepVerifier.create(jwtCacheService.getCachedJwtValidation(token))
                    .verifyComplete();
        }

        @Test
        @DisplayName("캐시된 결과가 만료되었으면 빈 Mono를 반환한다")
        void returnsEmptyWhenExpired() throws JsonProcessingException {
            String token = "test-token";
            JwtValidationResult expiredResult = new JwtValidationResult(1L, "test@example.com", "USER", System.currentTimeMillis() - 1000);
            String cachedJson = objectMapper.writeValueAsString(expiredResult);

            when(redisTemplate.opsForValue()).thenReturn(valueOperations);
            when(valueOperations.get(anyString())).thenReturn(Mono.just(cachedJson));

            StepVerifier.create(jwtCacheService.getCachedJwtValidation(token))
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("JWT 캐시 무효화 테스트")
    class InvalidateJwtCacheTest {

        @Test
        @DisplayName("캐시를 삭제하고 true를 반환한다")
        void deletesCache() {
            String token = "test-token";

            when(redisTemplate.delete(anyString())).thenReturn(Mono.just(1L));

            StepVerifier.create(jwtCacheService.invalidateJwtCache(token))
                    .expectNext(true)
                    .verifyComplete();

            ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);
            verify(redisTemplate).delete(keyCaptor.capture());

            String expectedHash = jwtCacheService.computeTokenHash(token);
            assertThat(keyCaptor.getValue()).isEqualTo("jwt:verify:" + expectedHash);
        }

        @Test
        @DisplayName("삭제할 캐시가 없으면 false를 반환한다")
        void returnsFalseWhenNothingDeleted() {
            String token = "test-token";

            when(redisTemplate.delete(anyString())).thenReturn(Mono.just(0L));

            StepVerifier.create(jwtCacheService.invalidateJwtCache(token))
                    .expectNext(false)
                    .verifyComplete();
        }
    }
}
