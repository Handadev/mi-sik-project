package org.mesik.crawling.domain.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mesik.crawling.domain.entity.Restaurant;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;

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
                    List.of("한식", "중식")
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
                    List.of()
            );

            // when
            Map<String, String> result = markerInfo.toMap();

            // then
            assertThat(result).containsEntry("foodTypes", "[]");
        }
    }

    @Nested
    @DisplayName("fromMap()")
    class FromMapTest {

        @Test
        @DisplayName("Map에서 RestaurantMarkerInfo로 올바르게 변환된다")
        void shouldConvertMapToMarkerInfo() {
            // given
            Map<String, String> map = Map.of(
                    "id", "restaurant-123",
                    "name", "맛있는 식당",
                    "address", "서울 강남구 테헤란로 123",
                    "lat", "37.5665",
                    "lng", "126.9780",
                    "foodTypes", "[\"한식\",\"중식\"]"
            );

            // when
            RestaurantMarkerInfo result = RestaurantMarkerInfo.fromMap(map);

            // then
            assertThat(result.id()).isEqualTo("restaurant-123");
            assertThat(result.name()).isEqualTo("맛있는 식당");
            assertThat(result.address()).isEqualTo("서울 강남구 테헤란로 123");
            assertThat(result.lat()).isEqualTo(37.5665);
            assertThat(result.lng()).isEqualTo(126.9780);
            assertThat(result.foodTypes()).containsExactly("한식", "중식");
        }

        @Test
        @DisplayName("빈 foodTypes JSON이 빈 리스트로 변환된다")
        void shouldHandleEmptyFoodTypesJson() {
            // given
            Map<String, String> map = Map.of(
                    "id", "restaurant-123",
                    "name", "맛있는 식당",
                    "address", "서울 강남구 테헤란로 123",
                    "lat", "37.5665",
                    "lng", "126.9780",
                    "foodTypes", "[]"
            );

            // when
            RestaurantMarkerInfo result = RestaurantMarkerInfo.fromMap(map);

            // then
            assertThat(result.foodTypes()).isEmpty();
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
                    List.of("한식", "중식", "일식")
            );

            // when
            Map<String, String> map = original.toMap();
            RestaurantMarkerInfo result = RestaurantMarkerInfo.fromMap(map);

            // then
            assertThat(result).isEqualTo(original);
        }
    }
}
