package org.mesik.user.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mesik.user.domain.entity.User;
import org.mesik.user.domain.enums.AuthProvider;
import org.mesik.user.domain.enums.UserStatus;
import org.mesik.user.dto.request.DeleteAccountRequest;
import org.mesik.user.dto.request.PasswordChangeRequest;
import org.mesik.user.dto.request.UserUpdateRequest;
import org.mesik.user.repository.RefreshTokenRepository;
import org.mesik.user.repository.UserRepository;
import org.mesik.user.service.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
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
import java.time.LocalDateTime;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
@DisplayName("UserController 통합 테스트")
class UserControllerIntegrationTest {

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

    @Autowired
    private JwtService jwtService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private User testUser;
    private String accessToken;

    @BeforeEach
    void setUp() {
        webTestClient = WebTestClient.bindToServer()
                .baseUrl("http://localhost:" + port)
                .build();

        // 기존 데이터 정리
        refreshTokenRepository.deleteAll().block();
        userRepository.deleteAll().block();

        // 테스트 사용자 생성
        testUser = userRepository.save(User.builder()
                .email("test@example.com")
                .password(passwordEncoder.encode("Password1!"))
                .nickname("테스트유저")
                .profileImageUrl("https://example.com/image.jpg")
                .provider(AuthProvider.LOCAL)
                .status(UserStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build()).block();

        // JWT 토큰 발급
        accessToken = jwtService.generateAccessToken(testUser);
    }

    @Nested
    @DisplayName("내 정보 조회 테스트")
    class GetMyProfileTest {

        @Test
        @DisplayName("유효한 토큰으로 내 정보를 조회한다")
        void should_return_profile_with_valid_token() {
            webTestClient.get()
                    .uri("/api/v1/users/me")
                    .header("Authorization", "Bearer " + accessToken)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.success").isEqualTo(true)
                    .jsonPath("$.data.email").isEqualTo("test@example.com")
                    .jsonPath("$.data.nickname").isEqualTo("테스트유저")
                    .jsonPath("$.data.provider").isEqualTo("LOCAL");
        }

        @Test
        @DisplayName("토큰 없이 요청 시 401 Unauthorized")
        void should_return_401_without_token() {
            webTestClient.get()
                    .uri("/api/v1/users/me")
                    .exchange()
                    .expectStatus().isUnauthorized();
        }

        @Test
        @DisplayName("잘못된 토큰으로 요청 시 401 Unauthorized")
        void should_return_401_with_invalid_token() {
            webTestClient.get()
                    .uri("/api/v1/users/me")
                    .header("Authorization", "Bearer invalid-token")
                    .exchange()
                    .expectStatus().isUnauthorized();
        }
    }

    @Nested
    @DisplayName("내 정보 수정 테스트")
    class UpdateMyProfileTest {

        @Test
        @DisplayName("닉네임과 프로필 이미지를 수정한다")
        void should_update_profile() {
            UserUpdateRequest request = new UserUpdateRequest("새닉네임", "https://new-image.com/img.jpg");

            webTestClient.put()
                    .uri("/api/v1/users/me")
                    .header("Authorization", "Bearer " + accessToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(request)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.success").isEqualTo(true)
                    .jsonPath("$.data.nickname").isEqualTo("새닉네임")
                    .jsonPath("$.data.profileImageUrl").isEqualTo("https://new-image.com/img.jpg")
                    .jsonPath("$.message").isEqualTo("프로필이 수정되었습니다");
        }

        @Test
        @DisplayName("닉네임이 2자 미만이면 400 Bad Request")
        void should_return_400_when_nickname_too_short() {
            UserUpdateRequest request = new UserUpdateRequest("a", null);

            webTestClient.put()
                    .uri("/api/v1/users/me")
                    .header("Authorization", "Bearer " + accessToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(request)
                    .exchange()
                    .expectStatus().isBadRequest()
                    .expectBody()
                    .jsonPath("$.success").isEqualTo(false)
                    .jsonPath("$.code").isEqualTo("VALIDATION_ERROR");
        }
    }

    @Nested
    @DisplayName("비밀번호 변경 테스트")
    class ChangePasswordTest {

        @Test
        @DisplayName("올바른 현재 비밀번호로 비밀번호를 변경한다")
        void should_change_password() {
            PasswordChangeRequest request = new PasswordChangeRequest("Password1!", "NewPass1!");

            webTestClient.put()
                    .uri("/api/v1/users/me/password")
                    .header("Authorization", "Bearer " + accessToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(request)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.success").isEqualTo(true)
                    .jsonPath("$.message").isEqualTo("비밀번호가 변경되었습니다. 다시 로그인해주세요");
        }

        @Test
        @DisplayName("잘못된 현재 비밀번호로 변경 시 400 Bad Request")
        void should_return_400_when_current_password_wrong() {
            PasswordChangeRequest request = new PasswordChangeRequest("WrongPass1!", "NewPass1!");

            webTestClient.put()
                    .uri("/api/v1/users/me/password")
                    .header("Authorization", "Bearer " + accessToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(request)
                    .exchange()
                    .expectStatus().isBadRequest()
                    .expectBody()
                    .jsonPath("$.success").isEqualTo(false)
                    .jsonPath("$.code").isEqualTo("INVALID_PASSWORD");
        }

        @Test
        @DisplayName("새 비밀번호가 규칙에 맞지 않으면 400 Bad Request")
        void should_return_400_when_new_password_invalid() {
            PasswordChangeRequest request = new PasswordChangeRequest("Password1!", "weak");

            webTestClient.put()
                    .uri("/api/v1/users/me/password")
                    .header("Authorization", "Bearer " + accessToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(request)
                    .exchange()
                    .expectStatus().isBadRequest()
                    .expectBody()
                    .jsonPath("$.success").isEqualTo(false)
                    .jsonPath("$.code").isEqualTo("VALIDATION_ERROR");
        }
    }

    @Nested
    @DisplayName("회원 탈퇴 테스트")
    class DeleteAccountTest {

        @Test
        @DisplayName("올바른 비밀번호로 회원 탈퇴 성공")
        void should_delete_account() {
            DeleteAccountRequest request = new DeleteAccountRequest("Password1!");

            webTestClient.method(org.springframework.http.HttpMethod.DELETE)
                    .uri("/api/v1/users/me")
                    .header("Authorization", "Bearer " + accessToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(request)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.success").isEqualTo(true)
                    .jsonPath("$.message").isEqualTo("회원 탈퇴가 완료되었습니다");

            // 사용자 상태가 DELETED로 변경되었는지 확인
            User deletedUser = userRepository.findById(testUser.getId()).block();
            assertThat(deletedUser.getStatus()).isEqualTo(UserStatus.DELETED);
        }

        @Test
        @DisplayName("잘못된 비밀번호로 탈퇴 시 400 Bad Request")
        void should_return_400_when_password_wrong() {
            DeleteAccountRequest request = new DeleteAccountRequest("WrongPass1!");

            webTestClient.method(org.springframework.http.HttpMethod.DELETE)
                    .uri("/api/v1/users/me")
                    .header("Authorization", "Bearer " + accessToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(request)
                    .exchange()
                    .expectStatus().isBadRequest()
                    .expectBody()
                    .jsonPath("$.success").isEqualTo(false)
                    .jsonPath("$.code").isEqualTo("INVALID_PASSWORD");
        }
    }

    @Nested
    @DisplayName("Google 전용 계정 테스트")
    class GoogleOnlyAccountTest {

        private User googleUser;
        private String googleAccessToken;

        @BeforeEach
        void setUp() {
            googleUser = userRepository.save(User.builder()
                    .email("google@example.com")
                    .password(null)  // Google 전용 계정은 비밀번호 없음
                    .nickname("구글유저")
                    .provider(AuthProvider.GOOGLE)
                    .providerId("google-sub-123")
                    .status(UserStatus.ACTIVE)
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build()).block();

            googleAccessToken = jwtService.generateAccessToken(googleUser);
        }

        @Test
        @DisplayName("Google 전용 계정은 비밀번호 변경 불가")
        void should_return_400_when_changing_password_for_google_user() {
            PasswordChangeRequest request = new PasswordChangeRequest("AnyPass1!", "NewPass1!");

            webTestClient.put()
                    .uri("/api/v1/users/me/password")
                    .header("Authorization", "Bearer " + googleAccessToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(request)
                    .exchange()
                    .expectStatus().isBadRequest()
                    .expectBody()
                    .jsonPath("$.success").isEqualTo(false)
                    .jsonPath("$.code").isEqualTo("INVALID_PASSWORD");
        }

        @Test
        @DisplayName("Google 전용 계정은 비밀번호 없이 탈퇴 가능")
        void should_delete_google_account_without_password() {
            DeleteAccountRequest request = new DeleteAccountRequest(null);

            webTestClient.method(org.springframework.http.HttpMethod.DELETE)
                    .uri("/api/v1/users/me")
                    .header("Authorization", "Bearer " + googleAccessToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(request)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.success").isEqualTo(true);
        }
    }
}
