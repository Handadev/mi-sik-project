package org.mesik.review.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.mesik.review.dto.request.ReportCreateRequest;
import org.mesik.review.dto.request.ReviewCreateRequest;
import org.mesik.review.dto.request.ReviewUpdateRequest;
import org.mesik.review.dto.response.ApiResponse;
import org.mesik.review.dto.response.LikeResponse;
import org.mesik.review.dto.response.ReportResponse;
import org.mesik.review.dto.response.ReviewDTO;
import org.mesik.review.dto.response.ReviewDetailDTO;
import org.mesik.review.dto.response.ReviewListResponse;
import org.mesik.review.service.ReportService;
import org.mesik.review.service.ReviewLikeService;
import org.mesik.review.service.ReviewService;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;
    private final ReviewLikeService reviewLikeService;
    private final ReportService reportService;

    @GetMapping("/{reviewId}")
    public Mono<ApiResponse<ReviewDetailDTO>> getReview(@PathVariable Long reviewId) {
        return reviewService.getReview(reviewId)
                .map(ApiResponse::success);
    }

    @PostMapping
    public Mono<ApiResponse<ReviewDTO>> createReview(
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody ReviewCreateRequest request
    ) {
        return reviewService.createReview(userId, request)
                .map(ApiResponse::success);
    }

    @PutMapping("/{reviewId}")
    public Mono<ApiResponse<ReviewDTO>> updateReview(
            @PathVariable Long reviewId,
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody ReviewUpdateRequest request
    ) {
        return reviewService.updateReview(reviewId, userId, request)
                .map(ApiResponse::success);
    }

    @DeleteMapping("/{reviewId}")
    public Mono<ApiResponse<Void>> deleteReview(
            @PathVariable Long reviewId,
            @RequestHeader("X-User-Id") Long userId
    ) {
        return reviewService.deleteReview(reviewId, userId)
                .thenReturn(ApiResponse.success(null, "리뷰가 삭제되었습니다"));
    }

    @GetMapping("/users/{userId}")
    public Mono<ApiResponse<ReviewListResponse>> getReviewsByUser(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return reviewService.getReviewsByUser(userId, page, size)
                .map(ApiResponse::success);
    }

    @PostMapping("/{reviewId}/like")
    public Mono<ApiResponse<LikeResponse>> addLike(
            @PathVariable Long reviewId,
            @RequestHeader("X-User-Id") Long userId
    ) {
        return reviewLikeService.addLike(reviewId, userId)
                .map(ApiResponse::success);
    }

    @DeleteMapping("/{reviewId}/like")
    public Mono<ApiResponse<LikeResponse>> removeLike(
            @PathVariable Long reviewId,
            @RequestHeader("X-User-Id") Long userId
    ) {
        return reviewLikeService.removeLike(reviewId, userId)
                .map(ApiResponse::success);
    }

    @GetMapping("/{reviewId}/like")
    public Mono<ApiResponse<LikeResponse>> isLiked(
            @PathVariable Long reviewId,
            @RequestHeader("X-User-Id") Long userId
    ) {
        return reviewLikeService.isLiked(reviewId, userId)
                .map(ApiResponse::success);
    }

    @PostMapping("/{reviewId}/report")
    public Mono<ApiResponse<ReportResponse>> createReport(
            @PathVariable Long reviewId,
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody ReportCreateRequest request
    ) {
        return reportService.createReport(reviewId, userId, request)
                .map(response -> ApiResponse.success(response, "신고가 접수되었습니다"));
    }
}
