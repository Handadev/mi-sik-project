package org.mesik.crawling.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bson.Document;
import org.mesik.crawling.converter.RestaurantConverter;
import org.mesik.crawling.domain.CpType;
import org.mesik.crawling.domain.entity.Restaurant;
import org.mesik.crawling.repository.DynamicCollectionRepository;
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
        long pendingCount = dynamicRepository.countByStatus(cpType, STATUS_PENDING);
        long processedCount = dynamicRepository.countByStatus(cpType, STATUS_PROCESSED);
        long failedCount = dynamicRepository.countByStatus(cpType, STATUS_FAILED);

        return new SyncStatus(cpType, pendingCount, processedCount, failedCount);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private SyncSummary doSync(CpType cpType, String status) {
        LocalDateTime startTime = LocalDateTime.now();

        Optional<RestaurantConverter<?>> converterOpt = findConverter(cpType);
        if (converterOpt.isEmpty()) {
            log.error("No converter found for CP type: {}", cpType);
            return new SyncSummary(cpType, 0, 0, 0, startTime, LocalDateTime.now());
        }

        RestaurantConverter converter = converterOpt.get();
        List<Document> documents = dynamicRepository.findByStatus(cpType, status);

        int successCount = 0;
        int failureCount = 0;

        for (Document doc : documents) {
            Long id = extractId(doc);
            try {
                Map<String, Object> docMap = new HashMap<>(doc);
                Object rawData = converter.fromDocument(docMap);
                Restaurant restaurant = converter.convert(rawData);

                restaurantRepository.save(restaurant);
                dynamicRepository.updateStatus(cpType, id, STATUS_PROCESSED);
                successCount++;

                log.debug("Successfully synced document id={} for CP type={}", id, cpType);
            } catch (Exception e) {
                log.error("Failed to sync document id={} for CP type={}: {}", id, cpType, e.getMessage());
                dynamicRepository.updateStatus(cpType, id, STATUS_FAILED);
                failureCount++;
            }
        }

        LocalDateTime endTime = LocalDateTime.now();
        SyncSummary summary = new SyncSummary(cpType, documents.size(), successCount, failureCount, startTime, endTime);

        log.info("Sync completed for {}: total={}, success={}, failure={}",
                cpType, summary.totalCount(), summary.successCount(), summary.failureCount());

        return summary;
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
