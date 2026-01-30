package org.mesik.restaurant.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mesik.restaurant.domain.document.CpId;
import org.mesik.restaurant.domain.document.Restaurant;
import org.mesik.restaurant.domain.document.Score;
import org.mesik.restaurant.domain.enums.ParkingStatus;
import org.mesik.restaurant.domain.enums.Province;
import org.mesik.restaurant.domain.enums.RibbonType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import reactor.test.StepVerifier;

import java.time.LocalDateTime;
import java.util.List;

@SpringBootTest
@Testcontainers
@DisplayName("RestaurantRepository 테스트")
class RestaurantRepositoryTest {

    @Container
    @ServiceConnection
    static MongoDBContainer mongoDBContainer = new MongoDBContainer("mongo:7.0");

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private RestaurantCustomRepository restaurantCustomRepository;

    @Autowired
    private ReactiveMongoTemplate mongoTemplate;

    @BeforeEach
    void setUp() {
        restaurantRepository.deleteAll().block();
    }

    @Test
    @DisplayName("레스토랑을 저장하고 ID로 조회할 수 있다")
    void shouldSaveAndFindById() {
        // given
        Restaurant restaurant = createTestRestaurant("test-id-1", "맛있는 식당", Province.SEOUL);

        // when & then
        StepVerifier.create(
                restaurantRepository.save(restaurant)
                        .then(restaurantRepository.findById("test-id-1"))
        )
                .expectNextMatches(found -> found.getName().equals("맛있는 식당"))
                .verifyComplete();
    }

    @Test
    @DisplayName("이름으로 레스토랑을 조회할 수 있다")
    void shouldFindByName() {
        // given
        Restaurant restaurant1 = createTestRestaurant("id-1", "한우명가", Province.SEOUL);
        Restaurant restaurant2 = createTestRestaurant("id-2", "한우명가 강남점", Province.SEOUL);
        Restaurant restaurant3 = createTestRestaurant("id-3", "스시 오마카세", Province.SEOUL);

        // when & then
        StepVerifier.create(
                restaurantRepository.saveAll(List.of(restaurant1, restaurant2, restaurant3))
                        .thenMany(restaurantRepository.findByNameContaining("한우명가"))
        )
                .expectNextCount(2)
                .verifyComplete();
    }

    @Test
    @DisplayName("지역(Province)으로 레스토랑을 조회할 수 있다")
    void shouldFindByProvince() {
        // given
        Restaurant seoulRestaurant = createTestRestaurant("id-seoul", "서울 식당", Province.SEOUL);
        Restaurant busanRestaurant = createTestRestaurant("id-busan", "부산 식당", Province.BUSAN);

        // when & then
        StepVerifier.create(
                restaurantRepository.saveAll(List.of(seoulRestaurant, busanRestaurant))
                        .thenMany(restaurantRepository.findByProvince(Province.SEOUL))
        )
                .expectNextMatches(r -> r.getName().equals("서울 식당"))
                .verifyComplete();
    }

    @Test
    @DisplayName("음식 종류(FoodType)로 레스토랑을 조회할 수 있다")
    void shouldFindByFoodTypesContaining() {
        // given
        Restaurant koreanRestaurant = createTestRestaurantWithFoodTypes("id-korean", "한식당", List.of("한식", "가정식"));
        Restaurant japaneseRestaurant = createTestRestaurantWithFoodTypes("id-japanese", "스시집", List.of("일식", "스시"));

        // when & then
        StepVerifier.create(
                restaurantRepository.saveAll(List.of(koreanRestaurant, japaneseRestaurant))
                        .thenMany(restaurantRepository.findByFoodTypesContaining("한식"))
        )
                .expectNextMatches(r -> r.getName().equals("한식당"))
                .verifyComplete();
    }

    @Test
    @DisplayName("CpId의 블루리본 ID로 레스토랑을 조회할 수 있다")
    void shouldFindByCpIdBlueRibbonId() {
        // given
        CpId cpId = CpId.builder().blueRibbonId(12345L).build();
        Restaurant restaurant = Restaurant.builder()
                .id("id-blueribbon")
                .name("블루리본 맛집")
                .cpId(cpId)
                .province(Province.SEOUL)
                .createdAt(LocalDateTime.now())
                .build();

        // when & then
        StepVerifier.create(
                restaurantRepository.save(restaurant)
                        .then(restaurantRepository.findByCpIdBlueRibbonId(12345L))
        )
                .expectNextMatches(r -> r.getName().equals("블루리본 맛집"))
                .verifyComplete();
    }

    @Test
    @DisplayName("존재하지 않는 ID로 조회하면 빈 결과를 반환한다")
    void shouldReturnEmptyForNonExistentId() {
        // when & then
        StepVerifier.create(restaurantRepository.findById("non-existent-id"))
                .verifyComplete();
    }

    @Test
    @DisplayName("모든 레스토랑을 조회할 수 있다")
    void shouldFindAll() {
        // given
        Restaurant r1 = createTestRestaurant("id-1", "식당1", Province.SEOUL);
        Restaurant r2 = createTestRestaurant("id-2", "식당2", Province.BUSAN);
        Restaurant r3 = createTestRestaurant("id-3", "식당3", Province.INCHEON);

        // when & then
        StepVerifier.create(
                restaurantRepository.saveAll(List.of(r1, r2, r3))
                        .thenMany(restaurantRepository.findAll())
        )
                .expectNextCount(3)
                .verifyComplete();
    }

    @Test
    @DisplayName("레스토랑을 삭제할 수 있다")
    void shouldDeleteRestaurant() {
        // given
        Restaurant restaurant = createTestRestaurant("delete-test-id", "삭제 테스트 식당", Province.SEOUL);

        // when & then
        StepVerifier.create(
                restaurantRepository.save(restaurant)
                        .then(restaurantRepository.deleteById("delete-test-id"))
                        .then(restaurantRepository.findById("delete-test-id"))
        )
                .verifyComplete();
    }

    @Test
    @DisplayName("좌표와 함께 레스토랑을 저장할 수 있다")
    void shouldSaveRestaurantWithCoordinates() {
        // given
        GeoJsonPoint coordinates = new GeoJsonPoint(126.9780, 37.5665);
        Restaurant restaurant = Restaurant.builder()
                .id("geo-test-id")
                .name("좌표 테스트 식당")
                .coordinates(coordinates)
                .province(Province.SEOUL)
                .createdAt(LocalDateTime.now())
                .build();

        // when & then
        StepVerifier.create(
                restaurantRepository.save(restaurant)
                        .then(restaurantRepository.findById("geo-test-id"))
        )
                .expectNextMatches(r -> {
                    return r.getCoordinates() != null
                            && r.getCoordinates().getX() == 126.9780
                            && r.getCoordinates().getY() == 37.5665;
                })
                .verifyComplete();
    }

    private Restaurant createTestRestaurant(String id, String name, Province province) {
        return Restaurant.builder()
                .id(id)
                .name(name)
                .province(province)
                .parkingYn(ParkingStatus.AVAILABLE)
                .createdAt(LocalDateTime.now())
                .build();
    }

    private Restaurant createTestRestaurantWithFoodTypes(String id, String name, List<String> foodTypes) {
        return Restaurant.builder()
                .id(id)
                .name(name)
                .foodTypes(foodTypes)
                .province(Province.SEOUL)
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("레스토랑 평점을 업데이트할 수 있다")
    void shouldUpdateRating() {
        // given
        Restaurant restaurant = createTestRestaurant("rating-test-id", "평점 테스트 식당", Province.SEOUL);

        // when & then
        StepVerifier.create(
                restaurantRepository.save(restaurant)
                        .then(restaurantCustomRepository.updateRating("rating-test-id", 4.5, 100L))
        )
                .expectNext(true)
                .verifyComplete();

        // verify the rating was updated
        StepVerifier.create(restaurantRepository.findById("rating-test-id"))
                .expectNextMatches(r ->
                        r.getAvgRating() != null &&
                        r.getAvgRating() == 4.5 &&
                        r.getReviewCount() != null &&
                        r.getReviewCount() == 100L &&
                        r.getRatingUpdatedAt() != null
                )
                .verifyComplete();
    }

    @Test
    @DisplayName("존재하지 않는 레스토랑 평점 업데이트 시 false 반환")
    void shouldReturnFalseForNonExistentRestaurantRatingUpdate() {
        // when & then
        StepVerifier.create(
                restaurantCustomRepository.updateRating("non-existent-id", 4.0, 50L)
        )
                .expectNext(false)
                .verifyComplete();
    }
}
