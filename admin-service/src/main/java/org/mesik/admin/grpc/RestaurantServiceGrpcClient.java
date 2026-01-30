package org.mesik.admin.grpc;

import io.grpc.StatusRuntimeException;
import lombok.extern.slf4j.Slf4j;
import org.mesik.common.grpc.PageRequest;
import org.mesik.restaurant.grpc.*;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.List;

@Slf4j
@Component
public class RestaurantServiceGrpcClient {

    private final ReactorRestaurantServiceGrpc.ReactorRestaurantServiceStub reactorStub;

    public RestaurantServiceGrpcClient(ReactorRestaurantServiceGrpc.ReactorRestaurantServiceStub reactorStub) {
        this.reactorStub = reactorStub;
    }

    public Mono<RestaurantResponse> getRestaurantById(String restaurantId) {
        RestaurantIdRequest request = RestaurantIdRequest.newBuilder()
                .setRestaurantId(restaurantId)
                .build();

        log.debug("gRPC 호출: getRestaurantById restaurantId={}", restaurantId);

        return reactorStub.getRestaurantById(Mono.just(request))
                .doOnError(StatusRuntimeException.class, e ->
                        log.error("gRPC 호출 실패: getRestaurantById restaurantId={}, status={}", restaurantId, e.getStatus()))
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
                        log.debug("gRPC 호출 완료: getRestaurantsByIds resultCount={}", response.getRestaurantsCount()));
    }

    public Mono<Boolean> existsRestaurant(String restaurantId) {
        RestaurantIdRequest request = RestaurantIdRequest.newBuilder()
                .setRestaurantId(restaurantId)
                .build();

        log.debug("gRPC 호출: existsRestaurant restaurantId={}", restaurantId);

        return reactorStub.existsRestaurant(Mono.just(request))
                .map(ExistsRestaurantResponse::getExists)
                .doOnError(StatusRuntimeException.class, e ->
                        log.error("gRPC 호출 실패: existsRestaurant restaurantId={}, status={}", restaurantId, e.getStatus()))
                .doOnSuccess(exists ->
                        log.debug("gRPC 호출 완료: existsRestaurant restaurantId={}, exists={}", restaurantId, exists));
    }

    public Mono<RestaurantStatsResponse> getRestaurantStats(String restaurantId) {
        RestaurantIdRequest request = RestaurantIdRequest.newBuilder()
                .setRestaurantId(restaurantId)
                .build();

        log.debug("gRPC 호출: getRestaurantStats restaurantId={}", restaurantId);

        return reactorStub.getRestaurantStats(Mono.just(request))
                .doOnError(StatusRuntimeException.class, e ->
                        log.error("gRPC 호출 실패: getRestaurantStats restaurantId={}, status={}", restaurantId, e.getStatus()))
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
                        log.debug("gRPC 호출 완료: getRestaurantCountByProvince totalCount={}", response.getTotalCount()));
    }

    public Mono<ListRestaurantsResponse> listRestaurants(int page, int size, String statusFilter,
                                                          String provinceFilter, String searchKeyword) {
        ListRestaurantsRequest.Builder builder = ListRestaurantsRequest.newBuilder()
                .setPage(PageRequest.newBuilder()
                        .setPage(page)
                        .setSize(size)
                        .build());

        if (statusFilter != null && !statusFilter.isEmpty()) {
            builder.setStatusFilter(statusFilter);
        }
        if (provinceFilter != null && !provinceFilter.isEmpty()) {
            builder.setProvinceFilter(provinceFilter);
        }
        if (searchKeyword != null && !searchKeyword.isEmpty()) {
            builder.setSearchKeyword(searchKeyword);
        }

        log.debug("gRPC 호출: listRestaurants page={}, size={}", page, size);

        return reactorStub.listRestaurants(Mono.just(builder.build()))
                .doOnError(StatusRuntimeException.class, e ->
                        log.error("gRPC 호출 실패: listRestaurants, status={}", e.getStatus()))
                .doOnSuccess(response ->
                        log.debug("gRPC 호출 완료: listRestaurants totalElements={}",
                                response.getPageInfo().getTotalElements()));
    }

    public Mono<UpdateRestaurantStatusResponse> updateRestaurantStatus(String restaurantId, String status,
                                                                        String reason, long adminId) {
        UpdateRestaurantStatusRequest request = UpdateRestaurantStatusRequest.newBuilder()
                .setRestaurantId(restaurantId)
                .setStatus(status)
                .setReason(reason != null ? reason : "")
                .setAdminId(adminId)
                .build();

        log.debug("gRPC 호출: updateRestaurantStatus restaurantId={}, status={}", restaurantId, status);

        return reactorStub.updateRestaurantStatus(Mono.just(request))
                .doOnError(StatusRuntimeException.class, e ->
                        log.error("gRPC 호출 실패: updateRestaurantStatus restaurantId={}, status={}",
                                restaurantId, e.getStatus()))
                .doOnSuccess(response ->
                        log.debug("gRPC 호출 완료: updateRestaurantStatus restaurantId={}, success={}",
                                restaurantId, response.getSuccess()));
    }
}
