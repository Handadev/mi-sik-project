package org.mesik.review.service;

import lombok.extern.slf4j.Slf4j;
import org.mesik.review.cache.ReviewCacheKeys;
import org.mesik.review.cache.ReviewListCache;
import org.mesik.review.domain.Review;
import org.mesik.review.domain.ReviewImage;
import org.mesik.review.domain.enums.ReviewStatus;
import org.mesik.review.dto.response.PageInfo;
import org.mesik.review.dto.response.ReviewDTO;
import org.mesik.review.dto.response.ReviewListResponse;
import org.mesik.review.repository.ReviewImageRepository;
import org.mesik.review.repository.ReviewRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ReviewCacheServiceImpl implements ReviewCacheService {

    private final ReviewRepository reviewRepository;
    private final ReviewImageRepository reviewImageRepository;
    private final ReactiveRedisTemplate<String, ReviewListCache> redisTemplate;
    private final Duration cacheTtl;

    public ReviewCacheServiceImpl(
            ReviewRepository reviewRepository,
            ReviewImageRepository reviewImageRepository,
            ReactiveRedisTemplate<String, ReviewListCache> redisTemplate,
            @Value("${review.cache.list-ttl:PT5M}") Duration cacheTtl) {
        this.reviewRepository = reviewRepository;
        this.reviewImageRepository = reviewImageRepository;
        this.redisTemplate = redisTemplate;
        this.cacheTtl = cacheTtl;
    }

    @Override
    public Mono<ReviewListResponse> getCachedReviews(String restaurantId, int page, int size) {
        String cacheKey = ReviewCacheKeys.restaurantReviews(restaurantId, page);

        return redisTemplate.opsForValue().get(cacheKey)
                .map(cache -> {
                    log.debug("캐시 히트: restaurantId={}, page={}", restaurantId, page);
                    return ReviewListResponse.of(cache.reviews(), cache.pageInfo());
                })
                .switchIfEmpty(Mono.defer(() -> {
                    log.debug("캐시 미스: restaurantId={}, page={}", restaurantId, page);
                    return fetchAndCacheReviews(restaurantId, page, size, cacheKey);
                }));
    }

    private Mono<ReviewListResponse> fetchAndCacheReviews(
            String restaurantId, int page, int size, String cacheKey) {
        // 첫 페이지인 경우와 커서 기반 페이지네이션을 구분
        Flux<Review> reviewsFlux = (page == 0)
                ? reviewRepository.findByRestaurantIdAndStatusFirstPage(restaurantId, ReviewStatus.ACTIVE, size)
                : reviewRepository.findByRestaurantIdAndStatusFirstPage(restaurantId, ReviewStatus.ACTIVE, size);

        return reviewsFlux
                .collectList()
                .flatMap(reviews -> {
                    if (reviews.isEmpty()) {
                        return reviewRepository.countByRestaurantIdAndStatus(restaurantId, ReviewStatus.ACTIVE)
                                .map(total -> {
                                    ReviewListCache cache = ReviewListCache.empty(restaurantId, page, size);
                                    return new CacheAndResponse(cache, ReviewListResponse.of(List.of(), PageInfo.of(page, size, total)));
                                });
                    }

                    List<Long> reviewIds = reviews.stream()
                            .map(Review::getId)
                            .toList();

                    // N+1 해결: 모든 이미지를 한 번에 조회
                    return reviewImageRepository.findByReviewIdInOrderByImageOrder(reviewIds)
                            .collectList()
                            .flatMap(images -> {
                                Map<Long, List<String>> imageMap = images.stream()
                                        .collect(Collectors.groupingBy(
                                                ReviewImage::getReviewId,
                                                Collectors.mapping(ReviewImage::getImageUrl, Collectors.toList())
                                        ));

                                List<ReviewDTO> reviewDTOs = reviews.stream()
                                        .map(review -> ReviewDTO.from(
                                                review,
                                                imageMap.getOrDefault(review.getId(), List.of())
                                        ))
                                        .toList();

                                return reviewRepository.countByRestaurantIdAndStatus(restaurantId, ReviewStatus.ACTIVE)
                                        .map(total -> {
                                            PageInfo pageInfo = PageInfo.of(page, size, total);
                                            ReviewListCache cache = ReviewListCache.of(restaurantId, page, reviewDTOs, pageInfo);
                                            return new CacheAndResponse(cache, ReviewListResponse.of(reviewDTOs, pageInfo));
                                        });
                            });
                })
                .flatMap(cacheAndResponse ->
                        redisTemplate.opsForValue()
                                .set(cacheKey, cacheAndResponse.cache(), cacheTtl)
                                .doOnSuccess(success -> log.debug("캐시 저장: key={}", cacheKey))
                                .thenReturn(cacheAndResponse.response())
                );
    }

    private record CacheAndResponse(ReviewListCache cache, ReviewListResponse response) {}

    @Override
    public Mono<Void> evictReviewCache(String restaurantId) {
        String pattern = ReviewCacheKeys.restaurantReviewsPattern(restaurantId);
        log.info("리뷰 캐시 무효화: restaurantId={}, pattern={}", restaurantId, pattern);

        return redisTemplate.keys(pattern)
                .flatMap(key -> {
                    log.debug("캐시 삭제: key={}", key);
                    return redisTemplate.delete(key);
                })
                .then();
    }
}
