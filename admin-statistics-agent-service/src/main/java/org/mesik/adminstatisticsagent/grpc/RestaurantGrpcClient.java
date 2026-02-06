package org.mesik.adminstatisticsagent.grpc;

import io.grpc.StatusRuntimeException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.common.grpc.DateRangeCountRequest;
import org.mesik.common.grpc.DateRangeCountResponse;
import org.mesik.restaurant.grpc.*;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class RestaurantGrpcClient {

    private final ReactorRestaurantServiceGrpc.ReactorRestaurantServiceStub reactorStub;

    public Mono<RestaurantResponse> getRestaurantById(String restaurantId) {
        RestaurantIdRequest request = RestaurantIdRequest.newBuilder()
                .setRestaurantId(restaurantId)
                .build();

        log.debug("gRPC 호출: getRestaurantById restaurantId={}", restaurantId);

        return reactorStub.getRestaurantById(Mono.just(request))
                .doOnError(StatusRuntimeException.class, e ->
                        log.error("gRPC 호출 실패: getRestaurantById restaurantId={}, status={}",
                                restaurantId, e.getStatus()))
                .doOnSuccess(response ->
                        log.debug("gRPC 호출 완료: getRestaurantById restaurantId={}", restaurantId));
    }

    public Mono<RestaurantsResponse> getRestaurantsByIds(List<String> restaurantIds) {
        RestaurantIdsRequest request = RestaurantIdsRequest.newBuilder()
                .addAllRestaurantIds(restaurantIds)
                .build();

        log.debug("gRPC 호출: getRestaurantsByIds count={}", restaurantIds.size());

        return reactorStub.getRestaurantsByIds(Mono.just(request))
                .doOnError(StatusRuntimeException.class, e ->
                        log.error("gRPC 호출 실패: getRestaurantsByIds, status={}", e.getStatus()))
                .doOnSuccess(response ->
                        log.debug("gRPC 호출 완료: getRestaurantsByIds resultCount={}",
                                response.getRestaurantsCount()));
    }

    public Mono<RestaurantStatsResponse> getRestaurantStats(String restaurantId) {
        RestaurantIdRequest request = RestaurantIdRequest.newBuilder()
                .setRestaurantId(restaurantId)
                .build();

        log.debug("gRPC 호출: getRestaurantStats restaurantId={}", restaurantId);

        return reactorStub.getRestaurantStats(Mono.just(request))
                .doOnError(StatusRuntimeException.class, e ->
                        log.error("gRPC 호출 실패: getRestaurantStats restaurantId={}, status={}",
                                restaurantId, e.getStatus()))
                .doOnSuccess(response ->
                        log.debug("gRPC 호출 완료: getRestaurantStats restaurantId={}, reviewCount={}",
                                restaurantId, response.getReviewCount()));
    }

    public Mono<ProvinceCountResponse> getRestaurantCountByProvince() {
        log.debug("gRPC 호출: getRestaurantCountByProvince");

        return reactorStub.getRestaurantCountByProvince(Mono.just(EmptyRequest.newBuilder().build()))
                .doOnError(StatusRuntimeException.class, e ->
                        log.error("gRPC 호출 실패: getRestaurantCountByProvince, status={}", e.getStatus()))
                .doOnSuccess(response ->
                        log.debug("gRPC 호출 완료: getRestaurantCountByProvince totalCount={}",
                                response.getTotalCount()));
    }

    public Mono<TopRestaurantsResponse> getTopRestaurants(int limit, String criteria, String category, String province) {
        TopRestaurantsRequest.Builder builder = TopRestaurantsRequest.newBuilder()
                .setLimit(limit)
                .setSortCriteria(criteria != null ? criteria : "REVIEW_COUNT");
        if (category != null && !category.isEmpty()) {
            builder.setCategoryFilter(category);
        }
        if (province != null && !province.isEmpty()) {
            builder.setProvinceFilter(province);
        }

        log.debug("gRPC 호출: getTopRestaurants limit={}, criteria={}", limit, criteria);

        return reactorStub.getTopRestaurants(Mono.just(builder.build()))
                .doOnError(StatusRuntimeException.class, e ->
                        log.error("gRPC 호출 실패: getTopRestaurants, status={}", e.getStatus()))
                .doOnSuccess(response ->
                        log.debug("gRPC 호출 완료: getTopRestaurants count={}", response.getRestaurantsCount()));
    }

    public Mono<StatsGroupResponse> getRestaurantStatsByGroup(String groupBy) {
        StatsGroupRequest request = StatsGroupRequest.newBuilder()
                .setGroupBy(groupBy)
                .build();

        log.debug("gRPC 호출: getRestaurantStatsByGroup groupBy={}", groupBy);

        return reactorStub.getRestaurantStatsByGroup(Mono.just(request))
                .doOnError(StatusRuntimeException.class, e ->
                        log.error("gRPC 호출 실패: getRestaurantStatsByGroup, status={}", e.getStatus()))
                .doOnSuccess(response ->
                        log.debug("gRPC 호출 완료: getRestaurantStatsByGroup groupCount={}", response.getGroupsCount()));
    }

    public Mono<DateRangeCountResponse> getRestaurantCountByDateRange(String startDate, String endDate, String interval) {
        DateRangeCountRequest request = DateRangeCountRequest.newBuilder()
                .setStartDate(startDate)
                .setEndDate(endDate)
                .setInterval(interval)
                .build();

        log.debug("gRPC 호출: getRestaurantCountByDateRange start={}, end={}, interval={}", startDate, endDate, interval);

        return reactorStub.getRestaurantCountByDateRange(Mono.just(request))
                .doOnError(StatusRuntimeException.class, e ->
                        log.error("gRPC 호출 실패: getRestaurantCountByDateRange, status={}", e.getStatus()))
                .doOnSuccess(response ->
                        log.debug("gRPC 호출 완료: getRestaurantCountByDateRange totalCount={}", response.getTotalCount()));
    }

    public Mono<Boolean> existsRestaurant(String restaurantId) {
        RestaurantIdRequest request = RestaurantIdRequest.newBuilder()
                .setRestaurantId(restaurantId)
                .build();

        log.debug("gRPC 호출: existsRestaurant restaurantId={}", restaurantId);

        return reactorStub.existsRestaurant(Mono.just(request))
                .map(ExistsRestaurantResponse::getExists)
                .doOnError(StatusRuntimeException.class, e ->
                        log.error("gRPC 호출 실패: existsRestaurant restaurantId={}, status={}",
                                restaurantId, e.getStatus()))
                .doOnSuccess(exists ->
                        log.debug("gRPC 호출 완료: existsRestaurant restaurantId={}, exists={}",
                                restaurantId, exists));
    }
}
