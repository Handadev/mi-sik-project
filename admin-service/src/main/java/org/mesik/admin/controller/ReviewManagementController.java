package org.mesik.admin.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.admin.dto.request.ReviewStatusChangeRequest;
import org.mesik.admin.dto.response.ApiResponse;
import org.mesik.admin.dto.response.ReviewDetailResponse;
import org.mesik.admin.dto.response.ReviewListResponse;
import org.mesik.admin.service.ReviewManagementService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@Slf4j
@RestController
@RequestMapping("/api/v1/admin/reviews")
@RequiredArgsConstructor
public class ReviewManagementController {

    private final ReviewManagementService reviewManagementService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN', 'VIEWER')")
    public Mono<ResponseEntity<ApiResponse<ReviewListResponse>>> getReviews(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String restaurantId,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Integer minRating,
            @RequestParam(required = false) Integer maxRating
    ) {
        log.debug("리뷰 목록 조회: page={}, size={}, status={}, restaurantId={}, userId={}",
                page, size, status, restaurantId, userId);

        return reviewManagementService.getReviews(page, size, status, restaurantId, userId, minRating, maxRating)
                .map(response -> ResponseEntity.ok(ApiResponse.success(response)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN', 'VIEWER')")
    public Mono<ResponseEntity<ApiResponse<ReviewDetailResponse>>> getReviewById(@PathVariable Long id) {
        log.debug("리뷰 상세 조회: id={}", id);

        return reviewManagementService.getReviewById(id)
                .map(response -> ResponseEntity.ok(ApiResponse.success(response)));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public Mono<ResponseEntity<ApiResponse<ReviewDetailResponse>>> updateReviewStatus(
            @PathVariable Long id,
            @Valid @RequestBody ReviewStatusChangeRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        log.info("리뷰 상태 변경 요청: reviewId={}, newStatus={}, admin={}",
                id, request.status(), userDetails != null ? userDetails.getUsername() : "unknown");

        // TODO: 실제 adminId를 가져오는 로직 필요
        long adminId = 1L; // 임시값

        return reviewManagementService.updateReviewStatus(id, request.status(), request.reason(), adminId)
                .map(response -> ResponseEntity.ok(ApiResponse.success(response)));
    }
}
