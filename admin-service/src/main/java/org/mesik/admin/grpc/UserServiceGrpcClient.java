package org.mesik.admin.grpc;

import io.grpc.StatusRuntimeException;
import lombok.extern.slf4j.Slf4j;
import org.mesik.common.grpc.PageRequest;
import org.mesik.user.grpc.*;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.List;

@Slf4j
@Component
public class UserServiceGrpcClient {

    private final ReactorUserServiceGrpc.ReactorUserServiceStub reactorStub;

    public UserServiceGrpcClient(ReactorUserServiceGrpc.ReactorUserServiceStub reactorStub) {
        this.reactorStub = reactorStub;
    }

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

    public Mono<ValidateUserResponse> validateUser(long userId) {
        ValidateUserRequest request = ValidateUserRequest.newBuilder()
                .setUserId(userId)
                .build();

        log.debug("gRPC 호출: validateUser userId={}", userId);

        return reactorStub.validateUser(Mono.just(request))
                .doOnError(StatusRuntimeException.class, e ->
                        log.error("gRPC 호출 실패: validateUser userId={}, status={}", userId, e.getStatus()))
                .doOnSuccess(response ->
                        log.debug("gRPC 호출 완료: validateUser userId={}, valid={}", userId, response.getValid()));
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

    public Mono<ListUsersResponse> listUsers(int page, int size, String statusFilter, String searchKeyword) {
        ListUsersRequest.Builder builder = ListUsersRequest.newBuilder()
                .setPage(PageRequest.newBuilder()
                        .setPage(page)
                        .setSize(size)
                        .build());

        if (statusFilter != null && !statusFilter.isEmpty()) {
            builder.setStatusFilter(statusFilter);
        }
        if (searchKeyword != null && !searchKeyword.isEmpty()) {
            builder.setSearchKeyword(searchKeyword);
        }

        log.debug("gRPC 호출: listUsers page={}, size={}, statusFilter={}, searchKeyword={}",
                page, size, statusFilter, searchKeyword);

        return reactorStub.listUsers(Mono.just(builder.build()))
                .doOnError(StatusRuntimeException.class, e ->
                        log.error("gRPC 호출 실패: listUsers, status={}", e.getStatus()))
                .doOnSuccess(response ->
                        log.debug("gRPC 호출 완료: listUsers totalElements={}",
                                response.getPageInfo().getTotalElements()));
    }

    public Mono<UpdateUserStatusResponse> updateUserStatus(long userId, String status, String reason, long adminId) {
        UpdateUserStatusRequest request = UpdateUserStatusRequest.newBuilder()
                .setUserId(userId)
                .setStatus(status)
                .setReason(reason != null ? reason : "")
                .setAdminId(adminId)
                .build();

        log.debug("gRPC 호출: updateUserStatus userId={}, status={}, adminId={}", userId, status, adminId);

        return reactorStub.updateUserStatus(Mono.just(request))
                .doOnError(StatusRuntimeException.class, e ->
                        log.error("gRPC 호출 실패: updateUserStatus userId={}, status={}", userId, e.getStatus()))
                .doOnSuccess(response ->
                        log.debug("gRPC 호출 완료: updateUserStatus userId={}, success={}", userId, response.getSuccess()));
    }
}
