package org.mesik.review.controller;

import lombok.RequiredArgsConstructor;
import org.mesik.review.dto.response.ApiResponse;
import org.mesik.review.dto.response.ReviewListResponse;
import org.mesik.review.service.ReviewService;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/restaurants")
@RequiredArgsConstructor
public class RestaurantReviewController {

    private final ReviewService reviewService;

    @GetMapping("/{restaurantId}/reviews")
    public Mono<ApiResponse<ReviewListResponse>> getReviewsByRestaurant(
            @PathVariable String restaurantId,
            @RequestParam(required = false) Long cursorId,
            @RequestParam(defaultValue = "10") int size
    ) {
        return reviewService.getReviewsByRestaurant(restaurantId, cursorId, size)
                .map(ApiResponse::success);
    }

    @GetMapping("/{restaurantId}/reviews/rating")
    public Mono<ApiResponse<Double>> getAverageRating(@PathVariable String restaurantId) {
        return reviewService.calculateAverageRating(restaurantId)
                .map(ApiResponse::success);
    }

    @GetMapping("/{restaurantId}/reviews/count")
    public Mono<ApiResponse<Long>> getReviewCount(@PathVariable String restaurantId) {
        return reviewService.getReviewCount(restaurantId)
                .map(ApiResponse::success);
    }
}
