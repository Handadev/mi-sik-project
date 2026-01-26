package org.mesik.restaurant.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.mesik.restaurant.dto.request.NearbySearchRequest;
import org.mesik.restaurant.dto.response.ApiResponse;
import org.mesik.restaurant.dto.response.RestaurantListResponse;
import org.mesik.restaurant.dto.response.RestaurantResponse;
import org.mesik.restaurant.service.RestaurantService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/restaurants")
@RequiredArgsConstructor
public class RestaurantController {

    private final RestaurantService restaurantService;

    @GetMapping("/{id}")
    public Mono<ResponseEntity<ApiResponse<RestaurantResponse>>> getRestaurant(@PathVariable String id) {
        return restaurantService.findById(id)
                .map(restaurant -> ResponseEntity.ok(ApiResponse.success(RestaurantResponse.from(restaurant))));
    }

    @GetMapping("/nearby")
    public Mono<ResponseEntity<ApiResponse<RestaurantListResponse>>> getNearbyRestaurants(
            @Valid NearbySearchRequest request) {
        return restaurantService.findNearby(request)
                .map(result -> ResponseEntity.ok(ApiResponse.success(result)));
    }
}
