package org.mesik.review.service;

import lombok.extern.slf4j.Slf4j;
import org.mesik.review.cache.RestaurantRatingCache;
import org.mesik.review.cache.ReviewCacheKeys;
import org.mesik.review.domain.enums.ReviewStatus;
import org.mesik.review.repository.ReviewRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.Map;

@Slf4j
@Service
public class RatingAggregationServiceImpl implements RatingAggregationService {

    private final ReviewRepository reviewRepository;
    private final ReactiveRedisTemplate<String, RestaurantRatingCache> redisTemplate;
    private final Duration cacheTtl;

    public RatingAggregationServiceImpl(
            ReviewRepository reviewRepository,
            ReactiveRedisTemplate<String, RestaurantRatingCache> redisTemplate,
            @Value("${review.cache.rating-ttl:PT10M}") Duration cacheTtl) {
        this.reviewRepository = reviewRepository;
        this.redisTemplate = redisTemplate;
        this.cacheTtl = cacheTtl;
    }

    @Override
    public Mono<Double> calculateAverageRating(String restaurantId) {
        return getCachedOrFetch(restaurantId)
                .map(RestaurantRatingCache::averageRating);
    }

    @Override
    public Mono<Long> getReviewCount(String restaurantId) {
        return getCachedOrFetch(restaurantId)
                .map(RestaurantRatingCache::reviewCount);
    }

    @Override
    public Mono<Map<Integer, Long>> getRatingDistribution(String restaurantId) {
        return getCachedOrFetch(restaurantId)
                .map(RestaurantRatingCache::ratingDistribution);
    }

    @Override
    public Mono<Void> evictCache(String restaurantId) {
        String cacheKey = ReviewCacheKeys.restaurantRating(restaurantId);
        return redisTemplate.delete(cacheKey)
                .doOnSuccess(deleted -> log.debug("캐시 삭제: restaurantId={}, deleted={}", restaurantId, deleted))
                .then();
    }

    private Mono<RestaurantRatingCache> getCachedOrFetch(String restaurantId) {
        String cacheKey = ReviewCacheKeys.restaurantRating(restaurantId);

        return redisTemplate.opsForValue().get(cacheKey)
                .doOnNext(cached -> log.debug("캐시 히트: restaurantId={}", restaurantId))
                .switchIfEmpty(Mono.defer(() -> fetchAndCache(restaurantId, cacheKey)));
    }

    private Mono<RestaurantRatingCache> fetchAndCache(String restaurantId, String cacheKey) {
        log.debug("캐시 미스 - DB 조회: restaurantId={}", restaurantId);

        Mono<Double> avgRatingMono = reviewRepository
                .calculateAverageRatingByRestaurantId(restaurantId, ReviewStatus.ACTIVE)
                .defaultIfEmpty(0.0);

        Mono<Long> countMono = reviewRepository
                .countByRestaurantIdAndStatus(restaurantId, ReviewStatus.ACTIVE)
                .defaultIfEmpty(0L);

        Mono<Map<Integer, Long>> distributionMono = reviewRepository
                .getRatingDistribution(restaurantId, ReviewStatus.ACTIVE)
                .defaultIfEmpty(Map.of());

        return Mono.zip(avgRatingMono, countMono, distributionMono)
                .map(tuple -> RestaurantRatingCache.of(
                        restaurantId,
                        tuple.getT1(),
                        tuple.getT2(),
                        tuple.getT3()))
                .flatMap(cache -> redisTemplate.opsForValue()
                        .set(cacheKey, cache, cacheTtl)
                        .doOnSuccess(result -> log.debug("캐시 저장: restaurantId={}", restaurantId))
                        .thenReturn(cache));
    }
}
