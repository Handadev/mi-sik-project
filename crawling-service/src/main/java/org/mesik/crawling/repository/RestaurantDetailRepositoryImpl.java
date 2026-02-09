package org.mesik.crawling.repository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.crawling.domain.dto.RestaurantDetailInfo;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Repository
@RequiredArgsConstructor
public class RestaurantDetailRepositoryImpl implements RestaurantDetailRepository {

    private static final String DETAIL_KEY_PREFIX = "restaurant:detail:";

    private final RedisTemplate<String, String> redisTemplate;
    private final CpIdIndexRepository cpIdIndexRepository;

    @Override
    @SuppressWarnings("unchecked")
    public void save(RestaurantDetailInfo detailInfo, String suffix) {
        String key = DETAIL_KEY_PREFIX + detailInfo.id() + suffix;
        redisTemplate.opsForHash().putAll(key, detailInfo.toMap());

        // :new 접미사 사용 시 CP ID 인덱스는 finalize 후 본키에서 저장
        if (suffix.isEmpty()) {
            cpIdIndexRepository.saveIndex(detailInfo.toMarkerInfo());
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public Optional<RestaurantDetailInfo> findById(String restaurantId) {
        String key = DETAIL_KEY_PREFIX + restaurantId;
        Map<Object, Object> entries = redisTemplate.opsForHash().entries(key);

        if (entries == null || entries.isEmpty()) {
            return Optional.empty();
        }

        Map<String, String> stringMap = new LinkedHashMap<>();
        entries.forEach((k, v) -> stringMap.put(k.toString(), v.toString()));
        return Optional.of(RestaurantDetailInfo.fromMap(stringMap));
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<RestaurantDetailInfo> findByIds(List<String> restaurantIds) {
        if (restaurantIds == null || restaurantIds.isEmpty()) {
            return Collections.emptyList();
        }

        List<Object> results = redisTemplate.executePipelined((RedisCallback<Object>) connection -> {
            for (String id : restaurantIds) {
                connection.hashCommands().hGetAll((DETAIL_KEY_PREFIX + id).getBytes());
            }
            return null;
        });

        List<RestaurantDetailInfo> detailInfos = new ArrayList<>();
        for (Object result : results) {
            if (result instanceof Map<?, ?> map && !map.isEmpty()) {
                Map<String, String> stringMap = new LinkedHashMap<>();
                map.forEach((k, v) -> stringMap.put(k.toString(), v.toString()));
                detailInfos.add(RestaurantDetailInfo.fromMap(stringMap));
            }
        }

        return detailInfos;
    }

    @Override
    public void delete(String restaurantId) {
        findById(restaurantId).ifPresent(detail ->
                cpIdIndexRepository.deleteIndex(detail.toMarkerInfo()));
        redisTemplate.delete(DETAIL_KEY_PREFIX + restaurantId);
    }

    @Override
    public void clearAll() {
        Set<String> keys = redisTemplate.keys(DETAIL_KEY_PREFIX + "*");
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
        cpIdIndexRepository.clearAll();
    }

    @Override
    public void finalizeSync() {
        Set<String> newKeys = redisTemplate.keys(DETAIL_KEY_PREFIX + "*:new");
        if (newKeys == null || newKeys.isEmpty()) {
            log.info("No :new detail keys to finalize");
            return;
        }

        // 대응하는 본키 집합 추출
        Set<String> targetKeys = newKeys.stream()
                .map(k -> k.substring(0, k.length() - ":new".length()))
                .collect(Collectors.toSet());

        // RENAME: :new → 본키
        for (String newKey : newKeys) {
            String liveKey = newKey.substring(0, newKey.length() - ":new".length());
            redisTemplate.rename(newKey, liveKey);
        }

        // CP ID 인덱스 재구축: 본키에서 조회하여 인덱스 저장
        cpIdIndexRepository.clearAll();
        for (String liveKey : targetKeys) {
            findById(liveKey.replace(DETAIL_KEY_PREFIX, ""))
                    .ifPresent(info -> cpIdIndexRepository.saveIndex(info.toMarkerInfo()));
        }

        log.info("Renamed {} detail :new keys to live keys", newKeys.size());

        // 고아 키 정리
        Set<String> allCurrentKeys = redisTemplate.keys(DETAIL_KEY_PREFIX + "*");
        if (allCurrentKeys != null) {
            Set<String> orphanKeys = new HashSet<>(allCurrentKeys);
            orphanKeys.removeAll(targetKeys);
            orphanKeys.removeIf(k -> k.endsWith(":new"));

            for (String orphanKey : orphanKeys) {
                redisTemplate.delete(orphanKey);
                log.debug("Deleted orphan detail key: {}", orphanKey);
            }

            if (!orphanKeys.isEmpty()) {
                log.info("Deleted {} orphan detail keys", orphanKeys.size());
            }
        }
    }
}
