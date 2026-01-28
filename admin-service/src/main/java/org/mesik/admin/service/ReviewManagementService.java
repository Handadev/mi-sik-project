package org.mesik.admin.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.admin.dto.response.ReviewDetailResponse;
import org.mesik.admin.dto.response.ReviewListResponse;
import org.mesik.admin.exception.BusinessException;
import org.mesik.admin.exception.ErrorCode;
import org.mesik.admin.grpc.ReviewServiceGrpcClient;
import org.mesik.review.grpc.ReviewSummary;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReviewManagementService {

    private final ReviewServiceGrpcClient reviewGrpcClient;

    public Mono<ReviewListResponse> getReviews(int page, int size, String statusFilter,
                                                String restaurantId, Long userId,
                                                Integer minRating, Integer maxRating) {
        return reviewGrpcClient.listReviews(page, size, statusFilter, restaurantId, userId, minRating, maxRating)
                .map(response -> new ReviewListResponse(
                        response.getReviewsList().stream()
                                .map(this::toReviewItem)
                                .toList(),
                        new ReviewListResponse.PageInfo(
                                response.getPageInfo().getPage(),
                                response.getPageInfo().getSize(),
                                response.getPageInfo().getTotalElements(),
                                response.getPageInfo().getTotalPages(),
                                response.getPageInfo().getHasNext(),
                                response.getPageInfo().getHasPrevious()
                        )
                ))
                .doOnSuccess(response -> log.debug("리뷰 목록 조회 성공: {} 건", response.reviews().size()));
    }

    public Mono<ReviewDetailResponse> getReviewById(long reviewId) {
        return reviewGrpcClient.getReviewById(reviewId)
                .map(this::toReviewDetailResponse)
                .doOnSuccess(response -> log.debug("리뷰 상세 조회 성공: reviewId={}", reviewId));
    }

    public Mono<ReviewDetailResponse> updateReviewStatus(long reviewId, String status, String reason, long adminId) {
        return reviewGrpcClient.updateReviewStatus(reviewId, status, reason, adminId)
                .flatMap(response -> {
                    if (!response.getSuccess()) {
                        return Mono.error(new BusinessException(ErrorCode.REVIEW_NOT_FOUND, response.getMessage()));
                    }
                    // 상태 변경 후 상세 정보 다시 조회
                    return getReviewById(reviewId);
                })
                .doOnSuccess(response -> log.info("리뷰 상태 변경 성공: reviewId={}, status={}, adminId={}",
                        reviewId, status, adminId));
    }

    private ReviewListResponse.ReviewItem toReviewItem(ReviewSummary review) {
        return new ReviewListResponse.ReviewItem(
                review.getId(),
                review.getUserId(),
                review.getRestaurantId(),
                review.getRating(),
                review.getContentPreview(),
                review.getLikeCount(),
                review.getStatus(),
                review.hasCreatedAt() ? Instant.ofEpochSecond(
                        review.getCreatedAt().getSeconds(),
                        review.getCreatedAt().getNanos()
                ) : null
        );
    }

    private ReviewDetailResponse toReviewDetailResponse(org.mesik.review.grpc.ReviewDetailResponse review) {
        return new ReviewDetailResponse(
                review.getId(),
                review.getUserId(),
                review.getUserNickname(),
                review.getRestaurantId(),
                review.getRestaurantName(),
                review.getRating(),
                review.getContent(),
                review.getImageUrlsList(),
                review.getLikeCount(),
                review.getStatus(),
                review.hasCreatedAt() ? Instant.ofEpochSecond(
                        review.getCreatedAt().getSeconds(),
                        review.getCreatedAt().getNanos()
                ) : null,
                review.hasUpdatedAt() ? Instant.ofEpochSecond(
                        review.getUpdatedAt().getSeconds(),
                        review.getUpdatedAt().getNanos()
                ) : null
        );
    }
}
