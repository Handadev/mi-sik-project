package org.mesik.crawling.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.data.geo.Circle;
import org.springframework.data.geo.Distance;
import org.springframework.data.geo.GeoResults;
import org.springframework.data.geo.Point;
import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class RestaurantGeoRepositoryImpl implements RestaurantGeoRepository {

    private static final String GEO_KEY = "restaurant:geo";

    private final RedisTemplate<String, String> redisTemplate;

    @Override
    public void addLocation(String restaurantId, double longitude, double latitude) {
        redisTemplate.opsForGeo().add(GEO_KEY, new Point(longitude, latitude), restaurantId);
    }

    @Override
    public List<String> findNearby(double longitude, double latitude, double radiusMeters) {
        Circle circle = new Circle(
                new Point(longitude, latitude),
                new Distance(radiusMeters, RedisGeoCommands.DistanceUnit.METERS)
        );

        GeoResults<RedisGeoCommands.GeoLocation<String>> results = redisTemplate.opsForGeo()
                .radius(GEO_KEY, circle);

        if (results == null) {
            return Collections.emptyList();
        }

        return results.getContent().stream()
                .map(geoResult -> geoResult.getContent().getName())
                .toList();
    }

    @Override
    public void removeLocation(String restaurantId) {
        redisTemplate.opsForZSet().remove(GEO_KEY, restaurantId);
    }

    @Override
    public void clearAll() {
        redisTemplate.delete(GEO_KEY);
    }
}
