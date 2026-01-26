package org.mesik.restaurant.repository;

import org.bson.Document;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mesik.restaurant.domain.document.Restaurant;
import org.mesik.restaurant.domain.document.Score;
import org.mesik.restaurant.domain.enums.ParkingStatus;
import org.mesik.restaurant.domain.enums.Province;
import org.mesik.restaurant.dto.request.NearbySearchRequest;
import org.mesik.restaurant.dto.response.RestaurantWithDistance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.data.mongodb.core.index.GeoSpatialIndexType;
import org.springframework.data.mongodb.core.index.GeospatialIndex;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import reactor.test.StepVerifier;

import java.time.LocalDateTime;
import java.util.List;

@SpringBootTest
@Testcontainers
@DisplayName("RestaurantCustomRepository 테스트")
class RestaurantCustomRepositoryTest {

    @Container
    @ServiceConnection
    static MongoDBContainer mongoDBContainer = new MongoDBContainer("mongo:7.0");

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private RestaurantCustomRepository restaurantCustomRepository;

    @Autowired
    private ReactiveMongoTemplate mongoTemplate;

    private static final double TEST_LAT = 37.5665;
    private static final double TEST_LNG = 126.9780;

    @BeforeEach
    void setUp() {
        restaurantRepository.deleteAll().block();
        // 2dsphere 인덱스 생성
        mongoTemplate.indexOps(Restaurant.class)
                .ensureIndex(new GeospatialIndex("coordinates").typed(GeoSpatialIndexType.GEO_2DSPHERE))
                .block();
        insertTestData();
    }

    private void insertTestData() {
        Restaurant nearRestaurant = Restaurant.builder()
                .id("near-1")
                .name("근처 한식당")
                .coordinates(new GeoJsonPoint(126.9785, 37.5670))
                .foodTypes(List.of("한식", "가정식"))
                .province(Province.SEOUL)
                .parkingYn(ParkingStatus.AVAILABLE)
                .score(Score.builder()
                        .sikSinScore(Score.SikSinScore.builder()
                                .userScore(4.5)
                                .sikSinCount(3)
                                .build())
                        .build())
                .createdAt(LocalDateTime.now())
                .build();

        restaurantRepository.save(nearRestaurant).block();
    }

    @Test
    @DisplayName("findNearbyWithDistance가 거리와 함께 레스토랑을 반환한다")
    void shouldFindNearbyWithDistance() {
        NearbySearchRequest request = new NearbySearchRequest(
                TEST_LAT, TEST_LNG, 1000, null, null, null, "distance", 0, 20
        );

        StepVerifier.create(
                restaurantCustomRepository.findNearbyWithDistance(request, PageRequest.of(0, 20))
        )
                .expectNextMatches(rwd -> {
                    System.out.println("Restaurant: " + rwd.restaurant());
                    System.out.println("Distance: " + rwd.distance());
                    return rwd.distance() != null && rwd.distance() < 1000;
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("countNearbyWithFilters가 필터링된 결과 수를 반환한다")
    void shouldCountNearbyWithFilters() {
        NearbySearchRequest request = new NearbySearchRequest(
                TEST_LAT, TEST_LNG, 1000, null, null, null, "distance", 0, 20
        );

        StepVerifier.create(
                restaurantCustomRepository.countNearbyWithFilters(request)
        )
                .expectNextMatches(count -> {
                    System.out.println("Count: " + count);
                    return count == 1L;
                })
                .verifyComplete();
    }
}
