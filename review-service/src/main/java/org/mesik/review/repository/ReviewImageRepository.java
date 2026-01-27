package org.mesik.review.repository;

import org.mesik.review.domain.ReviewImage;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ReviewImageRepository extends R2dbcRepository<ReviewImage, Long> {

    Flux<ReviewImage> findByReviewIdOrderByImageOrderAsc(Long reviewId);

    Mono<Void> deleteByReviewId(Long reviewId);

    Mono<Long> countByReviewId(Long reviewId);

    Mono<Integer> findMaxImageOrderByReviewId(Long reviewId);
}
