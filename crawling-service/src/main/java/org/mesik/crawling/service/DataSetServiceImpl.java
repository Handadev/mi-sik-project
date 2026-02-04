package org.mesik.crawling.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bson.Document;
import org.mesik.crawling.converter.RestaurantConverter;
import org.mesik.crawling.domain.CpType;
import org.mesik.crawling.domain.dto.RestaurantMarkerInfo;
import org.mesik.crawling.domain.entity.Restaurant;
import org.mesik.crawling.repository.DynamicCollectionRepository;
import org.mesik.crawling.repository.RestaurantGeoRepository;
import org.mesik.crawling.repository.RestaurantMarkerRepository;
import org.mesik.crawling.repository.RestaurantRepository;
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

    private final DynamicCollectionRepository dynamicRepository;
    private final RestaurantRepository restaurantRepository;
    private final RestaurantGeoRepository geoRepository;
    private final RestaurantMarkerRepository markerRepository;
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

                            // Redis Geo 및 마커 정보 갱신
                            registerGeoLocation(saved);

                            mergeCount++;
                            log.debug("Merged duplicate: id={}, existing={}, similarity(name={}, addr={})",
                                    id, existingId,
                                    duplicateResult.get().nameSimilarity(),
                                    duplicateResult.get().addressSimilarity());
                        } else {
                            // 기존 데이터를 찾을 수 없으면 신규로 처리
                            Restaurant saved = restaurantRepository.save(restaurant);
                            registerGeoLocation(saved);
                            insertCount++;
                            log.warn("Existing restaurant not found for merge, inserted as new: existingId={}", existingId);
                        }
                    } else {
                        // 신규: 저장 후 Redis Geo 등록
                        Restaurant saved = restaurantRepository.save(restaurant);
                        registerGeoLocation(saved);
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
     * Redis Geo 및 마커 정보 등록
     */
    private void registerGeoLocation(Restaurant restaurant) {
        if (restaurant.getId() != null && restaurant.getCoordinates() != null) {
            double longitude = restaurant.getCoordinates().getX();
            double latitude = restaurant.getCoordinates().getY();

            // Redis Geo 등록
            geoRepository.addLocation(restaurant.getId(), longitude, latitude);

            // Redis Hash 마커 정보 등록
            RestaurantMarkerInfo markerInfo = RestaurantMarkerInfo.fromRestaurant(restaurant);
            markerRepository.save(markerInfo);

            log.trace("Registered geo and marker: id={}, lng={}, lat={}",
                    restaurant.getId(), longitude, latitude);
        }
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
