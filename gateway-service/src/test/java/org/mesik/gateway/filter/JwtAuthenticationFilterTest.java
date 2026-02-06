package org.mesik.gateway.filter;

import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import org.mesik.gateway.config.CorsProperties;
import org.mesik.gateway.config.SecurityProperties;

import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.util.Date;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * JWT 인증 필터 단위 테스트
 */
class JwtAuthenticationFilterTest {

    private static RSAPrivateKey privateKey;
    private static RSAPublicKey publicKey;
    private JwtAuthenticationFilter filter;

    @BeforeAll
    static void setUpKeys() throws Exception {
        KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
        keyGen.initialize(2048);
        KeyPair keyPair = keyGen.generateKeyPair();
        privateKey = (RSAPrivateKey) keyPair.getPrivate();
        publicKey = (RSAPublicKey) keyPair.getPublic();
    }

    private CorsProperties corsProperties;

    @BeforeEach
    void setUp() {
        SecurityProperties securityProperties = new SecurityProperties();
        securityProperties.setPublicPaths(List.of(
                "/api/v1/auth/signup",
                "/api/v1/auth/login",
                "/api/v1/auth/oauth/**",
                "/api/v1/auth/refresh",
                "/actuator/health"
        ));
        corsProperties = new CorsProperties();
        corsProperties.setAllowedOrigins(List.of("http://localhost:3000", "http://localhost:3001"));
        filter = new JwtAuthenticationFilter(publicKey, securityProperties, corsProperties);
    }

    private String generateValidToken(Long userId, String email) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + 900000); // 15분

        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("email", email)
                .claim("role", "USER")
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

    private String generateAdminToken(Long adminId, String email) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + 900000); // 15분

        return Jwts.builder()
                .subject(String.valueOf(adminId))
                .claim("email", email)
                .claim("role", "ADMIN")
                .issuedAt(now)
                .expiration(expiry)
                .signWith(privateKey, Jwts.SIG.RS256)
                .compact();
    }

    private WebFilterChain mockChain() {
        return exchange -> Mono.empty();
    }

    @Nested
    @DisplayName("공개 경로 테스트")
    class PublicPathTests {

        @Test
        @DisplayName("로그인 API는 토큰 없이 필터를 통과")
        void loginPath_shouldPassFilter_withoutToken() {
            MockServerHttpRequest request = MockServerHttpRequest
                    .post("/api/v1/auth/login")
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            StepVerifier.create(filter.filter(exchange, mockChain()))
                    .verifyComplete();

            assertThat(exchange.getResponse().getStatusCode()).isNotEqualTo(HttpStatus.UNAUTHORIZED);
        }

        @Test
        @DisplayName("회원가입 API는 토큰 없이 필터를 통과")
        void signupPath_shouldPassFilter_withoutToken() {
            MockServerHttpRequest request = MockServerHttpRequest
                    .post("/api/v1/auth/signup")
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            StepVerifier.create(filter.filter(exchange, mockChain()))
                    .verifyComplete();

            assertThat(exchange.getResponse().getStatusCode()).isNotEqualTo(HttpStatus.UNAUTHORIZED);
        }

        @Test
        @DisplayName("토큰 갱신 API는 토큰 없이 필터를 통과")
        void refreshPath_shouldPassFilter_withoutToken() {
            MockServerHttpRequest request = MockServerHttpRequest
                    .post("/api/v1/auth/refresh")
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            StepVerifier.create(filter.filter(exchange, mockChain()))
                    .verifyComplete();

            assertThat(exchange.getResponse().getStatusCode()).isNotEqualTo(HttpStatus.UNAUTHORIZED);
        }

        @Test
        @DisplayName("맛집 목록 조회 (GET)는 토큰 없이 필터를 통과")
        void restaurantList_shouldPassFilter_withoutToken() {
            MockServerHttpRequest request = MockServerHttpRequest
                    .get("/api/v1/restaurants")
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            StepVerifier.create(filter.filter(exchange, mockChain()))
                    .verifyComplete();

            assertThat(exchange.getResponse().getStatusCode()).isNotEqualTo(HttpStatus.UNAUTHORIZED);
        }

        @Test
        @DisplayName("맛집 상세 조회 (GET)는 토큰 없이 필터를 통과")
        void restaurantDetail_shouldPassFilter_withoutToken() {
            MockServerHttpRequest request = MockServerHttpRequest
                    .get("/api/v1/restaurants/123")
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            StepVerifier.create(filter.filter(exchange, mockChain()))
                    .verifyComplete();

            assertThat(exchange.getResponse().getStatusCode()).isNotEqualTo(HttpStatus.UNAUTHORIZED);
        }

        @Test
        @DisplayName("헬스체크 엔드포인트는 토큰 없이 필터를 통과")
        void healthCheck_shouldPassFilter_withoutToken() {
            MockServerHttpRequest request = MockServerHttpRequest
                    .get("/actuator/health")
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            StepVerifier.create(filter.filter(exchange, mockChain()))
                    .verifyComplete();

            assertThat(exchange.getResponse().getStatusCode()).isNotEqualTo(HttpStatus.UNAUTHORIZED);
        }
    }

    @Nested
    @DisplayName("인증 필요 경로 테스트")
    class ProtectedPathTests {

        @Test
        @DisplayName("토큰 없이 보호된 경로 접근 시 401 반환")
        void protectedPath_shouldReturn401_withoutToken() {
            MockServerHttpRequest request = MockServerHttpRequest
                    .get("/api/v1/users/me")
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            StepVerifier.create(filter.filter(exchange, mockChain()))
                    .verifyComplete();

            assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        }

        @Test
        @DisplayName("Authorization 헤더가 Bearer 형식이 아니면 401 반환")
        void protectedPath_shouldReturn401_withInvalidAuthHeader() {
            MockServerHttpRequest request = MockServerHttpRequest
                    .get("/api/v1/users/me")
                    .header(HttpHeaders.AUTHORIZATION, "Basic invalid-token")
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            StepVerifier.create(filter.filter(exchange, mockChain()))
                    .verifyComplete();

            assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        }

        @Test
        @DisplayName("유효하지 않은 토큰으로 401 반환")
        void protectedPath_shouldReturn401_withInvalidToken() {
            MockServerHttpRequest request = MockServerHttpRequest
                    .get("/api/v1/users/me")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer invalid.jwt.token")
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            StepVerifier.create(filter.filter(exchange, mockChain()))
                    .verifyComplete();

            assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        }

        @Test
        @DisplayName("만료된 토큰으로 401 반환")
        void protectedPath_shouldReturn401_withExpiredToken() {
            String expiredToken = generateExpiredToken(1L, "test@example.com");
            MockServerHttpRequest request = MockServerHttpRequest
                    .get("/api/v1/users/me")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + expiredToken)
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            StepVerifier.create(filter.filter(exchange, mockChain()))
                    .verifyComplete();

            assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        }

        @Test
        @DisplayName("유효한 토큰으로 필터 통과")
        void protectedPath_shouldPassFilter_withValidToken() {
            String validToken = generateValidToken(1L, "test@example.com");
            MockServerHttpRequest request = MockServerHttpRequest
                    .get("/api/v1/users/me")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + validToken)
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            StepVerifier.create(filter.filter(exchange, mockChain()))
                    .verifyComplete();

            assertThat(exchange.getResponse().getStatusCode()).isNotEqualTo(HttpStatus.UNAUTHORIZED);
        }

        @Test
        @DisplayName("유효한 토큰으로 X-User-Id 헤더 추가 확인")
        void protectedPath_shouldAddUserHeaders_withValidToken() {
            String validToken = generateValidToken(123L, "test@example.com");
            MockServerHttpRequest request = MockServerHttpRequest
                    .get("/api/v1/users/me")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + validToken)
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            // 체인에서 헤더 확인
            WebFilterChain chainWithHeaderCheck = ex -> {
                assertThat(ex.getRequest().getHeaders().getFirst("X-User-Id")).isEqualTo("123");
                assertThat(ex.getRequest().getHeaders().getFirst("X-User-Email")).isEqualTo("test@example.com");
                assertThat(ex.getRequest().getHeaders().getFirst("X-User-Role")).isEqualTo("USER");
                return Mono.empty();
            };

            StepVerifier.create(filter.filter(exchange, chainWithHeaderCheck))
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("관리자 헤더 테스트")
    class AdminHeaderTests {

        @Test
        @DisplayName("ADMIN role 토큰으로 X-Admin-Id 헤더 추가 확인")
        void adminPath_shouldAddAdminIdHeader_withAdminToken() {
            String adminToken = generateAdminToken(999L, "admin@example.com");
            MockServerHttpRequest request = MockServerHttpRequest
                    .post("/api/v1/ai-stats/query")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            // 체인에서 헤더 확인
            WebFilterChain chainWithHeaderCheck = ex -> {
                assertThat(ex.getRequest().getHeaders().getFirst("X-User-Id")).isEqualTo("999");
                assertThat(ex.getRequest().getHeaders().getFirst("X-User-Email")).isEqualTo("admin@example.com");
                assertThat(ex.getRequest().getHeaders().getFirst("X-User-Role")).isEqualTo("ADMIN");
                assertThat(ex.getRequest().getHeaders().getFirst("X-Admin-Id")).isEqualTo("999");
                return Mono.empty();
            };

            StepVerifier.create(filter.filter(exchange, chainWithHeaderCheck))
                    .verifyComplete();
        }

        @Test
        @DisplayName("USER role 토큰으로는 X-Admin-Id 헤더 미설정")
        void userPath_shouldNotAddAdminIdHeader_withUserToken() {
            String userToken = generateValidToken(123L, "user@example.com");
            MockServerHttpRequest request = MockServerHttpRequest
                    .get("/api/v1/users/me")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + userToken)
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            // 체인에서 헤더 확인
            WebFilterChain chainWithHeaderCheck = ex -> {
                assertThat(ex.getRequest().getHeaders().getFirst("X-User-Id")).isEqualTo("123");
                assertThat(ex.getRequest().getHeaders().getFirst("X-User-Role")).isEqualTo("USER");
                assertThat(ex.getRequest().getHeaders().getFirst("X-Admin-Id")).isNull();
                return Mono.empty();
            };

            StepVerifier.create(filter.filter(exchange, chainWithHeaderCheck))
                    .verifyComplete();
        }

        @Test
        @DisplayName("ADMIN role 사용자가 일반 API 호출 시에도 X-Admin-Id 설정")
        void adminUser_shouldHaveAdminIdHeader_onAnyPath() {
            String adminToken = generateAdminToken(999L, "admin@example.com");
            MockServerHttpRequest request = MockServerHttpRequest
                    .get("/api/v1/users/me")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            // 체인에서 헤더 확인
            WebFilterChain chainWithHeaderCheck = ex -> {
                assertThat(ex.getRequest().getHeaders().getFirst("X-Admin-Id")).isEqualTo("999");
                return Mono.empty();
            };

            StepVerifier.create(filter.filter(exchange, chainWithHeaderCheck))
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("401 응답 CORS 헤더 + 에러 코드 테스트")
    class UnauthorizedCorsTests {

        private String extractResponseBody(MockServerWebExchange exchange) {
            return exchange.getResponse().getBodyAsString().block();
        }

        @Test
        @DisplayName("만료된 토큰 + 허용된 Origin → 401 응답에 CORS 헤더 포함")
        void expiredToken_withAllowedOrigin_shouldIncludeCorsHeaders() {
            String expiredToken = generateExpiredToken(1L, "test@example.com");
            MockServerHttpRequest request = MockServerHttpRequest
                    .get("/api/v1/users/me")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + expiredToken)
                    .header(HttpHeaders.ORIGIN, "http://localhost:3001")
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            StepVerifier.create(filter.filter(exchange, mockChain()))
                    .verifyComplete();

            assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
            assertThat(exchange.getResponse().getHeaders().getFirst("Access-Control-Allow-Origin"))
                    .isEqualTo("http://localhost:3001");
            assertThat(exchange.getResponse().getHeaders().getFirst("Access-Control-Allow-Credentials"))
                    .isEqualTo("true");
        }

        @Test
        @DisplayName("만료된 토큰 → error code TOKEN_EXPIRED 반환")
        void expiredToken_shouldReturnTokenExpiredCode() {
            String expiredToken = generateExpiredToken(1L, "test@example.com");
            MockServerHttpRequest request = MockServerHttpRequest
                    .get("/api/v1/users/me")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + expiredToken)
                    .header(HttpHeaders.ORIGIN, "http://localhost:3001")
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            StepVerifier.create(filter.filter(exchange, mockChain()))
                    .verifyComplete();

            String body = extractResponseBody(exchange);
            assertThat(body).contains("\"code\":\"TOKEN_EXPIRED\"");
        }

        @Test
        @DisplayName("변조된 토큰 → error code INVALID_TOKEN 반환")
        void malformedToken_shouldReturnInvalidTokenCode() {
            MockServerHttpRequest request = MockServerHttpRequest
                    .get("/api/v1/users/me")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer invalid.jwt.token")
                    .header(HttpHeaders.ORIGIN, "http://localhost:3000")
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            StepVerifier.create(filter.filter(exchange, mockChain()))
                    .verifyComplete();

            assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
            String body = extractResponseBody(exchange);
            assertThat(body).contains("\"code\":\"INVALID_TOKEN\"");
            assertThat(exchange.getResponse().getHeaders().getFirst("Access-Control-Allow-Origin"))
                    .isEqualTo("http://localhost:3000");
        }

        @Test
        @DisplayName("허용되지 않은 Origin → CORS 헤더 미포함")
        void unauthorizedWithDisallowedOrigin_shouldNotIncludeCorsHeaders() {
            String expiredToken = generateExpiredToken(1L, "test@example.com");
            MockServerHttpRequest request = MockServerHttpRequest
                    .get("/api/v1/users/me")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + expiredToken)
                    .header(HttpHeaders.ORIGIN, "http://evil.example.com")
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            StepVerifier.create(filter.filter(exchange, mockChain()))
                    .verifyComplete();

            assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
            assertThat(exchange.getResponse().getHeaders().getFirst("Access-Control-Allow-Origin"))
                    .isNull();
        }

        @Test
        @DisplayName("Authorization 헤더 없음 → error code UNAUTHORIZED 반환")
        void noAuthHeader_shouldReturnUnauthorizedCode() {
            MockServerHttpRequest request = MockServerHttpRequest
                    .get("/api/v1/users/me")
                    .header(HttpHeaders.ORIGIN, "http://localhost:3001")
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            StepVerifier.create(filter.filter(exchange, mockChain()))
                    .verifyComplete();

            assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
            String body = extractResponseBody(exchange);
            assertThat(body).contains("\"code\":\"UNAUTHORIZED\"");
            // CORS 헤더는 포함 (허용된 Origin이므로)
            assertThat(exchange.getResponse().getHeaders().getFirst("Access-Control-Allow-Origin"))
                    .isEqualTo("http://localhost:3001");
        }
    }

    @Nested
    @DisplayName("리뷰 API 권한 테스트")
    class ReviewApiTests {

        @Test
        @DisplayName("리뷰 작성 (POST)은 토큰 없이 401 반환")
        void createReview_shouldReturn401_withoutToken() {
            MockServerHttpRequest request = MockServerHttpRequest
                    .post("/api/v1/reviews")
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            StepVerifier.create(filter.filter(exchange, mockChain()))
                    .verifyComplete();

            assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        }

        @Test
        @DisplayName("리뷰 수정 (PUT)은 토큰 없이 401 반환")
        void updateReview_shouldReturn401_withoutToken() {
            MockServerHttpRequest request = MockServerHttpRequest
                    .put("/api/v1/reviews/123")
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            StepVerifier.create(filter.filter(exchange, mockChain()))
                    .verifyComplete();

            assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        }

        @Test
        @DisplayName("리뷰 삭제 (DELETE)는 토큰 없이 401 반환")
        void deleteReview_shouldReturn401_withoutToken() {
            MockServerHttpRequest request = MockServerHttpRequest
                    .delete("/api/v1/reviews/123")
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);

            StepVerifier.create(filter.filter(exchange, mockChain()))
                    .verifyComplete();

            assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        }
    }
}
