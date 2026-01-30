package org.mesik.review.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mesik.review.domain.Review;
import org.mesik.review.domain.enums.ReviewStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.mesik.review.config.TestGrpcConfig;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.r2dbc.core.DatabaseClient;
import org.testcontainers.containers.MariaDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import reactor.test.StepVerifier;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@SpringBootTest
@Testcontainers
@Import(TestGrpcConfig.class)
@DisplayName("ReviewRepository 테스트")
class ReviewRepositoryTest {

    @Container
    @ServiceConnection
    static MariaDBContainer<?> mariaDBContainer = new MariaDBContainer<>("mariadb:11.2");

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private DatabaseClient databaseClient;

    @BeforeEach
    void setUp() {
        databaseClient.sql("""
                CREATE TABLE IF NOT EXISTS reviews (
                    id BIGINT PRIMARY KEY AUTO_INCREMENT,
                    user_id BIGINT NOT NULL,
                    restaurant_id VARCHAR(50) NOT NULL,
                    rating TINYINT NOT NULL,
                    content TEXT,
                    visit_date DATE,
                    like_count INT DEFAULT 0,
                    status VARCHAR(20) DEFAULT 'ACTIVE',
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
                """).fetch().rowsUpdated().block();

        databaseClient.sql("DELETE FROM reviews").fetch().rowsUpdated().block();
    }

    @Test
    @DisplayName("리뷰를 저장하고 ID로 조회할 수 있다")
    void shouldSaveAndFindById() {
        // given
        Review review = createTestReview(1L, "restaurant-1", 5, "맛있어요!");

        // when & then
        StepVerifier.create(
                        reviewRepository.save(review)
                                .flatMap(saved -> reviewRepository.findById(saved.getId()))
                )
                .expectNextMatches(found ->
                        found.getUserId().equals(1L) &&
                                found.getRestaurantId().equals("restaurant-1") &&
                                found.getRating().equals(5)
                )
                .verifyComplete();
    }

    @Test
    @DisplayName("사용자 ID와 상태로 리뷰를 조회할 수 있다")
    void shouldFindByUserIdAndStatus() {
        // given
        Review review1 = createTestReview(1L, "restaurant-1", 5, "맛있어요!");
        Review review2 = createTestReview(1L, "restaurant-2", 4, "괜찮아요");
        Review review3 = createTestReview(2L, "restaurant-3", 3, "보통이에요");

        // when & then
        StepVerifier.create(
                        reviewRepository.saveAll(List.of(review1, review2, review3))
                                .thenMany(reviewRepository.findByUserIdAndStatus(1L, ReviewStatus.ACTIVE))
                )
                .expectNextCount(2)
                .verifyComplete();
    }

    @Test
    @DisplayName("레스토랑 ID와 상태로 리뷰를 조회할 수 있다")
    void shouldFindByRestaurantIdAndStatus() {
        // given
        Review review1 = createTestReview(1L, "restaurant-1", 5, "맛있어요!");
        Review review2 = createTestReview(2L, "restaurant-1", 4, "괜찮아요");
        Review review3 = createTestReview(3L, "restaurant-2", 3, "보통이에요");

        // when & then
        StepVerifier.create(
                        reviewRepository.saveAll(List.of(review1, review2, review3))
                                .thenMany(reviewRepository.findByRestaurantIdAndStatus("restaurant-1", ReviewStatus.ACTIVE))
                )
                .expectNextCount(2)
                .verifyComplete();
    }

    @Test
    @DisplayName("레스토랑의 평균 평점을 계산할 수 있다")
    void shouldCalculateAverageRating() {
        // given
        Review review1 = createTestReview(1L, "restaurant-1", 5, "맛있어요!");
        Review review2 = createTestReview(2L, "restaurant-1", 4, "괜찮아요");
        Review review3 = createTestReview(3L, "restaurant-1", 3, "보통이에요");

        // when & then
        StepVerifier.create(
                        reviewRepository.saveAll(List.of(review1, review2, review3))
                                .then(reviewRepository.calculateAverageRatingByRestaurantId("restaurant-1", ReviewStatus.ACTIVE))
                )
                .expectNextMatches(avg -> avg == 4.0)
                .verifyComplete();
    }

    @Test
    @DisplayName("레스토랑의 리뷰 개수를 조회할 수 있다")
    void shouldCountByRestaurantId() {
        // given
        Review review1 = createTestReview(1L, "restaurant-1", 5, "맛있어요!");
        Review review2 = createTestReview(2L, "restaurant-1", 4, "괜찮아요");

        // when & then
        StepVerifier.create(
                        reviewRepository.saveAll(List.of(review1, review2))
                                .then(reviewRepository.countByRestaurantIdAndStatus("restaurant-1", ReviewStatus.ACTIVE))
                )
                .expectNext(2L)
                .verifyComplete();
    }

    @Test
    @DisplayName("사용자가 해당 레스토랑에 리뷰를 작성했는지 확인할 수 있다")
    void shouldCheckExistsByUserIdAndRestaurantId() {
        // given
        Review review = createTestReview(1L, "restaurant-1", 5, "맛있어요!");

        // when & then
        StepVerifier.create(
                        reviewRepository.save(review)
                                .then(reviewRepository.existsByUserIdAndRestaurantIdAndStatus(1L, "restaurant-1", ReviewStatus.ACTIVE))
                )
                .expectNext(true)
                .verifyComplete();
    }

    @Test
    @DisplayName("커서 기반 페이지네이션으로 리뷰를 조회할 수 있다")
    void shouldFindWithCursorPagination() {
        // given - 리뷰 5개 저장
        List<Review> reviews = List.of(
                createTestReview(1L, "restaurant-1", 5, "리뷰1"),
                createTestReview(2L, "restaurant-1", 4, "리뷰2"),
                createTestReview(3L, "restaurant-1", 3, "리뷰3"),
                createTestReview(4L, "restaurant-1", 4, "리뷰4"),
                createTestReview(5L, "restaurant-1", 5, "리뷰5")
        );

        // when & then - 첫 페이지 3개 조회
        StepVerifier.create(
                        reviewRepository.saveAll(reviews)
                                .then(reviewRepository.findByRestaurantIdAndStatusFirstPage("restaurant-1", ReviewStatus.ACTIVE, 3)
                                        .collectList())
                )
                .expectNextMatches(list -> list.size() == 3)
                .verifyComplete();
    }

    private Review createTestReview(Long userId, String restaurantId, int rating, String content) {
        return Review.builder()
                .userId(userId)
                .restaurantId(restaurantId)
                .rating(rating)
                .content(content)
                .visitDate(LocalDate.now())
                .likeCount(0)
                .status(ReviewStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .build();
    }
}
