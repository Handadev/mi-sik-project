package org.mesik.adminstatisticsagent.grpc;

import io.grpc.StatusRuntimeException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.restaurant.grpc.*;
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
class RestaurantGrpcClientTest {

    @Mock
    private RestaurantServiceGrpc.RestaurantServiceBlockingStub blockingStub;

    @Mock
    private RestaurantResponse mockRestaurantResponse;

    @Mock
    private ProvinceCountResponse mockProvinceCountResponse;

    private RestaurantGrpcClient restaurantGrpcClient;

    @BeforeEach
    void setUp() {
        restaurantGrpcClient = new RestaurantGrpcClient(blockingStub);
    }

    @Test
    @DisplayName("레스토랑 정보를 ID로 조회할 수 있다")
    void shouldGetRestaurantById() {
        // given
        String restaurantId = "restaurant-123";
        when(mockRestaurantResponse.getId()).thenReturn(restaurantId);
        when(mockRestaurantResponse.getName()).thenReturn("테스트 맛집");
        when(blockingStub.getRestaurantById(any(RestaurantIdRequest.class)))
                .thenReturn(mockRestaurantResponse);

        // when & then
        StepVerifier.create(restaurantGrpcClient.getRestaurantById(restaurantId))
                .assertNext(response -> {
                    assertThat(response.getId()).isEqualTo(restaurantId);
                    assertThat(response.getName()).isEqualTo("테스트 맛집");
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("지역별 레스토랑 수를 조회할 수 있다")
    void shouldGetRestaurantCountByProvince() {
        // given
        when(mockProvinceCountResponse.getTotalCount()).thenReturn(100L);
        when(blockingStub.getRestaurantCountByProvince(any(EmptyRequest.class)))
                .thenReturn(mockProvinceCountResponse);

        // when & then
        StepVerifier.create(restaurantGrpcClient.getRestaurantCountByProvince())
                .assertNext(response -> {
                    assertThat(response.getTotalCount()).isEqualTo(100L);
                })
                .verifyComplete();
    }
}
