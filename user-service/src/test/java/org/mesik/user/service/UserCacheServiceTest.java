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
import org.mesik.user.domain.enums.AuthProvider;
import org.mesik.user.dto.response.UserResponse;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.data.redis.core.ReactiveValueOperations;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Duration;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@DisplayName("UserCacheService 테스트")
@ExtendWith(MockitoExtension.class)
class UserCacheServiceTest {

    @Mock
    private ReactiveRedisTemplate<String, String> redisTemplate;

    @Mock
    private ReactiveValueOperations<String, String> valueOperations;

    private CacheProperties cacheProperties;
    private ObjectMapper objectMapper;
    private UserCacheService userCacheService;

    @BeforeEach
    void setUp() {
        cacheProperties = new CacheProperties();
        cacheProperties.setTtl(new CacheProperties.TtlProperties());
        cacheProperties.getTtl().setWarm(Duration.ofMinutes(30));

        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        userCacheService = new UserCacheService(redisTemplate, objectMapper, cacheProperties);
    }

    private UserResponse createTestUserResponse() {
        return new UserResponse(
                1L,
                "test@example.com",
                "테스트유저",
                "https://example.com/profile.jpg",
                AuthProvider.LOCAL,
                LocalDateTime.now()
        );
    }

    @Nested
    @DisplayName("사용자 프로필 캐싱 테스트")
    class CacheUserProfileTest {

        @Test
        @DisplayName("사용자 프로필을 캐싱한다")
        void cachesUserProfile() throws JsonProcessingException {
            Long userId = 1L;
            UserResponse profile = createTestUserResponse();

            when(redisTemplate.opsForValue()).thenReturn(valueOperations);
            when(valueOperations.set(anyString(), anyString(), any(Duration.class))).thenReturn(Mono.just(true));

            StepVerifier.create(userCacheService.cacheUserProfile(userId, profile))
                    .verifyComplete();

            ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);
            ArgumentCaptor<String> valueCaptor = ArgumentCaptor.forClass(String.class);
            ArgumentCaptor<Duration> ttlCaptor = ArgumentCaptor.forClass(Duration.class);

            verify(valueOperations).set(keyCaptor.capture(), valueCaptor.capture(), ttlCaptor.capture());

            assertThat(keyCaptor.getValue()).isEqualTo("user:1:profile");
            assertThat(ttlCaptor.getValue()).isEqualTo(Duration.ofMinutes(30));

            UserResponse cached = objectMapper.readValue(valueCaptor.getValue(), UserResponse.class);
            assertThat(cached.id()).isEqualTo(1L);
            assertThat(cached.email()).isEqualTo("test@example.com");
        }

        @Test
        @DisplayName("캐시 키가 올바른 형식으로 생성된다")
        void cacheKeyHasCorrectFormat() {
            Long userId = 123L;
            UserResponse profile = createTestUserResponse();

            when(redisTemplate.opsForValue()).thenReturn(valueOperations);
            when(valueOperations.set(anyString(), anyString(), any(Duration.class))).thenReturn(Mono.just(true));

            StepVerifier.create(userCacheService.cacheUserProfile(userId, profile))
                    .verifyComplete();

            ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);
            verify(valueOperations).set(keyCaptor.capture(), anyString(), any(Duration.class));

            assertThat(keyCaptor.getValue()).isEqualTo("user:123:profile");
        }
    }

    @Nested
    @DisplayName("캐시된 사용자 프로필 조회 테스트")
    class GetCachedUserProfileTest {

        @Test
        @DisplayName("캐시된 결과가 있으면 반환한다")
        void returnsCachedProfile() throws JsonProcessingException {
            Long userId = 1L;
            UserResponse profile = createTestUserResponse();
            String cachedJson = objectMapper.writeValueAsString(profile);

            when(redisTemplate.opsForValue()).thenReturn(valueOperations);
            when(valueOperations.get("user:1:profile")).thenReturn(Mono.just(cachedJson));

            StepVerifier.create(userCacheService.getCachedUserProfile(userId))
                    .assertNext(cached -> {
                        assertThat(cached.id()).isEqualTo(1L);
                        assertThat(cached.email()).isEqualTo("test@example.com");
                        assertThat(cached.nickname()).isEqualTo("테스트유저");
                    })
                    .verifyComplete();
        }

        @Test
        @DisplayName("캐시가 없으면 빈 Mono를 반환한다")
        void returnsEmptyWhenNotCached() {
            Long userId = 1L;

            when(redisTemplate.opsForValue()).thenReturn(valueOperations);
            when(valueOperations.get("user:1:profile")).thenReturn(Mono.empty());

            StepVerifier.create(userCacheService.getCachedUserProfile(userId))
                    .verifyComplete();
        }

        @Test
        @DisplayName("JSON 파싱 실패 시 빈 Mono를 반환한다")
        void returnsEmptyOnJsonParseError() {
            Long userId = 1L;

            when(redisTemplate.opsForValue()).thenReturn(valueOperations);
            when(valueOperations.get("user:1:profile")).thenReturn(Mono.just("invalid-json"));

            StepVerifier.create(userCacheService.getCachedUserProfile(userId))
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("사용자 프로필 캐시 무효화 테스트")
    class InvalidateUserProfileCacheTest {

        @Test
        @DisplayName("캐시를 삭제하고 true를 반환한다")
        void deletesCache() {
            Long userId = 1L;

            when(redisTemplate.delete("user:1:profile")).thenReturn(Mono.just(1L));

            StepVerifier.create(userCacheService.invalidateUserProfileCache(userId))
                    .expectNext(true)
                    .verifyComplete();

            verify(redisTemplate).delete("user:1:profile");
        }

        @Test
        @DisplayName("삭제할 캐시가 없으면 false를 반환한다")
        void returnsFalseWhenNothingDeleted() {
            Long userId = 1L;

            when(redisTemplate.delete("user:1:profile")).thenReturn(Mono.just(0L));

            StepVerifier.create(userCacheService.invalidateUserProfileCache(userId))
                    .expectNext(false)
                    .verifyComplete();
        }
    }
}
