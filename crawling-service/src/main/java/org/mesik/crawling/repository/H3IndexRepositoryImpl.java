package org.mesik.crawling.repository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Repository
@RequiredArgsConstructor
public class H3IndexRepositoryImpl implements H3IndexRepository {

    private static final String H3_KEY_PREFIX = "restaurant:h3:";

    private final RedisTemplate<String, String> redisTemplate;

    @Override
    public void addToSet(int resolution, String h3Index, String restaurantId, String suffix) {
        String key = H3_KEY_PREFIX + resolution + ":" + h3Index + suffix;
        redisTemplate.opsForSet().add(key, restaurantId);
    }

    @Override
    public Set<String> getMembers(int resolution, String h3Index) {
        String key = H3_KEY_PREFIX + resolution + ":" + h3Index;
        Set<String> members = redisTemplate.opsForSet().members(key);
        return members != null ? members : Collections.emptySet();
    }

    @Override
    public void finalizeSync() {
        Set<String> newKeys = findAllNewKeys();
        if (newKeys.isEmpty()) {
            log.info("No :new H3 keys to finalize");
            return;
        }

        // :new 키에서 대응하는 본키 집합 추출
        Set<String> targetKeys = newKeys.stream()
                .map(k -> k.substring(0, k.length() - ":new".length()))
                .collect(Collectors.toSet());

        // RENAME: :new → 본키
        for (String newKey : newKeys) {
            String liveKey = newKey.substring(0, newKey.length() - ":new".length());
            redisTemplate.rename(newKey, liveKey);
        }

        log.info("Renamed {} H3 :new keys to live keys", newKeys.size());

        // 고아 키 정리: 기존 본키 중 새로운 sync에 없는 것 삭제
        Set<String> allCurrentKeys = findAllCurrentKeys();
        Set<String> orphanKeys = new HashSet<>(allCurrentKeys);
        orphanKeys.removeAll(targetKeys);
        // :new 키 패턴이 아닌 실제 본키 중에서만 고아 찾기
        orphanKeys.removeIf(k -> k.endsWith(":new"));

        for (String orphanKey : orphanKeys) {
            redisTemplate.delete(orphanKey);
            log.debug("Deleted orphan H3 key: {}", orphanKey);
        }

        if (!orphanKeys.isEmpty()) {
            log.info("Deleted {} orphan H3 keys", orphanKeys.size());
        }
    }

    @Override
    public void clearAll() {
        Set<String> keys = redisTemplate.keys(H3_KEY_PREFIX + "*");
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
    }

    @Override
    public Set<String> findAllNewKeys() {
        Set<String> keys = redisTemplate.keys(H3_KEY_PREFIX + "*:new");
        return keys != null ? keys : Collections.emptySet();
    }

    @Override
    public Set<String> findAllCurrentKeys() {
        Set<String> keys = redisTemplate.keys(H3_KEY_PREFIX + "*");
        return keys != null ? keys : Collections.emptySet();
    }
}
