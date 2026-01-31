package org.mesik.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.server.WebFilter;

/**
 * Gateway 보안 헤더 설정
 * PRD 8.2.2 백엔드 보안 요구사항 구현
 *
 * 설정되는 헤더:
 * - Content-Security-Policy: XSS 및 데이터 주입 공격 방지
 * - X-Frame-Options: 클릭재킹 방지
 * - X-Content-Type-Options: MIME 타입 스니핑 방지
 * - X-XSS-Protection: 브라우저 XSS 필터 활성화
 * - Referrer-Policy: 리퍼러 정보 제어
 */
@Configuration
public class SecurityHeadersConfig {

    /**
     * Content-Security-Policy 정책
     * PRD 8.2.3 CSP 설정 참조
     */
    private static final String CONTENT_SECURITY_POLICY = String.join("; ",
            "default-src 'self'",
            "script-src 'self' 'unsafe-eval' 'unsafe-inline' https://openapi.map.naver.com",
            "style-src 'self' 'unsafe-inline'",
            "img-src 'self' data: https: blob:",
            "font-src 'self'",
            "connect-src 'self' https://api.matzip.com https://openapi.map.naver.com",
            "frame-ancestors 'none'"
    );

    /**
     * 보안 헤더를 설정하는 WebFilter
     * 모든 응답에 보안 헤더를 추가
     */
    @Bean
    public WebFilter securityHeadersFilter() {
        return (exchange, chain) -> {
            HttpHeaders headers = exchange.getResponse().getHeaders();

            // Content-Security-Policy
            headers.set("Content-Security-Policy", CONTENT_SECURITY_POLICY);

            // X-Frame-Options: 클릭재킹 방지
            headers.set("X-Frame-Options", "DENY");

            // X-Content-Type-Options: MIME 스니핑 방지
            headers.set("X-Content-Type-Options", "nosniff");

            // X-XSS-Protection: XSS 필터 활성화
            headers.set("X-XSS-Protection", "1; mode=block");

            // Referrer-Policy: 리퍼러 정보 제어
            headers.set("Referrer-Policy", "strict-origin-when-cross-origin");

            // 민감한 경로에 대한 Cache-Control 설정
            String path = exchange.getRequest().getPath().value();
            if (isSensitivePath(path)) {
                headers.set("Cache-Control", "no-store, no-cache, must-revalidate, private");
            }

            return chain.filter(exchange);
        };
    }

    /**
     * 민감한 경로인지 확인
     * 사용자 정보, 인증 관련 경로는 캐시하지 않음
     */
    private boolean isSensitivePath(String path) {
        return path.contains("/users/") ||
               path.contains("/auth/") ||
               path.contains("/admin/");
    }
}
