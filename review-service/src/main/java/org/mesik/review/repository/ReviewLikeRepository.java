package org.mesik.review.repository;

import org.mesik.review.domain.ReviewLike;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import reactor.core.publisher.Mono;

public interface ReviewLikeRepository extends R2dbcRepository<ReviewLike, Long> {

    Mono<ReviewLike> findByUserIdAndReviewId(Long userId, Long reviewId);

    Mono<Boolean> existsByUserIdAndReviewId(Long userId, Long reviewId);

    Mono<Void> deleteByUserIdAndReviewId(Long userId, Long reviewId);

    Mono<Long> countByReviewId(Long reviewId);
}
