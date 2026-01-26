package org.mesik.restaurant.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mesik.restaurant.domain.document.Restaurant;
import org.mesik.restaurant.domain.document.Score;
import org.mesik.restaurant.domain.enums.ParkingStatus;
import org.mesik.restaurant.domain.enums.Province;
import org.mesik.restaurant.repository.RestaurantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.ApplicationContext;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.data.mongodb.core.index.GeoSpatialIndexType;
import org.springframework.data.mongodb.core.index.GeospatialIndex;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDateTime;
import java.util.List;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
@DisplayName("Nearby API 통합 테스트")
class RestaurantNearbyControllerTest {

    @Container
    @ServiceConnection
    static MongoDBContainer mongoDBContainer = new MongoDBContainer("mongo:7.0");

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private ReactiveMongoTemplate mongoTemplate;

    private WebTestClient webTestClient;

    // 테스트용 좌표 (서울시청 기준)
    private static final double TEST_LAT = 37.5665;
    private static final double TEST_LNG = 126.9780;

    @BeforeEach
    void setUp() {
        webTestClient = WebTestClient.bindToApplicationContext(applicationContext)
                .configureClient()
                .build();
        restaurantRepository.deleteAll().block();
        // 2dsphere 인덱스 생성
        mongoTemplate.indexOps(Restaurant.class)
                .ensureIndex(new GeospatialIndex("coordinates").typed(GeoSpatialIndexType.GEO_2DSPHERE))
                .block();
        insertTestData();
    }

    private void insertTestData() {
        // 서울시청 근처 (500m 이내)
        Restaurant nearRestaurant1 = createRestaurant(
                "near-1", "근처 한식당",
                126.9785, 37.5670,  // 약 100m
                List.of("한식", "가정식"),
                4.5
        );

        Restaurant nearRestaurant2 = createRestaurant(
                "near-2", "근처 일식당",
                126.9790, 37.5660,  // 약 150m
                List.of("일식", "스시"),
                4.2
        );

        // 1km 이내
        Restaurant midRestaurant = createRestaurant(
                "mid-1", "중간거리 양식당",
                126.9850, 37.5700,  // 약 700m
                List.of("양식", "파스타"),
                3.8
        );

        // 2km 이내
        Restaurant farRestaurant = createRestaurant(
                "far-1", "먼 중식당",
                127.0000, 37.5800,  // 약 2km
                List.of("중식", "딤섬"),
                4.8
        );

        // 5km 밖 (검색 범위 밖)
        Restaurant veryFarRestaurant = createRestaurant(
                "veryfar-1", "아주 먼 식당",
                127.1000, 37.6500,  // 약 15km
                List.of("한식"),
                5.0
        );

        restaurantRepository.saveAll(List.of(
                nearRestaurant1, nearRestaurant2, midRestaurant, farRestaurant, veryFarRestaurant
        )).blockLast();
    }

    private Restaurant createRestaurant(String id, String name, double lng, double lat,
                                         List<String> foodTypes, double userScore) {
        return Restaurant.builder()
                .id(id)
                .name(name)
                .coordinates(new GeoJsonPoint(lng, lat))
                .foodTypes(foodTypes)
                .province(Province.SEOUL)
                .parkingYn(ParkingStatus.AVAILABLE)
                .score(Score.builder()
                        .sikSinScore(Score.SikSinScore.builder()
                                .userScore(userScore)
                                .sikSinCount(3)
                                .build())
                        .build())
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Nested
    @DisplayName("GET /api/v1/restaurants/nearby")
    class NearbySearch {

        @Test
        @DisplayName("위치 기반 주변 맛집을 검색할 수 있다")
        void shouldFindNearbyRestaurants() {
            webTestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v1/restaurants/nearby")
                            .queryParam("lat", TEST_LAT)
                            .queryParam("lng", TEST_LNG)
                            .queryParam("radius", 1000)
                            .build())
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.success").isEqualTo(true)
                    .jsonPath("$.data.content").isArray()
                    .jsonPath("$.data.content.length()").isEqualTo(3)  // 1km 이내 3개
                    .jsonPath("$.data.page.totalElements").isEqualTo(3);
        }

        @Test
        @DisplayName("기본 반경(1000m)으로 검색한다")
        void shouldUseDefaultRadius() {
            webTestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v1/restaurants/nearby")
                            .queryParam("lat", TEST_LAT)
                            .queryParam("lng", TEST_LNG)
                            .build())
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.data.content.length()").isEqualTo(3);  // 기본 1km
        }

        @Test
        @DisplayName("반경을 확대하면 더 많은 결과가 반환된다")
        void shouldReturnMoreWithLargerRadius() {
            webTestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v1/restaurants/nearby")
                            .queryParam("lat", TEST_LAT)
                            .queryParam("lng", TEST_LNG)
                            .queryParam("radius", 3000)  // 3km
                            .build())
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.data.content.length()").isEqualTo(4);  // 3km 이내 4개
        }

        @Test
        @DisplayName("위도 파라미터가 없으면 400 에러를 반환한다")
        void shouldReturn400WhenLatMissing() {
            webTestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v1/restaurants/nearby")
                            .queryParam("lng", TEST_LNG)
                            .build())
                    .exchange()
                    .expectStatus().isBadRequest();
        }

        @Test
        @DisplayName("경도 파라미터가 없으면 400 에러를 반환한다")
        void shouldReturn400WhenLngMissing() {
            webTestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v1/restaurants/nearby")
                            .queryParam("lat", TEST_LAT)
                            .build())
                    .exchange()
                    .expectStatus().isBadRequest();
        }

        @Test
        @DisplayName("잘못된 위도 범위일 때 400 에러를 반환한다")
        void shouldReturn400WhenLatOutOfRange() {
            webTestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v1/restaurants/nearby")
                            .queryParam("lat", 100.0)  // 잘못된 범위
                            .queryParam("lng", TEST_LNG)
                            .build())
                    .exchange()
                    .expectStatus().isBadRequest();
        }
    }

    @Nested
    @DisplayName("카테고리 필터")
    class CategoryFilter {

        @Test
        @DisplayName("카테고리로 필터링할 수 있다")
        void shouldFilterByCategory() {
            webTestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v1/restaurants/nearby")
                            .queryParam("lat", TEST_LAT)
                            .queryParam("lng", TEST_LNG)
                            .queryParam("radius", 3000)
                            .queryParam("category", "한식")
                            .build())
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.data.content.length()").isEqualTo(1)
                    .jsonPath("$.data.content[0].name").isEqualTo("근처 한식당");
        }

        @Test
        @DisplayName("일치하는 카테고리가 없으면 빈 결과를 반환한다")
        void shouldReturnEmptyWhenNoCategoryMatch() {
            webTestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v1/restaurants/nearby")
                            .queryParam("lat", TEST_LAT)
                            .queryParam("lng", TEST_LNG)
                            .queryParam("category", "멕시칸")
                            .build())
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.data.content.length()").isEqualTo(0);
        }
    }

    @Nested
    @DisplayName("평점 필터")
    class RatingFilter {

        @Test
        @DisplayName("최소 평점 이상의 맛집만 필터링한다")
        void shouldFilterByMinRating() {
            webTestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v1/restaurants/nearby")
                            .queryParam("lat", TEST_LAT)
                            .queryParam("lng", TEST_LNG)
                            .queryParam("radius", 3000)
                            .queryParam("minRating", 4.0)
                            .build())
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.data.content.length()").isEqualTo(3);  // 4.5, 4.2, 4.8
        }

        @Test
        @DisplayName("높은 최소 평점으로 필터링하면 결과가 줄어든다")
        void shouldReturnFewerWithHigherMinRating() {
            webTestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v1/restaurants/nearby")
                            .queryParam("lat", TEST_LAT)
                            .queryParam("lng", TEST_LNG)
                            .queryParam("radius", 3000)
                            .queryParam("minRating", 4.5)
                            .build())
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.data.content.length()").isEqualTo(2);  // 4.5, 4.8
        }
    }

    @Nested
    @DisplayName("정렬")
    class Sorting {

        @Test
        @DisplayName("기본 정렬은 거리순이다")
        void shouldSortByDistanceByDefault() {
            webTestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v1/restaurants/nearby")
                            .queryParam("lat", TEST_LAT)
                            .queryParam("lng", TEST_LNG)
                            .queryParam("radius", 3000)
                            .build())
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.data.content[0].name").isEqualTo("근처 한식당")  // 가장 가까움
                    .jsonPath("$.data.content[0].distance").exists();
        }

        @Test
        @DisplayName("평점순으로 정렬할 수 있다")
        void shouldSortByRating() {
            webTestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v1/restaurants/nearby")
                            .queryParam("lat", TEST_LAT)
                            .queryParam("lng", TEST_LNG)
                            .queryParam("radius", 3000)
                            .queryParam("sort", "rating")
                            .build())
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.data.content[0].name").isEqualTo("먼 중식당");  // 평점 4.8 가장 높음
        }
    }

    @Nested
    @DisplayName("페이지네이션")
    class Pagination {

        @Test
        @DisplayName("페이지 크기를 지정할 수 있다")
        void shouldRespectPageSize() {
            webTestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v1/restaurants/nearby")
                            .queryParam("lat", TEST_LAT)
                            .queryParam("lng", TEST_LNG)
                            .queryParam("radius", 3000)
                            .queryParam("size", 2)
                            .build())
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.data.content.length()").isEqualTo(2)
                    .jsonPath("$.data.page.size").isEqualTo(2)
                    .jsonPath("$.data.page.totalElements").isEqualTo(4)
                    .jsonPath("$.data.page.hasNext").isEqualTo(true);
        }

        @Test
        @DisplayName("다음 페이지를 조회할 수 있다")
        void shouldNavigateToNextPage() {
            webTestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v1/restaurants/nearby")
                            .queryParam("lat", TEST_LAT)
                            .queryParam("lng", TEST_LNG)
                            .queryParam("radius", 3000)
                            .queryParam("page", 1)
                            .queryParam("size", 2)
                            .build())
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.data.content.length()").isEqualTo(2)
                    .jsonPath("$.data.page.page").isEqualTo(1)
                    .jsonPath("$.data.page.hasPrevious").isEqualTo(true);
        }

        @Test
        @DisplayName("마지막 페이지에서는 hasNext가 false다")
        void shouldIndicateLastPage() {
            webTestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v1/restaurants/nearby")
                            .queryParam("lat", TEST_LAT)
                            .queryParam("lng", TEST_LNG)
                            .queryParam("radius", 3000)
                            .queryParam("page", 1)
                            .queryParam("size", 3)
                            .build())
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.data.page.hasNext").isEqualTo(false);
        }
    }

    @Nested
    @DisplayName("거리 계산")
    class DistanceCalculation {

        @Test
        @DisplayName("응답에 거리 정보가 포함된다")
        void shouldIncludeDistanceInResponse() {
            webTestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v1/restaurants/nearby")
                            .queryParam("lat", TEST_LAT)
                            .queryParam("lng", TEST_LNG)
                            .queryParam("radius", 1000)
                            .build())
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.data.content[0].distance").isNumber();
        }

        @Test
        @DisplayName("거리는 미터 단위로 반환된다")
        void shouldReturnDistanceInMeters() {
            webTestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v1/restaurants/nearby")
                            .queryParam("lat", TEST_LAT)
                            .queryParam("lng", TEST_LNG)
                            .queryParam("radius", 500)
                            .build())
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.data.content[0].distance").value(distance -> {
                        // 약 100m 이내
                        double d = Double.parseDouble(distance.toString());
                        assert d < 500 : "거리가 500m 이내여야 함";
                    });
        }
    }

    @Nested
    @DisplayName("복합 필터")
    class CombinedFilters {

        @Test
        @DisplayName("카테고리와 평점을 동시에 필터링할 수 있다")
        void shouldCombineCategoryAndRatingFilters() {
            webTestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v1/restaurants/nearby")
                            .queryParam("lat", TEST_LAT)
                            .queryParam("lng", TEST_LNG)
                            .queryParam("radius", 3000)
                            .queryParam("category", "일식")
                            .queryParam("minRating", 4.0)
                            .build())
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.data.content.length()").isEqualTo(1)
                    .jsonPath("$.data.content[0].name").isEqualTo("근처 일식당");
        }
    }
}
