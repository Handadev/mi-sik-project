package org.mesik.review.repository;

import org.mesik.review.domain.Review;
import org.mesik.review.domain.enums.ReviewStatus;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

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
}
