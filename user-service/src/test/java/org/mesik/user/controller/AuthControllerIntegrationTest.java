package org.mesik.user.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mesik.user.dto.request.LoginRequest;
import org.mesik.user.dto.request.SignupRequest;
import org.mesik.user.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.testcontainers.containers.MariaDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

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

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.r2dbc.url", () ->
                "r2dbc:mariadb://" + mariaDB.getHost() + ":" + mariaDB.getFirstMappedPort() + "/matzip_user_test");
        registry.add("spring.r2dbc.username", mariaDB::getUsername);
        registry.add("spring.r2dbc.password", mariaDB::getPassword);
    }

    @LocalServerPort
    private int port;

    private WebTestClient webTestClient;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        webTestClient = WebTestClient.bindToServer()
                .baseUrl("http://localhost:" + port)
                .build();
        userRepository.deleteAll().block();
    }

    @Nested
    @DisplayName("POST /api/v1/auth/signup - 회원가입")
    class SignupTest {

        @Test
        @DisplayName("유효한 요청으로 회원가입에 성공한다")
        void should_return_201_when_signup_success() {
            // given
            SignupRequest request = new SignupRequest(
                    "test@example.com",
                    "Password1!",
                    "테스트유저"
            );

            // when & then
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
        @DisplayName("중복된 이메일로 회원가입 시 409를 반환한다")
        void should_return_409_when_email_already_exists() {
            // given - 먼저 회원가입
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

            // 같은 이메일로 다시 회원가입 시도
            SignupRequest duplicateRequest = new SignupRequest(
                    "duplicate@example.com",
                    "Password1!",
                    "두번째유저"
            );

            // when & then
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
            // given
            String invalidRequest = """
                {
                    "email": "invalid-email",
                    "password": "Password1!",
                    "nickname": "테스트유저"
                }
                """;

            // when & then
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
            // given
            String invalidRequest = """
                {
                    "email": "test@example.com",
                    "password": "short",
                    "nickname": "테스트유저"
                }
                """;

            // when & then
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
            // 테스트용 사용자 생성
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
            // given
            LoginRequest request = new LoginRequest("login@example.com", "Password1!");

            // when & then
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
        @DisplayName("잘못된 비밀번호로 로그인 시 401을 반환한다")
        void should_return_401_when_invalid_password() {
            // given
            LoginRequest request = new LoginRequest("login@example.com", "WrongPassword1!");

            // when & then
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
            // given
            LoginRequest request = new LoginRequest("notfound@example.com", "Password1!");

            // when & then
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
}
