package org.mesik.user.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.user.cache.UserCacheKeys;
import org.mesik.user.config.CacheProperties;
import org.mesik.user.dto.response.UserResponse;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

/**
 * 사용자 프로필 캐시 서비스.
 * DB 조회 비용을 줄이기 위해 사용자 프로필을 캐싱합니다.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserCacheService {

    private final ReactiveRedisTemplate<String, String> redisTemplate;
    private final ObjectMapper objectMapper;
    private final CacheProperties cacheProperties;

    /**
     * 사용자 프로필을 캐싱합니다.
     *
     * @param userId  사용자 ID
     * @param profile 사용자 프로필
     * @return 완료 Mono
     */
    public Mono<Void> cacheUserProfile(Long userId, UserResponse profile) {
        String key = UserCacheKeys.userProfile(String.valueOf(userId));

        try {
            String json = objectMapper.writeValueAsString(profile);
            return redisTemplate.opsForValue()
                    .set(key, json, cacheProperties.getTtl().getWarm())
                    .then();
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize UserResponse", e);
            return Mono.empty();
        }
    }

    /**
     * 캐시된 사용자 프로필을 조회합니다.
     *
     * @param userId 사용자 ID
     * @return 캐시된 프로필 (없으면 빈 Mono)
     */
    public Mono<UserResponse> getCachedUserProfile(Long userId) {
        String key = UserCacheKeys.userProfile(String.valueOf(userId));

        return redisTemplate.opsForValue()
                .get(key)
                .flatMap(json -> {
                    try {
                        return Mono.just(objectMapper.readValue(json, UserResponse.class));
                    } catch (JsonProcessingException e) {
                        log.error("Failed to deserialize UserResponse", e);
                        return Mono.empty();
                    }
                });
    }

    /**
     * 사용자 프로필 캐시를 무효화합니다.
     *
     * @param userId 사용자 ID
     * @return 삭제 성공 여부
     */
    public Mono<Boolean> invalidateUserProfileCache(Long userId) {
        String key = UserCacheKeys.userProfile(String.valueOf(userId));

        return redisTemplate.delete(key)
                .map(count -> count > 0);
    }
}
