package org.mesik.restaurant.domain.document;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mesik.restaurant.domain.enums.MichelinType;
import org.mesik.restaurant.domain.enums.ParkingStatus;
import org.mesik.restaurant.domain.enums.Province;
import org.mesik.restaurant.domain.enums.RibbonType;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Restaurant Document 테스트")
class RestaurantTest {

    @Test
    @DisplayName("Restaurant 객체를 Builder로 생성할 수 있다")
    void shouldCreateRestaurantWithBuilder() {
        // given
        String id = "test-restaurant-id";
        String name = "맛있는 식당";
        String address = "서울특별시 강남구 테헤란로 123";

        // when
        Restaurant restaurant = Restaurant.builder()
                .id(id)
                .name(name)
                .address(address)
                .province(Province.SEOUL)
                .build();

        // then
        assertThat(restaurant.getId()).isEqualTo(id);
        assertThat(restaurant.getName()).isEqualTo(name);
        assertThat(restaurant.getAddress()).isEqualTo(address);
        assertThat(restaurant.getProvince()).isEqualTo(Province.SEOUL);
    }

    @Test
    @DisplayName("CpId를 포함한 Restaurant 객체를 생성할 수 있다")
    void shouldCreateRestaurantWithCpId() {
        // given
        CpId cpId = CpId.builder()
                .blueRibbonId(12345L)
                .sikSinId(67890L)
                .michelinId(11111L)
                .build();

        // when
        Restaurant restaurant = Restaurant.builder()
                .id("test-id")
                .name("테스트 식당")
                .cpId(cpId)
                .build();

        // then
        assertThat(restaurant.getCpId()).isNotNull();
        assertThat(restaurant.getCpId().getBlueRibbonId()).isEqualTo(12345L);
        assertThat(restaurant.getCpId().getSikSinId()).isEqualTo(67890L);
        assertThat(restaurant.getCpId().getMichelinId()).isEqualTo(11111L);
    }

    @Test
    @DisplayName("GeoJsonPoint 좌표를 포함한 Restaurant 객체를 생성할 수 있다")
    void shouldCreateRestaurantWithCoordinates() {
        // given
        double longitude = 126.9780;
        double latitude = 37.5665;
        GeoJsonPoint coordinates = new GeoJsonPoint(longitude, latitude);

        // when
        Restaurant restaurant = Restaurant.builder()
                .id("test-id")
                .name("테스트 식당")
                .coordinates(coordinates)
                .build();

        // then
        assertThat(restaurant.getCoordinates()).isNotNull();
        assertThat(restaurant.getCoordinates().getX()).isEqualTo(longitude);
        assertThat(restaurant.getCoordinates().getY()).isEqualTo(latitude);
    }

    @Test
    @DisplayName("Site 정보를 포함한 Restaurant 객체를 생성할 수 있다")
    void shouldCreateRestaurantWithSite() {
        // given
        Site site = Site.builder()
                .restaurantSite("https://restaurant.com")
                .blueRibbonSite("https://blueribbon.com/restaurant/123")
                .sikSinSite("https://siksin.com/restaurant/456")
                .michelinSite("https://guide.michelin.com/restaurant/789")
                .build();

        // when
        Restaurant restaurant = Restaurant.builder()
                .id("test-id")
                .name("테스트 식당")
                .site(site)
                .build();

        // then
        assertThat(restaurant.getSite()).isNotNull();
        assertThat(restaurant.getSite().getRestaurantSite()).isEqualTo("https://restaurant.com");
        assertThat(restaurant.getSite().getBlueRibbonSite()).isEqualTo("https://blueribbon.com/restaurant/123");
    }

    @Test
    @DisplayName("Score 정보를 포함한 Restaurant 객체를 생성할 수 있다")
    void shouldCreateRestaurantWithScore() {
        // given
        Score.BlueRibbonScore blueRibbonScore = Score.BlueRibbonScore.builder()
                .ribbonCount(RibbonType.RIBBON_THREE)
                .build();

        Score.SikSinScore sikSinScore = Score.SikSinScore.builder()
                .sikSinCount(3)
                .userScore(4.5)
                .build();

        Score.MichelinScore michelinScore = Score.MichelinScore.builder()
                .michelinType(MichelinType.TWO_STAR)
                .isGreenStar(false)
                .build();

        Score score = Score.builder()
                .blueRibbonScore(blueRibbonScore)
                .sikSinScore(sikSinScore)
                .michelinScore(michelinScore)
                .build();

        // when
        Restaurant restaurant = Restaurant.builder()
                .id("test-id")
                .name("테스트 식당")
                .score(score)
                .build();

        // then
        assertThat(restaurant.getScore()).isNotNull();
        assertThat(restaurant.getScore().getBlueRibbonScore().getRibbonCount()).isEqualTo(RibbonType.RIBBON_THREE);
        assertThat(restaurant.getScore().getSikSinScore().getUserScore()).isEqualTo(4.5);
        assertThat(restaurant.getScore().getMichelinScore().getMichelinType()).isEqualTo(MichelinType.TWO_STAR);
    }

    @Test
    @DisplayName("OperatingHour 정보를 포함한 Restaurant 객체를 생성할 수 있다")
    void shouldCreateRestaurantWithOperatingHour() {
        // given
        OperatingHour operatingHour = OperatingHour.builder()
                .open("11:00")
                .close("22:00")
                .openWeekend("12:00")
                .closeWeekend("21:00")
                .dayOff("매주 월요일")
                .build();

        // when
        Restaurant restaurant = Restaurant.builder()
                .id("test-id")
                .name("테스트 식당")
                .operatingHour(operatingHour)
                .build();

        // then
        assertThat(restaurant.getOperatingHour()).isNotNull();
        assertThat(restaurant.getOperatingHour().getOpen()).isEqualTo("11:00");
        assertThat(restaurant.getOperatingHour().getClose()).isEqualTo("22:00");
        assertThat(restaurant.getOperatingHour().getDayOff()).isEqualTo("매주 월요일");
    }

    @Test
    @DisplayName("H3Index 정보를 포함한 Restaurant 객체를 생성할 수 있다")
    void shouldCreateRestaurantWithH3Index() {
        // given
        H3Index h3Index = H3Index.builder()
                .resFive("85283473fffffff")
                .resSix("862834707ffffff")
                .resSeven("87283470bffffff")
                .resEight("88283470b9fffff")
                .build();

        // when
        Restaurant restaurant = Restaurant.builder()
                .id("test-id")
                .name("테스트 식당")
                .h3Index(h3Index)
                .build();

        // then
        assertThat(restaurant.getH3Index()).isNotNull();
        assertThat(restaurant.getH3Index().getResSix()).isEqualTo("862834707ffffff");
    }

    @Test
    @DisplayName("Menu 정보를 포함한 Restaurant 객체를 생성할 수 있다")
    void shouldCreateRestaurantWithMenu() {
        // given
        SikSinMenuItem menuItem1 = SikSinMenuItem.builder()
                .menuNm("된장찌개")
                .price(10000)
                .build();

        SikSinMenuItem menuItem2 = SikSinMenuItem.builder()
                .menuNm("제육볶음")
                .price(12000)
                .build();

        Menu menu = Menu.builder()
                .blueRibbonMenu("대표 메뉴: 한우 불고기, 된장찌개")
                .sikSinMenu(List.of(menuItem1, menuItem2))
                .build();

        // when
        Restaurant restaurant = Restaurant.builder()
                .id("test-id")
                .name("테스트 식당")
                .menu(menu)
                .build();

        // then
        assertThat(restaurant.getMenu()).isNotNull();
        assertThat(restaurant.getMenu().getBlueRibbonMenu()).contains("한우 불고기");
        assertThat(restaurant.getMenu().getSikSinMenu()).hasSize(2);
        assertThat(restaurant.getMenu().getSikSinMenu().get(0).getMenuNm()).isEqualTo("된장찌개");
    }

    @Test
    @DisplayName("FoodTypes 목록을 포함한 Restaurant 객체를 생성할 수 있다")
    void shouldCreateRestaurantWithFoodTypes() {
        // given
        List<String> foodTypes = List.of("한식", "가정식", "백반");

        // when
        Restaurant restaurant = Restaurant.builder()
                .id("test-id")
                .name("테스트 식당")
                .foodTypes(foodTypes)
                .build();

        // then
        assertThat(restaurant.getFoodTypes()).hasSize(3);
        assertThat(restaurant.getFoodTypes()).contains("한식", "가정식", "백반");
    }

    @Test
    @DisplayName("주차 및 발렛 상태를 포함한 Restaurant 객체를 생성할 수 있다")
    void shouldCreateRestaurantWithParkingStatus() {
        // when
        Restaurant restaurant = Restaurant.builder()
                .id("test-id")
                .name("테스트 식당")
                .parkingYn(ParkingStatus.AVAILABLE)
                .valetYn(ParkingStatus.NOT_AVAILABLE)
                .build();

        // then
        assertThat(restaurant.getParkingYn()).isEqualTo(ParkingStatus.AVAILABLE);
        assertThat(restaurant.getValetYn()).isEqualTo(ParkingStatus.NOT_AVAILABLE);
    }

    @Test
    @DisplayName("모든 필드를 포함한 Restaurant 객체를 생성할 수 있다")
    void shouldCreateFullRestaurant() {
        // given
        LocalDateTime now = LocalDateTime.now();

        CpId cpId = CpId.builder()
                .blueRibbonId(12345L)
                .build();

        GeoJsonPoint coordinates = new GeoJsonPoint(126.9780, 37.5665);

        Score score = Score.builder()
                .blueRibbonScore(Score.BlueRibbonScore.builder()
                        .ribbonCount(RibbonType.RIBBON_TWO)
                        .build())
                .build();

        // when
        Restaurant restaurant = Restaurant.builder()
                .id("full-restaurant-id")
                .cpId(cpId)
                .name("완전한 식당")
                .address("서울특별시 강남구 역삼동 123-45")
                .coordinates(coordinates)
                .phone("02-1234-5678")
                .foodTypes(List.of("한식", "퓨전"))
                .parkingYn(ParkingStatus.AVAILABLE)
                .valetYn(ParkingStatus.NOT_AVAILABLE)
                .province(Province.SEOUL)
                .score(score)
                .createdAt(now)
                .updatedAt(now)
                .build();

        // then
        assertThat(restaurant.getId()).isEqualTo("full-restaurant-id");
        assertThat(restaurant.getName()).isEqualTo("완전한 식당");
        assertThat(restaurant.getPhone()).isEqualTo("02-1234-5678");
        assertThat(restaurant.getProvince()).isEqualTo(Province.SEOUL);
        assertThat(restaurant.getCreatedAt()).isEqualTo(now);
    }
}
