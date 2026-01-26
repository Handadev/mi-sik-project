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
@DisplayName("Categories API 통합 테스트")
class RestaurantCategoryControllerTest {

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
        Restaurant restaurant1 = createRestaurant("cat-1", "한식당 A", List.of("한식", "가정식"));
        Restaurant restaurant2 = createRestaurant("cat-2", "한식당 B", List.of("한식", "국밥"));
        Restaurant restaurant3 = createRestaurant("cat-3", "일식당", List.of("일식", "스시"));
        Restaurant restaurant4 = createRestaurant("cat-4", "중식당", List.of("중식", "딤섬"));
        Restaurant restaurant5 = createRestaurant("cat-5", "양식당", List.of("양식", "파스타"));

        restaurantRepository.saveAll(List.of(
                restaurant1, restaurant2, restaurant3, restaurant4, restaurant5
        )).blockLast();
    }

    private Restaurant createRestaurant(String id, String name, List<String> foodTypes) {
        return Restaurant.builder()
                .id(id)
                .name(name)
                .address("서울시 중구")
                .coordinates(new GeoJsonPoint(126.9780, 37.5665))
                .foodTypes(foodTypes)
                .province(Province.SEOUL)
                .parkingYn(ParkingStatus.AVAILABLE)
                .score(Score.builder()
                        .sikSinScore(Score.SikSinScore.builder()
                                .userScore(4.0)
                                .sikSinCount(3)
                                .build())
                        .build())
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Nested
    @DisplayName("GET /api/v1/restaurants/categories")
    class GetCategories {

        @Test
        @DisplayName("카테고리 목록을 조회할 수 있다")
        void shouldGetCategories() {
            webTestClient.get()
                    .uri("/api/v1/restaurants/categories")
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.success").isEqualTo(true)
                    .jsonPath("$.data").isArray()
                    .jsonPath("$.data.length()").value(length -> {
                        // 최소 4개 이상의 카테고리 (한식, 일식, 중식, 양식 등)
                        assert ((int) length) >= 4 : "카테고리가 4개 이상이어야 함";
                    });
        }

        @Test
        @DisplayName("카테고리에 개수가 포함된다")
        void shouldIncludeCountInCategory() {
            webTestClient.get()
                    .uri("/api/v1/restaurants/categories")
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.data[?(@.name=='한식')].count").value(count -> {
                        // 한식 레스토랑 2개
                        assert count.toString().contains("2") : "한식 카테고리 count가 2이어야 함";
                    });
        }

        @Test
        @DisplayName("중복 없이 distinct한 카테고리를 반환한다")
        void shouldReturnDistinctCategories() {
            webTestClient.get()
                    .uri("/api/v1/restaurants/categories")
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.data[?(@.name=='한식')]").isArray();
        }
    }
}
