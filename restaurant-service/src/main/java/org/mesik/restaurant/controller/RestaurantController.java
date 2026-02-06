package org.mesik.restaurant.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.mesik.restaurant.dto.request.MarkerSearchRequest;
import org.mesik.restaurant.dto.request.PopularRequest;
import org.mesik.restaurant.dto.request.SearchRequest;
import org.mesik.restaurant.dto.request.ViewportSearchRequest;
import org.mesik.restaurant.dto.response.ApiResponse;
import org.mesik.restaurant.dto.response.CategoryResponse;
import org.mesik.restaurant.dto.response.MainCategoryResponse;
import org.mesik.restaurant.dto.response.MarkerListResponse;
import org.mesik.restaurant.dto.response.RestaurantListResponse;
import org.mesik.restaurant.dto.response.RestaurantResponse;
import org.mesik.restaurant.service.MarkerService;
import org.mesik.restaurant.service.RestaurantService;
import org.mesik.restaurant.service.ViewportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/api/v1/restaurants")
@RequiredArgsConstructor
public class RestaurantController {

    private final RestaurantService restaurantService;
    private final MarkerService markerService;
    private final ViewportService viewportService;

    @GetMapping("/{id}")
    public Mono<ResponseEntity<ApiResponse<RestaurantResponse>>> getRestaurant(@PathVariable String id) {
        return restaurantService.findById(id)
                .map(restaurant -> ResponseEntity.ok(ApiResponse.success(RestaurantResponse.from(restaurant))));
    }

    @GetMapping("/search")
    public Mono<ResponseEntity<ApiResponse<RestaurantListResponse>>> searchRestaurants(
            @Valid SearchRequest request) {
        return restaurantService.search(request)
                .map(result -> ResponseEntity.ok(ApiResponse.success(result)));
    }

    @GetMapping("/categories")
    public Mono<ResponseEntity<ApiResponse<List<CategoryResponse.CategoryItem>>>> getCategories() {
        return restaurantService.getCategories()
                .map(categories -> ResponseEntity.ok(ApiResponse.success(categories)));
    }

    @GetMapping("/main-categories")
    public Mono<ResponseEntity<ApiResponse<List<MainCategoryResponse.MainCategoryItem>>>> getMainCategories() {
        return restaurantService.getMainCategories()
                .map(categories -> ResponseEntity.ok(ApiResponse.success(categories)));
    }

    @GetMapping("/popular")
    public Mono<ResponseEntity<ApiResponse<RestaurantListResponse>>> getPopularRestaurants(
            @Valid PopularRequest request) {
        return restaurantService.getPopular(request)
                .map(result -> ResponseEntity.ok(ApiResponse.success(result)));
    }

    @GetMapping("/markers")
    public Mono<ResponseEntity<ApiResponse<MarkerListResponse>>> getMarkers(
            @Valid MarkerSearchRequest request) {
        return markerService.getMarkers(request)
                .map(result -> ResponseEntity.ok(ApiResponse.success(result)));
    }

    @GetMapping("/viewport")
    public Mono<ResponseEntity<ApiResponse<RestaurantListResponse>>> getViewportRestaurants(
            @Valid ViewportSearchRequest request) {
        return viewportService.getViewportRestaurants(request)
                .map(result -> ResponseEntity.ok(ApiResponse.success(result)));
    }
}
