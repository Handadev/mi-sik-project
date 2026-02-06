package org.mesik.restaurant.grpc;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.common.grpc.PageRequest;
import org.mesik.restaurant.domain.document.Restaurant;
import org.mesik.restaurant.domain.document.Score;
import org.mesik.restaurant.domain.enums.Province;
import org.mesik.restaurant.domain.enums.RibbonType;
import org.mesik.restaurant.repository.RestaurantRepository;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("RestaurantServiceGrpcServer 테스트")
class RestaurantServiceGrpcServerTest {

    @Mock
    private RestaurantRepository restaurantRepository;

    @Mock
    private ReactiveMongoTemplate mongoTemplate;

    private RestaurantServiceGrpcServer grpcServer;

    private Restaurant testRestaurant;
    private Restaurant testRestaurant2;

    @BeforeEach
    void setUp() {
        grpcServer = new RestaurantServiceGrpcServer(restaurantRepository, mongoTemplate);

        testRestaurant = Restaurant.builder()
                .id("restaurant-123")
                .name("맛있는 식당")
                .address("서울특별시 강남구 테헤란로 123")
                .coordinates(new GeoJsonPoint(127.028, 37.498))
                .phone("02-1234-5678")
                .foodTypes(List.of("한식", "국밥"))
                .province(Province.SEOUL)
                .score(Score.builder()
                        .blueRibbonScore(Score.BlueRibbonScore.builder()
                                .ribbonCount(RibbonType.RIBBON_TWO)
                                .build())
                        .build())
                .avgRating(4.5)
                .reviewCount(100L)
                .createdAt(LocalDateTime.of(2024, 1, 15, 10, 30, 0))
                .updatedAt(LocalDateTime.of(2024, 1, 15, 10, 30, 0))
                .build();

        testRestaurant2 = Restaurant.builder()
                .id("restaurant-456")
                .name("더 맛있는 식당")
                .address("서울특별시 서초구 서초대로 456")
                .coordinates(new GeoJsonPoint(127.022, 37.491))
                .phone("02-9876-5432")
                .foodTypes(List.of("일식", "스시"))
                .province(Province.SEOUL)
                .avgRating(4.8)
                .reviewCount(200L)
                .createdAt(LocalDateTime.of(2024, 1, 16, 11, 0, 0))
                .updatedAt(LocalDateTime.of(2024, 1, 16, 11, 0, 0))
                .build();
    }

    @Nested
    @DisplayName("GetRestaurantById")
    class GetRestaurantByIdTest {

        @Test
        @DisplayName("레스토랑 조회 성공")
        void getRestaurantById_success() {
            // given
            RestaurantIdRequest request = RestaurantIdRequest.newBuilder()
                    .setRestaurantId("restaurant-123")
                    .build();

            when(restaurantRepository.findById("restaurant-123")).thenReturn(Mono.just(testRestaurant));

            // when & then
            StepVerifier.create(grpcServer.getRestaurantById(Mono.just(request)))
                    .assertNext(response -> {
                        assertThat(response.getId()).isEqualTo("restaurant-123");
                        assertThat(response.getName()).isEqualTo("맛있는 식당");
                        assertThat(response.getAddress()).isEqualTo("서울특별시 강남구 테헤란로 123");
                        assertThat(response.getPhone()).isEqualTo("02-1234-5678");
                        assertThat(response.getFoodTypesCount()).isEqualTo(2);
                        assertThat(response.getProvince()).isEqualTo("SEOUL");
                    })
                    .verifyComplete();
        }

        @Test
        @DisplayName("레스토랑 미존재 시 빈 응답")
        void getRestaurantById_notFound() {
            // given
            RestaurantIdRequest request = RestaurantIdRequest.newBuilder()
                    .setRestaurantId("non-existent")
                    .build();

            when(restaurantRepository.findById("non-existent")).thenReturn(Mono.empty());

            // when & then
            StepVerifier.create(grpcServer.getRestaurantById(Mono.just(request)))
                    .assertNext(response -> {
                        assertThat(response.getId()).isEmpty();
                    })
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("GetRestaurantsByIds")
    class GetRestaurantsByIdsTest {

        @Test
        @DisplayName("복수 레스토랑 조회 성공")
        void getRestaurantsByIds_success() {
            // given
            RestaurantIdsRequest request = RestaurantIdsRequest.newBuilder()
                    .addAllRestaurantIds(List.of("restaurant-123", "restaurant-456"))
                    .build();

            when(restaurantRepository.findAllById(List.of("restaurant-123", "restaurant-456")))
                    .thenReturn(Flux.just(testRestaurant, testRestaurant2));

            // when & then
            StepVerifier.create(grpcServer.getRestaurantsByIds(Mono.just(request)))
                    .assertNext(response -> {
                        assertThat(response.getRestaurantsCount()).isEqualTo(2);
                        assertThat(response.getRestaurants(0).getId()).isEqualTo("restaurant-123");
                        assertThat(response.getRestaurants(1).getId()).isEqualTo("restaurant-456");
                    })
                    .verifyComplete();
        }

        @Test
        @DisplayName("빈 ID 목록 시 빈 응답")
        void getRestaurantsByIds_emptyIds() {
            // given
            RestaurantIdsRequest request = RestaurantIdsRequest.newBuilder().build();

            when(restaurantRepository.findAllById(List.of())).thenReturn(Flux.empty());

            // when & then
            StepVerifier.create(grpcServer.getRestaurantsByIds(Mono.just(request)))
                    .assertNext(response -> {
                        assertThat(response.getRestaurantsCount()).isEqualTo(0);
                    })
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("ExistsRestaurant")
    class ExistsRestaurantTest {

        @Test
        @DisplayName("레스토랑 존재 확인 - 존재함")
        void existsRestaurant_exists() {
            // given
            RestaurantIdRequest request = RestaurantIdRequest.newBuilder()
                    .setRestaurantId("restaurant-123")
                    .build();

            when(restaurantRepository.existsById("restaurant-123")).thenReturn(Mono.just(true));

            // when & then
            StepVerifier.create(grpcServer.existsRestaurant(Mono.just(request)))
                    .assertNext(response -> {
                        assertThat(response.getExists()).isTrue();
                    })
                    .verifyComplete();
        }

        @Test
        @DisplayName("레스토랑 존재 확인 - 존재하지 않음")
        void existsRestaurant_notExists() {
            // given
            RestaurantIdRequest request = RestaurantIdRequest.newBuilder()
                    .setRestaurantId("non-existent")
                    .build();

            when(restaurantRepository.existsById("non-existent")).thenReturn(Mono.just(false));

            // when & then
            StepVerifier.create(grpcServer.existsRestaurant(Mono.just(request)))
                    .assertNext(response -> {
                        assertThat(response.getExists()).isFalse();
                    })
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("GetRestaurantStats")
    class GetRestaurantStatsTest {

        @Test
        @DisplayName("레스토랑 통계 조회 성공")
        void getRestaurantStats_success() {
            // given
            RestaurantIdRequest request = RestaurantIdRequest.newBuilder()
                    .setRestaurantId("restaurant-123")
                    .build();

            when(restaurantRepository.findById("restaurant-123")).thenReturn(Mono.just(testRestaurant));

            // when & then
            StepVerifier.create(grpcServer.getRestaurantStats(Mono.just(request)))
                    .assertNext(response -> {
                        assertThat(response.getRestaurantId()).isEqualTo("restaurant-123");
                        assertThat(response.getReviewCount()).isEqualTo(100);
                        assertThat(response.getAverageRating()).isEqualTo(4.5);
                    })
                    .verifyComplete();
        }

        @Test
        @DisplayName("레스토랑 미존재 시 빈 통계")
        void getRestaurantStats_notFound() {
            // given
            RestaurantIdRequest request = RestaurantIdRequest.newBuilder()
                    .setRestaurantId("non-existent")
                    .build();

            when(restaurantRepository.findById("non-existent")).thenReturn(Mono.empty());

            // when & then
            StepVerifier.create(grpcServer.getRestaurantStats(Mono.just(request)))
                    .assertNext(response -> {
                        assertThat(response.getRestaurantId()).isEqualTo("non-existent");
                        assertThat(response.getReviewCount()).isEqualTo(0);
                        assertThat(response.getAverageRating()).isEqualTo(0.0);
                    })
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("GetRestaurantCountByProvince")
    class GetRestaurantCountByProvinceTest {

        @Test
        @DisplayName("지역별 레스토랑 수 조회")
        void getRestaurantCountByProvince_success() {
            // given
            EmptyRequest request = EmptyRequest.newBuilder().build();

            when(restaurantRepository.findAll())
                    .thenReturn(Flux.just(testRestaurant, testRestaurant2));

            // when & then
            StepVerifier.create(grpcServer.getRestaurantCountByProvince(Mono.just(request)))
                    .assertNext(response -> {
                        assertThat(response.getTotalCount()).isEqualTo(2);
                        assertThat(response.getProvinceCountsCount()).isGreaterThan(0);
                    })
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("ListRestaurants")
    class ListRestaurantsTest {

        @Test
        @DisplayName("레스토랑 목록 조회 - 페이지네이션")
        void listRestaurants_withPagination() {
            // given
            ListRestaurantsRequest request = ListRestaurantsRequest.newBuilder()
                    .setPage(PageRequest.newBuilder()
                            .setPage(0)
                            .setSize(10)
                            .build())
                    .build();

            when(restaurantRepository.findAll()).thenReturn(Flux.just(testRestaurant, testRestaurant2));
            when(restaurantRepository.count()).thenReturn(Mono.just(2L));

            // when & then
            StepVerifier.create(grpcServer.listRestaurants(Mono.just(request)))
                    .assertNext(response -> {
                        assertThat(response.getRestaurantsCount()).isEqualTo(2);
                        assertThat(response.getPageInfo().getTotalElements()).isEqualTo(2);
                    })
                    .verifyComplete();
        }

        @Test
        @DisplayName("레스토랑 목록 조회 - 지역 필터")
        void listRestaurants_withProvinceFilter() {
            // given
            ListRestaurantsRequest request = ListRestaurantsRequest.newBuilder()
                    .setPage(PageRequest.newBuilder()
                            .setPage(0)
                            .setSize(10)
                            .build())
                    .setProvinceFilter("SEOUL")
                    .build();

            when(restaurantRepository.findByProvince(Province.SEOUL))
                    .thenReturn(Flux.just(testRestaurant, testRestaurant2));

            // when & then
            StepVerifier.create(grpcServer.listRestaurants(Mono.just(request)))
                    .assertNext(response -> {
                        assertThat(response.getRestaurantsCount()).isEqualTo(2);
                        assertThat(response.getRestaurants(0).getProvince()).isEqualTo("SEOUL");
                    })
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("UpdateRestaurantStatus")
    class UpdateRestaurantStatusTest {

        @Test
        @DisplayName("레스토랑 상태 변경은 현재 미구현")
        void updateRestaurantStatus_notImplemented() {
            // given
            UpdateRestaurantStatusRequest request = UpdateRestaurantStatusRequest.newBuilder()
                    .setRestaurantId("restaurant-123")
                    .setStatus("INACTIVE")
                    .setReason("영업 종료")
                    .setAdminId(100L)
                    .build();

            // when & then
            StepVerifier.create(grpcServer.updateRestaurantStatus(Mono.just(request)))
                    .assertNext(response -> {
                        assertThat(response.getSuccess()).isFalse();
                        assertThat(response.getMessage()).contains("미구현");
                    })
                    .verifyComplete();
        }
    }
}
