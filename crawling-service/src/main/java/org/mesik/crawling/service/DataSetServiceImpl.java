package org.mesik.crawling.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bson.Document;
import org.mesik.crawling.converter.RestaurantConverter;
import org.mesik.crawling.domain.CpType;
import org.mesik.crawling.domain.dto.RestaurantDetailInfo;
import org.mesik.crawling.domain.entity.Restaurant;
import org.mesik.crawling.repository.DynamicCollectionRepository;
import org.mesik.crawling.repository.H3IndexRepository;
import org.mesik.crawling.repository.RestaurantDetailRepository;
import org.mesik.crawling.repository.RestaurantGeoRepository;
import org.mesik.crawling.repository.RestaurantRepository;
import org.mesik.crawling.util.H3IndexGenerator;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class DataSetServiceImpl implements DataSetService {

    private static final String STATUS_PENDING = "PENDING";
    private static final String STATUS_PROCESSED = "PROCESSED";
    private static final String STATUS_FAILED = "FAILED";

    private static final int[] H3_RESOLUTIONS = {5, 6, 7, 8};
    private static final String DETAIL_KEY_PREFIX = "restaurant:detail:";

    private final DynamicCollectionRepository dynamicRepository;
    private final RestaurantRepository restaurantRepository;
    private final RestaurantGeoRepository geoRepository;
    private final RestaurantDetailRepository detailRepository;
    private final H3IndexRepository h3IndexRepository;
    private final H3IndexGenerator h3IndexGenerator;
    private final DuplicateDetector duplicateDetector;
    private final MergeDataService mergeDataService;
    private final List<RestaurantConverter<?>> converters;

    @Override
    public SyncSummary syncByCpType(CpType cpType) {
        log.info("Starting sync for CP type: {}", cpType);
        return doSync(cpType, STATUS_PENDING);
    }

    @Override
    public Map<CpType, SyncSummary> syncAll() {
        log.info("Starting sync for all CP types");

        Map<CpType, SyncSummary> summaries = new HashMap<>();

        for (CpType cpType : CpType.values()) {
            SyncSummary summary = syncByCpType(cpType);
            summaries.put(cpType, summary);
        }

        // 모든 CP 타입 sync 완료 후 캐시 finalize
        finalizeSyncCache();

        log.info("Sync completed for all CP types");
        return summaries;
    }

    @Override
    public SyncSummary syncPendingOnly(CpType cpType) {
        log.info("Starting sync for PENDING items only, CP type: {}", cpType);
        return doSync(cpType, STATUS_PENDING);
    }

    @Override
    public SyncStatus getSyncStatus(CpType cpType) {
        long pendingCount = dynamicRepository.countBySyncStatus(cpType, STATUS_PENDING);
        long processedCount = dynamicRepository.countBySyncStatus(cpType, STATUS_PROCESSED);
        long failedCount = dynamicRepository.countBySyncStatus(cpType, STATUS_FAILED);

        return new SyncStatus(cpType, pendingCount, processedCount, failedCount);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private SyncSummary doSync(CpType cpType, String status) {
        LocalDateTime startTime = LocalDateTime.now();

        Optional<RestaurantConverter<?>> converterOpt = findConverter(cpType);
        if (converterOpt.isEmpty()) {
            log.error("No converter found for CP type: {}", cpType);
            return new SyncSummary(cpType, 0, 0, 0, 0, 0, startTime, LocalDateTime.now());
        }

        RestaurantConverter converter = converterOpt.get();
        List<Document> documents = dynamicRepository.findBySyncStatus(cpType, status);

        int successCount = 0;
        int failureCount = 0;
        int insertCount = 0;
        int mergeCount = 0;

        for (Document doc : documents) {
            Long id = extractId(doc);
            try {
                Map<String, Object> docMap = new HashMap<>(doc);
                Object rawData = converter.fromDocument(docMap);
                Restaurant restaurant = converter.convert(rawData);

                // 좌표가 있는 경우에만 중복 감지 수행
                if (hasCoordinates(restaurant)) {
                    Optional<DuplicateDetector.DuplicateResult> duplicateResult =
                            duplicateDetector.findDuplicate(restaurant);

                    if (duplicateResult.isPresent()) {
                        // 중복 발견: MongoDB에서 기존 데이터 조회 후 병합
                        String existingId = duplicateResult.get().existingRestaurantId();
                        Optional<Restaurant> existingOpt = restaurantRepository.findById(existingId);

                        if (existingOpt.isPresent()) {
                            Restaurant existing = existingOpt.get();
                            Restaurant merged = mergeDataService.merge(existing, restaurant);
                            Restaurant saved = restaurantRepository.save(merged);

                            // Redis Geo + Detail Hash + H3 SET 갱신
                            registerCacheData(saved);

                            mergeCount++;
                            log.debug("Merged duplicate: id={}, existing={}, similarity(name={}, addr={})",
                                    id, existingId,
                                    duplicateResult.get().nameSimilarity(),
                                    duplicateResult.get().addressSimilarity());
                        } else {
                            // 기존 데이터를 찾을 수 없으면 신규로 처리
                            Restaurant saved = restaurantRepository.save(restaurant);
                            registerCacheData(saved);
                            insertCount++;
                            log.warn("Existing restaurant not found for merge, inserted as new: existingId={}", existingId);
                        }
                    } else {
                        // 신규: 저장 후 캐시 등록
                        Restaurant saved = restaurantRepository.save(restaurant);
                        registerCacheData(saved);
                        insertCount++;
                        log.debug("Inserted new restaurant: id={}, name={}", id, restaurant.getName());
                    }
                } else {
                    // 좌표 없음: 중복 감지 없이 바로 저장
                    restaurantRepository.save(restaurant);
                    insertCount++;
                    log.debug("Inserted restaurant without coordinates: id={}, name={}", id, restaurant.getName());
                }

                dynamicRepository.updateSyncStatus(cpType, id, STATUS_PROCESSED);
                successCount++;

            } catch (Exception e) {
                log.error("Failed to sync document id={} for CP type={}: {}", id, cpType, e.getMessage());
                dynamicRepository.updateSyncStatus(cpType, id, STATUS_FAILED);
                failureCount++;
            }
        }

        LocalDateTime endTime = LocalDateTime.now();
        SyncSummary summary = new SyncSummary(
                cpType, documents.size(), successCount, failureCount,
                insertCount, mergeCount, startTime, endTime
        );

        log.info("Sync completed for {}: total={}, success={}, failure={}, insert={}, merge={}",
                cpType, summary.totalCount(), summary.successCount(), summary.failureCount(),
                summary.insertCount(), summary.mergeCount());

        return summary;
    }

    /**
     * 레스토랑에 좌표 정보가 있는지 확인
     */
    private boolean hasCoordinates(Restaurant restaurant) {
        return restaurant.getCoordinates() != null;
    }

    /**
     * Redis Geo + Detail Hash + H3 SET 등록
     */
    void registerCacheData(Restaurant restaurant) {
        if (restaurant.getId() == null || restaurant.getCoordinates() == null) {
            return;
        }

        double longitude = restaurant.getCoordinates().getX();
        double latitude = restaurant.getCoordinates().getY();

        // 1. Redis Geo 등록
        geoRepository.addLocation(restaurant.getId(), longitude, latitude);

        // 2. Detail Hash 등록
        RestaurantDetailInfo detailInfo = RestaurantDetailInfo.fromRestaurant(restaurant);
        detailRepository.save(detailInfo, ":new");   // finalize용
        detailRepository.save(detailInfo, "");        // DuplicateDetector 즉시 조회용 + CP ID 인덱스

        // 3. H3 SET 등록 (4개 해상도, :new 접미사)
        for (int resolution : H3_RESOLUTIONS) {
            String h3Index = h3IndexGenerator.generateAtResolution(latitude, longitude, resolution);
            if (h3Index != null) {
                h3IndexRepository.addToSet(resolution, h3Index, restaurant.getId(), ":new");
            }
        }

        log.trace("Registered cache data: id={}, lng={}, lat={}", restaurant.getId(), longitude, latitude);
    }

    /**
     * sync 완료 후 :new 키들을 본키로 교체하고 고아 키를 정리
     */
    void finalizeSyncCache() {
        log.info("Finalizing sync cache - renaming :new keys to live keys");

        // 1. H3 SET 키 finalize
        h3IndexRepository.finalizeSync();

        // 2. Detail Hash 키 finalize + CP ID 인덱스 재구축
        detailRepository.finalizeSync();

        log.info("Sync cache finalization completed");
    }

    private Optional<RestaurantConverter<?>> findConverter(CpType cpType) {
        return converters.stream()
                .filter(c -> c.getCpType() == cpType)
                .findFirst();
    }

    private Long extractId(Document doc) {
        Object id = doc.get("_id");
        if (id instanceof Number num) {
            return num.longValue();
        }
        return null;
    }
}
