package org.mesik.gateway.filter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.security.SignatureException;
import lombok.extern.slf4j.Slf4j;
import org.mesik.gateway.config.CorsProperties;
import org.mesik.gateway.config.SecurityProperties;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.security.interfaces.RSAPublicKey;
import java.util.List;

/**
 * JWT 인증 필터
 * Authorization 헤더의 Bearer 토큰을 검증하고 SecurityContext에 인증 정보를 설정
 */
@Slf4j
@Component
public class JwtAuthenticationFilter implements WebFilter, Ordered {

    private static final String BEARER_PREFIX = "Bearer ";
    private static final String X_USER_ID_HEADER = "X-User-Id";
    private static final String X_USER_EMAIL_HEADER = "X-User-Email";
    private static final String X_USER_ROLE_HEADER = "X-User-Role";
    private static final String X_ADMIN_ID_HEADER = "X-Admin-Id";
    private static final String ADMIN_ROLE = "ADMIN";

    private final RSAPublicKey publicKey;
    private final SecurityProperties securityProperties;
    private final CorsProperties corsProperties;
    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    public JwtAuthenticationFilter(RSAPublicKey publicKey, SecurityProperties securityProperties, CorsProperties corsProperties) {
        this.publicKey = publicKey;
        this.securityProperties = securityProperties;
        this.corsProperties = corsProperties;
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 10;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getPath().value();
        String method = request.getMethod().name();

        log.debug("JwtAuthenticationFilter processing: method={}, path={}", method, path);

        // 공개 경로 체크
        if (isPublicPath(path, method)) {
            log.debug("Public path accessed: {} {}", method, path);
            return chain.filter(exchange);
        }

        // 공개키가 설정되지 않은 경우 (개발 환경)
        if (publicKey == null) {
            log.warn("JWT public key not configured. Allowing request without authentication.");
            return chain.filter(exchange);
        }

        // Authorization 헤더 추출
        String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);

        if (authHeader == null || !authHeader.startsWith(BEARER_PREFIX)) {
            log.debug("Missing or invalid Authorization header for path: {}", path);
            return unauthorized(exchange, "Unauthorized", "UNAUTHORIZED");
        }

        String token = authHeader.substring(BEARER_PREFIX.length());

        try {
            // JWT 토큰 검증 및 Claims 추출
            Claims claims = validateAndGetClaims(token);
            String userId = claims.getSubject();
            String email = claims.get("email", String.class);
            String role = claims.get("role", String.class);

            log.debug("JWT validated for user: {} ({})", userId, email);

            // 하위 서비스용 헤더 추가
            ServerHttpRequest.Builder requestBuilder = request.mutate()
                    .header(X_USER_ID_HEADER, userId)
                    .header(X_USER_EMAIL_HEADER, email)
                    .header(X_USER_ROLE_HEADER, role != null ? role : "USER");

            // ADMIN role일 경우 X-Admin-Id 헤더 추가
            if (ADMIN_ROLE.equals(role)) {
                requestBuilder.header(X_ADMIN_ID_HEADER, userId);
            }

            ServerHttpRequest mutatedRequest = requestBuilder.build();

            ServerWebExchange mutatedExchange = exchange.mutate()
                    .request(mutatedRequest)
                    .build();

            // SecurityContext에 인증 정보 설정
            Authentication authentication = new UsernamePasswordAuthenticationToken(
                    userId,
                    null,
                    List.of(new SimpleGrantedAuthority("ROLE_" + (role != null ? role : "USER")))
            );

            return chain.filter(mutatedExchange)
                    .contextWrite(ReactiveSecurityContextHolder.withAuthentication(authentication));

        } catch (ExpiredJwtException e) {
            log.debug("Expired token for path: {}", path);
            return unauthorized(exchange, "Token expired", "TOKEN_EXPIRED");
        } catch (MalformedJwtException | SignatureException | IllegalArgumentException e) {
            log.debug("Invalid token for path: {} - {}", path, e.getMessage());
            return unauthorized(exchange, "Invalid token", "INVALID_TOKEN");
        } catch (Exception e) {
            log.error("JWT validation error for path: {}", path, e);
            return unauthorized(exchange, "Authentication failed", "UNAUTHORIZED");
        }
    }

    private boolean isPublicPath(String path, String method) {
        // OPTIONS 요청은 CORS preflight이므로 공개
        if ("OPTIONS".equals(method)) {
            return true;
        }

        // GET 요청으로 레스토랑 조회는 공개
        if ("GET".equals(method) && path.startsWith("/api/v1/restaurants")) {
            return true;
        }

        // 설정된 공개 경로 체크
        for (String publicPath : securityProperties.getPublicPaths()) {
            if (pathMatcher.match(publicPath, path)) {
                return true;
            }
        }

        return false;
    }

    private Claims validateAndGetClaims(String token) {
        return Jwts.parser()
                .verifyWith(publicKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange, String message, String errorCode) {
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        exchange.getResponse().getHeaders().add("Content-Type", "application/json");

        // 허용된 Origin일 경우 CORS 헤더 추가
        String origin = exchange.getRequest().getHeaders().getFirst(HttpHeaders.ORIGIN);
        if (origin != null && corsProperties.getAllowedOrigins().contains(origin)) {
            exchange.getResponse().getHeaders().add("Access-Control-Allow-Origin", origin);
            exchange.getResponse().getHeaders().add("Access-Control-Allow-Credentials", "true");
        }

        String body = String.format("{\"success\":false,\"error\":{\"code\":\"%s\",\"message\":\"%s\"}}", errorCode, message);
        return exchange.getResponse().writeWith(
                Mono.just(exchange.getResponse().bufferFactory().wrap(body.getBytes()))
        );
    }
}
