package org.mesik.user.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mesik.user.domain.entity.Favorite;
import org.mesik.user.domain.entity.User;
import org.mesik.user.domain.enums.AuthProvider;
import org.mesik.user.domain.enums.UserStatus;
import org.mesik.user.repository.FavoriteRepository;
import org.mesik.user.repository.RefreshTokenRepository;
import org.mesik.user.repository.UserRepository;
import org.mesik.user.service.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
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
@DisplayName("FavoriteController 통합 테스트")
class FavoriteControllerIntegrationTest {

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
        registry.add("spring.r2dbc.url", () ->
                "r2dbc:mariadb://" + mariaDB.getHost() + ":" + mariaDB.getFirstMappedPort() + "/matzip_user_test");
        registry.add("spring.r2dbc.username", mariaDB::getUsername);
        registry.add("spring.r2dbc.password", mariaDB::getPassword);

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
    private FavoriteRepository favoriteRepository;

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

        // 기존 데이터 정리 (외래키 순서대로)
        favoriteRepository.deleteAll().block();
        refreshTokenRepository.deleteAll().block();
        userRepository.deleteAll().block();

        // 테스트 사용자 생성
        testUser = userRepository.save(User.builder()
                .email("test@example.com")
                .password(passwordEncoder.encode("Password1!"))
                .nickname("테스트유저")
                .provider(AuthProvider.LOCAL)
                .status(UserStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build()).block();

        accessToken = jwtService.generateAccessToken(testUser);
    }

    @Nested
    @DisplayName("즐겨찾기 추가 테스트")
    class AddFavoriteTest {

        @Test
        @DisplayName("즐겨찾기를 추가한다")
        void should_add_favorite() {
            webTestClient.post()
                    .uri("/api/v1/users/me/favorites/restaurant-001")
                    .header("Authorization", "Bearer " + accessToken)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.success").isEqualTo(true)
                    .jsonPath("$.message").isEqualTo("즐겨찾기에 추가되었습니다");

            // DB 확인
            Boolean exists = favoriteRepository
                    .existsByUserIdAndRestaurantId(testUser.getId(), "restaurant-001")
                    .block();
            assertThat(exists).isTrue();
        }

        @Test
        @DisplayName("이미 즐겨찾기된 식당 추가 시에도 200 OK (멱등성)")
        void should_return_ok_when_already_favorite() {
            // given - 이미 즐겨찾기 추가
            favoriteRepository.save(Favorite.builder()
                    .userId(testUser.getId())
                    .restaurantId("restaurant-001")
                    .createdAt(LocalDateTime.now())
                    .build()).block();

            // when & then
            webTestClient.post()
                    .uri("/api/v1/users/me/favorites/restaurant-001")
                    .header("Authorization", "Bearer " + accessToken)
                    .exchange()
                    .expectStatus().isOk();
        }

        @Test
        @DisplayName("토큰 없이 요청 시 401 Unauthorized")
        void should_return_401_without_token() {
            webTestClient.post()
                    .uri("/api/v1/users/me/favorites/restaurant-001")
                    .exchange()
                    .expectStatus().isUnauthorized();
        }
    }

    @Nested
    @DisplayName("즐겨찾기 삭제 테스트")
    class RemoveFavoriteTest {

        @Test
        @DisplayName("즐겨찾기를 삭제한다")
        void should_remove_favorite() {
            // given
            favoriteRepository.save(Favorite.builder()
                    .userId(testUser.getId())
                    .restaurantId("restaurant-001")
                    .createdAt(LocalDateTime.now())
                    .build()).block();

            // when & then
            webTestClient.delete()
                    .uri("/api/v1/users/me/favorites/restaurant-001")
                    .header("Authorization", "Bearer " + accessToken)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.success").isEqualTo(true)
                    .jsonPath("$.message").isEqualTo("즐겨찾기에서 삭제되었습니다");

            // DB 확인
            Boolean exists = favoriteRepository
                    .existsByUserIdAndRestaurantId(testUser.getId(), "restaurant-001")
                    .block();
            assertThat(exists).isFalse();
        }

        @Test
        @DisplayName("존재하지 않는 즐겨찾기 삭제 시에도 200 OK (멱등성)")
        void should_return_ok_when_favorite_not_exists() {
            webTestClient.delete()
                    .uri("/api/v1/users/me/favorites/not-exists")
                    .header("Authorization", "Bearer " + accessToken)
                    .exchange()
                    .expectStatus().isOk();
        }
    }

    @Nested
    @DisplayName("즐겨찾기 목록 조회 테스트")
    class GetFavoritesTest {

        @BeforeEach
        void addFavorites() {
            for (int i = 1; i <= 5; i++) {
                favoriteRepository.save(Favorite.builder()
                        .userId(testUser.getId())
                        .restaurantId("restaurant-00" + i)
                        .createdAt(LocalDateTime.now().plusMinutes(i))
                        .build()).block();
            }
        }

        @Test
        @DisplayName("즐겨찾기 목록을 조회한다")
        void should_get_favorites() {
            webTestClient.get()
                    .uri("/api/v1/users/me/favorites")
                    .header("Authorization", "Bearer " + accessToken)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.success").isEqualTo(true)
                    .jsonPath("$.data.favorites").isArray()
                    .jsonPath("$.data.favorites.length()").isEqualTo(5)
                    .jsonPath("$.data.totalCount").isEqualTo(5)
                    .jsonPath("$.data.page").isEqualTo(0)
                    .jsonPath("$.data.size").isEqualTo(10);
        }

        @Test
        @DisplayName("페이지네이션으로 즐겨찾기 목록을 조회한다")
        void should_get_favorites_with_pagination() {
            webTestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v1/users/me/favorites")
                            .queryParam("page", 0)
                            .queryParam("size", 2)
                            .build())
                    .header("Authorization", "Bearer " + accessToken)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.data.favorites.length()").isEqualTo(2)
                    .jsonPath("$.data.totalCount").isEqualTo(5)
                    .jsonPath("$.data.totalPages").isEqualTo(3)
                    .jsonPath("$.data.hasNext").isEqualTo(true)
                    .jsonPath("$.data.hasPrevious").isEqualTo(false);
        }

        @Test
        @DisplayName("빈 즐겨찾기 목록을 조회한다")
        void should_get_empty_favorites() {
            favoriteRepository.deleteAll().block();

            webTestClient.get()
                    .uri("/api/v1/users/me/favorites")
                    .header("Authorization", "Bearer " + accessToken)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.data.favorites").isArray()
                    .jsonPath("$.data.favorites.length()").isEqualTo(0)
                    .jsonPath("$.data.totalCount").isEqualTo(0);
        }
    }

    @Nested
    @DisplayName("즐겨찾기 여부 확인 테스트")
    class CheckFavoriteTest {

        @Test
        @DisplayName("즐겨찾기한 식당이면 isFavorite=true 반환")
        void should_return_true_when_favorite() {
            // given
            favoriteRepository.save(Favorite.builder()
                    .userId(testUser.getId())
                    .restaurantId("restaurant-001")
                    .createdAt(LocalDateTime.now())
                    .build()).block();

            // when & then
            webTestClient.get()
                    .uri("/api/v1/users/me/favorites/restaurant-001")
                    .header("Authorization", "Bearer " + accessToken)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.success").isEqualTo(true)
                    .jsonPath("$.data.restaurantId").isEqualTo("restaurant-001")
                    .jsonPath("$.data.favorite").isEqualTo(true);
        }

        @Test
        @DisplayName("즐겨찾기하지 않은 식당이면 isFavorite=false 반환")
        void should_return_false_when_not_favorite() {
            webTestClient.get()
                    .uri("/api/v1/users/me/favorites/restaurant-999")
                    .header("Authorization", "Bearer " + accessToken)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.data.restaurantId").isEqualTo("restaurant-999")
                    .jsonPath("$.data.favorite").isEqualTo(false);
        }
    }

    @Nested
    @DisplayName("즐겨찾기 제한 테스트")
    class FavoriteLimitTest {

        @Test
        @DisplayName("즐겨찾기가 100개 이상이면 400 Bad Request")
        void should_return_400_when_favorite_limit_exceeded() {
            // given - 100개 즐겨찾기 생성
            for (int i = 1; i <= 100; i++) {
                favoriteRepository.save(Favorite.builder()
                        .userId(testUser.getId())
                        .restaurantId("restaurant-" + String.format("%03d", i))
                        .createdAt(LocalDateTime.now())
                        .build()).block();
            }

            // when & then - 101번째 추가 시도
            webTestClient.post()
                    .uri("/api/v1/users/me/favorites/restaurant-101")
                    .header("Authorization", "Bearer " + accessToken)
                    .exchange()
                    .expectStatus().isBadRequest()
                    .expectBody()
                    .jsonPath("$.success").isEqualTo(false)
                    .jsonPath("$.code").isEqualTo("FAVORITE_LIMIT_EXCEEDED");
        }
    }
}
