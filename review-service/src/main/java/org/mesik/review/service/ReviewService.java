package org.mesik.review.service;

import org.mesik.review.dto.request.ReviewCreateRequest;
import org.mesik.review.dto.request.ReviewUpdateRequest;
import org.mesik.review.dto.response.ReviewDTO;
import org.mesik.review.dto.response.ReviewDetailDTO;
import org.mesik.review.dto.response.ReviewListResponse;
import reactor.core.publisher.Mono;

public interface ReviewService {

    Mono<ReviewDTO> createReview(Long userId, ReviewCreateRequest request);

    Mono<ReviewDetailDTO> getReview(Long reviewId);

    Mono<ReviewListResponse> getReviewsByRestaurant(String restaurantId, Long cursorId, int size);

    Mono<ReviewListResponse> getReviewsByUser(Long userId, int page, int size);

    Mono<ReviewDTO> updateReview(Long reviewId, Long userId, ReviewUpdateRequest request);

    Mono<Void> deleteReview(Long reviewId, Long userId);

    Mono<Double> calculateAverageRating(String restaurantId);

    Mono<Long> getReviewCount(String restaurantId);
}
