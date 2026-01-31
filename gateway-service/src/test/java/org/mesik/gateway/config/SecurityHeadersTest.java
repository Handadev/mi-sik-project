package org.mesik.gateway.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.header.ContentSecurityPolicyServerHttpHeadersWriter;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Gateway 보안 헤더 테스트 (TDD)
 * PRD 8.2.2 백엔드 보안 요구사항 검증
 */
@DisplayName("SecurityHeaders 테스트")
class SecurityHeadersTest {

    private SecurityHeadersConfig securityHeadersConfig;

    @BeforeEach
    void setUp() {
        securityHeadersConfig = new SecurityHeadersConfig();
    }

    private WebFilterChain mockChain() {
        return exchange -> Mono.empty();
    }

    @Nested
    @DisplayName("Content-Security-Policy 헤더 테스트")
    class ContentSecurityPolicyTests {

        @Test
        @DisplayName("CSP 헤더가 응답에 포함되어야 함")
        void response_shouldIncludeCspHeader() {
            MockServerHttpRequest request = MockServerHttpRequest
                    .get("/api/v1/restaurants")
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            WebFilter securityHeadersFilter = securityHeadersConfig.securityHeadersFilter();

            StepVerifier.create(securityHeadersFilter.filter(exchange, mockChain()))
                    .verifyComplete();

            String csp = exchange.getResponse().getHeaders().getFirst("Content-Security-Policy");
            assertThat(csp).isNotNull();
            assertThat(csp).contains("default-src 'self'");
        }

        @Test
        @DisplayName("CSP 헤더에 script-src 정책이 포함되어야 함")
        void cspHeader_shouldIncludeScriptSrc() {
            MockServerHttpRequest request = MockServerHttpRequest
                    .get("/api/v1/restaurants")
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            WebFilter securityHeadersFilter = securityHeadersConfig.securityHeadersFilter();

            StepVerifier.create(securityHeadersFilter.filter(exchange, mockChain()))
                    .verifyComplete();

            String csp = exchange.getResponse().getHeaders().getFirst("Content-Security-Policy");
            assertThat(csp).contains("script-src");
        }

        @Test
        @DisplayName("CSP 헤더에 frame-ancestors 'none' 정책이 포함되어야 함")
        void cspHeader_shouldIncludeFrameAncestors() {
            MockServerHttpRequest request = MockServerHttpRequest
                    .get("/api/v1/restaurants")
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            WebFilter securityHeadersFilter = securityHeadersConfig.securityHeadersFilter();

            StepVerifier.create(securityHeadersFilter.filter(exchange, mockChain()))
                    .verifyComplete();

            String csp = exchange.getResponse().getHeaders().getFirst("Content-Security-Policy");
            assertThat(csp).contains("frame-ancestors 'none'");
        }
    }

    @Nested
    @DisplayName("X-Frame-Options 헤더 테스트")
    class XFrameOptionsTests {

        @Test
        @DisplayName("X-Frame-Options: DENY 헤더가 응답에 포함되어야 함")
        void response_shouldIncludeXFrameOptionsDeny() {
            MockServerHttpRequest request = MockServerHttpRequest
                    .get("/api/v1/restaurants")
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            WebFilter securityHeadersFilter = securityHeadersConfig.securityHeadersFilter();

            StepVerifier.create(securityHeadersFilter.filter(exchange, mockChain()))
                    .verifyComplete();

            String xFrameOptions = exchange.getResponse().getHeaders().getFirst("X-Frame-Options");
            assertThat(xFrameOptions).isEqualTo("DENY");
        }
    }

    @Nested
    @DisplayName("X-Content-Type-Options 헤더 테스트")
    class XContentTypeOptionsTests {

        @Test
        @DisplayName("X-Content-Type-Options: nosniff 헤더가 응답에 포함되어야 함")
        void response_shouldIncludeXContentTypeOptionsNosniff() {
            MockServerHttpRequest request = MockServerHttpRequest
                    .get("/api/v1/restaurants")
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            WebFilter securityHeadersFilter = securityHeadersConfig.securityHeadersFilter();

            StepVerifier.create(securityHeadersFilter.filter(exchange, mockChain()))
                    .verifyComplete();

            String xContentTypeOptions = exchange.getResponse().getHeaders().getFirst("X-Content-Type-Options");
            assertThat(xContentTypeOptions).isEqualTo("nosniff");
        }
    }

    @Nested
    @DisplayName("X-XSS-Protection 헤더 테스트")
    class XXssProtectionTests {

        @Test
        @DisplayName("X-XSS-Protection: 1; mode=block 헤더가 응답에 포함되어야 함")
        void response_shouldIncludeXXssProtection() {
            MockServerHttpRequest request = MockServerHttpRequest
                    .get("/api/v1/restaurants")
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            WebFilter securityHeadersFilter = securityHeadersConfig.securityHeadersFilter();

            StepVerifier.create(securityHeadersFilter.filter(exchange, mockChain()))
                    .verifyComplete();

            String xXssProtection = exchange.getResponse().getHeaders().getFirst("X-XSS-Protection");
            assertThat(xXssProtection).isEqualTo("1; mode=block");
        }
    }

    @Nested
    @DisplayName("Referrer-Policy 헤더 테스트")
    class ReferrerPolicyTests {

        @Test
        @DisplayName("Referrer-Policy: strict-origin-when-cross-origin 헤더가 응답에 포함되어야 함")
        void response_shouldIncludeReferrerPolicy() {
            MockServerHttpRequest request = MockServerHttpRequest
                    .get("/api/v1/restaurants")
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            WebFilter securityHeadersFilter = securityHeadersConfig.securityHeadersFilter();

            StepVerifier.create(securityHeadersFilter.filter(exchange, mockChain()))
                    .verifyComplete();

            String referrerPolicy = exchange.getResponse().getHeaders().getFirst("Referrer-Policy");
            assertThat(referrerPolicy).isEqualTo("strict-origin-when-cross-origin");
        }
    }

    @Nested
    @DisplayName("Cache-Control 보안 헤더 테스트")
    class CacheControlSecurityTests {

        @Test
        @DisplayName("민감한 API 응답에는 Cache-Control: no-store 헤더가 포함되어야 함")
        void sensitiveApi_shouldIncludeCacheControlNoStore() {
            MockServerHttpRequest request = MockServerHttpRequest
                    .get("/api/v1/users/me")
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            WebFilter securityHeadersFilter = securityHeadersConfig.securityHeadersFilter();

            StepVerifier.create(securityHeadersFilter.filter(exchange, mockChain()))
                    .verifyComplete();

            String cacheControl = exchange.getResponse().getHeaders().getFirst("Cache-Control");
            assertThat(cacheControl).contains("no-store");
        }
    }

    @Nested
    @DisplayName("모든 보안 헤더 통합 테스트")
    class AllSecurityHeadersTests {

        @Test
        @DisplayName("모든 보안 헤더가 한 번에 설정되어야 함")
        void response_shouldIncludeAllSecurityHeaders() {
            MockServerHttpRequest request = MockServerHttpRequest
                    .get("/api/v1/restaurants")
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            WebFilter securityHeadersFilter = securityHeadersConfig.securityHeadersFilter();

            StepVerifier.create(securityHeadersFilter.filter(exchange, mockChain()))
                    .verifyComplete();

            HttpHeaders headers = exchange.getResponse().getHeaders();

            assertThat(headers.getFirst("Content-Security-Policy")).isNotNull();
            assertThat(headers.getFirst("X-Frame-Options")).isNotNull();
            assertThat(headers.getFirst("X-Content-Type-Options")).isNotNull();
            assertThat(headers.getFirst("X-XSS-Protection")).isNotNull();
            assertThat(headers.getFirst("Referrer-Policy")).isNotNull();
        }

        @Test
        @DisplayName("POST 요청에도 보안 헤더가 적용되어야 함")
        void postRequest_shouldIncludeSecurityHeaders() {
            MockServerHttpRequest request = MockServerHttpRequest
                    .post("/api/v1/reviews")
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            WebFilter securityHeadersFilter = securityHeadersConfig.securityHeadersFilter();

            StepVerifier.create(securityHeadersFilter.filter(exchange, mockChain()))
                    .verifyComplete();

            HttpHeaders headers = exchange.getResponse().getHeaders();

            assertThat(headers.getFirst("Content-Security-Policy")).isNotNull();
            assertThat(headers.getFirst("X-Frame-Options")).isNotNull();
        }
    }
}
