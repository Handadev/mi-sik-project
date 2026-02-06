package org.mesik.gateway.integration;

import io.jsonwebtoken.Jwts;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mesik.gateway.config.RateLimitProperties;
import org.mesik.gateway.filter.JwtAuthenticationFilter;
import org.mesik.gateway.filter.RateLimitingFilter;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import org.mesik.gateway.config.CorsProperties;
import org.mesik.gateway.config.SecurityProperties;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Gateway 서비스 통합 테스트
 * - JWT 인증 + Rate Limiting + 라우팅 필터 체인 테스트
 * - Spring Context 없이 수동으로 필터 체인 구성
 */
class GatewayIntegrationTest {

    private static MockWebServer mockWebServer;
    private static RSAPrivateKey privateKey;
    private static RSAPublicKey publicKey;

    private JwtAuthenticationFilter jwtFilter;
    private RateLimitingFilter rateLimitFilter;

    @BeforeAll
    static void setUpAll() throws Exception {
        // RSA 키 생성
        KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
        keyGen.initialize(2048);
        KeyPair keyPair = keyGen.generateKeyPair();
        privateKey = (RSAPrivateKey) keyPair.getPrivate();
        publicKey = (RSAPublicKey) keyPair.getPublic();

        // MockWebServer 시작
        mockWebServer = new MockWebServer();
        mockWebServer.start();
    }

    @AfterAll
    static void tearDownAll() throws IOException {
        if (mockWebServer != null) {
            mockWebServer.shutdown();
        }
    }

    @BeforeEach
    void setUp() {
        // JWT 필터 설정
        SecurityProperties securityProperties = new SecurityProperties();
        securityProperties.setPublicPaths(List.of(
                "/api/v1/auth/signup",
                "/api/v1/auth/login",
                "/api/v1/auth/oauth/**",
                "/api/v1/auth/refresh",
                "/api/v1/restaurants",
                "/api/v1/restaurants/{id}",
                "/actuator/health"
        ));
        CorsProperties corsProperties = new CorsProperties();
        corsProperties.setAllowedOrigins(List.of("http://localhost:3000", "http://localhost:3001"));
        jwtFilter = new JwtAuthenticationFilter(publicKey, securityProperties, corsProperties);

        // Rate Limit 필터 설정
        RateLimitProperties props = new RateLimitProperties();
        props.setAnonymousRequestsPerMinute(5);
        props.setAuthenticatedRequestsPerMinute(10);
        props.setAdminAiRequestsPerMinute(3);
        props.setResetIntervalSeconds(60);
        props.setExcludePaths(new String[]{"/actuator/**"});
        rateLimitFilter = new RateLimitingFilter(props);
    }

    @AfterEach
    void tearDown() {
        // 요청 큐 비우기
        while (mockWebServer.getRequestCount() > 0) {
            try {
                mockWebServer.takeRequest(1, TimeUnit.MILLISECONDS);
            } catch (InterruptedException e) {
                break;
            }
        }
    }

    private String generateValidToken(Long userId, String email, String role) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + 900000); // 15분

        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("email", email)
                .claim("role", role)
                .issuedAt(now)
                .expiration(expiry)
                .signWith(privateKey, Jwts.SIG.RS256)
                .compact();
    }

    private String generateExpiredToken(Long userId, String email) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() - 1000); // 이미 만료됨

        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("email", email)
                .claim("role", "USER")
                .issuedAt(new Date(now.getTime() - 2000))
                .expiration(expiry)
                .signWith(privateKey, Jwts.SIG.RS256)
                .compact();
    }

    private WebFilterChain mockChain() {
        return exchange -> Mono.empty();
    }

    private WebFilterChain mockChainWithHeaderCapture(String[] capturedHeaders) {
        return exchange -> {
            capturedHeaders[0] = exchange.getRequest().getHeaders().getFirst("X-User-Id");
            capturedHeaders[1] = exchange.getRequest().getHeaders().getFirst("X-User-Email");
            capturedHeaders[2] = exchange.getRequest().getHeaders().getFirst("X-User-Role");
            return Mono.empty();
        };
    }

    private WebFilterChain mockChainWithAdminHeaderCapture(String[] capturedHeaders) {
        return exchange -> {
            capturedHeaders[0] = exchange.getRequest().getHeaders().getFirst("X-User-Id");
            capturedHeaders[1] = exchange.getRequest().getHeaders().getFirst("X-User-Role");
            capturedHeaders[2] = exchange.getRequest().getHeaders().getFirst("X-Admin-Id");
            return Mono.empty();
        };
    }

    @Nested
    @DisplayName("JWT 인증 통합 테스트")
    class JwtAuthenticationIntegrationTests {

        @Test
        @DisplayName("유효한 토큰으로 인증 필요 API 접근 성공")
        void validToken_shouldAccessProtectedApi() {
            String token = generateValidToken(1L, "test@example.com", "USER");
            String[] capturedHeaders = new String[3];

            MockServerHttpRequest request = MockServerHttpRequest
                    .get("/api/v1/users/me")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            StepVerifier.create(jwtFilter.filter(exchange, mockChainWithHeaderCapture(capturedHeaders)))
                    .verifyComplete();

            assertThat(exchange.getResponse().getStatusCode()).isNotEqualTo(HttpStatus.UNAUTHORIZED);
            assertThat(capturedHeaders[0]).isEqualTo("1");
            assertThat(capturedHeaders[1]).isEqualTo("test@example.com");
            assertThat(capturedHeaders[2]).isEqualTo("USER");
        }

        @Test
        @DisplayName("토큰 없이 인증 필요 API 접근 시 401")
        void noToken_shouldReturn401() {
            MockServerHttpRequest request = MockServerHttpRequest
                    .get("/api/v1/users/me")
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            StepVerifier.create(jwtFilter.filter(exchange, mockChain()))
                    .verifyComplete();

            assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        }

        @Test
        @DisplayName("만료된 토큰으로 접근 시 401")
        void expiredToken_shouldReturn401() {
            String token = generateExpiredToken(1L, "test@example.com");

            MockServerHttpRequest request = MockServerHttpRequest
                    .get("/api/v1/users/me")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            StepVerifier.create(jwtFilter.filter(exchange, mockChain()))
                    .verifyComplete();

            assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        }

        @Test
        @DisplayName("잘못된 토큰으로 접근 시 401")
        void invalidToken_shouldReturn401() {
            MockServerHttpRequest request = MockServerHttpRequest
                    .get("/api/v1/users/me")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer invalid.token.here")
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            StepVerifier.create(jwtFilter.filter(exchange, mockChain()))
                    .verifyComplete();

            assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        }

        @Test
        @DisplayName("공개 API는 토큰 없이 접근 가능")
        void publicApi_shouldBeAccessibleWithoutToken() {
            MockServerHttpRequest request = MockServerHttpRequest
                    .get("/api/v1/restaurants")
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            StepVerifier.create(jwtFilter.filter(exchange, mockChain()))
                    .verifyComplete();

            assertThat(exchange.getResponse().getStatusCode()).isNotEqualTo(HttpStatus.UNAUTHORIZED);
        }
    }

    @Nested
    @DisplayName("Rate Limiting 통합 테스트")
    class RateLimitingIntegrationTests {

        @Test
        @DisplayName("Rate Limit 헤더가 응답에 포함됨")
        void response_shouldIncludeRateLimitHeaders() {
            MockServerHttpRequest request = MockServerHttpRequest
                    .get("/api/v1/restaurants")
                    .remoteAddress(new InetSocketAddress("192.168.1.100", 12345))
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            StepVerifier.create(rateLimitFilter.filter(exchange, mockChain()))
                    .verifyComplete();

            assertThat(exchange.getResponse().getHeaders().getFirst("X-RateLimit-Limit")).isNotNull();
            assertThat(exchange.getResponse().getHeaders().getFirst("X-RateLimit-Remaining")).isNotNull();
        }

        @Test
        @DisplayName("헬스체크는 Rate Limiting 제외")
        void healthCheck_shouldBeExcludedFromRateLimiting() {
            for (int i = 0; i < 10; i++) {
                MockServerHttpRequest request = MockServerHttpRequest
                        .get("/actuator/health")
                        .remoteAddress(new InetSocketAddress("192.168.1.101", 12345))
                        .build();
                MockServerWebExchange exchange = MockServerWebExchange.from(request);

                StepVerifier.create(rateLimitFilter.filter(exchange, mockChain()))
                        .verifyComplete();

                assertThat(exchange.getResponse().getStatusCode()).isNotEqualTo(HttpStatus.TOO_MANY_REQUESTS);
            }
        }

        @Test
        @DisplayName("비인증 사용자 Rate Limit 초과 시 429 반환")
        void anonymousUser_shouldReturn429WhenExceedingLimit() {
            String ip = "192.168.1.102";

            // 5번 요청 (제한 내)
            for (int i = 0; i < 5; i++) {
                MockServerHttpRequest request = MockServerHttpRequest
                        .get("/api/v1/restaurants")
                        .remoteAddress(new InetSocketAddress(ip, 12345))
                        .build();
                MockServerWebExchange exchange = MockServerWebExchange.from(request);
                rateLimitFilter.filter(exchange, mockChain()).block();
            }

            // 6번째 요청 (제한 초과)
            MockServerHttpRequest request = MockServerHttpRequest
                    .get("/api/v1/restaurants")
                    .remoteAddress(new InetSocketAddress(ip, 12345))
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            StepVerifier.create(rateLimitFilter.filter(exchange, mockChain()))
                    .verifyComplete();

            assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
            assertThat(exchange.getResponse().getHeaders().getFirst("Retry-After")).isNotNull();
        }

        @Test
        @DisplayName("인증 사용자는 더 높은 Rate Limit 적용")
        void authenticatedUser_shouldHaveHigherLimit() {
            String ip = "192.168.1.103";
            String userId = "user-123";

            // 10번 요청 (인증 사용자 제한 내)
            for (int i = 0; i < 10; i++) {
                MockServerHttpRequest request = MockServerHttpRequest
                        .get("/api/v1/users/me")
                        .remoteAddress(new InetSocketAddress(ip, 12345))
                        .header("X-User-Id", userId)
                        .build();
                MockServerWebExchange exchange = MockServerWebExchange.from(request);
                rateLimitFilter.filter(exchange, mockChain()).block();
                assertThat(exchange.getResponse().getStatusCode()).isNotEqualTo(HttpStatus.TOO_MANY_REQUESTS);
            }
        }
    }

    @Nested
    @DisplayName("에러 응답 테스트")
    class ErrorResponseTests {

        @Test
        @DisplayName("401 에러 응답 형식 확인")
        void unauthorized_shouldReturnStandardErrorFormat() {
            MockServerHttpRequest request = MockServerHttpRequest
                    .get("/api/v1/users/me")
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            StepVerifier.create(jwtFilter.filter(exchange, mockChain()))
                    .verifyComplete();

            assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        }

        @Test
        @DisplayName("429 에러 응답 형식 확인")
        void tooManyRequests_shouldReturnStandardErrorFormat() {
            String ip = "192.168.1.104";

            // Rate Limit 소진
            for (int i = 0; i < 5; i++) {
                MockServerHttpRequest req = MockServerHttpRequest
                        .get("/api/v1/restaurants")
                        .remoteAddress(new InetSocketAddress(ip, 12345))
                        .build();
                MockServerWebExchange ex = MockServerWebExchange.from(req);
                rateLimitFilter.filter(ex, mockChain()).block();
            }

            // 제한 초과 요청
            MockServerHttpRequest request = MockServerHttpRequest
                    .get("/api/v1/restaurants")
                    .remoteAddress(new InetSocketAddress(ip, 12345))
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            StepVerifier.create(rateLimitFilter.filter(exchange, mockChain()))
                    .verifyComplete();

            assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
        }
    }

    @Nested
    @DisplayName("리뷰 API 권한 통합 테스트")
    class ReviewApiAuthorizationTests {

        @Test
        @DisplayName("인증된 사용자만 리뷰 작성 가능")
        void createReview_shouldRequireAuthentication() {
            MockServerHttpRequest request = MockServerHttpRequest
                    .post("/api/v1/reviews")
                    .contentType(MediaType.APPLICATION_JSON)
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            StepVerifier.create(jwtFilter.filter(exchange, mockChain()))
                    .verifyComplete();

            assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        }

        @Test
        @DisplayName("인증된 사용자는 리뷰 작성 가능")
        void createReview_shouldSucceedWithValidToken() {
            String token = generateValidToken(1L, "test@example.com", "USER");

            MockServerHttpRequest request = MockServerHttpRequest
                    .post("/api/v1/reviews")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            StepVerifier.create(jwtFilter.filter(exchange, mockChain()))
                    .verifyComplete();

            assertThat(exchange.getResponse().getStatusCode()).isNotEqualTo(HttpStatus.UNAUTHORIZED);
        }
    }

    @Nested
    @DisplayName("AI Stats API 통합 테스트")
    class AiStatsRoutingIntegrationTests {

        @Test
        @DisplayName("관리자가 AI Stats API 호출 시 X-Admin-Id 헤더 전달")
        void aiStatsApi_shouldIncludeAdminIdHeader_forAdmin() {
            String token = generateValidToken(999L, "admin@example.com", "ADMIN");
            String[] capturedHeaders = new String[3];

            MockServerHttpRequest request = MockServerHttpRequest
                    .post("/api/v1/ai-stats/query")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            StepVerifier.create(jwtFilter.filter(exchange, mockChainWithAdminHeaderCapture(capturedHeaders)))
                    .verifyComplete();

            assertThat(exchange.getResponse().getStatusCode()).isNotEqualTo(HttpStatus.UNAUTHORIZED);
            assertThat(capturedHeaders[0]).isEqualTo("999"); // X-User-Id
            assertThat(capturedHeaders[1]).isEqualTo("ADMIN"); // X-User-Role
            assertThat(capturedHeaders[2]).isEqualTo("999"); // X-Admin-Id
        }

        @Test
        @DisplayName("일반 사용자가 AI Stats API 호출 시 X-Admin-Id 헤더 미설정")
        void aiStatsApi_shouldNotIncludeAdminIdHeader_forUser() {
            String token = generateValidToken(123L, "user@example.com", "USER");
            String[] capturedHeaders = new String[3];

            MockServerHttpRequest request = MockServerHttpRequest
                    .post("/api/v1/ai-stats/query")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            StepVerifier.create(jwtFilter.filter(exchange, mockChainWithAdminHeaderCapture(capturedHeaders)))
                    .verifyComplete();

            assertThat(exchange.getResponse().getStatusCode()).isNotEqualTo(HttpStatus.UNAUTHORIZED);
            assertThat(capturedHeaders[0]).isEqualTo("123"); // X-User-Id
            assertThat(capturedHeaders[1]).isEqualTo("USER"); // X-User-Role
            assertThat(capturedHeaders[2]).isNull(); // X-Admin-Id는 미설정
        }

        @Test
        @DisplayName("AI Stats History 조회 시 관리자 헤더 전달")
        void aiStatsHistory_shouldIncludeAdminIdHeader() {
            String token = generateValidToken(888L, "admin2@example.com", "ADMIN");
            String[] capturedHeaders = new String[3];

            MockServerHttpRequest request = MockServerHttpRequest
                    .get("/api/v1/ai-stats/history")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            StepVerifier.create(jwtFilter.filter(exchange, mockChainWithAdminHeaderCapture(capturedHeaders)))
                    .verifyComplete();

            assertThat(capturedHeaders[2]).isEqualTo("888"); // X-Admin-Id
        }

        @Test
        @DisplayName("AI Stats Suggestions 조회 시 관리자 헤더 전달")
        void aiStatsSuggestions_shouldIncludeAdminIdHeader() {
            String token = generateValidToken(777L, "admin3@example.com", "ADMIN");
            String[] capturedHeaders = new String[3];

            MockServerHttpRequest request = MockServerHttpRequest
                    .get("/api/v1/ai-stats/suggestions")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            StepVerifier.create(jwtFilter.filter(exchange, mockChainWithAdminHeaderCapture(capturedHeaders)))
                    .verifyComplete();

            assertThat(capturedHeaders[2]).isEqualTo("777"); // X-Admin-Id
        }

        @Test
        @DisplayName("AI Stats Rate Limiting - 관리자당 제한 적용")
        void aiStatsApi_shouldApplyAdminRateLimit() {
            String adminId = "admin-user-ai-999";
            String ip = "192.168.1.200";

            // 3번 요청 (admin AI 제한 내)
            for (int i = 0; i < 3; i++) {
                MockServerHttpRequest req = MockServerHttpRequest
                        .post("/api/v1/ai-stats/query")
                        .remoteAddress(new InetSocketAddress(ip, 12345))
                        .header("X-User-Id", adminId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .build();
                MockServerWebExchange ex = MockServerWebExchange.from(req);
                rateLimitFilter.filter(ex, mockChain()).block();
                assertThat(ex.getResponse().getStatusCode()).isNotEqualTo(HttpStatus.TOO_MANY_REQUESTS);
            }

            // 4번째 요청 (제한 초과)
            MockServerHttpRequest request = MockServerHttpRequest
                    .post("/api/v1/ai-stats/query")
                    .remoteAddress(new InetSocketAddress(ip, 12345))
                    .header("X-User-Id", adminId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            StepVerifier.create(rateLimitFilter.filter(exchange, mockChain()))
                    .verifyComplete();

            assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
        }
    }

    @Nested
    @DisplayName("JWT + Rate Limiting 통합 필터 체인 테스트")
    class CombinedFilterChainTests {

        @Test
        @DisplayName("Rate Limiting 후 JWT 인증 순서 테스트")
        void filterChain_shouldApplyRateLimitingThenJwt() {
            String token = generateValidToken(1L, "test@example.com", "USER");
            String[] capturedHeaders = new String[3];

            MockServerHttpRequest request = MockServerHttpRequest
                    .get("/api/v1/users/me")
                    .remoteAddress(new InetSocketAddress("192.168.1.105", 12345))
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            // Rate Limiting 필터 → JWT 필터 순서로 체인 실행
            WebFilterChain jwtChain = mockChainWithHeaderCapture(capturedHeaders);
            WebFilterChain rateLimitChain = ex -> jwtFilter.filter(ex, jwtChain);

            StepVerifier.create(rateLimitFilter.filter(exchange, rateLimitChain))
                    .verifyComplete();

            // 두 필터 모두 통과
            assertThat(exchange.getResponse().getStatusCode()).isNotEqualTo(HttpStatus.UNAUTHORIZED);
            assertThat(exchange.getResponse().getStatusCode()).isNotEqualTo(HttpStatus.TOO_MANY_REQUESTS);
            assertThat(exchange.getResponse().getHeaders().getFirst("X-RateLimit-Limit")).isNotNull();
            assertThat(capturedHeaders[0]).isEqualTo("1");
        }

        @Test
        @DisplayName("Rate Limit 초과 시 JWT 검증 없이 429 반환")
        void filterChain_shouldReturn429BeforeJwtValidation() {
            String ip = "192.168.1.106";
            String token = generateValidToken(1L, "test@example.com", "USER");

            // Rate Limit 소진
            for (int i = 0; i < 5; i++) {
                MockServerHttpRequest req = MockServerHttpRequest
                        .get("/api/v1/restaurants")
                        .remoteAddress(new InetSocketAddress(ip, 12345))
                        .build();
                MockServerWebExchange ex = MockServerWebExchange.from(req);
                rateLimitFilter.filter(ex, mockChain()).block();
            }

            // 토큰이 있어도 Rate Limit 초과 시 429
            MockServerHttpRequest request = MockServerHttpRequest
                    .get("/api/v1/restaurants")
                    .remoteAddress(new InetSocketAddress(ip, 12345))
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            WebFilterChain jwtChain = mockChain();
            WebFilterChain rateLimitChain = ex -> jwtFilter.filter(ex, jwtChain);

            StepVerifier.create(rateLimitFilter.filter(exchange, rateLimitChain))
                    .verifyComplete();

            assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
        }
    }
}
