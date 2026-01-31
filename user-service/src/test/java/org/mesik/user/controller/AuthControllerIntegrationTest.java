package org.mesik.user.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mesik.user.dto.request.LoginRequest;
import org.mesik.user.dto.request.SignupRequest;
import org.mesik.user.repository.RefreshTokenRepository;
import org.mesik.user.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseCookie;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.MariaDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
@DisplayName("AuthController 통합 테스트")
class AuthControllerIntegrationTest {

    @Container
    static MariaDBContainer<?> mariaDB = new MariaDBContainer<>("mariadb:11.4")
            .withDatabaseName("matzip_user_test")
            .withUsername("test")
            .withPassword("test")
            .withInitScript("schema.sql");

    @Container
    static GenericContainer<?> redis = new GenericContainer<>(DockerImageName.parse("redis:7-alpine"))
            .withExposedPorts(6379);

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) throws IOException {
        // R2DBC 설정
        registry.add("spring.r2dbc.url", () ->
                "r2dbc:mariadb://" + mariaDB.getHost() + ":" + mariaDB.getFirstMappedPort() + "/matzip_user_test");
        registry.add("spring.r2dbc.username", mariaDB::getUsername);
        registry.add("spring.r2dbc.password", mariaDB::getPassword);

        // JWT 키 설정
        Path privateKeyPath = Path.of("src/test/resources/keys/private.pem");
        Path publicKeyPath = Path.of("src/test/resources/keys/public.pem");

        String privateKeyContent = Files.readString(privateKeyPath);
        String publicKeyContent = Files.readString(publicKeyPath);

        String privateKeyBase64 = Base64.getEncoder().encodeToString(privateKeyContent.getBytes());
        String publicKeyBase64 = Base64.getEncoder().encodeToString(publicKeyContent.getBytes());

        registry.add("jwt.private-key", () -> privateKeyBase64);
        registry.add("jwt.public-key", () -> publicKeyBase64);

        // Redis 설정
        registry.add("spring.data.redis.host", redis::getHost);
        registry.add("spring.data.redis.port", redis::getFirstMappedPort);
    }

    @LocalServerPort
    private int port;

    private WebTestClient webTestClient;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @BeforeEach
    void setUp() {
        webTestClient = WebTestClient.bindToServer()
                .baseUrl("http://localhost:" + port)
                .build();
        refreshTokenRepository.deleteAll().block();
        userRepository.deleteAll().block();
    }

    @Nested
    @DisplayName("POST /api/v1/auth/signup - 회원가입")
    class SignupTest {

        @Test
        @DisplayName("유효한 요청으로 회원가입에 성공한다")
        void should_return_201_when_signup_success() {
            SignupRequest request = new SignupRequest(
                    "test@example.com",
                    "Password1!",
                    "테스트유저"
            );

            webTestClient.post()
                    .uri("/api/v1/auth/signup")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(request)
                    .exchange()
                    .expectStatus().isCreated()
                    .expectBody()
                    .jsonPath("$.success").isEqualTo(true)
                    .jsonPath("$.data.accessToken").isNotEmpty()
                    .jsonPath("$.data.tokenType").isEqualTo("Bearer");
        }

        @Test
        @DisplayName("회원가입 성공 시 Refresh Token이 Cookie에 설정된다")
        void should_set_refresh_token_cookie_on_signup() {
            SignupRequest request = new SignupRequest(
                    "cookie@example.com",
                    "Password1!",
                    "쿠키유저"
            );

            webTestClient.post()
                    .uri("/api/v1/auth/signup")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(request)
                    .exchange()
                    .expectStatus().isCreated()
                    .expectCookie().exists("refreshToken")
                    .expectCookie().httpOnly("refreshToken", true)
                    .expectCookie().path("refreshToken", "/api/v1/auth");
        }

        @Test
        @DisplayName("중복된 이메일로 회원가입 시 409를 반환한다")
        void should_return_409_when_email_already_exists() {
            SignupRequest firstRequest = new SignupRequest(
                    "duplicate@example.com",
                    "Password1!",
                    "첫번째유저"
            );
            webTestClient.post()
                    .uri("/api/v1/auth/signup")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(firstRequest)
                    .exchange()
                    .expectStatus().isCreated();

            SignupRequest duplicateRequest = new SignupRequest(
                    "duplicate@example.com",
                    "Password1!",
                    "두번째유저"
            );

            webTestClient.post()
                    .uri("/api/v1/auth/signup")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(duplicateRequest)
                    .exchange()
                    .expectStatus().isEqualTo(409)
                    .expectBody()
                    .jsonPath("$.success").isEqualTo(false)
                    .jsonPath("$.code").isEqualTo("DUPLICATE_EMAIL");
        }

        @Test
        @DisplayName("유효하지 않은 이메일로 요청 시 400을 반환한다")
        void should_return_400_when_invalid_email() {
            String invalidRequest = """
                {
                    "email": "invalid-email",
                    "password": "Password1!",
                    "nickname": "테스트유저"
                }
                """;

            webTestClient.post()
                    .uri("/api/v1/auth/signup")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(invalidRequest)
                    .exchange()
                    .expectStatus().isBadRequest()
                    .expectBody()
                    .jsonPath("$.success").isEqualTo(false);
        }

        @Test
        @DisplayName("유효하지 않은 비밀번호로 요청 시 400을 반환한다")
        void should_return_400_when_invalid_password() {
            String invalidRequest = """
                {
                    "email": "test@example.com",
                    "password": "short",
                    "nickname": "테스트유저"
                }
                """;

            webTestClient.post()
                    .uri("/api/v1/auth/signup")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(invalidRequest)
                    .exchange()
                    .expectStatus().isBadRequest()
                    .expectBody()
                    .jsonPath("$.success").isEqualTo(false);
        }
    }

    @Nested
    @DisplayName("POST /api/v1/auth/login - 로그인")
    class LoginTest {

        @BeforeEach
        void setUpUser() {
            SignupRequest request = new SignupRequest(
                    "login@example.com",
                    "Password1!",
                    "로그인유저"
            );
            webTestClient.post()
                    .uri("/api/v1/auth/signup")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(request)
                    .exchange()
                    .expectStatus().isCreated();
        }

        @Test
        @DisplayName("올바른 자격증명으로 로그인에 성공한다")
        void should_return_200_when_login_success() {
            LoginRequest request = new LoginRequest("login@example.com", "Password1!");

            webTestClient.post()
                    .uri("/api/v1/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(request)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.success").isEqualTo(true)
                    .jsonPath("$.data.accessToken").isNotEmpty();
        }

        @Test
        @DisplayName("로그인 성공 시 Refresh Token이 Cookie에 설정된다")
        void should_set_refresh_token_cookie_on_login() {
            LoginRequest request = new LoginRequest("login@example.com", "Password1!");

            webTestClient.post()
                    .uri("/api/v1/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(request)
                    .exchange()
                    .expectStatus().isOk()
                    .expectCookie().exists("refreshToken")
                    .expectCookie().httpOnly("refreshToken", true);
        }

        @Test
        @DisplayName("잘못된 비밀번호로 로그인 시 401을 반환한다")
        void should_return_401_when_invalid_password() {
            LoginRequest request = new LoginRequest("login@example.com", "WrongPassword1!");

            webTestClient.post()
                    .uri("/api/v1/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(request)
                    .exchange()
                    .expectStatus().isUnauthorized()
                    .expectBody()
                    .jsonPath("$.success").isEqualTo(false)
                    .jsonPath("$.code").isEqualTo("INVALID_CREDENTIALS");
        }

        @Test
        @DisplayName("존재하지 않는 이메일로 로그인 시 401을 반환한다")
        void should_return_401_when_email_not_found() {
            LoginRequest request = new LoginRequest("notfound@example.com", "Password1!");

            webTestClient.post()
                    .uri("/api/v1/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(request)
                    .exchange()
                    .expectStatus().isUnauthorized()
                    .expectBody()
                    .jsonPath("$.success").isEqualTo(false)
                    .jsonPath("$.code").isEqualTo("INVALID_CREDENTIALS");
        }
    }

    @Nested
    @DisplayName("POST /api/v1/auth/refresh - 토큰 갱신")
    class RefreshTest {

        private String refreshTokenCookie;

        @BeforeEach
        void setUpUserAndGetToken() {
            SignupRequest request = new SignupRequest(
                    "refresh@example.com",
                    "Password1!",
                    "토큰갱신유저"
            );

            refreshTokenCookie = webTestClient.post()
                    .uri("/api/v1/auth/signup")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(request)
                    .exchange()
                    .expectStatus().isCreated()
                    .returnResult(String.class)
                    .getResponseCookies()
                    .getFirst("refreshToken")
                    .getValue();
        }

        @Test
        @DisplayName("유효한 Refresh Token으로 토큰을 갱신한다")
        void should_refresh_tokens_with_valid_cookie() {
            webTestClient.post()
                    .uri("/api/v1/auth/refresh")
                    .cookie("refreshToken", refreshTokenCookie)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.success").isEqualTo(true)
                    .jsonPath("$.data.accessToken").isNotEmpty();
        }

        @Test
        @DisplayName("토큰 갱신 시 새로운 Refresh Token Cookie가 설정된다 (Token Rotation)")
        void should_set_new_refresh_token_cookie_on_refresh() {
            String newCookie = webTestClient.post()
                    .uri("/api/v1/auth/refresh")
                    .cookie("refreshToken", refreshTokenCookie)
                    .exchange()
                    .expectStatus().isOk()
                    .expectCookie().exists("refreshToken")
                    .returnResult(String.class)
                    .getResponseCookies()
                    .getFirst("refreshToken")
                    .getValue();

            assertThat(newCookie).isNotEqualTo(refreshTokenCookie);
        }

        @Test
        @DisplayName("Refresh Token Cookie 없이 요청 시 401을 반환한다")
        void should_return_401_when_no_cookie() {
            webTestClient.post()
                    .uri("/api/v1/auth/refresh")
                    .exchange()
                    .expectStatus().isUnauthorized()
                    .expectBody()
                    .jsonPath("$.success").isEqualTo(false)
                    .jsonPath("$.code").isEqualTo("INVALID_TOKEN");
        }

        @Test
        @DisplayName("잘못된 Refresh Token으로 요청 시 401을 반환한다")
        void should_return_401_when_invalid_token() {
            webTestClient.post()
                    .uri("/api/v1/auth/refresh")
                    .cookie("refreshToken", "invalid-token-value")
                    .exchange()
                    .expectStatus().isUnauthorized()
                    .expectBody()
                    .jsonPath("$.success").isEqualTo(false)
                    .jsonPath("$.code").isEqualTo("INVALID_TOKEN");
        }
    }

    @Nested
    @DisplayName("POST /api/v1/auth/logout - 로그아웃")
    class LogoutTest {

        private String refreshTokenCookie;

        @BeforeEach
        void setUpUserAndGetToken() {
            SignupRequest request = new SignupRequest(
                    "logout@example.com",
                    "Password1!",
                    "로그아웃유저"
            );

            refreshTokenCookie = webTestClient.post()
                    .uri("/api/v1/auth/signup")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(request)
                    .exchange()
                    .expectStatus().isCreated()
                    .returnResult(String.class)
                    .getResponseCookies()
                    .getFirst("refreshToken")
                    .getValue();
        }

        @Test
        @DisplayName("로그아웃에 성공한다")
        void should_logout_successfully() {
            webTestClient.post()
                    .uri("/api/v1/auth/logout")
                    .cookie("refreshToken", refreshTokenCookie)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.success").isEqualTo(true)
                    .jsonPath("$.message").isEqualTo("로그아웃 되었습니다");
        }

        @Test
        @DisplayName("로그아웃 시 Refresh Token Cookie가 삭제된다")
        void should_clear_refresh_token_cookie_on_logout() {
            webTestClient.post()
                    .uri("/api/v1/auth/logout")
                    .cookie("refreshToken", refreshTokenCookie)
                    .exchange()
                    .expectStatus().isOk()
                    .expectCookie().maxAge("refreshToken", java.time.Duration.ZERO);
        }

        @Test
        @DisplayName("로그아웃 후 이전 Refresh Token으로 갱신 시 401을 반환한다")
        void should_return_401_when_refresh_with_old_token_after_logout() {
            // 로그아웃
            webTestClient.post()
                    .uri("/api/v1/auth/logout")
                    .cookie("refreshToken", refreshTokenCookie)
                    .exchange()
                    .expectStatus().isOk();

            // 이전 토큰으로 갱신 시도
            webTestClient.post()
                    .uri("/api/v1/auth/refresh")
                    .cookie("refreshToken", refreshTokenCookie)
                    .exchange()
                    .expectStatus().isUnauthorized();
        }

        @Test
        @DisplayName("Cookie 없이 로그아웃해도 성공한다")
        void should_logout_even_without_cookie() {
            webTestClient.post()
                    .uri("/api/v1/auth/logout")
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.success").isEqualTo(true);
        }
    }
}
