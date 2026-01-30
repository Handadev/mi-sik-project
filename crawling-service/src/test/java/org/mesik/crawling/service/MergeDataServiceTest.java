package org.mesik.crawling.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mesik.crawling.domain.entity.Restaurant;
import org.mesik.crawling.domain.enums.MainCategory;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("MergeDataService 테스트")
class MergeDataServiceTest {

    private MergeDataService mergeDataService;

    @BeforeEach
    void setUp() {
        mergeDataService = new MergeDataServiceImpl();
    }

    // === merge 메서드 테스트 ===

    @Test
    @DisplayName("merge - 기존 값이 있으면 incoming이 null이어도 유지")
    void merge_shouldPreserveExistingValuesWhenIncomingIsNull() {
        // given
        Restaurant existing = Restaurant.builder()
                .id("existing-id")
                .name("기존 맛집")
                .address("서울 강남구 테헤란로 123")
                .phone("02-1234-5678")
                .parkingYn("Y")
                .valetYn("N")
                .province("서울")
                .createdAt(LocalDateTime.of(2024, 1, 1, 0, 0))
                .build();

        Restaurant incoming = Restaurant.builder()
                .name(null)
                .address(null)
                .phone(null)
                .build();

        // when
        Restaurant merged = mergeDataService.merge(existing, incoming);

        // then
        assertThat(merged.getId()).isEqualTo("existing-id");
        assertThat(merged.getName()).isEqualTo("기존 맛집");
        assertThat(merged.getAddress()).isEqualTo("서울 강남구 테헤란로 123");
        assertThat(merged.getPhone()).isEqualTo("02-1234-5678");
        assertThat(merged.getParkingYn()).isEqualTo("Y");
        assertThat(merged.getValetYn()).isEqualTo("N");
        assertThat(merged.getProvince()).isEqualTo("서울");
        assertThat(merged.getCreatedAt()).isEqualTo(LocalDateTime.of(2024, 1, 1, 0, 0));
    }

    @Test
    @DisplayName("merge - 기존 null 필드는 incoming 값으로 채움")
    void merge_shouldFillNullFieldsWithIncomingValues() {
        // given
        Restaurant existing = Restaurant.builder()
                .id("existing-id")
                .name("기존 맛집")
                .address(null)
                .phone(null)
                .parkingYn(null)
                .build();

        Restaurant incoming = Restaurant.builder()
                .name("새로운 이름")
                .address("서울 강남구 도산대로 456")
                .phone("02-9876-5432")
                .parkingYn("Y")
                .valetYn("Y")
                .province("서울")
                .build();

        // when
        Restaurant merged = mergeDataService.merge(existing, incoming);

        // then
        assertThat(merged.getId()).isEqualTo("existing-id");
        assertThat(merged.getName()).isEqualTo("기존 맛집"); // existing 우선
        assertThat(merged.getAddress()).isEqualTo("서울 강남구 도산대로 456"); // null이었으므로 채움
        assertThat(merged.getPhone()).isEqualTo("02-9876-5432"); // null이었으므로 채움
        assertThat(merged.getParkingYn()).isEqualTo("Y"); // null이었으므로 채움
        assertThat(merged.getValetYn()).isEqualTo("Y");
        assertThat(merged.getProvince()).isEqualTo("서울");
    }

    @Test
    @DisplayName("merge - CP ID 병합: 각 CP별 ID를 개별 저장")
    void merge_shouldMergeCpIds() {
        // given
        Restaurant existing = Restaurant.builder()
                .id("existing-id")
                .cpId(Restaurant.CpId.builder()
                        .blueRibbonId(100L)
                        .sikSinId(null)
                        .michelinId(null)
                        .build())
                .build();

        Restaurant incoming = Restaurant.builder()
                .cpId(Restaurant.CpId.builder()
                        .blueRibbonId(200L) // 다른 값이지만 existing 우선
                        .sikSinId(300L)
                        .michelinId(400L)
                        .build())
                .build();

        // when
        Restaurant merged = mergeDataService.merge(existing, incoming);

        // then
        assertThat(merged.getCpId()).isNotNull();
        assertThat(merged.getCpId().getBlueRibbonId()).isEqualTo(100L); // existing 우선
        assertThat(merged.getCpId().getSikSinId()).isEqualTo(300L); // null이었으므로 채움
        assertThat(merged.getCpId().getMichelinId()).isEqualTo(400L); // null이었으므로 채움
    }

    @Test
    @DisplayName("merge - Score 병합: 각 CP별 점수 개별 저장")
    void merge_shouldMergeScores() {
        // given
        Restaurant existing = Restaurant.builder()
                .id("existing-id")
                .score(Restaurant.Score.builder()
                        .blueRibbonScore(Restaurant.BlueRibbonScore.builder()
                                .ribbonCount("3")
                                .build())
                        .sikSinScore(null)
                        .michelinScore(null)
                        .build())
                .build();

        Restaurant incoming = Restaurant.builder()
                .score(Restaurant.Score.builder()
                        .blueRibbonScore(Restaurant.BlueRibbonScore.builder()
                                .ribbonCount("2")
                                .build())
                        .sikSinScore(Restaurant.SikSinScore.builder()
                                .sikSinCount(100)
                                .userScore(4.5)
                                .build())
                        .michelinScore(Restaurant.MichelinScore.builder()
                                .michelinType("STAR_1")
                                .isGreenStar(true)
                                .build())
                        .build())
                .build();

        // when
        Restaurant merged = mergeDataService.merge(existing, incoming);

        // then
        assertThat(merged.getScore()).isNotNull();
        assertThat(merged.getScore().getBlueRibbonScore().getRibbonCount()).isEqualTo("3"); // existing 우선
        assertThat(merged.getScore().getSikSinScore()).isNotNull();
        assertThat(merged.getScore().getSikSinScore().getSikSinCount()).isEqualTo(100);
        assertThat(merged.getScore().getSikSinScore().getUserScore()).isEqualTo(4.5);
        assertThat(merged.getScore().getMichelinScore()).isNotNull();
        assertThat(merged.getScore().getMichelinScore().getMichelinType()).isEqualTo("STAR_1");
        assertThat(merged.getScore().getMichelinScore().getIsGreenStar()).isTrue();
    }

    @Test
    @DisplayName("merge - Menu 병합: 각 CP별 메뉴 개별 저장")
    void merge_shouldMergeMenus() {
        // given
        Restaurant existing = Restaurant.builder()
                .id("existing-id")
                .menu(Restaurant.Menu.builder()
                        .blueRibbonMenu("삼겹살, 김치찌개")
                        .sikSinMenu(null)
                        .build())
                .build();

        Restaurant incoming = Restaurant.builder()
                .menu(Restaurant.Menu.builder()
                        .blueRibbonMenu("된장찌개")
                        .sikSinMenu(Arrays.asList(
                                Restaurant.SikSinMenuItem.builder()
                                        .menuNm("돼지갈비")
                                        .price(15000L)
                                        .build(),
                                Restaurant.SikSinMenuItem.builder()
                                        .menuNm("냉면")
                                        .price(10000L)
                                        .build()
                        ))
                        .build())
                .build();

        // when
        Restaurant merged = mergeDataService.merge(existing, incoming);

        // then
        assertThat(merged.getMenu()).isNotNull();
        assertThat(merged.getMenu().getBlueRibbonMenu()).isEqualTo("삼겹살, 김치찌개"); // existing 우선
        assertThat(merged.getMenu().getSikSinMenu()).hasSize(2);
        assertThat(merged.getMenu().getSikSinMenu().get(0).getMenuNm()).isEqualTo("돼지갈비");
    }

    @Test
    @DisplayName("merge - Site 병합: 각 사이트별 URL 개별 저장")
    void merge_shouldMergeSites() {
        // given
        Restaurant existing = Restaurant.builder()
                .id("existing-id")
                .site(Restaurant.Site.builder()
                        .restaurantSite("https://restaurant.com")
                        .blueRibbonSite("https://blueribbon.com/123")
                        .sikSinSite(null)
                        .michelinSite(null)
                        .build())
                .build();

        Restaurant incoming = Restaurant.builder()
                .site(Restaurant.Site.builder()
                        .restaurantSite("https://new-restaurant.com")
                        .blueRibbonSite("https://blueribbon.com/456")
                        .sikSinSite("https://siksin.com/789")
                        .michelinSite("https://michelin.com/abc")
                        .build())
                .build();

        // when
        Restaurant merged = mergeDataService.merge(existing, incoming);

        // then
        assertThat(merged.getSite()).isNotNull();
        assertThat(merged.getSite().getRestaurantSite()).isEqualTo("https://restaurant.com"); // existing 우선
        assertThat(merged.getSite().getBlueRibbonSite()).isEqualTo("https://blueribbon.com/123"); // existing 우선
        assertThat(merged.getSite().getSikSinSite()).isEqualTo("https://siksin.com/789"); // null이었으므로 채움
        assertThat(merged.getSite().getMichelinSite()).isEqualTo("https://michelin.com/abc"); // null이었으므로 채움
    }

    @Test
    @DisplayName("merge - mainCategory 병합: existing이 null이면 incoming 사용")
    void merge_shouldMergeMainCategory() {
        // given
        Restaurant existing = Restaurant.builder()
                .id("existing-id")
                .mainCategory(null)
                .build();

        Restaurant incoming = Restaurant.builder()
                .mainCategory(MainCategory.KOREAN)
                .build();

        // when
        Restaurant merged = mergeDataService.merge(existing, incoming);

        // then
        assertThat(merged.getMainCategory()).isEqualTo(MainCategory.KOREAN);
    }

    @Test
    @DisplayName("merge - mainCategory 병합: existing이 있으면 우선")
    void merge_shouldPreserveExistingMainCategory() {
        // given
        Restaurant existing = Restaurant.builder()
                .id("existing-id")
                .mainCategory(MainCategory.JAPANESE)
                .build();

        Restaurant incoming = Restaurant.builder()
                .mainCategory(MainCategory.KOREAN)
                .build();

        // when
        Restaurant merged = mergeDataService.merge(existing, incoming);

        // then
        assertThat(merged.getMainCategory()).isEqualTo(MainCategory.JAPANESE);
    }

    @Test
    @DisplayName("merge - coordinates 병합: existing이 null이면 incoming 사용")
    void merge_shouldMergeCoordinates() {
        // given
        Restaurant existing = Restaurant.builder()
                .id("existing-id")
                .coordinates(null)
                .build();

        Restaurant incoming = Restaurant.builder()
                .coordinates(new GeoJsonPoint(127.0, 37.5))
                .build();

        // when
        Restaurant merged = mergeDataService.merge(existing, incoming);

        // then
        assertThat(merged.getCoordinates()).isNotNull();
        assertThat(merged.getCoordinates().getX()).isEqualTo(127.0);
        assertThat(merged.getCoordinates().getY()).isEqualTo(37.5);
    }

    @Test
    @DisplayName("merge - H3Index 병합: existing이 null이면 incoming 사용")
    void merge_shouldMergeH3Index() {
        // given
        Restaurant existing = Restaurant.builder()
                .id("existing-id")
                .h3Index(null)
                .build();

        Restaurant incoming = Restaurant.builder()
                .h3Index(Restaurant.H3Index.builder()
                        .resFive("855c6a83fffffff")
                        .resSix("865c6a837ffffff")
                        .resSeven("875c6a831ffffff")
                        .resEight("885c6a8303fffff")
                        .build())
                .build();

        // when
        Restaurant merged = mergeDataService.merge(existing, incoming);

        // then
        assertThat(merged.getH3Index()).isNotNull();
        assertThat(merged.getH3Index().getResFive()).isEqualTo("855c6a83fffffff");
        assertThat(merged.getH3Index().getResSix()).isEqualTo("865c6a837ffffff");
    }

    @Test
    @DisplayName("merge - OperatingHour 병합: existing이 null이면 incoming 사용")
    void merge_shouldMergeOperatingHour() {
        // given
        Restaurant existing = Restaurant.builder()
                .id("existing-id")
                .operatingHour(null)
                .build();

        Restaurant incoming = Restaurant.builder()
                .operatingHour(Restaurant.OperatingHour.builder()
                        .open("11:00")
                        .close("22:00")
                        .openWeekend("12:00")
                        .closeWeekend("21:00")
                        .dayOff("월요일")
                        .build())
                .build();

        // when
        Restaurant merged = mergeDataService.merge(existing, incoming);

        // then
        assertThat(merged.getOperatingHour()).isNotNull();
        assertThat(merged.getOperatingHour().getOpen()).isEqualTo("11:00");
        assertThat(merged.getOperatingHour().getClose()).isEqualTo("22:00");
        assertThat(merged.getOperatingHour().getDayOff()).isEqualTo("월요일");
    }

    @Test
    @DisplayName("merge - updatedAt은 현재 시간으로 갱신")
    void merge_shouldUpdateUpdatedAt() {
        // given
        LocalDateTime oldTime = LocalDateTime.of(2024, 1, 1, 0, 0);
        Restaurant existing = Restaurant.builder()
                .id("existing-id")
                .updatedAt(oldTime)
                .build();

        Restaurant incoming = Restaurant.builder().build();

        // when
        Restaurant merged = mergeDataService.merge(existing, incoming);

        // then
        assertThat(merged.getUpdatedAt()).isNotNull();
        assertThat(merged.getUpdatedAt()).isAfter(oldTime);
    }

    // === mergeFoodTypes 메서드 테스트 ===

    @Test
    @DisplayName("mergeFoodTypes - foodTypes 합집합 반환 (중복 제거)")
    void mergeFoodTypes_shouldReturnUnionOfTypes() {
        // given
        List<String> existing = Arrays.asList("한식", "고기", "삼겹살");
        List<String> incoming = Arrays.asList("한식", "돼지고기", "삼겹살", "구이");

        // when
        List<String> merged = mergeDataService.mergeFoodTypes(existing, incoming);

        // then
        assertThat(merged).hasSize(5);
        assertThat(merged).containsExactlyInAnyOrder("한식", "고기", "삼겹살", "돼지고기", "구이");
    }

    @Test
    @DisplayName("mergeFoodTypes - existing이 null이면 incoming 반환")
    void mergeFoodTypes_shouldReturnIncomingWhenExistingIsNull() {
        // given
        List<String> incoming = Arrays.asList("한식", "고기");

        // when
        List<String> merged = mergeDataService.mergeFoodTypes(null, incoming);

        // then
        assertThat(merged).containsExactlyInAnyOrder("한식", "고기");
    }

    @Test
    @DisplayName("mergeFoodTypes - incoming이 null이면 existing 반환")
    void mergeFoodTypes_shouldReturnExistingWhenIncomingIsNull() {
        // given
        List<String> existing = Arrays.asList("한식", "고기");

        // when
        List<String> merged = mergeDataService.mergeFoodTypes(existing, null);

        // then
        assertThat(merged).containsExactlyInAnyOrder("한식", "고기");
    }

    @Test
    @DisplayName("mergeFoodTypes - 둘 다 null이면 빈 리스트 반환")
    void mergeFoodTypes_shouldReturnEmptyListWhenBothNull() {
        // when
        List<String> merged = mergeDataService.mergeFoodTypes(null, null);

        // then
        assertThat(merged).isEmpty();
    }

    // === mergeAll 메서드 테스트 ===

    @Test
    @DisplayName("mergeAll - 여러 레스토랑 순차적으로 병합")
    void mergeAll_shouldMergeMultipleRestaurants() {
        // given
        Restaurant r1 = Restaurant.builder()
                .id("r1-id")
                .name("맛집1")
                .address(null)
                .cpId(Restaurant.CpId.builder()
                        .blueRibbonId(100L)
                        .build())
                .foodTypes(Arrays.asList("한식"))
                .createdAt(LocalDateTime.of(2024, 1, 1, 0, 0))
                .build();

        Restaurant r2 = Restaurant.builder()
                .name("맛집2")
                .address("서울 강남구")
                .cpId(Restaurant.CpId.builder()
                        .sikSinId(200L)
                        .build())
                .foodTypes(Arrays.asList("고기", "구이"))
                .build();

        Restaurant r3 = Restaurant.builder()
                .name("맛집3")
                .phone("02-1234-5678")
                .cpId(Restaurant.CpId.builder()
                        .michelinId(300L)
                        .build())
                .foodTypes(Arrays.asList("한식", "특선요리"))
                .build();

        List<Restaurant> restaurants = Arrays.asList(r1, r2, r3);

        // when
        Restaurant merged = mergeDataService.mergeAll(restaurants);

        // then
        assertThat(merged.getId()).isEqualTo("r1-id"); // 첫 번째 id 유지
        assertThat(merged.getName()).isEqualTo("맛집1"); // 첫 번째 name 유지
        assertThat(merged.getAddress()).isEqualTo("서울 강남구"); // null이었으므로 두 번째에서 채움
        assertThat(merged.getPhone()).isEqualTo("02-1234-5678"); // null이었으므로 세 번째에서 채움

        assertThat(merged.getCpId().getBlueRibbonId()).isEqualTo(100L);
        assertThat(merged.getCpId().getSikSinId()).isEqualTo(200L);
        assertThat(merged.getCpId().getMichelinId()).isEqualTo(300L);

        assertThat(merged.getFoodTypes()).containsExactlyInAnyOrder("한식", "고기", "구이", "특선요리");

        assertThat(merged.getCreatedAt()).isEqualTo(LocalDateTime.of(2024, 1, 1, 0, 0));
    }

    @Test
    @DisplayName("mergeAll - 빈 리스트이면 null 반환")
    void mergeAll_shouldReturnNullWhenEmptyList() {
        // when
        Restaurant merged = mergeDataService.mergeAll(List.of());

        // then
        assertThat(merged).isNull();
    }

    @Test
    @DisplayName("mergeAll - 하나만 있으면 그대로 반환")
    void mergeAll_shouldReturnSingleRestaurant() {
        // given
        Restaurant r1 = Restaurant.builder()
                .id("r1-id")
                .name("맛집1")
                .build();

        // when
        Restaurant merged = mergeDataService.mergeAll(List.of(r1));

        // then
        assertThat(merged.getId()).isEqualTo("r1-id");
        assertThat(merged.getName()).isEqualTo("맛집1");
    }

    // === 통합 테스트 ===

    @Test
    @DisplayName("통합 테스트 - 전체 필드 병합")
    void merge_shouldMergeAllFieldsCorrectly() {
        // given
        Restaurant blueRibbonData = Restaurant.builder()
                .name("블루리본 맛집")
                .address("서울 강남구 테헤란로 123")
                .phone("02-1234-5678")
                .cpId(Restaurant.CpId.builder()
                        .blueRibbonId(100L)
                        .build())
                .site(Restaurant.Site.builder()
                        .blueRibbonSite("https://blueribbon.com/100")
                        .build())
                .score(Restaurant.Score.builder()
                        .blueRibbonScore(Restaurant.BlueRibbonScore.builder()
                                .ribbonCount("3")
                                .build())
                        .build())
                .menu(Restaurant.Menu.builder()
                        .blueRibbonMenu("삼겹살, 김치찌개")
                        .build())
                .foodTypes(Arrays.asList("한식", "고기"))
                .coordinates(new GeoJsonPoint(127.0, 37.5))
                .h3Index(Restaurant.H3Index.builder()
                        .resFive("855c6a83fffffff")
                        .build())
                .createdAt(LocalDateTime.of(2024, 1, 1, 0, 0))
                .build();

        Restaurant sikSinData = Restaurant.builder()
                .name("식신 맛집")
                .parkingYn("Y")
                .valetYn("N")
                .province("서울")
                .cpId(Restaurant.CpId.builder()
                        .sikSinId(200L)
                        .build())
                .site(Restaurant.Site.builder()
                        .sikSinSite("https://siksin.com/200")
                        .build())
                .score(Restaurant.Score.builder()
                        .sikSinScore(Restaurant.SikSinScore.builder()
                                .sikSinCount(500)
                                .userScore(4.8)
                                .build())
                        .build())
                .menu(Restaurant.Menu.builder()
                        .sikSinMenu(Arrays.asList(
                                Restaurant.SikSinMenuItem.builder()
                                        .menuNm("돼지갈비")
                                        .price(15000L)
                                        .build()
                        ))
                        .build())
                .foodTypes(Arrays.asList("한식", "구이", "삼겹살"))
                .operatingHour(Restaurant.OperatingHour.builder()
                        .open("11:00")
                        .close("22:00")
                        .build())
                .build();

        // when
        Restaurant merged = mergeDataService.merge(blueRibbonData, sikSinData);

        // then
        // 기본 정보
        assertThat(merged.getName()).isEqualTo("블루리본 맛집");
        assertThat(merged.getAddress()).isEqualTo("서울 강남구 테헤란로 123");
        assertThat(merged.getPhone()).isEqualTo("02-1234-5678");
        assertThat(merged.getParkingYn()).isEqualTo("Y");
        assertThat(merged.getValetYn()).isEqualTo("N");
        assertThat(merged.getProvince()).isEqualTo("서울");

        // CP IDs
        assertThat(merged.getCpId().getBlueRibbonId()).isEqualTo(100L);
        assertThat(merged.getCpId().getSikSinId()).isEqualTo(200L);

        // Sites
        assertThat(merged.getSite().getBlueRibbonSite()).isEqualTo("https://blueribbon.com/100");
        assertThat(merged.getSite().getSikSinSite()).isEqualTo("https://siksin.com/200");

        // Scores
        assertThat(merged.getScore().getBlueRibbonScore().getRibbonCount()).isEqualTo("3");
        assertThat(merged.getScore().getSikSinScore().getUserScore()).isEqualTo(4.8);

        // Menus
        assertThat(merged.getMenu().getBlueRibbonMenu()).isEqualTo("삼겹살, 김치찌개");
        assertThat(merged.getMenu().getSikSinMenu()).hasSize(1);

        // FoodTypes (합집합)
        assertThat(merged.getFoodTypes()).containsExactlyInAnyOrder("한식", "고기", "구이", "삼겹살");

        // Coordinates & H3Index
        assertThat(merged.getCoordinates()).isNotNull();
        assertThat(merged.getH3Index()).isNotNull();

        // OperatingHour
        assertThat(merged.getOperatingHour()).isNotNull();
        assertThat(merged.getOperatingHour().getOpen()).isEqualTo("11:00");

        // Timestamps
        assertThat(merged.getCreatedAt()).isEqualTo(LocalDateTime.of(2024, 1, 1, 0, 0));
        assertThat(merged.getUpdatedAt()).isNotNull();
    }
}
