package org.mesik.crawling.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.geo.Circle;
import org.springframework.data.geo.Distance;
import org.springframework.data.geo.GeoResults;
import org.springframework.data.geo.Point;
import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.data.redis.core.GeoOperations;
import org.springframework.data.redis.core.RedisTemplate;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class RestaurantGeoRepositoryTest {

    private RedisTemplate<String, String> redisTemplate;
    private GeoOperations<String, String> geoOperations;
    private RestaurantGeoRepositoryImpl restaurantGeoRepository;

    private static final String GEO_KEY = "restaurant:geo";

    // 테스트 좌표 (강남역 부근)
    private static final double GANGNAM_LONGITUDE = 127.0276;
    private static final double GANGNAM_LATITUDE = 37.4979;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        redisTemplate = mock(RedisTemplate.class);
        geoOperations = mock(GeoOperations.class);
        when(redisTemplate.opsForGeo()).thenReturn(geoOperations);
        when(redisTemplate.opsForZSet()).thenReturn(mock(org.springframework.data.redis.core.ZSetOperations.class));

        restaurantGeoRepository = new RestaurantGeoRepositoryImpl(redisTemplate);
    }

    @Test
    @DisplayName("레스토랑 위치 추가 - addLocation")
    void addLocation_ShouldAddLocationToRedisGeo() {
        // given
        String restaurantId = "restaurant-001";

        // when
        restaurantGeoRepository.addLocation(restaurantId, GANGNAM_LONGITUDE, GANGNAM_LATITUDE);

        // then
        verify(geoOperations).add(eq(GEO_KEY), any(Point.class), eq(restaurantId));
    }

    @Test
    @DisplayName("반경 내 레스토랑 검색 - findNearby")
    @SuppressWarnings("unchecked")
    void findNearby_ShouldReturnRestaurantsWithinRadius() {
        // given
        GeoResults<RedisGeoCommands.GeoLocation<String>> mockResults = mock(GeoResults.class);
        org.springframework.data.geo.GeoResult<RedisGeoCommands.GeoLocation<String>> geoResult = mock(org.springframework.data.geo.GeoResult.class);
        RedisGeoCommands.GeoLocation<String> geoLocation = mock(RedisGeoCommands.GeoLocation.class);

        when(geoLocation.getName()).thenReturn("restaurant-nearby");
        when(geoResult.getContent()).thenReturn(geoLocation);
        when(mockResults.getContent()).thenReturn(List.of(geoResult));
        when(geoOperations.radius(eq(GEO_KEY), any(Circle.class))).thenReturn(mockResults);

        // when
        List<String> nearby = restaurantGeoRepository.findNearby(GANGNAM_LONGITUDE, GANGNAM_LATITUDE, 100);

        // then
        assertThat(nearby).contains("restaurant-nearby");
        verify(geoOperations).radius(eq(GEO_KEY), any(Circle.class));
    }

    @Test
    @DisplayName("반경 내 레스토랑 없음 - findNearby 빈 결과")
    void findNearby_WhenNoResults_ShouldReturnEmptyList() {
        // given
        when(geoOperations.radius(eq(GEO_KEY), any(Circle.class))).thenReturn(null);

        // when
        List<String> nearby = restaurantGeoRepository.findNearby(GANGNAM_LONGITUDE, GANGNAM_LATITUDE, 100);

        // then
        assertThat(nearby).isEmpty();
    }

    @Test
    @DisplayName("레스토랑 위치 제거 - removeLocation")
    void removeLocation_ShouldRemoveLocationFromRedisGeo() {
        // given
        String restaurantId = "restaurant-to-remove";

        // when
        restaurantGeoRepository.removeLocation(restaurantId);

        // then
        verify(redisTemplate.opsForZSet()).remove(GEO_KEY, restaurantId);
    }

    @Test
    @DisplayName("모든 위치 정보 삭제 - clearAll")
    void clearAll_ShouldDeleteGeoKey() {
        // when
        restaurantGeoRepository.clearAll();

        // then
        verify(redisTemplate).delete(GEO_KEY);
    }
}
