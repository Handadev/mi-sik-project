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
@DisplayName("Popular API 통합 테스트")
class RestaurantPopularControllerTest {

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
        // 다양한 평점의 레스토랑 생성
        Restaurant restaurant1 = createRestaurant("pop-1", "최고 맛집", 4.9);
        Restaurant restaurant2 = createRestaurant("pop-2", "좋은 맛집", 4.5);
        Restaurant restaurant3 = createRestaurant("pop-3", "괜찮은 맛집", 4.0);
        Restaurant restaurant4 = createRestaurant("pop-4", "보통 맛집", 3.5);
        Restaurant restaurant5 = createRestaurant("pop-5", "아쉬운 맛집", 3.0);

        restaurantRepository.saveAll(List.of(
                restaurant1, restaurant2, restaurant3, restaurant4, restaurant5
        )).blockLast();
    }

    private Restaurant createRestaurant(String id, String name, double userScore) {
        return Restaurant.builder()
                .id(id)
                .name(name)
                .address("서울시 중구")
                .coordinates(new GeoJsonPoint(126.9780, 37.5665))
                .foodTypes(List.of("한식"))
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
    @DisplayName("GET /api/v1/restaurants/popular")
    class GetPopular {

        @Test
        @DisplayName("인기 레스토랑 목록을 조회할 수 있다")
        void shouldGetPopularRestaurants() {
            webTestClient.get()
                    .uri("/api/v1/restaurants/popular")
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.success").isEqualTo(true)
                    .jsonPath("$.data.content").isArray()
                    .jsonPath("$.data.content.length()").isEqualTo(5);
        }

        @Test
        @DisplayName("인기 레스토랑은 평점순으로 정렬된다")
        void shouldSortByRating() {
            webTestClient.get()
                    .uri("/api/v1/restaurants/popular")
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.data.content[0].name").isEqualTo("최고 맛집")  // 4.9
                    .jsonPath("$.data.content[1].name").isEqualTo("좋은 맛집")  // 4.5
                    .jsonPath("$.data.content[4].name").isEqualTo("아쉬운 맛집");  // 3.0
        }

        @Test
        @DisplayName("페이지 크기를 지정할 수 있다")
        void shouldRespectPageSize() {
            webTestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v1/restaurants/popular")
                            .queryParam("size", 3)
                            .build())
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.data.content.length()").isEqualTo(3)
                    .jsonPath("$.data.page.size").isEqualTo(3)
                    .jsonPath("$.data.page.hasNext").isEqualTo(true);
        }

        @Test
        @DisplayName("기본 페이지 크기는 10이다")
        void shouldUseDefaultPageSize() {
            webTestClient.get()
                    .uri("/api/v1/restaurants/popular")
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.data.page.size").isEqualTo(10);
        }

        @Test
        @DisplayName("다음 페이지를 조회할 수 있다")
        void shouldNavigateToNextPage() {
            webTestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v1/restaurants/popular")
                            .queryParam("page", 1)
                            .queryParam("size", 3)
                            .build())
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.data.content.length()").isEqualTo(2)  // 5개 중 나머지 2개
                    .jsonPath("$.data.page.page").isEqualTo(1)
                    .jsonPath("$.data.page.hasPrevious").isEqualTo(true);
        }
    }
}
