package org.mesik.admin.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.admin.dto.response.RestaurantDetailResponse;
import org.mesik.admin.dto.response.RestaurantListResponse;
import org.mesik.admin.exception.BusinessException;
import org.mesik.admin.exception.ErrorCode;
import org.mesik.admin.grpc.RestaurantServiceGrpcClient;
import org.mesik.restaurant.grpc.RestaurantResponse;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
public class RestaurantManagementService {

    private final RestaurantServiceGrpcClient restaurantGrpcClient;

    public Mono<RestaurantListResponse> getRestaurants(int page, int size, String statusFilter,
                                                        String provinceFilter, String searchKeyword) {
        return restaurantGrpcClient.listRestaurants(page, size, statusFilter, provinceFilter, searchKeyword)
                .map(response -> new RestaurantListResponse(
                        response.getRestaurantsList().stream()
                                .map(this::toRestaurantItem)
                                .toList(),
                        new RestaurantListResponse.PageInfo(
                                response.getPageInfo().getPage(),
                                response.getPageInfo().getSize(),
                                response.getPageInfo().getTotalElements(),
                                response.getPageInfo().getTotalPages(),
                                response.getPageInfo().getHasNext(),
                                response.getPageInfo().getHasPrevious()
                        )
                ))
                .doOnSuccess(response -> log.debug("레스토랑 목록 조회 성공: {} 건", response.restaurants().size()));
    }

    public Mono<RestaurantDetailResponse> getRestaurantById(String restaurantId) {
        return Mono.zip(
                restaurantGrpcClient.getRestaurantById(restaurantId),
                restaurantGrpcClient.getRestaurantStats(restaurantId)
                        .onErrorReturn(org.mesik.restaurant.grpc.RestaurantStatsResponse.newBuilder().build())
        ).map(tuple -> {
            RestaurantResponse restaurant = tuple.getT1();
            var stats = tuple.getT2();
            return toRestaurantDetailResponse(restaurant, stats);
        }).doOnSuccess(response -> log.debug("레스토랑 상세 조회 성공: restaurantId={}", restaurantId));
    }

    public Mono<RestaurantDetailResponse> updateRestaurantStatus(String restaurantId, String status,
                                                                  String reason, long adminId) {
        return restaurantGrpcClient.updateRestaurantStatus(restaurantId, status, reason, adminId)
                .flatMap(response -> {
                    if (!response.getSuccess()) {
                        return Mono.error(new BusinessException(ErrorCode.RESTAURANT_NOT_FOUND, response.getMessage()));
                    }
                    return Mono.just(toRestaurantDetailResponse(response.getRestaurant(), null));
                })
                .doOnSuccess(response -> log.info("레스토랑 상태 변경 성공: restaurantId={}, status={}, adminId={}",
                        restaurantId, status, adminId));
    }

    private RestaurantListResponse.RestaurantItem toRestaurantItem(RestaurantResponse restaurant) {
        return new RestaurantListResponse.RestaurantItem(
                restaurant.getId(),
                restaurant.getName(),
                restaurant.getAddress(),
                restaurant.getProvince(),
                restaurant.getPhone(),
                restaurant.getFoodTypesList(),
                restaurant.hasCreatedAt() ? Instant.ofEpochSecond(
                        restaurant.getCreatedAt().getSeconds(),
                        restaurant.getCreatedAt().getNanos()
                ) : null,
                restaurant.hasUpdatedAt() ? Instant.ofEpochSecond(
                        restaurant.getUpdatedAt().getSeconds(),
                        restaurant.getUpdatedAt().getNanos()
                ) : null
        );
    }

    private RestaurantDetailResponse toRestaurantDetailResponse(RestaurantResponse restaurant,
                                                                 org.mesik.restaurant.grpc.RestaurantStatsResponse stats) {
        return new RestaurantDetailResponse(
                restaurant.getId(),
                restaurant.getName(),
                restaurant.getAddress(),
                restaurant.getProvince(),
                restaurant.getPhone(),
                restaurant.getFoodTypesList(),
                restaurant.hasCoordinates() ? restaurant.getCoordinates().getLongitude() : null,
                restaurant.hasCoordinates() ? restaurant.getCoordinates().getLatitude() : null,
                restaurant.hasCreatedAt() ? Instant.ofEpochSecond(
                        restaurant.getCreatedAt().getSeconds(),
                        restaurant.getCreatedAt().getNanos()
                ) : null,
                restaurant.hasUpdatedAt() ? Instant.ofEpochSecond(
                        restaurant.getUpdatedAt().getSeconds(),
                        restaurant.getUpdatedAt().getNanos()
                ) : null,
                stats != null ? stats.getReviewCount() : null,
                stats != null ? stats.getAverageRating() : null,
                stats != null ? stats.getFavoriteCount() : null
        );
    }
}
