package org.mesik.adminstatisticsagent.grpc;

import io.grpc.StatusRuntimeException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
