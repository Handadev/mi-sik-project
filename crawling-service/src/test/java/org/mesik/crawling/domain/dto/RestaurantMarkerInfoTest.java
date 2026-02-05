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

@DisplayName("RestaurantMarkerInfo 단위 테스트")
class RestaurantMarkerInfoTest {

    @Nested
    @DisplayName("toMap()")
    class ToMapTest {

        @Test
        @DisplayName("모든 필드가 올바르게 Map으로 변환된다")
        void shouldConvertAllFieldsToMap() {
            // given
            RestaurantMarkerInfo markerInfo = new RestaurantMarkerInfo(
                    "restaurant-123",
                    "맛있는 식당",
                    "서울 강남구 테헤란로 123",
                    37.5665,
                    126.9780,
                    List.of("한식", "중식"),
                    MainCategory.KOREAN,
                    12345L,
                    67890L,
                    11111L
            );

            // when
            Map<String, String> result = markerInfo.toMap();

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
        }

        @Test
        @DisplayName("foodTypes가 null이면 빈 배열로 변환된다")
        void shouldHandleNullFoodTypes() {
            // given
            RestaurantMarkerInfo markerInfo = new RestaurantMarkerInfo(
                    "restaurant-123",
                    "맛있는 식당",
                    "서울 강남구 테헤란로 123",
                    37.5665,
                    126.9780,
                    null,
                    MainCategory.KOREAN,
                    null,
                    null,
                    null
            );

            // when
            Map<String, String> result = markerInfo.toMap();

            // then
            assertThat(result).containsEntry("foodTypes", "[]");
        }

        @Test
        @DisplayName("foodTypes가 비어있으면 빈 배열로 변환된다")
        void shouldHandleEmptyFoodTypes() {
            // given
            RestaurantMarkerInfo markerInfo = new RestaurantMarkerInfo(
                    "restaurant-123",
                    "맛있는 식당",
                    "서울 강남구 테헤란로 123",
                    37.5665,
                    126.9780,
                    List.of(),
                    MainCategory.KOREAN,
                    null,
                    null,
                    null
            );

            // when
            Map<String, String> result = markerInfo.toMap();

            // then
            assertThat(result).containsEntry("foodTypes", "[]");
        }

        @Test
        @DisplayName("mainCategory가 null이면 빈 문자열로 변환된다")
        void shouldHandleNullMainCategory() {
            // given
            RestaurantMarkerInfo markerInfo = new RestaurantMarkerInfo(
                    "restaurant-123",
                    "맛있는 식당",
                    "서울 강남구 테헤란로 123",
                    37.5665,
                    126.9780,
                    List.of("한식"),
                    null,
                    null,
                    null,
                    null
            );

            // when
            Map<String, String> result = markerInfo.toMap();

            // then
            assertThat(result).containsEntry("mainCategory", "");
        }

        @Test
        @DisplayName("cpId 필드가 null이면 빈 문자열로 변환된다")
        void shouldHandleNullCpIds() {
            // given
            RestaurantMarkerInfo markerInfo = new RestaurantMarkerInfo(
                    "restaurant-123",
                    "맛있는 식당",
                    "서울 강남구 테헤란로 123",
                    37.5665,
                    126.9780,
                    List.of("한식"),
                    MainCategory.KOREAN,
                    null,
                    67890L,
                    null
            );

            // when
            Map<String, String> result = markerInfo.toMap();

            // then
            assertThat(result).containsEntry("blueRibbonId", "");
            assertThat(result).containsEntry("sikSinId", "67890");
            assertThat(result).containsEntry("michelinId", "");
        }
    }

    @Nested
    @DisplayName("fromMap()")
    class FromMapTest {

        @Test
        @DisplayName("Map에서 RestaurantMarkerInfo로 올바르게 변환된다")
        void shouldConvertMapToMarkerInfo() {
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

            // when
            RestaurantMarkerInfo result = RestaurantMarkerInfo.fromMap(map);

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
        }

        @Test
        @DisplayName("빈 foodTypes JSON이 빈 리스트로 변환된다")
        void shouldHandleEmptyFoodTypesJson() {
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

            // when
            RestaurantMarkerInfo result = RestaurantMarkerInfo.fromMap(map);

            // then
            assertThat(result.foodTypes()).isEmpty();
        }

        @Test
        @DisplayName("빈 문자열 mainCategory는 null로 변환된다")
        void shouldHandleEmptyMainCategory() {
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

            // when
            RestaurantMarkerInfo result = RestaurantMarkerInfo.fromMap(map);

            // then
            assertThat(result.mainCategory()).isNull();
        }

        @Test
        @DisplayName("빈 문자열 cpId 필드는 null로 변환된다")
        void shouldHandleEmptyCpIds() {
            // given
            Map<String, String> map = new HashMap<>();
            map.put("id", "restaurant-123");
            map.put("name", "맛있는 식당");
            map.put("address", "서울 강남구 테헤란로 123");
            map.put("lat", "37.5665");
            map.put("lng", "126.9780");
            map.put("foodTypes", "[]");
            map.put("mainCategory", "KOREAN");
            map.put("blueRibbonId", "");
            map.put("sikSinId", "67890");
            map.put("michelinId", "");

            // when
            RestaurantMarkerInfo result = RestaurantMarkerInfo.fromMap(map);

            // then
            assertThat(result.blueRibbonId()).isNull();
            assertThat(result.sikSinId()).isEqualTo(67890L);
            assertThat(result.michelinId()).isNull();
        }
    }

    @Nested
    @DisplayName("fromRestaurant()")
    class FromRestaurantTest {

        @Test
        @DisplayName("Restaurant 엔티티에서 RestaurantMarkerInfo로 올바르게 변환된다")
        void shouldConvertRestaurantToMarkerInfo() {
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
                    .build();

            // when
            RestaurantMarkerInfo result = RestaurantMarkerInfo.fromRestaurant(restaurant);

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
            RestaurantMarkerInfo result = RestaurantMarkerInfo.fromRestaurant(restaurant);

            // then
            assertThat(result.lat()).isEqualTo(0.0);
            assertThat(result.lng()).isEqualTo(0.0);
        }

        @Test
        @DisplayName("foodTypes가 null이면 빈 리스트로 변환된다")
        void shouldHandleNullFoodTypes() {
            // given
            Restaurant restaurant = Restaurant.builder()
                    .id("restaurant-123")
                    .name("맛있는 식당")
                    .normalizedAddress("서울 강남구 테헤란로 123")
                    .coordinates(new GeoJsonPoint(126.9780, 37.5665))
                    .foodTypes(null)
                    .build();

            // when
            RestaurantMarkerInfo result = RestaurantMarkerInfo.fromRestaurant(restaurant);

            // then
            assertThat(result.foodTypes()).isEmpty();
        }

        @Test
        @DisplayName("cpId가 null이면 모든 cpId 필드가 null이다")
        void shouldHandleNullCpId() {
            // given
            Restaurant restaurant = Restaurant.builder()
                    .id("restaurant-123")
                    .name("맛있는 식당")
                    .normalizedAddress("서울 강남구 테헤란로 123")
                    .coordinates(new GeoJsonPoint(126.9780, 37.5665))
                    .foodTypes(List.of("한식"))
                    .cpId(null)
                    .build();

            // when
            RestaurantMarkerInfo result = RestaurantMarkerInfo.fromRestaurant(restaurant);

            // then
            assertThat(result.blueRibbonId()).isNull();
            assertThat(result.sikSinId()).isNull();
            assertThat(result.michelinId()).isNull();
        }

        @Test
        @DisplayName("mainCategory가 null이면 null로 변환된다")
        void shouldHandleNullMainCategory() {
            // given
            Restaurant restaurant = Restaurant.builder()
                    .id("restaurant-123")
                    .name("맛있는 식당")
                    .normalizedAddress("서울 강남구 테헤란로 123")
                    .coordinates(new GeoJsonPoint(126.9780, 37.5665))
                    .foodTypes(List.of("한식"))
                    .mainCategory(null)
                    .build();

            // when
            RestaurantMarkerInfo result = RestaurantMarkerInfo.fromRestaurant(restaurant);

            // then
            assertThat(result.mainCategory()).isNull();
        }
    }

    @Nested
    @DisplayName("roundtrip 테스트")
    class RoundtripTest {

        @Test
        @DisplayName("toMap() -> fromMap() 변환 후 데이터가 보존된다")
        void shouldPreserveDataAfterRoundtrip() {
            // given
            RestaurantMarkerInfo original = new RestaurantMarkerInfo(
                    "restaurant-123",
                    "맛있는 식당",
                    "서울 강남구 테헤란로 123",
                    37.5665,
                    126.9780,
                    List.of("한식", "중식", "일식"),
                    MainCategory.KOREAN,
                    12345L,
                    67890L,
                    11111L
            );

            // when
            Map<String, String> map = original.toMap();
            RestaurantMarkerInfo result = RestaurantMarkerInfo.fromMap(map);

            // then
            assertThat(result).isEqualTo(original);
        }

        @Test
        @DisplayName("null 필드가 있어도 roundtrip 데이터가 보존된다")
        void shouldPreserveDataWithNullFieldsAfterRoundtrip() {
            // given
            RestaurantMarkerInfo original = new RestaurantMarkerInfo(
                    "restaurant-123",
                    "맛있는 식당",
                    "서울 강남구 테헤란로 123",
                    37.5665,
                    126.9780,
                    List.of("한식"),
                    null,
                    null,
                    67890L,
                    null
            );

            // when
            Map<String, String> map = original.toMap();
            RestaurantMarkerInfo result = RestaurantMarkerInfo.fromMap(map);

            // then
            assertThat(result).isEqualTo(original);
        }
    }
}
