package org.mesik.review.service;

import org.mesik.review.dto.response.ReviewListResponse;
import reactor.core.publisher.Mono;

public interface ReviewCacheService {

    Mono<ReviewListResponse> getCachedReviews(String restaurantId, int page, int size);

    Mono<Void> evictReviewCache(String restaurantId);
}
