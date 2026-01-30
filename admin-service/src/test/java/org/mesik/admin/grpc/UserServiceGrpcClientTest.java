package org.mesik.admin.grpc;

import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.user.grpc.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceGrpcClientTest {

    @Mock
    private ReactorUserServiceGrpc.ReactorUserServiceStub reactorStub;

    private UserServiceGrpcClient grpcClient;

    @BeforeEach
    void setUp() {
        grpcClient = new UserServiceGrpcClient(reactorStub);
    }

    @Nested
    @DisplayName("getUserById")
    class GetUserByIdTest {

        @Test
        @DisplayName("사용자 ID로 조회 성공")
        void shouldGetUserByIdSuccessfully() {
            // given
            long userId = 1L;
            UserResponse expectedResponse = UserResponse.newBuilder()
                    .setId(userId)
                    .setEmail("user@test.com")
                    .setNickname("테스트유저")
                    .setStatus("ACTIVE")
                    .build();

            when(reactorStub.getUserById(any(Mono.class)))
                    .thenReturn(Mono.just(expectedResponse));

            // when & then
            StepVerifier.create(grpcClient.getUserById(userId))
                    .expectNextMatches(response ->
                            response.getId() == userId &&
                            response.getEmail().equals("user@test.com") &&
                            response.getNickname().equals("테스트유저"))
                    .verifyComplete();
        }

        @Test
        @DisplayName("존재하지 않는 사용자 조회 시 에러")
        void shouldThrowErrorWhenUserNotFound() {
            // given
            long userId = 999L;
            when(reactorStub.getUserById(any(Mono.class)))
                    .thenReturn(Mono.error(new StatusRuntimeException(Status.NOT_FOUND)));

            // when & then
            StepVerifier.create(grpcClient.getUserById(userId))
                    .expectError(StatusRuntimeException.class)
                    .verify();
        }

        @Test
        @DisplayName("gRPC 서버 불가용 시 에러")
        void shouldHandleUnavailableError() {
            // given
            long userId = 1L;
            when(reactorStub.getUserById(any(Mono.class)))
                    .thenReturn(Mono.error(new StatusRuntimeException(Status.UNAVAILABLE)));

            // when & then
            StepVerifier.create(grpcClient.getUserById(userId))
                    .expectError(StatusRuntimeException.class)
                    .verify();
        }
    }

    @Nested
    @DisplayName("getUsersByIds")
    class GetUsersByIdsTest {

        @Test
        @DisplayName("여러 사용자 ID로 조회 성공")
        void shouldGetUsersByIdsSuccessfully() {
            // given
            List<Long> userIds = List.of(1L, 2L, 3L);
            UsersResponse expectedResponse = UsersResponse.newBuilder()
                    .addUsers(UserResponse.newBuilder().setId(1L).setEmail("user1@test.com").build())
                    .addUsers(UserResponse.newBuilder().setId(2L).setEmail("user2@test.com").build())
                    .addUsers(UserResponse.newBuilder().setId(3L).setEmail("user3@test.com").build())
                    .build();

            when(reactorStub.getUsersByIds(any(Mono.class)))
                    .thenReturn(Mono.just(expectedResponse));

            // when & then
            StepVerifier.create(grpcClient.getUsersByIds(userIds))
                    .expectNextMatches(response ->
                            response.getUsersCount() == 3 &&
                            response.getUsers(0).getId() == 1L)
                    .verifyComplete();
        }

        @Test
        @DisplayName("빈 ID 목록 조회 시 빈 응답")
        void shouldReturnEmptyWhenNoIds() {
            // given
            List<Long> userIds = List.of();
            UsersResponse expectedResponse = UsersResponse.newBuilder().build();

            when(reactorStub.getUsersByIds(any(Mono.class)))
                    .thenReturn(Mono.just(expectedResponse));

            // when & then
            StepVerifier.create(grpcClient.getUsersByIds(userIds))
                    .expectNextMatches(response -> response.getUsersCount() == 0)
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("validateUser")
    class ValidateUserTest {

        @Test
        @DisplayName("유효한 사용자 검증 성공")
        void shouldValidateUserSuccessfully() {
            // given
            long userId = 1L;
            ValidateUserResponse expectedResponse = ValidateUserResponse.newBuilder()
                    .setValid(true)
                    .setStatus("ACTIVE")
                    .build();

            when(reactorStub.validateUser(any(Mono.class)))
                    .thenReturn(Mono.just(expectedResponse));

            // when & then
            StepVerifier.create(grpcClient.validateUser(userId))
                    .expectNextMatches(response ->
                            response.getValid() &&
                            response.getStatus().equals("ACTIVE"))
                    .verifyComplete();
        }

        @Test
        @DisplayName("비활성 사용자 검증")
        void shouldReturnInvalidForInactiveUser() {
            // given
            long userId = 1L;
            ValidateUserResponse expectedResponse = ValidateUserResponse.newBuilder()
                    .setValid(false)
                    .setStatus("INACTIVE")
                    .build();

            when(reactorStub.validateUser(any(Mono.class)))
                    .thenReturn(Mono.just(expectedResponse));

            // when & then
            StepVerifier.create(grpcClient.validateUser(userId))
                    .expectNextMatches(response ->
                            !response.getValid() &&
                            response.getStatus().equals("INACTIVE"))
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("existsUser")
    class ExistsUserTest {

        @Test
        @DisplayName("존재하는 사용자 확인")
        void shouldReturnTrueForExistingUser() {
            // given
            long userId = 1L;
            ExistsUserResponse expectedResponse = ExistsUserResponse.newBuilder()
                    .setExists(true)
                    .build();

            when(reactorStub.existsUser(any(Mono.class)))
                    .thenReturn(Mono.just(expectedResponse));

            // when & then
            StepVerifier.create(grpcClient.existsUser(userId))
                    .expectNext(true)
                    .verifyComplete();
        }

        @Test
        @DisplayName("존재하지 않는 사용자 확인")
        void shouldReturnFalseForNonExistingUser() {
            // given
            long userId = 999L;
            ExistsUserResponse expectedResponse = ExistsUserResponse.newBuilder()
                    .setExists(false)
                    .build();

            when(reactorStub.existsUser(any(Mono.class)))
                    .thenReturn(Mono.just(expectedResponse));

            // when & then
            StepVerifier.create(grpcClient.existsUser(userId))
                    .expectNext(false)
                    .verifyComplete();
        }
    }
}
