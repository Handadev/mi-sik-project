package org.mesik.user.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mesik.user.domain.entity.Favorite;
import org.mesik.user.domain.entity.User;
import org.mesik.user.domain.enums.AuthProvider;
import org.mesik.user.domain.enums.UserStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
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
@DisplayName("FavoriteRepository 테스트")
class FavoriteRepositoryTest {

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
    private FavoriteRepository favoriteRepository;

    @Autowired
    private UserRepository userRepository;

    private Long testUserId;

    @BeforeEach
    void setUp() {
        // 먼저 favorites 삭제 후 users 삭제 (외래키 제약)
        favoriteRepository.deleteAll().block();
        userRepository.deleteAll().block();

        // 테스트용 사용자 생성
        User user = User.builder()
                .email("test@example.com")
                .password("encodedPassword")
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
    @DisplayName("즐겨찾기를 저장할 수 있다")
    void should_save_favorite() {
        // given
        Favorite favorite = createFavorite(testUserId, "restaurant-001");

        // when & then
        StepVerifier.create(favoriteRepository.save(favorite))
                .assertNext(saved -> {
                    assertThat(saved.getId()).isNotNull();
                    assertThat(saved.getUserId()).isEqualTo(testUserId);
                    assertThat(saved.getRestaurantId()).isEqualTo("restaurant-001");
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("사용자ID로 즐겨찾기 목록을 생성일 내림차순으로 조회할 수 있다")
    void should_find_favorites_by_user_id_ordered_by_created_at_desc() {
        // given - 명시적으로 다른 시간 설정
        LocalDateTime now = LocalDateTime.now();
        Favorite favorite1 = Favorite.builder()
                .userId(testUserId)
                .restaurantId("restaurant-001")
                .createdAt(now.minusHours(2))
                .build();
        Favorite favorite2 = Favorite.builder()
                .userId(testUserId)
                .restaurantId("restaurant-002")
                .createdAt(now.minusHours(1))
                .build();
        Favorite favorite3 = Favorite.builder()
                .userId(testUserId)
                .restaurantId("restaurant-003")
                .createdAt(now)
                .build();

        favoriteRepository.save(favorite1).block();
        favoriteRepository.save(favorite2).block();
        favoriteRepository.save(favorite3).block();

        // when & then
        StepVerifier.create(favoriteRepository.findByUserIdOrderByCreatedAtDesc(testUserId, PageRequest.of(0, 10)))
                .assertNext(f -> assertThat(f.getRestaurantId()).isEqualTo("restaurant-003"))
                .assertNext(f -> assertThat(f.getRestaurantId()).isEqualTo("restaurant-002"))
                .assertNext(f -> assertThat(f.getRestaurantId()).isEqualTo("restaurant-001"))
                .verifyComplete();
    }

    @Test
    @DisplayName("페이지네이션이 적용된 즐겨찾기 목록을 조회할 수 있다")
    void should_find_favorites_with_pagination() {
        // given - 5개 즐겨찾기 생성
        for (int i = 1; i <= 5; i++) {
            favoriteRepository.save(createFavorite(testUserId, "restaurant-00" + i)).block();
        }

        // when & then - 페이지 크기 2로 조회
        StepVerifier.create(favoriteRepository.findByUserIdOrderByCreatedAtDesc(testUserId, PageRequest.of(0, 2)))
                .expectNextCount(2)
                .verifyComplete();

        StepVerifier.create(favoriteRepository.findByUserIdOrderByCreatedAtDesc(testUserId, PageRequest.of(1, 2)))
                .expectNextCount(2)
                .verifyComplete();

        StepVerifier.create(favoriteRepository.findByUserIdOrderByCreatedAtDesc(testUserId, PageRequest.of(2, 2)))
                .expectNextCount(1)
                .verifyComplete();
    }

    @Test
    @DisplayName("사용자ID와 식당ID로 즐겨찾기 존재 여부를 확인할 수 있다")
    void should_check_if_favorite_exists_by_user_id_and_restaurant_id() {
        // given
        favoriteRepository.save(createFavorite(testUserId, "restaurant-001")).block();

        // when & then
        StepVerifier.create(favoriteRepository.existsByUserIdAndRestaurantId(testUserId, "restaurant-001"))
                .expectNext(true)
                .verifyComplete();

        StepVerifier.create(favoriteRepository.existsByUserIdAndRestaurantId(testUserId, "restaurant-999"))
                .expectNext(false)
                .verifyComplete();
    }

    @Test
    @DisplayName("사용자ID와 식당ID로 즐겨찾기를 삭제할 수 있다")
    void should_delete_favorite_by_user_id_and_restaurant_id() {
        // given
        favoriteRepository.save(createFavorite(testUserId, "restaurant-001")).block();

        // when
        favoriteRepository.deleteByUserIdAndRestaurantId(testUserId, "restaurant-001").block();

        // then
        StepVerifier.create(favoriteRepository.existsByUserIdAndRestaurantId(testUserId, "restaurant-001"))
                .expectNext(false)
                .verifyComplete();
    }

    @Test
    @DisplayName("사용자ID로 즐겨찾기 개수를 조회할 수 있다")
    void should_count_favorites_by_user_id() {
        // given
        favoriteRepository.save(createFavorite(testUserId, "restaurant-001")).block();
        favoriteRepository.save(createFavorite(testUserId, "restaurant-002")).block();
        favoriteRepository.save(createFavorite(testUserId, "restaurant-003")).block();

        // when & then
        StepVerifier.create(favoriteRepository.countByUserId(testUserId))
                .expectNext(3L)
                .verifyComplete();
    }

    @Test
    @DisplayName("같은 사용자가 같은 식당을 중복 저장하면 예외가 발생한다")
    void should_throw_exception_when_duplicate_favorite() {
        // given
        favoriteRepository.save(createFavorite(testUserId, "restaurant-001")).block();

        // when & then
        Favorite duplicate = createFavorite(testUserId, "restaurant-001");
        StepVerifier.create(favoriteRepository.save(duplicate))
                .expectError(DataIntegrityViolationException.class)
                .verify();
    }

    @Test
    @DisplayName("다른 사용자는 같은 식당을 즐겨찾기할 수 있다")
    void should_allow_different_users_to_favorite_same_restaurant() {
        // given - 다른 사용자 생성
        User anotherUser = User.builder()
                .email("another@example.com")
                .password("encodedPassword")
                .nickname("다른유저")
                .provider(AuthProvider.LOCAL)
                .status(UserStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        Long anotherUserId = userRepository.save(anotherUser).block().getId();

        // when
        favoriteRepository.save(createFavorite(testUserId, "restaurant-001")).block();
        favoriteRepository.save(createFavorite(anotherUserId, "restaurant-001")).block();

        // then
        StepVerifier.create(favoriteRepository.existsByUserIdAndRestaurantId(testUserId, "restaurant-001"))
                .expectNext(true)
                .verifyComplete();

        StepVerifier.create(favoriteRepository.existsByUserIdAndRestaurantId(anotherUserId, "restaurant-001"))
                .expectNext(true)
                .verifyComplete();
    }

    private Favorite createFavorite(Long userId, String restaurantId) {
        return Favorite.builder()
                .userId(userId)
                .restaurantId(restaurantId)
                .createdAt(LocalDateTime.now())
                .build();
    }
}
