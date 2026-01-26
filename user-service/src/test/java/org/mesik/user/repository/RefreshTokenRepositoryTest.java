package org.mesik.user.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mesik.user.domain.entity.RefreshToken;
import org.mesik.user.domain.entity.User;
import org.mesik.user.domain.enums.AuthProvider;
import org.mesik.user.domain.enums.UserStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MariaDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import reactor.test.StepVerifier;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Testcontainers
@DisplayName("RefreshTokenRepository 테스트")
class RefreshTokenRepositoryTest {

    @Container
    static MariaDBContainer<?> mariaDB = new MariaDBContainer<>("mariadb:11.4")
            .withDatabaseName("matzip_user_test")
            .withUsername("test")
            .withPassword("test")
            .withInitScript("schema.sql");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) throws IOException {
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
    }

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private UserRepository userRepository;

    private Long testUserId;

    @BeforeEach
    void setUp() {
        refreshTokenRepository.deleteAll().block();
        userRepository.deleteAll().block();

        // 테스트용 사용자 생성
        User user = User.builder()
                .email("test@example.com")
                .password("password")
                .nickname("테스트유저")
                .provider(AuthProvider.LOCAL)
                .status(UserStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        User savedUser = userRepository.save(user).block();
        testUserId = savedUser.getId();
    }

    @Test
    @DisplayName("토큰으로 RefreshToken을 조회할 수 있다")
    void should_find_by_token() {
        // given
        RefreshToken token = createRefreshToken("refresh-token-123");
        refreshTokenRepository.save(token).block();

        // when & then
        StepVerifier.create(refreshTokenRepository.findByToken("refresh-token-123"))
                .assertNext(found -> {
                    assertThat(found.getToken()).isEqualTo("refresh-token-123");
                    assertThat(found.getUserId()).isEqualTo(testUserId);
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("사용자 ID로 RefreshToken 목록을 조회할 수 있다")
    void should_find_by_user_id() {
        // given
        RefreshToken token1 = createRefreshToken("token-1");
        RefreshToken token2 = createRefreshToken("token-2");
        refreshTokenRepository.save(token1).block();
        refreshTokenRepository.save(token2).block();

        // when & then
        StepVerifier.create(refreshTokenRepository.findByUserId(testUserId))
                .expectNextCount(2)
                .verifyComplete();
    }

    @Test
    @DisplayName("사용자 ID로 모든 RefreshToken을 삭제할 수 있다")
    void should_delete_by_user_id() {
        // given
        RefreshToken token1 = createRefreshToken("token-1");
        RefreshToken token2 = createRefreshToken("token-2");
        refreshTokenRepository.save(token1).block();
        refreshTokenRepository.save(token2).block();

        // when
        refreshTokenRepository.deleteByUserId(testUserId).block();

        // then
        StepVerifier.create(refreshTokenRepository.findByUserId(testUserId))
                .verifyComplete();
    }

    @Test
    @DisplayName("토큰으로 RefreshToken을 삭제할 수 있다")
    void should_delete_by_token() {
        // given
        RefreshToken token = createRefreshToken("delete-token");
        refreshTokenRepository.save(token).block();

        // when
        refreshTokenRepository.deleteByToken("delete-token").block();

        // then
        StepVerifier.create(refreshTokenRepository.findByToken("delete-token"))
                .verifyComplete();
    }

    private RefreshToken createRefreshToken(String tokenValue) {
        return RefreshToken.builder()
                .userId(testUserId)
                .token(tokenValue)
                .expiresAt(LocalDateTime.now().plusDays(7))
                .createdAt(LocalDateTime.now())
                .build();
    }
}
