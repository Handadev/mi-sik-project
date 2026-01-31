package org.mesik.gateway.filter;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.gateway.cache.ResponseCacheService;
import org.mesik.gateway.config.CacheProperties;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.List;

/**
 * 응답 캐싱 필터.
 * GET 요청의 응답을 Redis에 캐싱하고 Cache-Control, ETag 헤더를 처리합니다.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ResponseCacheFilter implements WebFilter, Ordered {

    private static final List<String> CACHEABLE_PATH_PATTERNS = List.of(
            "/api/v1/restaurants",
            "/api/v1/restaurants/**",
            "/api/v1/reviews/restaurant/**"
    );

    private static final List<String> CACHE_INVALIDATION_PATH_PATTERNS = List.of(
            "/api/v1/restaurants/**",
            "/api/v1/reviews/**"
    );

    private final ResponseCacheService cacheService;
    private final CacheProperties cacheProperties;
    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    @Override
    public int getOrder() {
        // 인증 필터(HIGHEST_PRECEDENCE + 10) 이후 실행
        return Ordered.HIGHEST_PRECEDENCE + 15;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        HttpMethod method = request.getMethod();
        String path = request.getPath().value();

        // POST/PUT/DELETE 요청 시 캐시 무효화
        if (isModifyingMethod(method) && shouldInvalidateCacheForPath(path)) {
            return invalidateCacheAndProceed(exchange, chain, path);
        }

        // GET 요청이 아니거나 캐시 대상 경로가 아니면 통과
        if (!isCacheableMethod(method) || !isCacheablePath(path)) {
            return chain.filter(exchange);
        }

        // 캐시 키 생성
        String queryString = request.getURI().getQuery();
        String cacheKey = ResponseCacheService.buildCacheKey(method.name(), path, queryString);
        Duration ttl = cacheService.getTtlForPath(path);

        // 캐시 조회
        return cacheService.get(cacheKey)
                .hasElement()
                .flatMap(hasCache -> {
                    if (hasCache) {
                        return cacheService.get(cacheKey)
                                .flatMap(cachedBody -> handleCacheHit(exchange, cachedBody, ttl));
                    } else {
                        return handleCacheMiss(exchange, chain, cacheKey, ttl);
                    }
                });
    }

    /**
     * 캐시 히트 처리
     */
    private Mono<Void> handleCacheHit(ServerWebExchange exchange, String cachedBody, Duration ttl) {
        ServerHttpRequest request = exchange.getRequest();
        ServerHttpResponse response = exchange.getResponse();
        String etag = ResponseCacheService.generateETag(cachedBody);

        // If-None-Match 헤더 처리
        String ifNoneMatch = request.getHeaders().getFirst(HttpHeaders.IF_NONE_MATCH);
        if (ifNoneMatch != null && ifNoneMatch.equals(etag)) {
            log.debug("ETag match, returning 304: {}", request.getPath().value());
            response.setStatusCode(HttpStatus.NOT_MODIFIED);
            response.getHeaders().setETag(etag);
            return response.setComplete();
        }

        // 캐시 응답 반환
        log.debug("Cache hit: {}", request.getPath().value());
        setCacheHeaders(response, ttl, etag, true);

        return response.writeWith(
                Mono.just(response.bufferFactory().wrap(cachedBody.getBytes()))
        );
    }

    /**
     * 캐시 미스 처리
     */
    private Mono<Void> handleCacheMiss(ServerWebExchange exchange, WebFilterChain chain,
                                        String cacheKey, Duration ttl) {
        ServerHttpResponse response = exchange.getResponse();
        response.getHeaders().add("X-Cache", "MISS");

        return chain.filter(exchange);
    }

    /**
     * 캐시 무효화 후 체인 진행
     */
    private Mono<Void> invalidateCacheAndProceed(ServerWebExchange exchange, WebFilterChain chain, String path) {
        String basePath = extractBasePath(path);
        String pattern = "gateway:response:*:" + basePath + "*";

        return cacheService.invalidateByPattern(pattern)
                .then(chain.filter(exchange));
    }

    /**
     * 캐시 헤더 설정
     */
    private void setCacheHeaders(ServerHttpResponse response, Duration ttl, String etag, boolean isHit) {
        response.getHeaders().setCacheControl("max-age=" + ttl.toSeconds() + ", public");
        response.getHeaders().setETag(etag);
        response.getHeaders().add("X-Cache", isHit ? "HIT" : "MISS");
        response.getHeaders().add("Content-Type", "application/json");
    }

    /**
     * 캐시 가능한 경로인지 확인
     */
    public boolean isCacheablePath(String path) {
        for (String pattern : CACHEABLE_PATH_PATTERNS) {
            if (pathMatcher.match(pattern, path)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 캐시 가능한 메서드인지 확인
     */
    public boolean isCacheableMethod(HttpMethod method) {
        return HttpMethod.GET.equals(method);
    }

    /**
     * 수정 메서드인지 확인 (캐시 무효화 대상)
     */
    private boolean isModifyingMethod(HttpMethod method) {
        return HttpMethod.POST.equals(method) ||
               HttpMethod.PUT.equals(method) ||
               HttpMethod.DELETE.equals(method);
    }

    /**
     * 캐시 무효화가 필요한 경로인지 확인
     */
    private boolean shouldInvalidateCacheForPath(String path) {
        for (String pattern : CACHE_INVALIDATION_PATH_PATTERNS) {
            if (pathMatcher.match(pattern, path)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 경로에서 기본 경로 추출
     * 예: /api/v1/restaurants/123 → /api/v1/restaurants
     */
    private String extractBasePath(String path) {
        // /api/v1/restaurants/123 → /api/v1/restaurants
        if (path.startsWith("/api/v1/restaurants")) {
            return "/api/v1/restaurants";
        }
        if (path.startsWith("/api/v1/reviews")) {
            return "/api/v1/reviews";
        }
        return path;
    }
}
