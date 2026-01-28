package org.mesik.admin.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.admin.dto.response.UserDetailResponse;
import org.mesik.admin.dto.response.UserListResponse;
import org.mesik.admin.exception.BusinessException;
import org.mesik.admin.exception.ErrorCode;
import org.mesik.admin.grpc.ReviewServiceGrpcClient;
import org.mesik.admin.grpc.UserServiceGrpcClient;
import org.mesik.user.grpc.UserResponse;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserManagementService {

    private final UserServiceGrpcClient userGrpcClient;
    private final ReviewServiceGrpcClient reviewGrpcClient;

    public Mono<UserListResponse> getUsers(int page, int size, String statusFilter, String searchKeyword) {
        return userGrpcClient.listUsers(page, size, statusFilter, searchKeyword)
                .map(response -> new UserListResponse(
                        response.getUsersList().stream()
                                .map(this::toUserItem)
                                .toList(),
                        new UserListResponse.PageInfo(
                                response.getPageInfo().getPage(),
                                response.getPageInfo().getSize(),
                                response.getPageInfo().getTotalElements(),
                                response.getPageInfo().getTotalPages(),
                                response.getPageInfo().getHasNext(),
                                response.getPageInfo().getHasPrevious()
                        )
                ))
                .doOnSuccess(response -> log.debug("사용자 목록 조회 성공: {} 건", response.users().size()));
    }

    public Mono<UserDetailResponse> getUserById(long userId) {
        return Mono.zip(
                userGrpcClient.getUserById(userId),
                reviewGrpcClient.getReviewCountByUser(userId).onErrorReturn(0L)
        ).map(tuple -> {
            UserResponse user = tuple.getT1();
            Long reviewCount = tuple.getT2();
            return toUserDetailResponse(user, reviewCount);
        }).doOnSuccess(response -> log.debug("사용자 상세 조회 성공: userId={}", userId));
    }

    public Mono<UserDetailResponse> updateUserStatus(long userId, String status, String reason, long adminId) {
        return userGrpcClient.updateUserStatus(userId, status, reason, adminId)
                .flatMap(response -> {
                    if (!response.getSuccess()) {
                        return Mono.error(new BusinessException(ErrorCode.USER_NOT_FOUND, response.getMessage()));
                    }
                    return Mono.just(toUserDetailResponse(response.getUser(), null));
                })
                .doOnSuccess(response -> log.info("사용자 상태 변경 성공: userId={}, status={}, adminId={}",
                        userId, status, adminId));
    }

    private UserListResponse.UserItem toUserItem(UserResponse user) {
        return new UserListResponse.UserItem(
                user.getId(),
                user.getEmail(),
                user.getNickname(),
                user.getProfileImageUrl(),
                user.getProvider(),
                user.getStatus(),
                user.hasCreatedAt() ? Instant.ofEpochSecond(
                        user.getCreatedAt().getSeconds(),
                        user.getCreatedAt().getNanos()
                ) : null
        );
    }

    private UserDetailResponse toUserDetailResponse(UserResponse user, Long reviewCount) {
        return new UserDetailResponse(
                user.getId(),
                user.getEmail(),
                user.getNickname(),
                user.getProfileImageUrl(),
                user.getProvider(),
                user.getStatus(),
                user.hasCreatedAt() ? Instant.ofEpochSecond(
                        user.getCreatedAt().getSeconds(),
                        user.getCreatedAt().getNanos()
                ) : null,
                reviewCount,
                null // lastActivityAt - 현재 proto에 없음
        );
    }
}
