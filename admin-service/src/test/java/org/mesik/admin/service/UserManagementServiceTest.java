package org.mesik.admin.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.admin.dto.response.UserDetailResponse;
import org.mesik.admin.dto.response.UserListResponse;
import org.mesik.admin.grpc.ReviewServiceGrpcClient;
import org.mesik.admin.grpc.UserServiceGrpcClient;
import org.mesik.common.grpc.PageInfo;
import org.mesik.user.grpc.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserManagementServiceTest {

    @Mock
    private UserServiceGrpcClient userGrpcClient;

    @Mock
    private ReviewServiceGrpcClient reviewGrpcClient;

    private UserManagementService userManagementService;

    @BeforeEach
    void setUp() {
        userManagementService = new UserManagementService(userGrpcClient, reviewGrpcClient);
    }

    @Nested
    @DisplayName("getUsers")
    class GetUsersTest {

        @Test
        @DisplayName("사용자 목록 조회 성공")
        void shouldGetUsersSuccessfully() {
            // given
            int page = 0;
            int size = 20;
            ListUsersResponse grpcResponse = ListUsersResponse.newBuilder()
                    .addUsers(UserResponse.newBuilder()
                            .setId(1L)
                            .setEmail("user1@test.com")
                            .setNickname("유저1")
                            .setStatus("ACTIVE")
                            .build())
                    .addUsers(UserResponse.newBuilder()
                            .setId(2L)
                            .setEmail("user2@test.com")
                            .setNickname("유저2")
                            .setStatus("ACTIVE")
                            .build())
                    .setPageInfo(PageInfo.newBuilder()
                            .setPage(0)
                            .setSize(20)
                            .setTotalElements(2)
                            .setTotalPages(1)
                            .setHasNext(false)
                            .setHasPrevious(false)
                            .build())
                    .build();

            when(userGrpcClient.listUsers(eq(page), eq(size), isNull(), isNull()))
                    .thenReturn(Mono.just(grpcResponse));

            // when & then
            StepVerifier.create(userManagementService.getUsers(page, size, null, null))
                    .expectNextMatches(response ->
                            response.users().size() == 2 &&
                            response.users().get(0).email().equals("user1@test.com") &&
                            response.pageInfo().totalElements() == 2)
                    .verifyComplete();
        }

        @Test
        @DisplayName("상태 필터로 사용자 목록 조회")
        void shouldGetUsersWithStatusFilter() {
            // given
            int page = 0;
            int size = 20;
            String statusFilter = "ACTIVE";
            ListUsersResponse grpcResponse = ListUsersResponse.newBuilder()
                    .addUsers(UserResponse.newBuilder()
                            .setId(1L)
                            .setEmail("user1@test.com")
                            .setStatus("ACTIVE")
                            .build())
                    .setPageInfo(PageInfo.newBuilder()
                            .setPage(0)
                            .setSize(20)
                            .setTotalElements(1)
                            .setTotalPages(1)
                            .build())
                    .build();

            when(userGrpcClient.listUsers(eq(page), eq(size), eq(statusFilter), isNull()))
                    .thenReturn(Mono.just(grpcResponse));

            // when & then
            StepVerifier.create(userManagementService.getUsers(page, size, statusFilter, null))
                    .expectNextMatches(response ->
                            response.users().size() == 1 &&
                            response.users().get(0).status().equals("ACTIVE"))
                    .verifyComplete();
        }

        @Test
        @DisplayName("검색어로 사용자 목록 조회")
        void shouldGetUsersWithSearchKeyword() {
            // given
            int page = 0;
            int size = 20;
            String searchKeyword = "test";
            ListUsersResponse grpcResponse = ListUsersResponse.newBuilder()
                    .addUsers(UserResponse.newBuilder()
                            .setId(1L)
                            .setEmail("test@test.com")
                            .setNickname("테스트유저")
                            .build())
                    .setPageInfo(PageInfo.newBuilder()
                            .setPage(0)
                            .setSize(20)
                            .setTotalElements(1)
                            .setTotalPages(1)
                            .build())
                    .build();

            when(userGrpcClient.listUsers(eq(page), eq(size), isNull(), eq(searchKeyword)))
                    .thenReturn(Mono.just(grpcResponse));

            // when & then
            StepVerifier.create(userManagementService.getUsers(page, size, null, searchKeyword))
                    .expectNextMatches(response ->
                            response.users().size() == 1 &&
                            response.users().get(0).email().contains("test"))
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("getUserById")
    class GetUserByIdTest {

        @Test
        @DisplayName("사용자 상세 조회 성공")
        void shouldGetUserByIdSuccessfully() {
            // given
            long userId = 1L;
            UserResponse userResponse = UserResponse.newBuilder()
                    .setId(userId)
                    .setEmail("user@test.com")
                    .setNickname("테스트유저")
                    .setStatus("ACTIVE")
                    .build();

            when(userGrpcClient.getUserById(userId))
                    .thenReturn(Mono.just(userResponse));
            when(reviewGrpcClient.getReviewCountByUser(userId))
                    .thenReturn(Mono.just(10L));

            // when & then
            StepVerifier.create(userManagementService.getUserById(userId))
                    .expectNextMatches(response ->
                            response.id().equals(userId) &&
                            response.email().equals("user@test.com") &&
                            response.reviewCount().equals(10L))
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("updateUserStatus")
    class UpdateUserStatusTest {

        @Test
        @DisplayName("사용자 상태 변경 성공")
        void shouldUpdateUserStatusSuccessfully() {
            // given
            long userId = 1L;
            String newStatus = "SUSPENDED";
            String reason = "정책 위반";
            long adminId = 100L;

            UpdateUserStatusResponse grpcResponse = UpdateUserStatusResponse.newBuilder()
                    .setSuccess(true)
                    .setMessage("상태가 변경되었습니다")
                    .setUser(UserResponse.newBuilder()
                            .setId(userId)
                            .setStatus(newStatus)
                            .build())
                    .build();

            when(userGrpcClient.updateUserStatus(eq(userId), eq(newStatus), eq(reason), eq(adminId)))
                    .thenReturn(Mono.just(grpcResponse));

            // when & then
            StepVerifier.create(userManagementService.updateUserStatus(userId, newStatus, reason, adminId))
                    .expectNextMatches(response ->
                            response.id().equals(userId) &&
                            response.status().equals(newStatus))
                    .verifyComplete();
        }

        @Test
        @DisplayName("사용자 상태 변경 실패")
        void shouldThrowExceptionWhenUpdateFails() {
            // given
            long userId = 1L;
            String newStatus = "SUSPENDED";
            long adminId = 100L;

            UpdateUserStatusResponse grpcResponse = UpdateUserStatusResponse.newBuilder()
                    .setSuccess(false)
                    .setMessage("사용자를 찾을 수 없습니다")
                    .build();

            when(userGrpcClient.updateUserStatus(eq(userId), eq(newStatus), isNull(), eq(adminId)))
                    .thenReturn(Mono.just(grpcResponse));

            // when & then
            StepVerifier.create(userManagementService.updateUserStatus(userId, newStatus, null, adminId))
                    .expectErrorMatches(e -> e.getMessage().contains("사용자를 찾을 수 없습니다"))
                    .verify();
        }
    }
}
