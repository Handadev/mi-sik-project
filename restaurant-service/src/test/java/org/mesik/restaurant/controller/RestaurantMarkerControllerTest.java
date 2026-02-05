package org.mesik.restaurant.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mesik.restaurant.domain.document.H3Index;
import org.mesik.restaurant.domain.document.Restaurant;
import org.mesik.restaurant.domain.enums.MainCategory;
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
@DisplayName("Markers API 통합 테스트")
class RestaurantMarkerControllerTest {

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
        mongoTemplate.indexOps(Restaurant.class)
                .ensureIndex(new GeospatialIndex("coordinates").typed(GeoSpatialIndexType.GEO_2DSPHERE))
                .block();
        insertTestData();
    }

    private void insertTestData() {
        // H3 인덱스를 포함한 테스트 레스토랑 생성
        Restaurant restaurant1 = createRestaurant(
                "marker-1", "테스트 한식당",
                126.9785, 37.5670,
                List.of("한식", "가정식"),
                MainCategory.KOREAN
        );

        Restaurant restaurant2 = createRestaurant(
                "marker-2", "테스트 일식당",
                126.9790, 37.5660,
                List.of("일식", "스시"),
                MainCategory.JAPANESE
        );

        Restaurant restaurant3 = createRestaurant(
                "marker-3", "테스트 양식당",
                126.9850, 37.5700,
                List.of("양식", "파스타"),
                MainCategory.WESTERN
        );

        restaurantRepository.saveAll(List.of(restaurant1, restaurant2, restaurant3)).blockLast();
    }

    private Restaurant createRestaurant(String id, String name, double lng, double lat, List<String> foodTypes, MainCategory mainCategory) {
        return Restaurant.builder()
                .id(id)
                .name(name)
                .coordinates(new GeoJsonPoint(lng, lat))
                .foodTypes(foodTypes)
                .mainCategory(mainCategory)
                .province(Province.SEOUL)
                .h3Index(H3Index.builder()
                        .resFive("8530e1d9fffffff")
                        .resSix("8630e1d9fffffff")
                        .resSeven("8730e1d9fffffff")
                        .resEight("8830e1d9fffffff")
                        .build())
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Nested
    @DisplayName("GET /api/v1/restaurants/markers")
    class MarkersSearch {

        @Test
        @DisplayName("위치 기반 마커를 조회할 수 있다")
        void shouldGetMarkers() {
            webTestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v1/restaurants/markers")
                            .queryParam("lat", TEST_LAT)
                            .queryParam("lng", TEST_LNG)
                            .queryParam("zoom", 12)
                            .build())
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.success").isEqualTo(true)
                    .jsonPath("$.data.markers").isArray()
                    .jsonPath("$.data.resolution").exists()
                    .jsonPath("$.data.totalCount").exists();
        }

        @Test
        @DisplayName("기본 줌 레벨(12)로 마커를 조회할 수 있다")
        void shouldUseDefaultZoom() {
            webTestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v1/restaurants/markers")
                            .queryParam("lat", TEST_LAT)
                            .queryParam("lng", TEST_LNG)
                            .build())
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.data.resolution").isEqualTo(6);  // zoom 12 → resolution 6
        }

        @Test
        @DisplayName("줌 레벨에 따라 H3 해상도가 결정된다")
        void shouldMapZoomToResolution() {
            // 줌 레벨 8 → 해상도 5
            webTestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v1/restaurants/markers")
                            .queryParam("lat", TEST_LAT)
                            .queryParam("lng", TEST_LNG)
                            .queryParam("zoom", 8)
                            .build())
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.data.resolution").isEqualTo(5);

            // 줌 레벨 15 → 해상도 8
            webTestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v1/restaurants/markers")
                            .queryParam("lat", TEST_LAT)
                            .queryParam("lng", TEST_LNG)
                            .queryParam("zoom", 15)
                            .build())
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.data.resolution").isEqualTo(8);
        }

        @Test
        @DisplayName("마커에는 id, name, lat, lng, foodTypes, mainCategory가 포함된다")
        void shouldIncludeMarkerFields() {
            webTestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v1/restaurants/markers")
                            .queryParam("lat", TEST_LAT)
                            .queryParam("lng", TEST_LNG)
                            .queryParam("zoom", 12)
                            .build())
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.data.markers[0].id").exists()
                    .jsonPath("$.data.markers[0].name").exists()
                    .jsonPath("$.data.markers[0].lat").exists()
                    .jsonPath("$.data.markers[0].lng").exists()
                    .jsonPath("$.data.markers[0].foodTypes").isArray()
                    .jsonPath("$.data.markers[0].mainCategory").exists();
        }

        @Test
        @DisplayName("위도 파라미터가 없으면 400 에러를 반환한다")
        void shouldReturn400WhenLatMissing() {
            webTestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v1/restaurants/markers")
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
                            .path("/api/v1/restaurants/markers")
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
                            .path("/api/v1/restaurants/markers")
                            .queryParam("lat", 100.0)
                            .queryParam("lng", TEST_LNG)
                            .build())
                    .exchange()
                    .expectStatus().isBadRequest();
        }

        @Test
        @DisplayName("잘못된 줌 레벨일 때 400 에러를 반환한다")
        void shouldReturn400WhenZoomOutOfRange() {
            webTestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v1/restaurants/markers")
                            .queryParam("lat", TEST_LAT)
                            .queryParam("lng", TEST_LNG)
                            .queryParam("zoom", 25)
                            .build())
                    .exchange()
                    .expectStatus().isBadRequest();
        }
    }
}
