package org.mesik.admin.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.admin.dto.request.UserStatusChangeRequest;
import org.mesik.admin.dto.response.UserDetailResponse;
import org.mesik.admin.dto.response.UserListResponse;
import org.mesik.admin.exception.BusinessException;
import org.mesik.admin.exception.ErrorCode;
import org.mesik.admin.service.UserManagementService;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserManagementControllerTest {

    @Mock
    private UserManagementService userManagementService;

    private UserManagementController controller;

    @BeforeEach
    void setUp() {
        controller = new UserManagementController(userManagementService);
    }

    @Nested
    @DisplayName("getUsers")
    class GetUsersTest {

        @Test
        @DisplayName("사용자 목록 조회 성공")
        void shouldGetUsersSuccessfully() {
            // given
            UserListResponse response = new UserListResponse(
                    List.of(
                            new UserListResponse.UserItem(1L, "user1@test.com", "유저1", null, "EMAIL", "ACTIVE", Instant.now()),
                            new UserListResponse.UserItem(2L, "user2@test.com", "유저2", null, "GOOGLE", "ACTIVE", Instant.now())
                    ),
                    new UserListResponse.PageInfo(0, 20, 2, 1, false, false)
            );

            when(userManagementService.getUsers(eq(0), eq(20), isNull(), isNull()))
                    .thenReturn(Mono.just(response));

            // when & then
            StepVerifier.create(controller.getUsers(0, 20, null, null))
                    .assertNext(result -> {
                        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
                        assertThat(result.getBody()).isNotNull();
                        assertThat(result.getBody().isSuccess()).isTrue();
                        assertThat(result.getBody().getData().users()).hasSize(2);
                    })
                    .verifyComplete();
        }

        @Test
        @DisplayName("상태 필터로 사용자 목록 조회")
        void shouldGetUsersWithStatusFilter() {
            // given
            UserListResponse response = new UserListResponse(
                    List.of(new UserListResponse.UserItem(1L, "user1@test.com", "유저1", null, "EMAIL", "SUSPENDED", Instant.now())),
                    new UserListResponse.PageInfo(0, 20, 1, 1, false, false)
            );

            when(userManagementService.getUsers(eq(0), eq(20), eq("SUSPENDED"), isNull()))
                    .thenReturn(Mono.just(response));

            // when & then
            StepVerifier.create(controller.getUsers(0, 20, "SUSPENDED", null))
                    .assertNext(result -> {
                        assertThat(result.getBody().getData().users().get(0).status()).isEqualTo("SUSPENDED");
                    })
                    .verifyComplete();
        }

        @Test
        @DisplayName("검색어로 사용자 목록 조회")
        void shouldGetUsersWithSearchKeyword() {
            // given
            UserListResponse response = new UserListResponse(
                    List.of(new UserListResponse.UserItem(1L, "test@test.com", "테스트유저", null, "EMAIL", "ACTIVE", Instant.now())),
                    new UserListResponse.PageInfo(0, 20, 1, 1, false, false)
            );

            when(userManagementService.getUsers(eq(0), eq(20), isNull(), eq("test")))
                    .thenReturn(Mono.just(response));

            // when & then
            StepVerifier.create(controller.getUsers(0, 20, null, "test"))
                    .assertNext(result -> {
                        assertThat(result.getBody().getData().users().get(0).email()).contains("test");
                    })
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
            UserDetailResponse response = new UserDetailResponse(
                    userId, "user@test.com", "테스트유저", null, "EMAIL", "ACTIVE",
                    Instant.now(), 10L, null
            );

            when(userManagementService.getUserById(userId))
                    .thenReturn(Mono.just(response));

            // when & then
            StepVerifier.create(controller.getUserById(userId))
                    .assertNext(result -> {
                        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
                        assertThat(result.getBody().getData().id()).isEqualTo(userId);
                        assertThat(result.getBody().getData().reviewCount()).isEqualTo(10L);
                    })
                    .verifyComplete();
        }

        @Test
        @DisplayName("존재하지 않는 사용자 조회 시 에러")
        void shouldThrowErrorWhenUserNotFound() {
            // given
            long userId = 999L;
            when(userManagementService.getUserById(userId))
                    .thenReturn(Mono.error(new BusinessException(ErrorCode.USER_NOT_FOUND)));

            // when & then
            StepVerifier.create(controller.getUserById(userId))
                    .expectError(BusinessException.class)
                    .verify();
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
            UserStatusChangeRequest request = new UserStatusChangeRequest("SUSPENDED", "정책 위반");
            UserDetailResponse response = new UserDetailResponse(
                    userId, "user@test.com", "테스트유저", null, "EMAIL", "SUSPENDED",
                    Instant.now(), null, null
            );

            when(userManagementService.updateUserStatus(eq(userId), eq("SUSPENDED"), eq("정책 위반"), anyLong()))
                    .thenReturn(Mono.just(response));

            // when & then
            StepVerifier.create(controller.updateUserStatus(userId, request, null))
                    .assertNext(result -> {
                        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
                        assertThat(result.getBody().getData().status()).isEqualTo("SUSPENDED");
                    })
                    .verifyComplete();
        }

        @Test
        @DisplayName("사용자 상태 변경 실패")
        void shouldThrowErrorWhenUpdateFails() {
            // given
            long userId = 999L;
            UserStatusChangeRequest request = new UserStatusChangeRequest("SUSPENDED", null);

            when(userManagementService.updateUserStatus(eq(userId), eq("SUSPENDED"), isNull(), anyLong()))
                    .thenReturn(Mono.error(new BusinessException(ErrorCode.USER_NOT_FOUND)));

            // when & then
            StepVerifier.create(controller.updateUserStatus(userId, request, null))
                    .expectError(BusinessException.class)
                    .verify();
        }
    }
}
