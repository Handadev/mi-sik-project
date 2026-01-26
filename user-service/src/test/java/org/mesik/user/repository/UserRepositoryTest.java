package org.mesik.user.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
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
@DisplayName("UserRepository 테스트")
class UserRepositoryTest {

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
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll().block();
    }

    @Test
    @DisplayName("이메일로 사용자를 조회할 수 있다")
    void should_find_user_by_email() {
        // given
        User user = createUser("test@example.com", AuthProvider.LOCAL);
        userRepository.save(user).block();

        // when & then
        StepVerifier.create(userRepository.findByEmail("test@example.com"))
                .assertNext(found -> {
                    assertThat(found.getEmail()).isEqualTo("test@example.com");
                    assertThat(found.getNickname()).isEqualTo("테스트유저");
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("존재하지 않는 이메일로 조회하면 빈 결과를 반환한다")
    void should_return_empty_when_email_not_found() {
        StepVerifier.create(userRepository.findByEmail("notexist@example.com"))
                .verifyComplete();
    }

    @Test
    @DisplayName("Provider와 ProviderId로 사용자를 조회할 수 있다")
    void should_find_user_by_provider_and_provider_id() {
        // given
        User user = User.builder()
                .email("google@example.com")
                .nickname("구글유저")
                .provider(AuthProvider.GOOGLE)
                .providerId("google-123456")
                .status(UserStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        userRepository.save(user).block();

        // when & then
        StepVerifier.create(userRepository.findByProviderAndProviderId(AuthProvider.GOOGLE, "google-123456"))
                .assertNext(found -> {
                    assertThat(found.getProvider()).isEqualTo(AuthProvider.GOOGLE);
                    assertThat(found.getProviderId()).isEqualTo("google-123456");
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("이메일 존재 여부를 확인할 수 있다")
    void should_check_if_email_exists() {
        // given
        User user = createUser("exists@example.com", AuthProvider.LOCAL);
        userRepository.save(user).block();

        // when & then
        StepVerifier.create(userRepository.existsByEmail("exists@example.com"))
                .expectNext(true)
                .verifyComplete();

        StepVerifier.create(userRepository.existsByEmail("notexists@example.com"))
                .expectNext(false)
                .verifyComplete();
    }

    private User createUser(String email, AuthProvider provider) {
        return User.builder()
                .email(email)
                .password("encodedPassword")
                .nickname("테스트유저")
                .provider(provider)
                .status(UserStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }
}
