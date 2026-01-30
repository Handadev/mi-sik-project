package org.mesik.admin.grpc;

import io.grpc.StatusRuntimeException;
import lombok.extern.slf4j.Slf4j;
import org.mesik.common.grpc.PageRequest;
import org.mesik.review.grpc.*;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Slf4j
@Component
public class ReviewServiceGrpcClient {

    private final ReactorReviewServiceGrpc.ReactorReviewServiceStub reactorStub;

    public ReviewServiceGrpcClient(ReactorReviewServiceGrpc.ReactorReviewServiceStub reactorStub) {
        this.reactorStub = reactorStub;
    }

    public Mono<ReviewStatsResponse> getReviewStatsByRestaurant(String restaurantId) {
        RestaurantReviewRequest request = RestaurantReviewRequest.newBuilder()
                .setRestaurantId(restaurantId)
                .build();

        log.debug("gRPC 호출: getReviewStatsByRestaurant restaurantId={}", restaurantId);

        return reactorStub.getReviewStatsByRestaurant(Mono.just(request))
                .doOnError(StatusRuntimeException.class, e ->
                        log.error("gRPC 호출 실패: getReviewStatsByRestaurant restaurantId={}, status={}",
                                restaurantId, e.getStatus()))
                .doOnSuccess(response ->
                        log.debug("gRPC 호출 완료: getReviewStatsByRestaurant restaurantId={}, totalCount={}",
                                restaurantId, response.getTotalCount()));
    }

    public Mono<Long> getReviewCountByUser(long userId) {
        UserReviewRequest request = UserReviewRequest.newBuilder()
                .setUserId(userId)
                .build();

        log.debug("gRPC 호출: getReviewCountByUser userId={}", userId);

        return reactorStub.getReviewCountByUser(Mono.just(request))
                .map(ReviewCountResponse::getCount)
                .doOnError(StatusRuntimeException.class, e ->
                        log.error("gRPC 호출 실패: getReviewCountByUser userId={}, status={}", userId, e.getStatus()))
                .doOnSuccess(count ->
                        log.debug("gRPC 호출 완료: getReviewCountByUser userId={}, count={}", userId, count));
    }

    public Mono<Long> getReviewCountByRestaurant(String restaurantId) {
        RestaurantReviewRequest request = RestaurantReviewRequest.newBuilder()
                .setRestaurantId(restaurantId)
                .build();

        log.debug("gRPC 호출: getReviewCountByRestaurant restaurantId={}", restaurantId);

        return reactorStub.getReviewCountByRestaurant(Mono.just(request))
                .map(ReviewCountResponse::getCount)
                .doOnError(StatusRuntimeException.class, e ->
                        log.error("gRPC 호출 실패: getReviewCountByRestaurant restaurantId={}, status={}",
                                restaurantId, e.getStatus()))
                .doOnSuccess(count ->
                        log.debug("gRPC 호출 완료: getReviewCountByRestaurant restaurantId={}, count={}",
                                restaurantId, count));
    }

    public Mono<RecentReviewsResponse> getRecentReviews(int limit) {
        RecentReviewsRequest request = RecentReviewsRequest.newBuilder()
                .setLimit(limit)
                .build();

        log.debug("gRPC 호출: getRecentReviews limit={}", limit);

        return reactorStub.getRecentReviews(Mono.just(request))
                .doOnError(StatusRuntimeException.class, e ->
                        log.error("gRPC 호출 실패: getRecentReviews, status={}", e.getStatus()))
                .doOnSuccess(response ->
                        log.debug("gRPC 호출 완료: getRecentReviews resultCount={}", response.getReviewsCount()));
    }

    public Mono<ReportStatsResponse> getReportStats() {
        log.debug("gRPC 호출: getReportStats");

        return reactorStub.getReportStats(Mono.just(EmptyRequest.newBuilder().build()))
                .doOnError(StatusRuntimeException.class, e ->
                        log.error("gRPC 호출 실패: getReportStats, status={}", e.getStatus()))
                .doOnSuccess(response ->
                        log.debug("gRPC 호출 완료: getReportStats totalCount={}", response.getTotalCount()));
    }

    public Mono<ListReviewsResponse> listReviews(int page, int size, String statusFilter,
                                                  String restaurantId, Long userId,
                                                  Integer minRating, Integer maxRating) {
        ListReviewsRequest.Builder builder = ListReviewsRequest.newBuilder()
                .setPage(PageRequest.newBuilder()
                        .setPage(page)
                        .setSize(size)
                        .build());

        if (statusFilter != null && !statusFilter.isEmpty()) {
            builder.setStatusFilter(statusFilter);
        }
        if (restaurantId != null && !restaurantId.isEmpty()) {
            builder.setRestaurantId(restaurantId);
        }
        if (userId != null) {
            builder.setUserId(userId);
        }
        if (minRating != null) {
            builder.setMinRating(minRating);
        }
        if (maxRating != null) {
            builder.setMaxRating(maxRating);
        }

        log.debug("gRPC 호출: listReviews page={}, size={}", page, size);

        return reactorStub.listReviews(Mono.just(builder.build()))
                .doOnError(StatusRuntimeException.class, e ->
                        log.error("gRPC 호출 실패: listReviews, status={}", e.getStatus()))
                .doOnSuccess(response ->
                        log.debug("gRPC 호출 완료: listReviews totalElements={}",
                                response.getPageInfo().getTotalElements()));
    }

    public Mono<ReviewDetailResponse> getReviewById(long reviewId) {
        ReviewIdRequest request = ReviewIdRequest.newBuilder()
                .setReviewId(reviewId)
                .build();

        log.debug("gRPC 호출: getReviewById reviewId={}", reviewId);

        return reactorStub.getReviewById(Mono.just(request))
                .doOnError(StatusRuntimeException.class, e ->
                        log.error("gRPC 호출 실패: getReviewById reviewId={}, status={}", reviewId, e.getStatus()))
                .doOnSuccess(response ->
                        log.debug("gRPC 호출 완료: getReviewById reviewId={}", reviewId));
    }

    public Mono<UpdateReviewStatusResponse> updateReviewStatus(long reviewId, String status,
                                                                String reason, long adminId) {
        UpdateReviewStatusRequest request = UpdateReviewStatusRequest.newBuilder()
                .setReviewId(reviewId)
                .setStatus(status)
                .setReason(reason != null ? reason : "")
                .setAdminId(adminId)
                .build();

        log.debug("gRPC 호출: updateReviewStatus reviewId={}, status={}", reviewId, status);

        return reactorStub.updateReviewStatus(Mono.just(request))
                .doOnError(StatusRuntimeException.class, e ->
                        log.error("gRPC 호출 실패: updateReviewStatus reviewId={}, status={}", reviewId, e.getStatus()))
                .doOnSuccess(response ->
                        log.debug("gRPC 호출 완료: updateReviewStatus reviewId={}, success={}",
                                reviewId, response.getSuccess()));
    }
}
