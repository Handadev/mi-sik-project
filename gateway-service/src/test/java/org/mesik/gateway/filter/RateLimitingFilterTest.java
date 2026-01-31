package org.mesik.gateway.filter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mesik.gateway.config.RateLimitProperties;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.net.InetSocketAddress;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Rate Limiting 필터 단위 테스트
 */
class RateLimitingFilterTest {

    private RateLimitingFilter filter;
    private RateLimitProperties properties;

    @BeforeEach
    void setUp() {
        properties = new RateLimitProperties();
        properties.setAnonymousRequestsPerMinute(60);
        properties.setAuthenticatedRequestsPerMinute(120);
        properties.setAdminAiRequestsPerMinute(10);

        filter = new RateLimitingFilter(properties);
    }

    private WebFilterChain mockChain() {
        return exchange -> Mono.empty();
    }

    private MockServerWebExchange createExchange(String path, String ip) {
        MockServerHttpRequest request = MockServerHttpRequest
                .get(path)
                .remoteAddress(new InetSocketAddress(ip, 12345))
                .build();
        return MockServerWebExchange.from(request);
    }

    private MockServerWebExchange createAuthenticatedExchange(String path, String ip, String userId) {
        MockServerHttpRequest request = MockServerHttpRequest
                .get(path)
                .remoteAddress(new InetSocketAddress(ip, 12345))
                .header("X-User-Id", userId)
                .build();
        return MockServerWebExchange.from(request);
    }

    @Nested
    @DisplayName("비인증 사용자 Rate Limiting")
    class AnonymousRateLimitTests {

        @Test
        @DisplayName("첫 번째 요청은 허용")
        void firstRequest_shouldBeAllowed() {
            MockServerWebExchange exchange = createExchange("/api/v1/restaurants", "192.168.1.1");

            StepVerifier.create(filter.filter(exchange, mockChain()))
                    .verifyComplete();

            assertThat(exchange.getResponse().getStatusCode()).isNotEqualTo(HttpStatus.TOO_MANY_REQUESTS);
        }

        @Test
        @DisplayName("제한 내 요청은 모두 허용")
        void requestsWithinLimit_shouldBeAllowed() {
            String ip = "192.168.1.2";

            for (int i = 0; i < 60; i++) {
                MockServerWebExchange exchange = createExchange("/api/v1/restaurants", ip);
                StepVerifier.create(filter.filter(exchange, mockChain()))
                        .verifyComplete();
                assertThat(exchange.getResponse().getStatusCode()).isNotEqualTo(HttpStatus.TOO_MANY_REQUESTS);
            }
        }

        @Test
        @DisplayName("제한 초과 시 429 반환")
        void requestsExceedingLimit_shouldReturn429() {
            String ip = "192.168.1.3";

            // 60번 요청 (제한 내)
            for (int i = 0; i < 60; i++) {
                MockServerWebExchange exchange = createExchange("/api/v1/restaurants", ip);
                filter.filter(exchange, mockChain()).block();
            }

            // 61번째 요청 (제한 초과)
            MockServerWebExchange exchange = createExchange("/api/v1/restaurants", ip);
            StepVerifier.create(filter.filter(exchange, mockChain()))
                    .verifyComplete();

            assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
        }

        @Test
        @DisplayName("다른 IP는 별도로 제한")
        void differentIp_shouldHaveSeparateLimit() {
            // IP 1: 60번 요청으로 제한 소진
            for (int i = 0; i < 60; i++) {
                MockServerWebExchange exchange = createExchange("/api/v1/restaurants", "192.168.1.4");
                filter.filter(exchange, mockChain()).block();
            }

            // IP 2: 첫 요청은 허용
            MockServerWebExchange exchange = createExchange("/api/v1/restaurants", "192.168.1.5");
            StepVerifier.create(filter.filter(exchange, mockChain()))
                    .verifyComplete();

            assertThat(exchange.getResponse().getStatusCode()).isNotEqualTo(HttpStatus.TOO_MANY_REQUESTS);
        }
    }

    @Nested
    @DisplayName("인증 사용자 Rate Limiting")
    class AuthenticatedRateLimitTests {

        @Test
        @DisplayName("인증 사용자는 분당 120회 허용")
        void authenticatedUser_shouldHaveHigherLimit() {
            String userId = "user-1";
            String ip = "192.168.1.6";

            // 120번 요청 (인증 사용자 제한 내)
            for (int i = 0; i < 120; i++) {
                MockServerWebExchange exchange = createAuthenticatedExchange("/api/v1/users/me", ip, userId);
                filter.filter(exchange, mockChain()).block();
                assertThat(exchange.getResponse().getStatusCode()).isNotEqualTo(HttpStatus.TOO_MANY_REQUESTS);
            }
        }

        @Test
        @DisplayName("인증 사용자 제한 초과 시 429 반환")
        void authenticatedUser_shouldReturn429WhenExceedingLimit() {
            String userId = "user-2";
            String ip = "192.168.1.7";

            // 120번 요청 (제한 내)
            for (int i = 0; i < 120; i++) {
                MockServerWebExchange exchange = createAuthenticatedExchange("/api/v1/users/me", ip, userId);
                filter.filter(exchange, mockChain()).block();
            }

            // 121번째 요청 (제한 초과)
            MockServerWebExchange exchange = createAuthenticatedExchange("/api/v1/users/me", ip, userId);
            StepVerifier.create(filter.filter(exchange, mockChain()))
                    .verifyComplete();

            assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
        }

        @Test
        @DisplayName("다른 사용자는 별도로 제한")
        void differentUser_shouldHaveSeparateLimit() {
            String ip = "192.168.1.8";

            // 사용자 1: 120번 요청으로 제한 소진
            for (int i = 0; i < 120; i++) {
                MockServerWebExchange exchange = createAuthenticatedExchange("/api/v1/users/me", ip, "user-3");
                filter.filter(exchange, mockChain()).block();
            }

            // 사용자 2: 첫 요청은 허용
            MockServerWebExchange exchange = createAuthenticatedExchange("/api/v1/users/me", ip, "user-4");
            StepVerifier.create(filter.filter(exchange, mockChain()))
                    .verifyComplete();

            assertThat(exchange.getResponse().getStatusCode()).isNotEqualTo(HttpStatus.TOO_MANY_REQUESTS);
        }
    }

    @Nested
    @DisplayName("관리자 AI 통계 Rate Limiting")
    class AdminAiRateLimitTests {

        @Test
        @DisplayName("관리자 AI 통계 API는 분당 10회 제한")
        void adminAiStats_shouldHaveStricterLimit() {
            String adminId = "admin-1";
            String ip = "192.168.1.9";

            // 10번 요청 (제한 내)
            for (int i = 0; i < 10; i++) {
                MockServerWebExchange exchange = createAuthenticatedExchange("/api/v1/ai-stats/query", ip, adminId);
                filter.filter(exchange, mockChain()).block();
                assertThat(exchange.getResponse().getStatusCode()).isNotEqualTo(HttpStatus.TOO_MANY_REQUESTS);
            }
        }

        @Test
        @DisplayName("관리자 AI 통계 제한 초과 시 429 반환")
        void adminAiStats_shouldReturn429WhenExceedingLimit() {
            String adminId = "admin-2";
            String ip = "192.168.1.10";

            // 10번 요청 (제한 내)
            for (int i = 0; i < 10; i++) {
                MockServerWebExchange exchange = createAuthenticatedExchange("/api/v1/ai-stats/query", ip, adminId);
                filter.filter(exchange, mockChain()).block();
            }

            // 11번째 요청 (제한 초과)
            MockServerWebExchange exchange = createAuthenticatedExchange("/api/v1/ai-stats/query", ip, adminId);
            StepVerifier.create(filter.filter(exchange, mockChain()))
                    .verifyComplete();

            assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
        }
    }

    @Nested
    @DisplayName("응답 헤더 테스트")
    class ResponseHeaderTests {

        @Test
        @DisplayName("Rate Limit 헤더 포함")
        void response_shouldIncludeRateLimitHeaders() {
            MockServerWebExchange exchange = createExchange("/api/v1/restaurants", "192.168.1.11");

            StepVerifier.create(filter.filter(exchange, mockChain()))
                    .verifyComplete();

            assertThat(exchange.getResponse().getHeaders().getFirst("X-RateLimit-Limit")).isNotNull();
            assertThat(exchange.getResponse().getHeaders().getFirst("X-RateLimit-Remaining")).isNotNull();
        }

        @Test
        @DisplayName("429 응답 시 Retry-After 헤더 포함")
        void tooManyRequests_shouldIncludeRetryAfterHeader() {
            String ip = "192.168.1.12";

            // 60번 요청으로 제한 소진
            for (int i = 0; i < 60; i++) {
                MockServerWebExchange exchange = createExchange("/api/v1/restaurants", ip);
                filter.filter(exchange, mockChain()).block();
            }

            // 제한 초과 요청
            MockServerWebExchange exchange = createExchange("/api/v1/restaurants", ip);
            StepVerifier.create(filter.filter(exchange, mockChain()))
                    .verifyComplete();

            assertThat(exchange.getResponse().getHeaders().getFirst("Retry-After")).isNotNull();
        }

        @Test
        @DisplayName("429 응답 시 Retry-After 헤더 값이 리셋 간격과 일치")
        void tooManyRequests_retryAfterValueMatchesResetInterval() {
            String ip = "192.168.1.20";

            // 60번 요청으로 제한 소진
            for (int i = 0; i < 60; i++) {
                MockServerWebExchange exchange = createExchange("/api/v1/restaurants", ip);
                filter.filter(exchange, mockChain()).block();
            }

            // 제한 초과 요청
            MockServerWebExchange exchange = createExchange("/api/v1/restaurants", ip);
            StepVerifier.create(filter.filter(exchange, mockChain()))
                    .verifyComplete();

            String retryAfter = exchange.getResponse().getHeaders().getFirst("Retry-After");
            assertThat(retryAfter).isEqualTo(String.valueOf(properties.getResetIntervalSeconds()));
        }

        @Test
        @DisplayName("429 응답 본문이 올바른 JSON 형식")
        void tooManyRequests_shouldReturnValidJsonBody() {
            String ip = "192.168.1.21";

            // 60번 요청으로 제한 소진
            for (int i = 0; i < 60; i++) {
                MockServerWebExchange exchange = createExchange("/api/v1/restaurants", ip);
                filter.filter(exchange, mockChain()).block();
            }

            // 제한 초과 요청
            MockServerWebExchange exchange = createExchange("/api/v1/restaurants", ip);
            StepVerifier.create(filter.filter(exchange, mockChain()))
                    .verifyComplete();

            assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
            assertThat(exchange.getResponse().getHeaders().getFirst("Content-Type")).isEqualTo("application/json");
        }
    }

    @Nested
    @DisplayName("헬스체크 제외 테스트")
    class HealthCheckExclusionTests {

        @Test
        @DisplayName("헬스체크 엔드포인트는 Rate Limiting 제외")
        void healthCheck_shouldBeExcluded() {
            String ip = "192.168.1.13";

            // 100번 요청해도 모두 허용
            for (int i = 0; i < 100; i++) {
                MockServerWebExchange exchange = createExchange("/actuator/health", ip);
                StepVerifier.create(filter.filter(exchange, mockChain()))
                        .verifyComplete();
                assertThat(exchange.getResponse().getStatusCode()).isNotEqualTo(HttpStatus.TOO_MANY_REQUESTS);
            }
        }
    }

    @Nested
    @DisplayName("Rate Limit 격리 테스트")
    class RateLimitIsolationTests {

        @Test
        @DisplayName("사용자와 관리자 Rate Limit이 격리됨")
        void userAndAdminLimits_shouldBeIsolated() {
            String adminId = "admin-isolation-1";
            String ip = "192.168.1.30";

            // 관리자 AI 통계 API 10번 요청 (제한 소진)
            for (int i = 0; i < 10; i++) {
                MockServerWebExchange exchange = createAuthenticatedExchange("/api/v1/ai-stats/query", ip, adminId);
                filter.filter(exchange, mockChain()).block();
            }

            // 관리자 AI 통계 API 제한 초과
            MockServerWebExchange aiStatsExchange = createAuthenticatedExchange("/api/v1/ai-stats/query", ip, adminId);
            StepVerifier.create(filter.filter(aiStatsExchange, mockChain()))
                    .verifyComplete();
            assertThat(aiStatsExchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);

            // 같은 사용자지만 일반 API는 여전히 허용
            MockServerWebExchange normalExchange = createAuthenticatedExchange("/api/v1/users/me", ip, adminId);
            StepVerifier.create(filter.filter(normalExchange, mockChain()))
                    .verifyComplete();
            assertThat(normalExchange.getResponse().getStatusCode()).isNotEqualTo(HttpStatus.TOO_MANY_REQUESTS);
        }

        @Test
        @DisplayName("인증 사용자와 비인증 사용자 Rate Limit이 격리됨")
        void authenticatedAndAnonymous_shouldBeIsolated() {
            String ip = "192.168.1.31";
            String userId = "user-isolation-1";

            // 비인증 사용자 60번 요청 (제한 소진)
            for (int i = 0; i < 60; i++) {
                MockServerWebExchange exchange = createExchange("/api/v1/restaurants", ip);
                filter.filter(exchange, mockChain()).block();
            }

            // 비인증 사용자 제한 초과
            MockServerWebExchange anonymousExchange = createExchange("/api/v1/restaurants", ip);
            StepVerifier.create(filter.filter(anonymousExchange, mockChain()))
                    .verifyComplete();
            assertThat(anonymousExchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);

            // 같은 IP지만 인증 사용자는 별도 제한
            MockServerWebExchange authenticatedExchange = createAuthenticatedExchange("/api/v1/restaurants", ip, userId);
            StepVerifier.create(filter.filter(authenticatedExchange, mockChain()))
                    .verifyComplete();
            assertThat(authenticatedExchange.getResponse().getStatusCode()).isNotEqualTo(HttpStatus.TOO_MANY_REQUESTS);
        }
    }
}
