package org.mesik.review.service;

import org.mesik.review.dto.response.LikeResponse;
import reactor.core.publisher.Mono;

public interface ReviewLikeService {

    Mono<LikeResponse> addLike(Long reviewId, Long userId);

    Mono<LikeResponse> removeLike(Long reviewId, Long userId);

    Mono<LikeResponse> isLiked(Long reviewId, Long userId);
}
