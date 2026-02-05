package org.mesik.crawling.repository;

import lombok.RequiredArgsConstructor;
import org.mesik.crawling.domain.dto.RestaurantMarkerInfo;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class CpIdIndexRepositoryImpl implements CpIdIndexRepository {

    private static final String CP_INDEX_KEY = "restaurant:cpindex";
    private static final String BLUERIBBON_PREFIX = "blueribbon:";
    private static final String SIKSIN_PREFIX = "siksin:";
    private static final String MICHELIN_PREFIX = "michelin:";

    private final RedisTemplate<String, String> redisTemplate;

    @Override
    @SuppressWarnings("unchecked")
    public void saveIndex(RestaurantMarkerInfo markerInfo) {
        HashOperations<String, Object, Object> hashOps = redisTemplate.opsForHash();
        String restaurantId = markerInfo.id();

        if (markerInfo.blueRibbonId() != null) {
            hashOps.put(CP_INDEX_KEY, BLUERIBBON_PREFIX + markerInfo.blueRibbonId(), restaurantId);
        }
        if (markerInfo.sikSinId() != null) {
            hashOps.put(CP_INDEX_KEY, SIKSIN_PREFIX + markerInfo.sikSinId(), restaurantId);
        }
        if (markerInfo.michelinId() != null) {
            hashOps.put(CP_INDEX_KEY, MICHELIN_PREFIX + markerInfo.michelinId(), restaurantId);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public Optional<String> findByCpIds(Long blueRibbonId, Long sikSinId, Long michelinId) {
        HashOperations<String, Object, Object> hashOps = redisTemplate.opsForHash();

        // blueRibbonId 우선 조회
        if (blueRibbonId != null) {
            Object result = hashOps.get(CP_INDEX_KEY, BLUERIBBON_PREFIX + blueRibbonId);
            if (result != null) {
                return Optional.of(result.toString());
            }
        }

        // sikSinId 다음 조회
        if (sikSinId != null) {
            Object result = hashOps.get(CP_INDEX_KEY, SIKSIN_PREFIX + sikSinId);
            if (result != null) {
                return Optional.of(result.toString());
            }
        }

        // michelinId 마지막 조회
        if (michelinId != null) {
            Object result = hashOps.get(CP_INDEX_KEY, MICHELIN_PREFIX + michelinId);
            if (result != null) {
                return Optional.of(result.toString());
            }
        }

        return Optional.empty();
    }

    @Override
    @SuppressWarnings("unchecked")
    public void deleteIndex(RestaurantMarkerInfo markerInfo) {
        HashOperations<String, Object, Object> hashOps = redisTemplate.opsForHash();

        if (markerInfo.blueRibbonId() != null) {
            hashOps.delete(CP_INDEX_KEY, BLUERIBBON_PREFIX + markerInfo.blueRibbonId());
        }
        if (markerInfo.sikSinId() != null) {
            hashOps.delete(CP_INDEX_KEY, SIKSIN_PREFIX + markerInfo.sikSinId());
        }
        if (markerInfo.michelinId() != null) {
            hashOps.delete(CP_INDEX_KEY, MICHELIN_PREFIX + markerInfo.michelinId());
        }
    }

    @Override
    public void clearAll() {
        redisTemplate.delete(CP_INDEX_KEY);
    }
}
