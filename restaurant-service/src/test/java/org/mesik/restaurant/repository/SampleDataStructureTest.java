package org.mesik.restaurant.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mesik.restaurant.domain.document.*;
import org.mesik.restaurant.domain.enums.MichelinType;
import org.mesik.restaurant.domain.enums.ParkingStatus;
import org.mesik.restaurant.domain.enums.Province;
import org.mesik.restaurant.domain.enums.RibbonType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import reactor.test.StepVerifier;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Testcontainers
@DisplayName("샘플 데이터 구조 검증 테스트")
class SampleDataStructureTest {

    @Container
    @ServiceConnection
    static MongoDBContainer mongoDBContainer = new MongoDBContainer("mongo:7.0");

    @Autowired
    private RestaurantRepository restaurantRepository;

    @BeforeEach
    void setUp() {
        restaurantRepository.deleteAll().block();
    }

    @Test
    @DisplayName("모든 필드가 포함된 완전한 Restaurant 데이터를 저장하고 조회할 수 있다")
    void shouldSaveAndRetrieveCompleteRestaurant() {
        // given - init-mongo.js 샘플 데이터와 동일한 구조
        Restaurant restaurant = createCompleteSampleRestaurant();

        // when & then
        StepVerifier.create(
                restaurantRepository.save(restaurant)
                        .then(restaurantRepository.findById("sample-001"))
        )
                .assertNext(found -> {
                    // 기본 정보
                    assertThat(found.getId()).isEqualTo("sample-001");
                    assertThat(found.getName()).isEqualTo("스시 오마카세 미도리");
                    assertThat(found.getAddress()).isEqualTo("서울특별시 강남구 테헤란로 123");
                    assertThat(found.getPhone()).isEqualTo("02-1234-5678");

                    // 좌표
                    assertThat(found.getCoordinates()).isNotNull();
                    assertThat(found.getCoordinates().getX()).isEqualTo(127.0276);
                    assertThat(found.getCoordinates().getY()).isEqualTo(37.4979);

                    // CP ID
                    assertThat(found.getCpId()).isNotNull();
                    assertThat(found.getCpId().getBlueRibbonId()).isEqualTo(10001L);
                    assertThat(found.getCpId().getSikSinId()).isEqualTo(20001L);
                    assertThat(found.getCpId().getMichelinId()).isEqualTo(30001L);

                    // Site
                    assertThat(found.getSite()).isNotNull();
                    assertThat(found.getSite().getRestaurantSite()).isEqualTo("https://midori-sushi.kr");

                    // Score
                    assertThat(found.getScore()).isNotNull();
                    assertThat(found.getScore().getBlueRibbonScore().getRibbonCount()).isEqualTo(RibbonType.RIBBON_THREE);
                    assertThat(found.getScore().getSikSinScore().getSikSinCount()).isEqualTo(3);
                    assertThat(found.getScore().getSikSinScore().getUserScore()).isEqualTo(4.8);
                    assertThat(found.getScore().getMichelinScore().getMichelinType()).isEqualTo(MichelinType.TWO_STAR);
                    assertThat(found.getScore().getMichelinScore().getIsGreenStar()).isFalse();

                    // Food Types
                    assertThat(found.getFoodTypes()).containsExactly("일식", "스시", "오마카세");

                    // Parking
                    assertThat(found.getParkingYn()).isEqualTo(ParkingStatus.AVAILABLE);
                    assertThat(found.getValetYn()).isEqualTo(ParkingStatus.AVAILABLE);

                    // Province
                    assertThat(found.getProvince()).isEqualTo(Province.SEOUL);

                    // Operating Hour
                    assertThat(found.getOperatingHour()).isNotNull();
                    assertThat(found.getOperatingHour().getOpen()).isEqualTo("12:00");
                    assertThat(found.getOperatingHour().getClose()).isEqualTo("22:00");
                    assertThat(found.getOperatingHour().getDayOff()).isEqualTo("일요일");

                    // H3 Index
                    assertThat(found.getH3Index()).isNotNull();
                    assertThat(found.getH3Index().getResSix()).isEqualTo("86305b2a7ffffff");

                    // Menu
                    assertThat(found.getMenu()).isNotNull();
                    assertThat(found.getMenu().getBlueRibbonMenu()).contains("오마카세 런치");
                    assertThat(found.getMenu().getSikSinMenu()).hasSize(2);
                    assertThat(found.getMenu().getSikSinMenu().get(0).getMenuNm()).isEqualTo("런치 오마카세");
                    assertThat(found.getMenu().getSikSinMenu().get(0).getPrice()).isEqualTo(150000);
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("2dsphere 좌표로 저장된 데이터의 위치 정보가 올바르다")
    void shouldStoreGeoJsonPointCorrectly() {
        // given
        Restaurant restaurant = createCompleteSampleRestaurant();

        // when & then
        StepVerifier.create(
                restaurantRepository.save(restaurant)
                        .then(restaurantRepository.findById("sample-001"))
        )
                .assertNext(found -> {
                    // GeoJSON Point 형식 검증: [longitude, latitude]
                    GeoJsonPoint point = found.getCoordinates();
                    assertThat(point.getX()).isEqualTo(127.0276); // longitude
                    assertThat(point.getY()).isEqualTo(37.4979);  // latitude
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("H3 인덱스 필드로 검색할 수 있다")
    void shouldFindByH3Index() {
        // given
        Restaurant restaurant1 = createRestaurantWithH3Index("id-1", "강남역 맛집", "86305b2a7ffffff");
        Restaurant restaurant2 = createRestaurantWithH3Index("id-2", "선릉역 맛집", "86305b2afffffff");

        // when & then
        StepVerifier.create(
                restaurantRepository.saveAll(List.of(restaurant1, restaurant2))
                        .thenMany(restaurantRepository.findByH3IndexResSix("86305b2a7ffffff"))
        )
                .expectNextMatches(r -> r.getName().equals("강남역 맛집"))
                .verifyComplete();
    }

    @Test
    @DisplayName("여러 개의 완전한 샘플 데이터를 저장하고 조회할 수 있다")
    void shouldSaveMultipleSampleRestaurants() {
        // given - 다양한 속성을 가진 샘플 데이터
        List<Restaurant> samples = List.of(
                createSampleWithScore("id-1", "스시 오마카세", RibbonType.RIBBON_THREE, MichelinType.TWO_STAR),
                createSampleWithScore("id-2", "한우명가", RibbonType.RIBBON_TWO, null),
                createSampleWithScore("id-3", "라멘 이치란", RibbonType.RIBBON_ONE, MichelinType.ONE_STAR)
        );

        // when & then
        StepVerifier.create(
                restaurantRepository.saveAll(samples)
                        .thenMany(restaurantRepository.findAll())
        )
                .expectNextCount(3)
                .verifyComplete();
    }

    private Restaurant createCompleteSampleRestaurant() {
        return Restaurant.builder()
                .id("sample-001")
                .cpId(CpId.builder()
                        .blueRibbonId(10001L)
                        .sikSinId(20001L)
                        .michelinId(30001L)
                        .build())
                .name("스시 오마카세 미도리")
                .address("서울특별시 강남구 테헤란로 123")
                .coordinates(new GeoJsonPoint(127.0276, 37.4979))
                .phone("02-1234-5678")
                .site(Site.builder()
                        .restaurantSite("https://midori-sushi.kr")
                        .blueRibbonSite("https://blueribbon.co.kr/restaurant/10001")
                        .sikSinSite("https://sikshin.co.kr/store/20001")
                        .michelinSite("https://guide.michelin.com/kr/ko/restaurant/30001")
                        .build())
                .foodTypes(List.of("일식", "스시", "오마카세"))
                .parkingYn(ParkingStatus.AVAILABLE)
                .valetYn(ParkingStatus.AVAILABLE)
                .province(Province.SEOUL)
                .score(Score.builder()
                        .blueRibbonScore(Score.BlueRibbonScore.builder()
                                .ribbonCount(RibbonType.RIBBON_THREE)
                                .build())
                        .sikSinScore(Score.SikSinScore.builder()
                                .sikSinCount(3)
                                .userScore(4.8)
                                .build())
                        .michelinScore(Score.MichelinScore.builder()
                                .michelinType(MichelinType.TWO_STAR)
                                .isGreenStar(false)
                                .build())
                        .build())
                .operatingHour(OperatingHour.builder()
                        .open("12:00")
                        .close("22:00")
                        .openWeekend("12:00")
                        .closeWeekend("21:00")
                        .dayOff("일요일")
                        .build())
                .h3Index(H3Index.builder()
                        .resFive("85305b2a3ffffff")
                        .resSix("86305b2a7ffffff")
                        .resSeven("87305b2a7ffffff")
                        .resEight("88305b2a7ffffff")
                        .build())
                .menu(Menu.builder()
                        .blueRibbonMenu("오마카세 런치 150,000원 / 오마카세 디너 250,000원")
                        .sikSinMenu(List.of(
                                SikSinMenuItem.builder().menuNm("런치 오마카세").price(150000).build(),
                                SikSinMenuItem.builder().menuNm("디너 오마카세").price(250000).build()
                        ))
                        .build())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    private Restaurant createRestaurantWithH3Index(String id, String name, String h3ResSix) {
        return Restaurant.builder()
                .id(id)
                .name(name)
                .province(Province.SEOUL)
                .h3Index(H3Index.builder().resSix(h3ResSix).build())
                .createdAt(LocalDateTime.now())
                .build();
    }

    private Restaurant createSampleWithScore(String id, String name, RibbonType ribbonType, MichelinType michelinType) {
        Score.ScoreBuilder scoreBuilder = Score.builder()
                .blueRibbonScore(Score.BlueRibbonScore.builder().ribbonCount(ribbonType).build());

        if (michelinType != null) {
            scoreBuilder.michelinScore(Score.MichelinScore.builder()
                    .michelinType(michelinType)
                    .isGreenStar(false)
                    .build());
        }

        return Restaurant.builder()
                .id(id)
                .name(name)
                .province(Province.SEOUL)
                .score(scoreBuilder.build())
                .createdAt(LocalDateTime.now())
                .build();
    }
}
