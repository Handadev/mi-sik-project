package org.mesik.adminstatisticsagent.grpc;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.user.grpc.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserGrpcClientTest {

    @Mock
    private ReactorUserServiceGrpc.ReactorUserServiceStub reactorStub;

    private UserGrpcClient userGrpcClient;

    @BeforeEach
    void setUp() {
        userGrpcClient = new UserGrpcClient(reactorStub);
    }

    @Test
    @DisplayName("사용자 정보를 ID로 조회할 수 있다")
    void shouldGetUserById() {
        // given
        long userId = 123L;
        UserResponse expectedResponse = UserResponse.newBuilder()
                .setId(userId)
                .setNickname("테스트유저")
                .build();

        when(reactorStub.getUserById(any(Mono.class)))
                .thenReturn(Mono.just(expectedResponse));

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
        UsersResponse expectedResponse = UsersResponse.newBuilder()
                .addUsers(UserResponse.newBuilder().setId(1L).build())
                .addUsers(UserResponse.newBuilder().setId(2L).build())
                .addUsers(UserResponse.newBuilder().setId(3L).build())
                .build();

        when(reactorStub.getUsersByIds(any(Mono.class)))
                .thenReturn(Mono.just(expectedResponse));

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
        ExistsUserResponse expectedResponse = ExistsUserResponse.newBuilder()
                .setExists(true)
                .build();

        when(reactorStub.existsUser(any(Mono.class)))
                .thenReturn(Mono.just(expectedResponse));

        // when & then
        StepVerifier.create(userGrpcClient.existsUser(userId))
                .assertNext(exists -> {
                    assertThat(exists).isTrue();
                })
                .verifyComplete();
    }
}
