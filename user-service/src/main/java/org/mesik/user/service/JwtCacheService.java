package org.mesik.user.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.user.cache.UserCacheKeys;
import org.mesik.user.config.CacheProperties;
import org.mesik.user.dto.cache.JwtValidationResult;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * JWT 검증 결과 캐시 서비스.
 * JWT 검증 비용을 줄이기 위해 검증 결과를 캐싱합니다.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class JwtCacheService {

    private final ReactiveRedisTemplate<String, String> redisTemplate;
    private final ObjectMapper objectMapper;
    private final CacheProperties cacheProperties;

    /**
     * 토큰의 SHA-256 해시를 계산합니다.
     * 보안을 위해 원본 토큰 대신 해시값을 캐시 키로 사용합니다.
     *
     * @param token JWT 토큰
     * @return SHA-256 해시 (64자 hex 문자열)
     */
    public String computeTokenHash(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(token.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not found", e);
        }
    }

    /**
     * JWT 검증 결과를 캐싱합니다.
     *
     * @param token  JWT 토큰
     * @param result 검증 결과
     * @return 완료 Mono
     */
    public Mono<Void> cacheJwtValidation(String token, JwtValidationResult result) {
        String key = UserCacheKeys.jwtVerify(computeTokenHash(token));

        try {
            String json = objectMapper.writeValueAsString(result);
            return redisTemplate.opsForValue()
                    .set(key, json, cacheProperties.getTtl().getHot())
                    .then();
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize JwtValidationResult", e);
            return Mono.empty();
        }
    }

    /**
     * 캐시된 JWT 검증 결과를 조회합니다.
     *
     * @param token JWT 토큰
     * @return 캐시된 검증 결과 (없으면 빈 Mono)
     */
    public Mono<JwtValidationResult> getCachedJwtValidation(String token) {
        String key = UserCacheKeys.jwtVerify(computeTokenHash(token));

        return redisTemplate.opsForValue()
                .get(key)
                .flatMap(json -> {
                    try {
                        JwtValidationResult result = objectMapper.readValue(json, JwtValidationResult.class);
                        if (result.isExpired()) {
                            log.debug("Cached JWT validation result expired for key: {}", key);
                            return Mono.empty();
                        }
                        return Mono.just(result);
                    } catch (JsonProcessingException e) {
                        log.error("Failed to deserialize JwtValidationResult", e);
                        return Mono.empty();
                    }
                });
    }

    /**
     * JWT 캐시를 무효화합니다.
     *
     * @param token JWT 토큰
     * @return 삭제 성공 여부
     */
    public Mono<Boolean> invalidateJwtCache(String token) {
        String key = UserCacheKeys.jwtVerify(computeTokenHash(token));

        return redisTemplate.delete(key)
                .map(count -> count > 0);
    }

    private String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
