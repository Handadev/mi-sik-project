package org.mesik.review.service;

import reactor.core.publisher.Mono;

import java.util.Map;

public interface RatingAggregationService {

    Mono<Double> calculateAverageRating(String restaurantId);

    Mono<Long> getReviewCount(String restaurantId);

    Mono<Map<Integer, Long>> getRatingDistribution(String restaurantId);

    Mono<Void> evictCache(String restaurantId);
}
