package org.mesik.adminstatisticsagent.grpc;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.restaurant.grpc.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RestaurantGrpcClientTest {

    @Mock
    private ReactorRestaurantServiceGrpc.ReactorRestaurantServiceStub reactorStub;

    private RestaurantGrpcClient restaurantGrpcClient;

    @BeforeEach
    void setUp() {
        restaurantGrpcClient = new RestaurantGrpcClient(reactorStub);
    }

    @Test
    @DisplayName("레스토랑 정보를 ID로 조회할 수 있다")
    void shouldGetRestaurantById() {
        // given
        String restaurantId = "rest-123";
        RestaurantResponse expectedResponse = RestaurantResponse.newBuilder()
                .setId(restaurantId)
                .setName("테스트 레스토랑")
                .build();

        when(reactorStub.getRestaurantById(any(Mono.class)))
                .thenReturn(Mono.just(expectedResponse));

        // when & then
        StepVerifier.create(restaurantGrpcClient.getRestaurantById(restaurantId))
                .assertNext(response -> {
                    assertThat(response.getId()).isEqualTo(restaurantId);
                    assertThat(response.getName()).isEqualTo("테스트 레스토랑");
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("여러 레스토랑 정보를 ID 목록으로 조회할 수 있다")
    void shouldGetRestaurantsByIds() {
        // given
        List<String> restaurantIds = List.of("rest-1", "rest-2", "rest-3");
        RestaurantsResponse expectedResponse = RestaurantsResponse.newBuilder()
                .addRestaurants(RestaurantResponse.newBuilder().setId("rest-1").build())
                .addRestaurants(RestaurantResponse.newBuilder().setId("rest-2").build())
                .addRestaurants(RestaurantResponse.newBuilder().setId("rest-3").build())
                .build();

        when(reactorStub.getRestaurantsByIds(any(Mono.class)))
                .thenReturn(Mono.just(expectedResponse));

        // when & then
        StepVerifier.create(restaurantGrpcClient.getRestaurantsByIds(restaurantIds))
                .assertNext(response -> {
                    assertThat(response.getRestaurantsCount()).isEqualTo(3);
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("레스토랑 통계를 조회할 수 있다")
    void shouldGetRestaurantStats() {
        // given
        String restaurantId = "rest-123";
        RestaurantStatsResponse expectedResponse = RestaurantStatsResponse.newBuilder()
                .setRestaurantId(restaurantId)
                .setReviewCount(100)
                .setAverageRating(4.5)
                .build();

        when(reactorStub.getRestaurantStats(any(Mono.class)))
                .thenReturn(Mono.just(expectedResponse));

        // when & then
        StepVerifier.create(restaurantGrpcClient.getRestaurantStats(restaurantId))
                .assertNext(response -> {
                    assertThat(response.getRestaurantId()).isEqualTo(restaurantId);
                    assertThat(response.getReviewCount()).isEqualTo(100);
                    assertThat(response.getAverageRating()).isEqualTo(4.5);
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("지역별 레스토랑 수를 조회할 수 있다")
    void shouldGetRestaurantCountByProvince() {
        // given
        ProvinceCountResponse expectedResponse = ProvinceCountResponse.newBuilder()
                .addProvinceCounts(ProvinceCount.newBuilder().setProvince("서울").setCount(1000).build())
                .addProvinceCounts(ProvinceCount.newBuilder().setProvince("경기").setCount(800).build())
                .setTotalCount(1800)
                .build();

        when(reactorStub.getRestaurantCountByProvince(any(Mono.class)))
                .thenReturn(Mono.just(expectedResponse));

        // when & then
        StepVerifier.create(restaurantGrpcClient.getRestaurantCountByProvince())
                .assertNext(response -> {
                    assertThat(response.getTotalCount()).isEqualTo(1800);
                    assertThat(response.getProvinceCountsCount()).isEqualTo(2);
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("레스토랑 존재 여부를 확인할 수 있다")
    void shouldCheckRestaurantExists() {
        // given
        String restaurantId = "rest-123";
        ExistsRestaurantResponse expectedResponse = ExistsRestaurantResponse.newBuilder()
                .setExists(true)
                .build();

        when(reactorStub.existsRestaurant(any(Mono.class)))
                .thenReturn(Mono.just(expectedResponse));

        // when & then
        StepVerifier.create(restaurantGrpcClient.existsRestaurant(restaurantId))
                .assertNext(exists -> {
                    assertThat(exists).isTrue();
                })
                .verifyComplete();
    }
}
