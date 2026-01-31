package org.mesik.gateway.cache;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.gateway.config.CacheProperties;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.HexFormat;

/**
 * 응답 캐싱 서비스.
 * Redis 기반으로 GET 요청의 응답을 캐싱합니다.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ResponseCacheService {

    private static final String CACHE_PREFIX = "gateway:response:";

    private final ReactiveRedisTemplate<String, String> redisTemplate;
    private final CacheProperties cacheProperties;

    /**
     * 캐시된 응답을 조회합니다.
     *
     * @param cacheKey 캐시 키
     * @return 캐시된 응답 본문 (없으면 empty)
     */
    public Mono<String> get(String cacheKey) {
        return redisTemplate.opsForValue()
                .get(cacheKey)
                .doOnSuccess(cached -> {
                    if (cached != null) {
                        log.debug("Cache hit: {}", cacheKey);
                    } else {
                        log.debug("Cache miss: {}", cacheKey);
                    }
                });
    }

    /**
     * 응답을 캐시에 저장합니다.
     *
     * @param cacheKey 캐시 키
     * @param body 응답 본문
     * @param ttl 캐시 TTL
     * @return 저장 성공 여부
     */
    public Mono<Boolean> set(String cacheKey, String body, Duration ttl) {
        return redisTemplate.opsForValue()
                .set(cacheKey, body, ttl)
                .doOnSuccess(result -> {
                    if (Boolean.TRUE.equals(result)) {
                        log.debug("Cached response: {} (TTL: {})", cacheKey, ttl);
                    }
                });
    }

    /**
     * 캐시를 무효화합니다.
     *
     * @param cacheKey 캐시 키
     * @return 삭제된 키 수
     */
    public Mono<Long> invalidate(String cacheKey) {
        return redisTemplate.delete(cacheKey)
                .doOnSuccess(count -> log.debug("Invalidated cache: {} (count: {})", cacheKey, count));
    }

    /**
     * 패턴에 매칭되는 모든 캐시를 무효화합니다.
     *
     * @param pattern Redis 키 패턴 (예: gateway:response:*:/api/v1/restaurants/*)
     * @return 삭제된 키 수
     */
    public Mono<Long> invalidateByPattern(String pattern) {
        return redisTemplate.keys(pattern)
                .flatMap(redisTemplate::delete)
                .reduce(0L, Long::sum)
                .doOnSuccess(count -> log.debug("Invalidated by pattern: {} (count: {})", pattern, count));
    }

    /**
     * 캐시 키를 생성합니다.
     *
     * @param method HTTP 메서드
     * @param path 요청 경로
     * @param queryString 쿼리 파라미터
     * @return 캐시 키
     */
    public static String buildCacheKey(String method, String path, String queryString) {
        StringBuilder keyBuilder = new StringBuilder(CACHE_PREFIX)
                .append(method)
                .append(":")
                .append(path);

        if (queryString != null && !queryString.isEmpty()) {
            keyBuilder.append("?").append(queryString);
        }

        return keyBuilder.toString();
    }

    /**
     * ETag를 생성합니다.
     * 응답 본문의 MD5 해시를 사용합니다.
     *
     * @param body 응답 본문
     * @return ETag (따옴표 포함)
     */
    public static String generateETag(String body) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] hash = md.digest(body.getBytes(StandardCharsets.UTF_8));
            return "\"" + HexFormat.of().formatHex(hash) + "\"";
        } catch (NoSuchAlgorithmException e) {
            // MD5는 항상 사용 가능
            throw new IllegalStateException("MD5 algorithm not available", e);
        }
    }

    /**
     * 경로별 기본 TTL을 반환합니다.
     *
     * @param path 요청 경로
     * @return TTL
     */
    public Duration getTtlForPath(String path) {
        // 근처 레스토랑, 리뷰 목록은 짧은 TTL (5분)
        if (path.contains("/nearby") || path.contains("/reviews/restaurant/")) {
            return cacheProperties.getTtl().getHot();
        }
        // 레스토랑 목록, 상세 정보는 중간 TTL (30분)
        return cacheProperties.getTtl().getWarm();
    }
}
