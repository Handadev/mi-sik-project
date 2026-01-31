package org.mesik.review.repository;

import org.mesik.review.domain.ReviewImage;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public interface ReviewImageRepository extends R2dbcRepository<ReviewImage, Long> {

    Flux<ReviewImage> findByReviewIdOrderByImageOrderAsc(Long reviewId);

    Mono<Void> deleteByReviewId(Long reviewId);

    Mono<Long> countByReviewId(Long reviewId);

    Mono<Integer> findMaxImageOrderByReviewId(Long reviewId);

    @Query("SELECT * FROM review_images WHERE review_id IN (:reviewIds) ORDER BY review_id, image_order")
    Flux<ReviewImage> findByReviewIdInOrderByImageOrder(List<Long> reviewIds);
}
