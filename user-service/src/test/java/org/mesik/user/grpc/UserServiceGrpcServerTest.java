package org.mesik.user.grpc;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.common.grpc.PageRequest;
import org.mesik.user.domain.entity.User;
import org.mesik.user.domain.enums.AuthProvider;
import org.mesik.user.domain.enums.UserStatus;
import org.mesik.user.repository.UserRepository;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserServiceGrpcServer 테스트")
class UserServiceGrpcServerTest {

    @Mock
    private UserRepository userRepository;

    private UserServiceGrpcServer grpcServer;

    private User testUser;
    private User testUser2;

    @BeforeEach
    void setUp() {
        grpcServer = new UserServiceGrpcServer(userRepository);

        testUser = User.builder()
                .id(1L)
                .email("test@example.com")
                .nickname("테스트유저")
                .profileImageUrl("https://example.com/image.jpg")
                .provider(AuthProvider.LOCAL)
                .status(UserStatus.ACTIVE)
                .createdAt(LocalDateTime.of(2024, 1, 15, 10, 30, 0))
                .updatedAt(LocalDateTime.of(2024, 1, 15, 10, 30, 0))
                .build();

        testUser2 = User.builder()
                .id(2L)
                .email("test2@example.com")
                .nickname("테스트유저2")
                .profileImageUrl(null)
                .provider(AuthProvider.GOOGLE)
                .status(UserStatus.ACTIVE)
                .createdAt(LocalDateTime.of(2024, 1, 16, 11, 0, 0))
                .updatedAt(LocalDateTime.of(2024, 1, 16, 11, 0, 0))
                .build();
    }

    @Nested
    @DisplayName("GetUserById")
    class GetUserByIdTest {

        @Test
        @DisplayName("사용자 조회 성공")
        void getUserById_success() {
            // given
            UserIdRequest request = UserIdRequest.newBuilder()
                    .setUserId(1L)
                    .build();

            when(userRepository.findById(1L)).thenReturn(Mono.just(testUser));

            // when & then
            StepVerifier.create(grpcServer.getUserById(Mono.just(request)))
                    .assertNext(response -> {
                        assertThat(response.getId()).isEqualTo(1L);
                        assertThat(response.getEmail()).isEqualTo("test@example.com");
                        assertThat(response.getNickname()).isEqualTo("테스트유저");
                        assertThat(response.getProfileImageUrl()).isEqualTo("https://example.com/image.jpg");
                        assertThat(response.getProvider()).isEqualTo("LOCAL");
                        assertThat(response.getStatus()).isEqualTo("ACTIVE");
                    })
                    .verifyComplete();
        }

        @Test
        @DisplayName("사용자 미존재 시 빈 응답 반환")
        void getUserById_notFound() {
            // given
            UserIdRequest request = UserIdRequest.newBuilder()
                    .setUserId(999L)
                    .build();

            when(userRepository.findById(999L)).thenReturn(Mono.empty());

            // when & then
            StepVerifier.create(grpcServer.getUserById(Mono.just(request)))
                    .assertNext(response -> {
                        assertThat(response.getId()).isEqualTo(0);
                    })
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("GetUsersByIds")
    class GetUsersByIdsTest {

        @Test
        @DisplayName("복수 사용자 조회 성공")
        void getUsersByIds_success() {
            // given
            UserIdsRequest request = UserIdsRequest.newBuilder()
                    .addAllUserIds(List.of(1L, 2L))
                    .build();

            when(userRepository.findAllById(List.of(1L, 2L)))
                    .thenReturn(Flux.just(testUser, testUser2));

            // when & then
            StepVerifier.create(grpcServer.getUsersByIds(Mono.just(request)))
                    .assertNext(response -> {
                        assertThat(response.getUsersCount()).isEqualTo(2);
                        assertThat(response.getUsers(0).getId()).isEqualTo(1L);
                        assertThat(response.getUsers(1).getId()).isEqualTo(2L);
                    })
                    .verifyComplete();
        }

        @Test
        @DisplayName("빈 ID 목록 시 빈 응답 반환")
        void getUsersByIds_emptyIds() {
            // given
            UserIdsRequest request = UserIdsRequest.newBuilder().build();

            when(userRepository.findAllById(List.of())).thenReturn(Flux.empty());

            // when & then
            StepVerifier.create(grpcServer.getUsersByIds(Mono.just(request)))
                    .assertNext(response -> {
                        assertThat(response.getUsersCount()).isEqualTo(0);
                    })
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("ValidateUser")
    class ValidateUserTest {

        @Test
        @DisplayName("활성 사용자 검증 성공")
        void validateUser_active() {
            // given
            ValidateUserRequest request = ValidateUserRequest.newBuilder()
                    .setUserId(1L)
                    .build();

            when(userRepository.findById(1L)).thenReturn(Mono.just(testUser));

            // when & then
            StepVerifier.create(grpcServer.validateUser(Mono.just(request)))
                    .assertNext(response -> {
                        assertThat(response.getValid()).isTrue();
                        assertThat(response.getStatus()).isEqualTo("ACTIVE");
                    })
                    .verifyComplete();
        }

        @Test
        @DisplayName("정지된 사용자 검증")
        void validateUser_suspended() {
            // given
            User suspendedUser = testUser.toBuilder()
                    .status(UserStatus.SUSPENDED)
                    .build();

            ValidateUserRequest request = ValidateUserRequest.newBuilder()
                    .setUserId(1L)
                    .build();

            when(userRepository.findById(1L)).thenReturn(Mono.just(suspendedUser));

            // when & then
            StepVerifier.create(grpcServer.validateUser(Mono.just(request)))
                    .assertNext(response -> {
                        assertThat(response.getValid()).isFalse();
                        assertThat(response.getStatus()).isEqualTo("SUSPENDED");
                    })
                    .verifyComplete();
        }

        @Test
        @DisplayName("삭제된 사용자 검증")
        void validateUser_deleted() {
            // given
            User deletedUser = testUser.toBuilder()
                    .status(UserStatus.DELETED)
                    .build();

            ValidateUserRequest request = ValidateUserRequest.newBuilder()
                    .setUserId(1L)
                    .build();

            when(userRepository.findById(1L)).thenReturn(Mono.just(deletedUser));

            // when & then
            StepVerifier.create(grpcServer.validateUser(Mono.just(request)))
                    .assertNext(response -> {
                        assertThat(response.getValid()).isFalse();
                        assertThat(response.getStatus()).isEqualTo("DELETED");
                    })
                    .verifyComplete();
        }

        @Test
        @DisplayName("사용자 미존재 시 유효하지 않음")
        void validateUser_notFound() {
            // given
            ValidateUserRequest request = ValidateUserRequest.newBuilder()
                    .setUserId(999L)
                    .build();

            when(userRepository.findById(999L)).thenReturn(Mono.empty());

            // when & then
            StepVerifier.create(grpcServer.validateUser(Mono.just(request)))
                    .assertNext(response -> {
                        assertThat(response.getValid()).isFalse();
                        assertThat(response.getStatus()).isEmpty();
                    })
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("ExistsUser")
    class ExistsUserTest {

        @Test
        @DisplayName("사용자 존재 확인 - 존재함")
        void existsUser_exists() {
            // given
            UserIdRequest request = UserIdRequest.newBuilder()
                    .setUserId(1L)
                    .build();

            when(userRepository.existsById(1L)).thenReturn(Mono.just(true));

            // when & then
            StepVerifier.create(grpcServer.existsUser(Mono.just(request)))
                    .assertNext(response -> {
                        assertThat(response.getExists()).isTrue();
                    })
                    .verifyComplete();
        }

        @Test
        @DisplayName("사용자 존재 확인 - 존재하지 않음")
        void existsUser_notExists() {
            // given
            UserIdRequest request = UserIdRequest.newBuilder()
                    .setUserId(999L)
                    .build();

            when(userRepository.existsById(999L)).thenReturn(Mono.just(false));

            // when & then
            StepVerifier.create(grpcServer.existsUser(Mono.just(request)))
                    .assertNext(response -> {
                        assertThat(response.getExists()).isFalse();
                    })
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("ListUsers")
    class ListUsersTest {

        @Test
        @DisplayName("페이지네이션으로 사용자 목록 조회")
        void listUsers_withPagination() {
            // given
            ListUsersRequest request = ListUsersRequest.newBuilder()
                    .setPage(PageRequest.newBuilder()
                            .setPage(0)
                            .setSize(10)
                            .build())
                    .build();

            when(userRepository.findAll()).thenReturn(Flux.just(testUser, testUser2));
            when(userRepository.count()).thenReturn(Mono.just(2L));

            // when & then
            StepVerifier.create(grpcServer.listUsers(Mono.just(request)))
                    .assertNext(response -> {
                        assertThat(response.getUsersCount()).isEqualTo(2);
                        assertThat(response.getPageInfo().getTotalElements()).isEqualTo(2);
                        assertThat(response.getPageInfo().getTotalPages()).isEqualTo(1);
                    })
                    .verifyComplete();
        }

        @Test
        @DisplayName("상태 필터로 사용자 목록 조회")
        void listUsers_withStatusFilter() {
            // given
            ListUsersRequest request = ListUsersRequest.newBuilder()
                    .setPage(PageRequest.newBuilder()
                            .setPage(0)
                            .setSize(10)
                            .build())
                    .setStatusFilter("ACTIVE")
                    .build();

            when(userRepository.findByStatus(UserStatus.ACTIVE))
                    .thenReturn(Flux.just(testUser, testUser2));
            when(userRepository.countByStatus(UserStatus.ACTIVE))
                    .thenReturn(Mono.just(2L));

            // when & then
            StepVerifier.create(grpcServer.listUsers(Mono.just(request)))
                    .assertNext(response -> {
                        assertThat(response.getUsersCount()).isEqualTo(2);
                        assertThat(response.getUsers(0).getStatus()).isEqualTo("ACTIVE");
                    })
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("UpdateUserStatus")
    class UpdateUserStatusTest {

        @Test
        @DisplayName("사용자 상태 변경 성공")
        void updateUserStatus_success() {
            // given
            UpdateUserStatusRequest request = UpdateUserStatusRequest.newBuilder()
                    .setUserId(1L)
                    .setStatus("SUSPENDED")
                    .setReason("규정 위반")
                    .setAdminId(100L)
                    .build();

            User updatedUser = testUser.toBuilder()
                    .status(UserStatus.SUSPENDED)
                    .build();

            when(userRepository.findById(1L)).thenReturn(Mono.just(testUser));
            when(userRepository.save(any(User.class))).thenReturn(Mono.just(updatedUser));

            // when & then
            StepVerifier.create(grpcServer.updateUserStatus(Mono.just(request)))
                    .assertNext(response -> {
                        assertThat(response.getSuccess()).isTrue();
                        assertThat(response.getMessage()).contains("상태가 변경되었습니다");
                        assertThat(response.getUser().getStatus()).isEqualTo("SUSPENDED");
                    })
                    .verifyComplete();
        }

        @Test
        @DisplayName("사용자 미존재 시 실패")
        void updateUserStatus_notFound() {
            // given
            UpdateUserStatusRequest request = UpdateUserStatusRequest.newBuilder()
                    .setUserId(999L)
                    .setStatus("SUSPENDED")
                    .setReason("규정 위반")
                    .setAdminId(100L)
                    .build();

            when(userRepository.findById(999L)).thenReturn(Mono.empty());

            // when & then
            StepVerifier.create(grpcServer.updateUserStatus(Mono.just(request)))
                    .assertNext(response -> {
                        assertThat(response.getSuccess()).isFalse();
                        assertThat(response.getMessage()).contains("사용자를 찾을 수 없습니다");
                    })
                    .verifyComplete();
        }

        @Test
        @DisplayName("유효하지 않은 상태 값 처리")
        void updateUserStatus_invalidStatus() {
            // given
            UpdateUserStatusRequest request = UpdateUserStatusRequest.newBuilder()
                    .setUserId(1L)
                    .setStatus("INVALID_STATUS")
                    .setReason("테스트")
                    .setAdminId(100L)
                    .build();

            when(userRepository.findById(1L)).thenReturn(Mono.just(testUser));

            // when & then
            StepVerifier.create(grpcServer.updateUserStatus(Mono.just(request)))
                    .assertNext(response -> {
                        assertThat(response.getSuccess()).isFalse();
                        assertThat(response.getMessage()).contains("유효하지 않은 상태");
                    })
                    .verifyComplete();
        }
    }
}
