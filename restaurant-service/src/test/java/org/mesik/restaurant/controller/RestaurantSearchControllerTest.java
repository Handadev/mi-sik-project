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
@DisplayName("Search API 통합 테스트")
class RestaurantSearchControllerTest {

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
        Restaurant restaurant1 = createRestaurant(
                "search-1", "맛있는 한식당",
                126.9785, 37.5670,
                List.of("한식", "가정식"),
                4.5,
                "서울시 중구 세종대로 100"
        );

        Restaurant restaurant2 = createRestaurant(
                "search-2", "스시 오마카세",
                126.9790, 37.5660,
                List.of("일식", "스시"),
                4.8,
                "서울시 강남구 테헤란로 200"
        );

        Restaurant restaurant3 = createRestaurant(
                "search-3", "중화요리 전문점",
                126.9850, 37.5700,
                List.of("중식", "딤섬"),
                3.8,
                "서울시 중구 명동길 50"
        );

        Restaurant restaurant4 = createRestaurant(
                "search-4", "파스타 하우스",
                127.0000, 37.5800,
                List.of("양식", "파스타"),
                4.2,
                "서울시 마포구 홍대입구 300"
        );

        Restaurant restaurant5 = createRestaurant(
                "search-5", "부산 돼지국밥",
                129.0500, 35.1500,
                List.of("한식", "국밥"),
                4.0,
                "부산시 중구 광복로 100"
        );

        restaurantRepository.saveAll(List.of(
                restaurant1, restaurant2, restaurant3, restaurant4, restaurant5
        )).blockLast();
    }

    private Restaurant createRestaurant(String id, String name, double lng, double lat,
                                         List<String> foodTypes, double userScore, String address) {
        return Restaurant.builder()
                .id(id)
                .name(name)
                .address(address)
                .coordinates(new GeoJsonPoint(lng, lat))
                .foodTypes(foodTypes)
                .province(address.contains("부산") ? Province.BUSAN : Province.SEOUL)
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
    @DisplayName("GET /api/v1/restaurants/search - 키워드 검색")
    class KeywordSearch {

        @Test
        @DisplayName("키워드로 레스토랑을 검색할 수 있다")
        void shouldSearchByKeyword() {
            webTestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v1/restaurants/search")
                            .queryParam("q", "한식")
                            .build())
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.success").isEqualTo(true)
                    .jsonPath("$.data.content").isArray()
                    .jsonPath("$.data.content.length()").isEqualTo(1)  // 맛있는 한식당 (name 검색)
                    .jsonPath("$.data.page.totalElements").isEqualTo(1);
        }

        @Test
        @DisplayName("이름으로 레스토랑을 검색할 수 있다")
        void shouldSearchByName() {
            webTestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v1/restaurants/search")
                            .queryParam("q", "스시")
                            .build())
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.data.content.length()").isEqualTo(1)
                    .jsonPath("$.data.content[0].name").isEqualTo("스시 오마카세");
        }

        @Test
        @DisplayName("주소로 레스토랑을 검색할 수 있다")
        void shouldSearchByAddress() {
            webTestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v1/restaurants/search")
                            .queryParam("q", "강남구")
                            .build())
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.data.content.length()").isEqualTo(1)
                    .jsonPath("$.data.content[0].name").isEqualTo("스시 오마카세");
        }

        @Test
        @DisplayName("검색 결과가 없으면 빈 배열을 반환한다")
        void shouldReturnEmptyWhenNoMatch() {
            webTestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v1/restaurants/search")
                            .queryParam("q", "멕시칸")
                            .build())
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.data.content.length()").isEqualTo(0)
                    .jsonPath("$.data.page.totalElements").isEqualTo(0);
        }

        @Test
        @DisplayName("검색어가 2자 미만이면 400 에러를 반환한다")
        void shouldReturn400WhenKeywordTooShort() {
            webTestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v1/restaurants/search")
                            .queryParam("q", "한")
                            .build())
                    .exchange()
                    .expectStatus().isBadRequest();
        }
    }

    @Nested
    @DisplayName("카테고리 필터링")
    class CategoryFiltering {

        @Test
        @DisplayName("카테고리로 필터링할 수 있다")
        void shouldFilterByCategory() {
            webTestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v1/restaurants/search")
                            .queryParam("category", "일식")
                            .build())
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.data.content.length()").isEqualTo(1)
                    .jsonPath("$.data.content[0].name").isEqualTo("스시 오마카세");
        }

        @Test
        @DisplayName("키워드와 카테고리를 동시에 필터링할 수 있다")
        void shouldCombineKeywordAndCategory() {
            webTestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v1/restaurants/search")
                            .queryParam("q", "서울")
                            .queryParam("category", "한식")
                            .build())
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.data.content.length()").isEqualTo(1)
                    .jsonPath("$.data.content[0].name").isEqualTo("맛있는 한식당");
        }
    }

    @Nested
    @DisplayName("평점 필터링")
    class RatingFiltering {

        @Test
        @DisplayName("최소 평점으로 필터링할 수 있다")
        void shouldFilterByMinRating() {
            webTestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v1/restaurants/search")
                            .queryParam("minRating", 4.5)
                            .build())
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.data.content.length()").isEqualTo(2);  // 4.5, 4.8
        }

        @Test
        @DisplayName("키워드, 카테고리, 평점을 동시에 필터링할 수 있다")
        void shouldCombineAllFilters() {
            webTestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v1/restaurants/search")
                            .queryParam("q", "서울")
                            .queryParam("category", "한식")
                            .queryParam("minRating", 4.0)
                            .build())
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.data.content.length()").isEqualTo(1)
                    .jsonPath("$.data.content[0].name").isEqualTo("맛있는 한식당");
        }
    }

    @Nested
    @DisplayName("정렬")
    class Sorting {

        @Test
        @DisplayName("기본 정렬은 평점순이다")
        void shouldSortByRatingByDefault() {
            webTestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v1/restaurants/search")
                            .build())
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.data.content[0].name").isEqualTo("스시 오마카세");  // 평점 4.8 가장 높음
        }

        @Test
        @DisplayName("sort=rating으로 평점순 정렬할 수 있다")
        void shouldSortByRating() {
            webTestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v1/restaurants/search")
                            .queryParam("sort", "rating")
                            .build())
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.data.content[0].name").isEqualTo("스시 오마카세");
        }
    }

    @Nested
    @DisplayName("페이지네이션")
    class PaginationTests {

        @Test
        @DisplayName("페이지 크기를 지정할 수 있다")
        void shouldRespectPageSize() {
            webTestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v1/restaurants/search")
                            .queryParam("size", 2)
                            .build())
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.data.content.length()").isEqualTo(2)
                    .jsonPath("$.data.page.size").isEqualTo(2)
                    .jsonPath("$.data.page.totalElements").isEqualTo(5)
                    .jsonPath("$.data.page.hasNext").isEqualTo(true);
        }

        @Test
        @DisplayName("다음 페이지를 조회할 수 있다")
        void shouldNavigateToNextPage() {
            webTestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v1/restaurants/search")
                            .queryParam("page", 1)
                            .queryParam("size", 2)
                            .build())
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.data.page.page").isEqualTo(1)
                    .jsonPath("$.data.page.hasPrevious").isEqualTo(true);
        }

        @Test
        @DisplayName("마지막 페이지에서는 hasNext가 false다")
        void shouldIndicateLastPage() {
            webTestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v1/restaurants/search")
                            .queryParam("page", 2)
                            .queryParam("size", 2)
                            .build())
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.data.page.hasNext").isEqualTo(false);
        }
    }
}
