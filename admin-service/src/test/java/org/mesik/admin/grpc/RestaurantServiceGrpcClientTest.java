package org.mesik.admin.grpc;

import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.restaurant.grpc.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RestaurantServiceGrpcClientTest {

    @Mock
    private ReactorRestaurantServiceGrpc.ReactorRestaurantServiceStub reactorStub;

    private RestaurantServiceGrpcClient grpcClient;

    @BeforeEach
    void setUp() {
        grpcClient = new RestaurantServiceGrpcClient(reactorStub);
    }

    @Nested
    @DisplayName("getRestaurantById")
    class GetRestaurantByIdTest {

        @Test
        @DisplayName("레스토랑 ID로 조회 성공")
        void shouldGetRestaurantByIdSuccessfully() {
            // given
            String restaurantId = "rest-123";
            RestaurantResponse expectedResponse = RestaurantResponse.newBuilder()
                    .setId(restaurantId)
                    .setName("테스트 레스토랑")
                    .setAddress("서울시 강남구")
                    .setProvince("서울")
                    .build();

            when(reactorStub.getRestaurantById(any(Mono.class)))
                    .thenReturn(Mono.just(expectedResponse));

            // when & then
            StepVerifier.create(grpcClient.getRestaurantById(restaurantId))
                    .expectNextMatches(response ->
                            response.getId().equals(restaurantId) &&
                            response.getName().equals("테스트 레스토랑"))
                    .verifyComplete();
        }

        @Test
        @DisplayName("존재하지 않는 레스토랑 조회 시 에러")
        void shouldThrowErrorWhenRestaurantNotFound() {
            // given
            String restaurantId = "not-exist";
            when(reactorStub.getRestaurantById(any(Mono.class)))
                    .thenReturn(Mono.error(new StatusRuntimeException(Status.NOT_FOUND)));

            // when & then
            StepVerifier.create(grpcClient.getRestaurantById(restaurantId))
                    .expectError(StatusRuntimeException.class)
                    .verify();
        }
    }

    @Nested
    @DisplayName("getRestaurantsByIds")
    class GetRestaurantsByIdsTest {

        @Test
        @DisplayName("여러 레스토랑 ID로 조회 성공")
        void shouldGetRestaurantsByIdsSuccessfully() {
            // given
            List<String> restaurantIds = List.of("rest-1", "rest-2", "rest-3");
            RestaurantsResponse expectedResponse = RestaurantsResponse.newBuilder()
                    .addRestaurants(RestaurantResponse.newBuilder().setId("rest-1").setName("레스토랑1").build())
                    .addRestaurants(RestaurantResponse.newBuilder().setId("rest-2").setName("레스토랑2").build())
                    .addRestaurants(RestaurantResponse.newBuilder().setId("rest-3").setName("레스토랑3").build())
                    .build();

            when(reactorStub.getRestaurantsByIds(any(Mono.class)))
                    .thenReturn(Mono.just(expectedResponse));

            // when & then
            StepVerifier.create(grpcClient.getRestaurantsByIds(restaurantIds))
                    .expectNextMatches(response ->
                            response.getRestaurantsCount() == 3 &&
                            response.getRestaurants(0).getId().equals("rest-1"))
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("existsRestaurant")
    class ExistsRestaurantTest {

        @Test
        @DisplayName("존재하는 레스토랑 확인")
        void shouldReturnTrueForExistingRestaurant() {
            // given
            String restaurantId = "rest-123";
            ExistsRestaurantResponse expectedResponse = ExistsRestaurantResponse.newBuilder()
                    .setExists(true)
                    .build();

            when(reactorStub.existsRestaurant(any(Mono.class)))
                    .thenReturn(Mono.just(expectedResponse));

            // when & then
            StepVerifier.create(grpcClient.existsRestaurant(restaurantId))
                    .expectNext(true)
                    .verifyComplete();
        }

        @Test
        @DisplayName("존재하지 않는 레스토랑 확인")
        void shouldReturnFalseForNonExistingRestaurant() {
            // given
            String restaurantId = "not-exist";
            ExistsRestaurantResponse expectedResponse = ExistsRestaurantResponse.newBuilder()
                    .setExists(false)
                    .build();

            when(reactorStub.existsRestaurant(any(Mono.class)))
                    .thenReturn(Mono.just(expectedResponse));

            // when & then
            StepVerifier.create(grpcClient.existsRestaurant(restaurantId))
                    .expectNext(false)
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("getRestaurantStats")
    class GetRestaurantStatsTest {

        @Test
        @DisplayName("레스토랑 통계 조회 성공")
        void shouldGetRestaurantStatsSuccessfully() {
            // given
            String restaurantId = "rest-123";
            RestaurantStatsResponse expectedResponse = RestaurantStatsResponse.newBuilder()
                    .setRestaurantId(restaurantId)
                    .setReviewCount(150)
                    .setAverageRating(4.5)
                    .setFavoriteCount(200)
                    .build();

            when(reactorStub.getRestaurantStats(any(Mono.class)))
                    .thenReturn(Mono.just(expectedResponse));

            // when & then
            StepVerifier.create(grpcClient.getRestaurantStats(restaurantId))
                    .expectNextMatches(response ->
                            response.getRestaurantId().equals(restaurantId) &&
                            response.getReviewCount() == 150 &&
                            response.getAverageRating() == 4.5)
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("getRestaurantCountByProvince")
    class GetRestaurantCountByProvinceTest {

        @Test
        @DisplayName("지역별 레스토랑 수 조회 성공")
        void shouldGetRestaurantCountByProvinceSuccessfully() {
            // given
            ProvinceCountResponse expectedResponse = ProvinceCountResponse.newBuilder()
                    .addProvinceCounts(ProvinceCount.newBuilder().setProvince("서울").setCount(1000).build())
                    .addProvinceCounts(ProvinceCount.newBuilder().setProvince("경기").setCount(800).build())
                    .setTotalCount(1800)
                    .build();

            when(reactorStub.getRestaurantCountByProvince(any(Mono.class)))
                    .thenReturn(Mono.just(expectedResponse));

            // when & then
            StepVerifier.create(grpcClient.getRestaurantCountByProvince())
                    .expectNextMatches(response ->
                            response.getTotalCount() == 1800 &&
                            response.getProvinceCountsCount() == 2)
                    .verifyComplete();
        }
    }
}
