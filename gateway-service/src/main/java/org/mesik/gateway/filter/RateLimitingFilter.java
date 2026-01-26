package org.mesik.gateway.filter;

import io.github.resilience4j.ratelimiter.RateLimiter;
import io.github.resilience4j.ratelimiter.RateLimiterConfig;
import io.github.resilience4j.ratelimiter.RateLimiterRegistry;
import lombok.extern.slf4j.Slf4j;
import org.mesik.gateway.config.RateLimitProperties;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.net.InetSocketAddress;
import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Rate Limiting 필터
 * IP/사용자 기반으로 API 호출 제한
 */
@Slf4j
@Component
public class RateLimitingFilter implements WebFilter, Ordered {

    private static final String X_USER_ID_HEADER = "X-User-Id";
    private static final String AI_STATS_PATH_PREFIX = "/api/v1/ai-stats";

    private final RateLimitProperties properties;
    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    private final RateLimiterRegistry anonymousRegistry;
    private final RateLimiterRegistry authenticatedRegistry;
    private final RateLimiterRegistry adminAiRegistry;

    private final ConcurrentHashMap<String, RateLimiter> anonymousLimiters = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, RateLimiter> authenticatedLimiters = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, RateLimiter> adminAiLimiters = new ConcurrentHashMap<>();

    public RateLimitingFilter(RateLimitProperties properties) {
        this.properties = properties;

        // 비인증 사용자용 Rate Limiter 설정
        RateLimiterConfig anonymousConfig = RateLimiterConfig.custom()
                .limitForPeriod(properties.getAnonymousRequestsPerMinute())
                .limitRefreshPeriod(Duration.ofSeconds(properties.getResetIntervalSeconds()))
                .timeoutDuration(Duration.ZERO)
                .build();
        this.anonymousRegistry = RateLimiterRegistry.of(anonymousConfig);

        // 인증 사용자용 Rate Limiter 설정
        RateLimiterConfig authenticatedConfig = RateLimiterConfig.custom()
                .limitForPeriod(properties.getAuthenticatedRequestsPerMinute())
                .limitRefreshPeriod(Duration.ofSeconds(properties.getResetIntervalSeconds()))
                .timeoutDuration(Duration.ZERO)
                .build();
        this.authenticatedRegistry = RateLimiterRegistry.of(authenticatedConfig);

        // 관리자 AI 통계용 Rate Limiter 설정
        RateLimiterConfig adminAiConfig = RateLimiterConfig.custom()
                .limitForPeriod(properties.getAdminAiRequestsPerMinute())
                .limitRefreshPeriod(Duration.ofSeconds(properties.getResetIntervalSeconds()))
                .timeoutDuration(Duration.ZERO)
                .build();
        this.adminAiRegistry = RateLimiterRegistry.of(adminAiConfig);
    }

    @Override
    public int getOrder() {
        // JWT 인증 필터보다 먼저 실행
        return Ordered.HIGHEST_PRECEDENCE + 5;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getPath().value();

        // 제외 경로 체크
        if (isExcludedPath(path)) {
            return chain.filter(exchange);
        }

        String userId = request.getHeaders().getFirst(X_USER_ID_HEADER);
        String clientIp = getClientIp(request);

        // Rate Limiter 선택 및 적용
        RateLimiter rateLimiter;
        int limit;

        if (path.startsWith(AI_STATS_PATH_PREFIX) && userId != null) {
            // 관리자 AI 통계 API
            rateLimiter = getOrCreateAdminAiLimiter(userId);
            limit = properties.getAdminAiRequestsPerMinute();
        } else if (userId != null) {
            // 인증 사용자
            rateLimiter = getOrCreateAuthenticatedLimiter(userId);
            limit = properties.getAuthenticatedRequestsPerMinute();
        } else {
            // 비인증 사용자 (IP 기반)
            rateLimiter = getOrCreateAnonymousLimiter(clientIp);
            limit = properties.getAnonymousRequestsPerMinute();
        }

        // Rate Limit 체크
        if (rateLimiter.acquirePermission()) {
            // 허용: Rate Limit 헤더 추가
            long remaining = Math.max(0, rateLimiter.getMetrics().getAvailablePermissions());
            exchange.getResponse().getHeaders().add("X-RateLimit-Limit", String.valueOf(limit));
            exchange.getResponse().getHeaders().add("X-RateLimit-Remaining", String.valueOf(remaining));

            log.debug("Rate limit allowed: {} (remaining: {})", getKey(userId, clientIp), remaining);
            return chain.filter(exchange);
        } else {
            // 거부: 429 Too Many Requests
            log.warn("Rate limit exceeded: {}", getKey(userId, clientIp));
            return tooManyRequests(exchange, limit);
        }
    }

    private boolean isExcludedPath(String path) {
        for (String excludePath : properties.getExcludePaths()) {
            if (pathMatcher.match(excludePath, path)) {
                return true;
            }
        }
        return false;
    }

    private String getClientIp(ServerHttpRequest request) {
        // X-Forwarded-For 헤더 확인 (프록시/로드밸런서 뒤에서 실제 IP 추출)
        String xForwardedFor = request.getHeaders().getFirst("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }

        // X-Real-IP 헤더 확인
        String xRealIp = request.getHeaders().getFirst("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }

        // 직접 연결된 클라이언트 IP
        InetSocketAddress remoteAddress = request.getRemoteAddress();
        if (remoteAddress != null) {
            return remoteAddress.getAddress().getHostAddress();
        }

        return "unknown";
    }

    private RateLimiter getOrCreateAnonymousLimiter(String ip) {
        return anonymousLimiters.computeIfAbsent(ip, key ->
                anonymousRegistry.rateLimiter("anonymous-" + key));
    }

    private RateLimiter getOrCreateAuthenticatedLimiter(String userId) {
        return authenticatedLimiters.computeIfAbsent(userId, key ->
                authenticatedRegistry.rateLimiter("authenticated-" + key));
    }

    private RateLimiter getOrCreateAdminAiLimiter(String adminId) {
        return adminAiLimiters.computeIfAbsent(adminId, key ->
                adminAiRegistry.rateLimiter("admin-ai-" + key));
    }

    private String getKey(String userId, String clientIp) {
        return userId != null ? "user:" + userId : "ip:" + clientIp;
    }

    private Mono<Void> tooManyRequests(ServerWebExchange exchange, int limit) {
        exchange.getResponse().setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
        exchange.getResponse().getHeaders().add("Content-Type", "application/json");
        exchange.getResponse().getHeaders().add("X-RateLimit-Limit", String.valueOf(limit));
        exchange.getResponse().getHeaders().add("X-RateLimit-Remaining", "0");
        exchange.getResponse().getHeaders().add("Retry-After", String.valueOf(properties.getResetIntervalSeconds()));

        String body = "{\"success\":false,\"error\":{\"code\":\"RATE_LIMIT_EXCEEDED\",\"message\":\"Too many requests. Please try again later.\"}}";
        return exchange.getResponse().writeWith(
                Mono.just(exchange.getResponse().bufferFactory().wrap(body.getBytes()))
        );
    }
}
