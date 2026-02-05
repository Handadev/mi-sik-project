package org.mesik.crawling.repository;

import lombok.RequiredArgsConstructor;
import org.mesik.crawling.domain.dto.RestaurantMarkerInfo;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Repository
@RequiredArgsConstructor
public class RestaurantMarkerRepositoryImpl implements RestaurantMarkerRepository {

    private static final String MARKER_KEY_PREFIX = "restaurant:marker:";

    private final RedisTemplate<String, String> redisTemplate;
    private final CpIdIndexRepository cpIdIndexRepository;

    @Override
    @SuppressWarnings("unchecked")
    public void save(RestaurantMarkerInfo markerInfo) {
        String key = MARKER_KEY_PREFIX + markerInfo.id();
        redisTemplate.opsForHash().putAll(key, markerInfo.toMap());
        cpIdIndexRepository.saveIndex(markerInfo);
    }

    @Override
    @SuppressWarnings("unchecked")
    public Optional<RestaurantMarkerInfo> findById(String restaurantId) {
        String key = MARKER_KEY_PREFIX + restaurantId;
        Map<Object, Object> entries = redisTemplate.opsForHash().entries(key);

        if (entries == null || entries.isEmpty()) {
            return Optional.empty();
        }

        Map<String, String> stringMap = new LinkedHashMap<>();
        entries.forEach((k, v) -> stringMap.put(k.toString(), v.toString()));
        return Optional.of(RestaurantMarkerInfo.fromMap(stringMap));
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<RestaurantMarkerInfo> findByIds(List<String> restaurantIds) {
        if (restaurantIds == null || restaurantIds.isEmpty()) {
            return Collections.emptyList();
        }

        List<Object> results = redisTemplate.executePipelined((RedisCallback<Object>) connection -> {
            for (String id : restaurantIds) {
                connection.hashCommands().hGetAll((MARKER_KEY_PREFIX + id).getBytes());
            }
            return null;
        });

        List<RestaurantMarkerInfo> markerInfos = new ArrayList<>();
        for (Object result : results) {
            if (result instanceof Map<?, ?> map && !map.isEmpty()) {
                Map<String, String> stringMap = new LinkedHashMap<>();
                map.forEach((k, v) -> stringMap.put(k.toString(), v.toString()));
                markerInfos.add(RestaurantMarkerInfo.fromMap(stringMap));
            }
        }

        return markerInfos;
    }

    @Override
    public void delete(String restaurantId) {
        // 먼저 마커 정보를 조회하여 CP ID 인덱스 삭제
        findById(restaurantId).ifPresent(cpIdIndexRepository::deleteIndex);
        redisTemplate.delete(MARKER_KEY_PREFIX + restaurantId);
    }

    @Override
    public void clearAll() {
        Set<String> keys = redisTemplate.keys(MARKER_KEY_PREFIX + "*");
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
        cpIdIndexRepository.clearAll();
    }
}
