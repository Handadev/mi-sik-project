package org.mesik.adminstatisticsagent.grpc;

import io.grpc.StatusRuntimeException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.common.grpc.DateRangeCountRequest;
import org.mesik.common.grpc.DateRangeCountResponse;
import org.mesik.user.grpc.*;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserGrpcClient {

    private final ReactorUserServiceGrpc.ReactorUserServiceStub reactorStub;

    public Mono<UserResponse> getUserById(long userId) {
        UserIdRequest request = UserIdRequest.newBuilder()
                .setUserId(userId)
                .build();

        log.debug("gRPC 호출: getUserById userId={}", userId);

        return reactorStub.getUserById(Mono.just(request))
                .doOnError(StatusRuntimeException.class, e ->
                        log.error("gRPC 호출 실패: getUserById userId={}, status={}", userId, e.getStatus()))
                .doOnSuccess(response ->
                        log.debug("gRPC 호출 완료: getUserById userId={}", userId));
    }

    public Mono<UsersResponse> getUsersByIds(List<Long> userIds) {
        UserIdsRequest request = UserIdsRequest.newBuilder()
                .addAllUserIds(userIds)
                .build();

        log.debug("gRPC 호출: getUsersByIds count={}", userIds.size());

        return reactorStub.getUsersByIds(Mono.just(request))
                .doOnError(StatusRuntimeException.class, e ->
                        log.error("gRPC 호출 실패: getUsersByIds, status={}", e.getStatus()))
                .doOnSuccess(response ->
                        log.debug("gRPC 호출 완료: getUsersByIds resultCount={}", response.getUsersCount()));
    }

    public Mono<DateRangeCountResponse> getUserCountByDateRange(String startDate, String endDate, String interval) {
        DateRangeCountRequest request = DateRangeCountRequest.newBuilder()
                .setStartDate(startDate)
                .setEndDate(endDate)
                .setInterval(interval)
                .build();

        log.debug("gRPC 호출: getUserCountByDateRange start={}, end={}, interval={}", startDate, endDate, interval);

        return reactorStub.getUserCountByDateRange(Mono.just(request))
                .doOnError(StatusRuntimeException.class, e ->
                        log.error("gRPC 호출 실패: getUserCountByDateRange, status={}", e.getStatus()))
                .doOnSuccess(response ->
                        log.debug("gRPC 호출 완료: getUserCountByDateRange totalCount={}", response.getTotalCount()));
    }

    public Mono<UserStatsResponse> getUserStats() {
        log.debug("gRPC 호출: getUserStats");

        return reactorStub.getUserStats(Mono.just(EmptyRequest.newBuilder().build()))
                .doOnError(StatusRuntimeException.class, e ->
                        log.error("gRPC 호출 실패: getUserStats, status={}", e.getStatus()))
                .doOnSuccess(response ->
                        log.debug("gRPC 호출 완료: getUserStats total={}, active={}", response.getTotalCount(), response.getActiveCount()));
    }

    public Mono<Boolean> existsUser(long userId) {
        UserIdRequest request = UserIdRequest.newBuilder()
                .setUserId(userId)
                .build();

        log.debug("gRPC 호출: existsUser userId={}", userId);

        return reactorStub.existsUser(Mono.just(request))
                .map(ExistsUserResponse::getExists)
                .doOnError(StatusRuntimeException.class, e ->
                        log.error("gRPC 호출 실패: existsUser userId={}, status={}", userId, e.getStatus()))
                .doOnSuccess(exists ->
                        log.debug("gRPC 호출 완료: existsUser userId={}, exists={}", userId, exists));
    }
}
