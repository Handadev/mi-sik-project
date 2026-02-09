package org.mesik.crawling.domain.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mesik.crawling.domain.entity.Restaurant;
import org.mesik.crawling.domain.enums.MainCategory;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("RestaurantDetailInfo 단위 테스트")
class RestaurantDetailInfoTest {

    @Nested
    @DisplayName("toMap()")
    class ToMapTest {

        @Test
        @DisplayName("모든 필드가 올바르게 Map으로 변환된다")
        void shouldConvertAllFieldsToMap() {
            // given
            RestaurantDetailInfo detailInfo = new RestaurantDetailInfo(
                    "restaurant-123",
                    "맛있는 식당",
                    "서울 강남구 테헤란로 123",
                    37.5665,
                    126.9780,
                    List.of("한식", "중식"),
                    MainCategory.KOREAN,
                    12345L,
                    67890L,
                    11111L,
                    "3",
                    100,
                    4.2,
                    "ONE_STAR",
                    true,
                    4.5,
                    150L
            );

            // when
            Map<String, String> result = detailInfo.toMap();

            // then
            assertThat(result).containsEntry("id", "restaurant-123");
            assertThat(result).containsEntry("name", "맛있는 식당");
            assertThat(result).containsEntry("address", "서울 강남구 테헤란로 123");
            assertThat(result).containsEntry("lat", "37.5665");
            assertThat(result).containsEntry("lng", "126.978");
            assertThat(result).containsEntry("foodTypes", "[\"한식\",\"중식\"]");
            assertThat(result).containsEntry("mainCategory", "KOREAN");
            assertThat(result).containsEntry("blueRibbonId", "12345");
            assertThat(result).containsEntry("sikSinId", "67890");
            assertThat(result).containsEntry("michelinId", "11111");
            assertThat(result).containsEntry("ribbonCount", "3");
            assertThat(result).containsEntry("sikSinCount", "100");
            assertThat(result).containsEntry("userScore", "4.2");
            assertThat(result).containsEntry("michelinType", "ONE_STAR");
            assertThat(result).containsEntry("isGreenStar", "true");
            assertThat(result).containsEntry("avgRating", "4.5");
            assertThat(result).containsEntry("reviewCount", "150");
        }

        @Test
        @DisplayName("null 필드는 빈 문자열로 변환된다")
        void shouldHandleNullFields() {
            // given
            RestaurantDetailInfo detailInfo = new RestaurantDetailInfo(
                    "restaurant-123",
                    "맛있는 식당",
                    "서울 강남구 테헤란로 123",
                    37.5665,
                    126.9780,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null
            );

            // when
            Map<String, String> result = detailInfo.toMap();

            // then
            assertThat(result).containsEntry("foodTypes", "[]");
            assertThat(result).containsEntry("mainCategory", "");
            assertThat(result).containsEntry("blueRibbonId", "");
            assertThat(result).containsEntry("sikSinId", "");
            assertThat(result).containsEntry("michelinId", "");
            assertThat(result).containsEntry("ribbonCount", "");
            assertThat(result).containsEntry("sikSinCount", "");
            assertThat(result).containsEntry("userScore", "");
            assertThat(result).containsEntry("michelinType", "");
            assertThat(result).containsEntry("isGreenStar", "");
            assertThat(result).containsEntry("avgRating", "");
            assertThat(result).containsEntry("reviewCount", "");
        }
    }

    @Nested
    @DisplayName("fromMap()")
    class FromMapTest {

        @Test
        @DisplayName("Map에서 RestaurantDetailInfo로 올바르게 변환된다")
        void shouldConvertMapToDetailInfo() {
            // given
            Map<String, String> map = new HashMap<>();
            map.put("id", "restaurant-123");
            map.put("name", "맛있는 식당");
            map.put("address", "서울 강남구 테헤란로 123");
            map.put("lat", "37.5665");
            map.put("lng", "126.9780");
            map.put("foodTypes", "[\"한식\",\"중식\"]");
            map.put("mainCategory", "KOREAN");
            map.put("blueRibbonId", "12345");
            map.put("sikSinId", "67890");
            map.put("michelinId", "11111");
            map.put("ribbonCount", "3");
            map.put("sikSinCount", "100");
            map.put("userScore", "4.2");
            map.put("michelinType", "ONE_STAR");
            map.put("isGreenStar", "true");
            map.put("avgRating", "4.5");
            map.put("reviewCount", "150");

            // when
            RestaurantDetailInfo result = RestaurantDetailInfo.fromMap(map);

            // then
            assertThat(result.id()).isEqualTo("restaurant-123");
            assertThat(result.name()).isEqualTo("맛있는 식당");
            assertThat(result.address()).isEqualTo("서울 강남구 테헤란로 123");
            assertThat(result.lat()).isEqualTo(37.5665);
            assertThat(result.lng()).isEqualTo(126.9780);
            assertThat(result.foodTypes()).containsExactly("한식", "중식");
            assertThat(result.mainCategory()).isEqualTo(MainCategory.KOREAN);
            assertThat(result.blueRibbonId()).isEqualTo(12345L);
            assertThat(result.sikSinId()).isEqualTo(67890L);
            assertThat(result.michelinId()).isEqualTo(11111L);
            assertThat(result.ribbonCount()).isEqualTo("3");
            assertThat(result.sikSinCount()).isEqualTo(100);
            assertThat(result.userScore()).isEqualTo(4.2);
            assertThat(result.michelinType()).isEqualTo("ONE_STAR");
            assertThat(result.isGreenStar()).isTrue();
            assertThat(result.avgRating()).isEqualTo(4.5);
            assertThat(result.reviewCount()).isEqualTo(150L);
        }

        @Test
        @DisplayName("빈 문자열 필드는 null로 변환된다")
        void shouldHandleEmptyStrings() {
            // given
            Map<String, String> map = new HashMap<>();
            map.put("id", "restaurant-123");
            map.put("name", "맛있는 식당");
            map.put("address", "서울 강남구 테헤란로 123");
            map.put("lat", "37.5665");
            map.put("lng", "126.9780");
            map.put("foodTypes", "[]");
            map.put("mainCategory", "");
            map.put("blueRibbonId", "");
            map.put("sikSinId", "");
            map.put("michelinId", "");
            map.put("ribbonCount", "");
            map.put("sikSinCount", "");
            map.put("userScore", "");
            map.put("michelinType", "");
            map.put("isGreenStar", "");
            map.put("avgRating", "");
            map.put("reviewCount", "");

            // when
            RestaurantDetailInfo result = RestaurantDetailInfo.fromMap(map);

            // then
            assertThat(result.foodTypes()).isEmpty();
            assertThat(result.mainCategory()).isNull();
            assertThat(result.blueRibbonId()).isNull();
            assertThat(result.sikSinId()).isNull();
            assertThat(result.michelinId()).isNull();
            assertThat(result.ribbonCount()).isNull();
            assertThat(result.sikSinCount()).isNull();
            assertThat(result.userScore()).isNull();
            assertThat(result.michelinType()).isNull();
            assertThat(result.isGreenStar()).isNull();
            assertThat(result.avgRating()).isNull();
            assertThat(result.reviewCount()).isNull();
        }
    }

    @Nested
    @DisplayName("fromRestaurant()")
    class FromRestaurantTest {

        @Test
        @DisplayName("Restaurant 엔티티에서 RestaurantDetailInfo로 올바르게 변환된다")
        void shouldConvertRestaurantToDetailInfo() {
            // given
            Restaurant restaurant = Restaurant.builder()
                    .id("restaurant-123")
                    .name("맛있는 식당")
                    .normalizedAddress("서울 강남구 테헤란로 123")
                    .coordinates(new GeoJsonPoint(126.9780, 37.5665))
                    .foodTypes(List.of("한식", "중식"))
                    .mainCategory(MainCategory.KOREAN)
                    .cpId(Restaurant.CpId.builder()
                            .blueRibbonId(12345L)
                            .sikSinId(67890L)
                            .michelinId(11111L)
                            .build())
                    .score(Restaurant.Score.builder()
                            .blueRibbonScore(Restaurant.BlueRibbonScore.builder().ribbonCount("3").build())
                            .sikSinScore(Restaurant.SikSinScore.builder().sikSinCount(100).userScore(4.2).build())
                            .michelinScore(Restaurant.MichelinScore.builder().michelinType("ONE_STAR").isGreenStar(true).build())
                            .build())
                    .build();

            // when
            RestaurantDetailInfo result = RestaurantDetailInfo.fromRestaurant(restaurant);

            // then
            assertThat(result.id()).isEqualTo("restaurant-123");
            assertThat(result.name()).isEqualTo("맛있는 식당");
            assertThat(result.address()).isEqualTo("서울 강남구 테헤란로 123");
            assertThat(result.lat()).isEqualTo(37.5665);
            assertThat(result.lng()).isEqualTo(126.9780);
            assertThat(result.foodTypes()).containsExactly("한식", "중식");
            assertThat(result.mainCategory()).isEqualTo(MainCategory.KOREAN);
            assertThat(result.blueRibbonId()).isEqualTo(12345L);
            assertThat(result.sikSinId()).isEqualTo(67890L);
            assertThat(result.michelinId()).isEqualTo(11111L);
            assertThat(result.ribbonCount()).isEqualTo("3");
            assertThat(result.sikSinCount()).isEqualTo(100);
            assertThat(result.userScore()).isEqualTo(4.2);
            assertThat(result.michelinType()).isEqualTo("ONE_STAR");
            assertThat(result.isGreenStar()).isTrue();
        }

        @Test
        @DisplayName("score가 null이면 score 필드들이 null이다")
        void shouldHandleNullScore() {
            // given
            Restaurant restaurant = Restaurant.builder()
                    .id("restaurant-123")
                    .name("맛있는 식당")
                    .normalizedAddress("서울 강남구 테헤란로 123")
                    .coordinates(new GeoJsonPoint(126.9780, 37.5665))
                    .foodTypes(List.of("한식"))
                    .build();

            // when
            RestaurantDetailInfo result = RestaurantDetailInfo.fromRestaurant(restaurant);

            // then
            assertThat(result.ribbonCount()).isNull();
            assertThat(result.sikSinCount()).isNull();
            assertThat(result.userScore()).isNull();
            assertThat(result.michelinType()).isNull();
            assertThat(result.isGreenStar()).isNull();
        }

        @Test
        @DisplayName("coordinates가 null이면 lat, lng는 0.0이다")
        void shouldHandleNullCoordinates() {
            // given
            Restaurant restaurant = Restaurant.builder()
                    .id("restaurant-123")
                    .name("맛있는 식당")
                    .normalizedAddress("서울 강남구 테헤란로 123")
                    .coordinates(null)
                    .foodTypes(List.of("한식"))
                    .build();

            // when
            RestaurantDetailInfo result = RestaurantDetailInfo.fromRestaurant(restaurant);

            // then
            assertThat(result.lat()).isEqualTo(0.0);
            assertThat(result.lng()).isEqualTo(0.0);
        }
    }

    @Nested
    @DisplayName("roundtrip 테스트")
    class RoundtripTest {

        @Test
        @DisplayName("toMap() -> fromMap() 변환 후 데이터가 보존된다")
        void shouldPreserveDataAfterRoundtrip() {
            // given
            RestaurantDetailInfo original = new RestaurantDetailInfo(
                    "restaurant-123",
                    "맛있는 식당",
                    "서울 강남구 테헤란로 123",
                    37.5665,
                    126.9780,
                    List.of("한식", "중식", "일식"),
                    MainCategory.KOREAN,
                    12345L,
                    67890L,
                    11111L,
                    "3",
                    100,
                    4.2,
                    "ONE_STAR",
                    true,
                    4.5,
                    150L
            );

            // when
            Map<String, String> map = original.toMap();
            RestaurantDetailInfo result = RestaurantDetailInfo.fromMap(map);

            // then
            assertThat(result).isEqualTo(original);
        }

        @Test
        @DisplayName("null 필드가 있어도 roundtrip 데이터가 보존된다")
        void shouldPreserveDataWithNullFieldsAfterRoundtrip() {
            // given
            RestaurantDetailInfo original = new RestaurantDetailInfo(
                    "restaurant-123",
                    "맛있는 식당",
                    "서울 강남구 테헤란로 123",
                    37.5665,
                    126.9780,
                    List.of("한식"),
                    null,
                    null,
                    67890L,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null
            );

            // when
            Map<String, String> map = original.toMap();
            RestaurantDetailInfo result = RestaurantDetailInfo.fromMap(map);

            // then
            assertThat(result).isEqualTo(original);
        }
    }

    @Nested
    @DisplayName("toMarkerInfo() 호환성 테스트")
    class ToMarkerInfoTest {

        @Test
        @DisplayName("RestaurantDetailInfo에서 RestaurantMarkerInfo로 변환된다")
        void shouldConvertToMarkerInfo() {
            // given
            RestaurantDetailInfo detailInfo = new RestaurantDetailInfo(
                    "restaurant-123",
                    "맛있는 식당",
                    "서울 강남구 테헤란로 123",
                    37.5665,
                    126.9780,
                    List.of("한식", "중식"),
                    MainCategory.KOREAN,
                    12345L,
                    67890L,
                    11111L,
                    "3",
                    100,
                    4.2,
                    "ONE_STAR",
                    true,
                    4.5,
                    150L
            );

            // when
            RestaurantMarkerInfo markerInfo = detailInfo.toMarkerInfo();

            // then
            assertThat(markerInfo.id()).isEqualTo("restaurant-123");
            assertThat(markerInfo.name()).isEqualTo("맛있는 식당");
            assertThat(markerInfo.address()).isEqualTo("서울 강남구 테헤란로 123");
            assertThat(markerInfo.lat()).isEqualTo(37.5665);
            assertThat(markerInfo.lng()).isEqualTo(126.9780);
            assertThat(markerInfo.foodTypes()).containsExactly("한식", "중식");
            assertThat(markerInfo.mainCategory()).isEqualTo(MainCategory.KOREAN);
            assertThat(markerInfo.blueRibbonId()).isEqualTo(12345L);
            assertThat(markerInfo.sikSinId()).isEqualTo(67890L);
            assertThat(markerInfo.michelinId()).isEqualTo(11111L);
        }
    }
}
