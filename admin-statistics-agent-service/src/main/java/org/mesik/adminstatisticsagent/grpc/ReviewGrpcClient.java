package org.mesik.adminstatisticsagent.grpc;

import io.grpc.StatusRuntimeException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.common.grpc.DateRangeCountRequest;
import org.mesik.common.grpc.DateRangeCountResponse;
import org.mesik.review.grpc.*;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Slf4j
@Component
@RequiredArgsConstructor
public class ReviewGrpcClient {

    private final ReactorReviewServiceGrpc.ReactorReviewServiceStub reactorStub;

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
                        log.error("gRPC 호출 실패: getReviewCountByUser userId={}, status={}",
                                userId, e.getStatus()))
                .doOnSuccess(count ->
                        log.debug("gRPC 호출 완료: getReviewCountByUser userId={}, count={}",
                                userId, count));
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
                        log.debug("gRPC 호출 완료: getRecentReviews resultCount={}",
                                response.getReviewsCount()));
    }

    public Mono<OverallReviewStatsResponse> getOverallReviewStats() {
        log.debug("gRPC 호출: getOverallReviewStats");

        return reactorStub.getOverallReviewStats(Mono.just(EmptyRequest.newBuilder().build()))
                .doOnError(StatusRuntimeException.class, e ->
                        log.error("gRPC 호출 실패: getOverallReviewStats, status={}", e.getStatus()))
                .doOnSuccess(response ->
                        log.debug("gRPC 호출 완료: getOverallReviewStats totalCount={}", response.getTotalCount()));
    }

    public Mono<DateRangeCountResponse> getReviewCountByDateRange(String startDate, String endDate, String interval) {
        DateRangeCountRequest request = DateRangeCountRequest.newBuilder()
                .setStartDate(startDate)
                .setEndDate(endDate)
                .setInterval(interval)
                .build();

        log.debug("gRPC 호출: getReviewCountByDateRange start={}, end={}, interval={}", startDate, endDate, interval);

        return reactorStub.getReviewCountByDateRange(Mono.just(request))
                .doOnError(StatusRuntimeException.class, e ->
                        log.error("gRPC 호출 실패: getReviewCountByDateRange, status={}", e.getStatus()))
                .doOnSuccess(response ->
                        log.debug("gRPC 호출 완료: getReviewCountByDateRange totalCount={}", response.getTotalCount()));
    }

    public Mono<ReportStatsResponse> getReportStats() {
        log.debug("gRPC 호출: getReportStats");

        return reactorStub.getReportStats(Mono.just(EmptyRequest.newBuilder().build()))
                .doOnError(StatusRuntimeException.class, e ->
                        log.error("gRPC 호출 실패: getReportStats, status={}", e.getStatus()))
                .doOnSuccess(response ->
                        log.debug("gRPC 호출 완료: getReportStats totalCount={}",
                                response.getTotalCount()));
    }
}
