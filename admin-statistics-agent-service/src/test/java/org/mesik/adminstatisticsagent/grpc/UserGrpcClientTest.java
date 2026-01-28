package org.mesik.adminstatisticsagent.grpc;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.user.grpc.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import reactor.test.StepVerifier;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class UserGrpcClientTest {

    @Mock
    private UserServiceGrpc.UserServiceBlockingStub blockingStub;

    @Mock
    private UserResponse mockUserResponse;

    @Mock
    private UsersResponse mockUsersResponse;

    @Mock
    private ExistsUserResponse mockExistsUserResponse;

    private UserGrpcClient userGrpcClient;

    @BeforeEach
    void setUp() {
        userGrpcClient = new UserGrpcClient(blockingStub);
    }

    @Test
    @DisplayName("사용자 정보를 ID로 조회할 수 있다")
    void shouldGetUserById() {
        // given
        long userId = 123L;
        when(mockUserResponse.getId()).thenReturn(userId);
        when(mockUserResponse.getNickname()).thenReturn("테스트유저");
        when(blockingStub.getUserById(any(UserIdRequest.class)))
                .thenReturn(mockUserResponse);

        // when & then
        StepVerifier.create(userGrpcClient.getUserById(userId))
                .assertNext(response -> {
                    assertThat(response.getId()).isEqualTo(userId);
                    assertThat(response.getNickname()).isEqualTo("테스트유저");
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("여러 사용자 정보를 ID 목록으로 조회할 수 있다")
    void shouldGetUsersByIds() {
        // given
        List<Long> userIds = List.of(1L, 2L, 3L);
        when(mockUsersResponse.getUsersCount()).thenReturn(3);
        when(blockingStub.getUsersByIds(any(UserIdsRequest.class)))
                .thenReturn(mockUsersResponse);

        // when & then
        StepVerifier.create(userGrpcClient.getUsersByIds(userIds))
                .assertNext(response -> {
                    assertThat(response.getUsersCount()).isEqualTo(3);
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("사용자 존재 여부를 확인할 수 있다")
    void shouldCheckUserExists() {
        // given
        long userId = 123L;
        when(mockExistsUserResponse.getExists()).thenReturn(true);
        when(blockingStub.existsUser(any(UserIdRequest.class)))
                .thenReturn(mockExistsUserResponse);

        // when & then
        StepVerifier.create(userGrpcClient.existsUser(userId))
                .assertNext(exists -> {
                    assertThat(exists).isTrue();
                })
                .verifyComplete();
    }
}
