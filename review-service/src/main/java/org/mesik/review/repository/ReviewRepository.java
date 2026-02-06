package org.mesik.review.repository;

import org.mesik.review.domain.Review;
import org.mesik.review.domain.enums.ReviewStatus;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.Map;

public interface ReviewRepository extends R2dbcRepository<Review, Long> {

    Flux<Review> findByUserIdAndStatus(Long userId, ReviewStatus status);

    Flux<Review> findByRestaurantIdAndStatus(String restaurantId, ReviewStatus status);

    @Query("SELECT * FROM reviews WHERE restaurant_id = :restaurantId AND status = :status AND id < :cursorId ORDER BY id DESC LIMIT :size")
    Flux<Review> findByRestaurantIdAndStatusWithCursor(String restaurantId, ReviewStatus status, Long cursorId, int size);

    @Query("SELECT * FROM reviews WHERE restaurant_id = :restaurantId AND status = :status ORDER BY id DESC LIMIT :size")
    Flux<Review> findByRestaurantIdAndStatusFirstPage(String restaurantId, ReviewStatus status, int size);

    Mono<Boolean> existsByUserIdAndRestaurantIdAndStatus(Long userId, String restaurantId, ReviewStatus status);

    @Query("SELECT COUNT(*) FROM reviews WHERE restaurant_id = :restaurantId AND status = :status")
    Mono<Long> countByRestaurantIdAndStatus(String restaurantId, ReviewStatus status);

    @Query("SELECT AVG(rating) FROM reviews WHERE restaurant_id = :restaurantId AND status = :status")
    Mono<Double> calculateAverageRatingByRestaurantId(String restaurantId, ReviewStatus status);

    @Query("SELECT rating, COUNT(*) as count FROM reviews WHERE restaurant_id = :restaurantId AND status = :status GROUP BY rating")
    Flux<RatingCount> getRatingDistributionRaw(String restaurantId, ReviewStatus status);

    default Mono<Map<Integer, Long>> getRatingDistribution(String restaurantId, ReviewStatus status) {
        return getRatingDistributionRaw(restaurantId, status)
                .collectMap(RatingCount::rating, RatingCount::count);
    }

    record RatingCount(Integer rating, Long count) {}

    // gRPC 서버용 메서드
    Mono<Long> countByUserId(Long userId);

    Mono<Long> countByRestaurantId(String restaurantId);

    @Query("SELECT * FROM reviews WHERE status = :status ORDER BY created_at DESC LIMIT :limit")
    Flux<Review> findTopByStatusOrderByCreatedAtDesc(ReviewStatus status, int limit);

    Flux<Review> findByStatus(ReviewStatus status);

    Mono<Long> countByStatus(ReviewStatus status);

    // [Stats] 전체 평균 평점
    @Query("SELECT AVG(rating) FROM reviews WHERE status = :status")
    Mono<Double> calculateOverallAverageRating(ReviewStatus status);

    // [Stats] 전체 별점 분포
    @Query("SELECT rating, COUNT(*) as count FROM reviews WHERE status = :status GROUP BY rating")
    Flux<RatingCount> getOverallRatingDistribution(ReviewStatus status);

    // [Stats] 기간별 리뷰 수
    @Query("SELECT DATE_FORMAT(created_at, :format) as date_label, COUNT(*) as cnt FROM reviews WHERE status = 'ACTIVE' AND created_at BETWEEN :startDate AND :endDate GROUP BY date_label ORDER BY date_label")
    Flux<DateLabelCount> countByDateRange(LocalDateTime startDate, LocalDateTime endDate, String format);

    record DateLabelCount(String dateLabel, Long cnt) {}
}
