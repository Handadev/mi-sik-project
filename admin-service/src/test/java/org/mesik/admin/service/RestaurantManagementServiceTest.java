package org.mesik.admin.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.admin.grpc.RestaurantServiceGrpcClient;
import org.mesik.common.grpc.PageInfo;
import org.mesik.restaurant.grpc.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RestaurantManagementServiceTest {

    @Mock
    private RestaurantServiceGrpcClient restaurantGrpcClient;

    private RestaurantManagementService restaurantManagementService;

    @BeforeEach
    void setUp() {
        restaurantManagementService = new RestaurantManagementService(restaurantGrpcClient);
    }

    @Nested
    @DisplayName("getRestaurants")
    class GetRestaurantsTest {

        @Test
        @DisplayName("레스토랑 목록 조회 성공")
        void shouldGetRestaurantsSuccessfully() {
            // given
            ListRestaurantsResponse grpcResponse = ListRestaurantsResponse.newBuilder()
                    .addRestaurants(RestaurantResponse.newBuilder()
                            .setId("rest-1")
                            .setName("맛있는 식당")
                            .setProvince("서울")
                            .build())
                    .addRestaurants(RestaurantResponse.newBuilder()
                            .setId("rest-2")
                            .setName("좋은 카페")
                            .setProvince("서울")
                            .build())
                    .setPageInfo(PageInfo.newBuilder()
                            .setPage(0)
                            .setSize(20)
                            .setTotalElements(2)
                            .setTotalPages(1)
                            .build())
                    .build();

            when(restaurantGrpcClient.listRestaurants(eq(0), eq(20), isNull(), isNull(), isNull()))
                    .thenReturn(Mono.just(grpcResponse));

            // when & then
            StepVerifier.create(restaurantManagementService.getRestaurants(0, 20, null, null, null))
                    .expectNextMatches(response ->
                            response.restaurants().size() == 2 &&
                            response.restaurants().get(0).name().equals("맛있는 식당"))
                    .verifyComplete();
        }

        @Test
        @DisplayName("지역 필터로 레스토랑 목록 조회")
        void shouldGetRestaurantsWithProvinceFilter() {
            // given
            ListRestaurantsResponse grpcResponse = ListRestaurantsResponse.newBuilder()
                    .addRestaurants(RestaurantResponse.newBuilder()
                            .setId("rest-1")
                            .setName("부산 맛집")
                            .setProvince("부산")
                            .build())
                    .setPageInfo(PageInfo.newBuilder()
                            .setPage(0)
                            .setSize(20)
                            .setTotalElements(1)
                            .setTotalPages(1)
                            .build())
                    .build();

            when(restaurantGrpcClient.listRestaurants(eq(0), eq(20), isNull(), eq("부산"), isNull()))
                    .thenReturn(Mono.just(grpcResponse));

            // when & then
            StepVerifier.create(restaurantManagementService.getRestaurants(0, 20, null, "부산", null))
                    .expectNextMatches(response ->
                            response.restaurants().size() == 1 &&
                            response.restaurants().get(0).province().equals("부산"))
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("getRestaurantById")
    class GetRestaurantByIdTest {

        @Test
        @DisplayName("레스토랑 상세 조회 성공")
        void shouldGetRestaurantByIdSuccessfully() {
            // given
            String restaurantId = "rest-123";
            RestaurantResponse restaurantResponse = RestaurantResponse.newBuilder()
                    .setId(restaurantId)
                    .setName("테스트 레스토랑")
                    .setAddress("서울시 강남구")
                    .setProvince("서울")
                    .build();

            RestaurantStatsResponse statsResponse = RestaurantStatsResponse.newBuilder()
                    .setRestaurantId(restaurantId)
                    .setReviewCount(100)
                    .setAverageRating(4.5)
                    .setFavoriteCount(50)
                    .build();

            when(restaurantGrpcClient.getRestaurantById(restaurantId))
                    .thenReturn(Mono.just(restaurantResponse));
            when(restaurantGrpcClient.getRestaurantStats(restaurantId))
                    .thenReturn(Mono.just(statsResponse));

            // when & then
            StepVerifier.create(restaurantManagementService.getRestaurantById(restaurantId))
                    .expectNextMatches(response ->
                            response.id().equals(restaurantId) &&
                            response.name().equals("테스트 레스토랑") &&
                            response.reviewCount().equals(100L) &&
                            response.averageRating().equals(4.5))
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("updateRestaurantStatus")
    class UpdateRestaurantStatusTest {

        @Test
        @DisplayName("레스토랑 상태 변경 성공")
        void shouldUpdateRestaurantStatusSuccessfully() {
            // given
            String restaurantId = "rest-123";
            String newStatus = "INACTIVE";
            String reason = "운영 종료";
            long adminId = 100L;

            UpdateRestaurantStatusResponse grpcResponse = UpdateRestaurantStatusResponse.newBuilder()
                    .setSuccess(true)
                    .setMessage("상태가 변경되었습니다")
                    .setRestaurant(RestaurantResponse.newBuilder()
                            .setId(restaurantId)
                            .setName("테스트 레스토랑")
                            .build())
                    .build();

            when(restaurantGrpcClient.updateRestaurantStatus(eq(restaurantId), eq(newStatus), eq(reason), eq(adminId)))
                    .thenReturn(Mono.just(grpcResponse));

            // when & then
            StepVerifier.create(restaurantManagementService.updateRestaurantStatus(restaurantId, newStatus, reason, adminId))
                    .expectNextMatches(response -> response.id().equals(restaurantId))
                    .verifyComplete();
        }

        @Test
        @DisplayName("레스토랑 상태 변경 실패")
        void shouldThrowExceptionWhenUpdateFails() {
            // given
            String restaurantId = "not-exist";
            String newStatus = "INACTIVE";
            long adminId = 100L;

            UpdateRestaurantStatusResponse grpcResponse = UpdateRestaurantStatusResponse.newBuilder()
                    .setSuccess(false)
                    .setMessage("레스토랑을 찾을 수 없습니다")
                    .build();

            when(restaurantGrpcClient.updateRestaurantStatus(eq(restaurantId), eq(newStatus), isNull(), eq(adminId)))
                    .thenReturn(Mono.just(grpcResponse));

            // when & then
            StepVerifier.create(restaurantManagementService.updateRestaurantStatus(restaurantId, newStatus, null, adminId))
                    .expectErrorMatches(e -> e.getMessage().contains("레스토랑을 찾을 수 없습니다"))
                    .verify();
        }
    }
}
