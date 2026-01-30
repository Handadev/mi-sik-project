package org.mesik.crawling.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.crawling.crawler.CrawlResult;
import org.mesik.crawling.crawler.Crawler;
import org.mesik.crawling.domain.CpType;
import org.mesik.crawling.repository.DynamicCollectionRepository;
import org.mesik.crawling.repository.DynamicCollectionRepository.BulkUpsertResult;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CrawlService {

    private final List<Crawler> crawlers;
    private final DynamicCollectionRepository repository;

    public CrawlSummary crawlByCpType(CpType cpType) {
        log.info("Starting crawl for CP type: {}", cpType);

        Optional<Crawler> crawlerOpt = crawlers.stream()
                .filter(c -> c.getCpType() == cpType)
                .findFirst();

        if (crawlerOpt.isEmpty()) {
            log.error("No crawler found for CP type: {}", cpType);
            return new CrawlSummary(cpType, 0, 0, 0, LocalDateTime.now(), LocalDateTime.now());
        }

        LocalDateTime startTime = LocalDateTime.now();
        Crawler crawler = crawlerOpt.get();
        List<CrawlResult> results = crawler.crawl();

        // 성공/실패 분리
        List<Map<String, Object>> successData = results.stream()
                .filter(CrawlResult::success)
                .map(CrawlResult::rawData)
                .collect(Collectors.toList());

        int failureCount = (int) results.stream()
                .filter(r -> !r.success())
                .peek(r -> log.warn("Crawl failed for {} id={}: {}", cpType, r.cpId(), r.errorMessage()))
                .count();

        // Bulk upsert
        BulkUpsertResult bulkResult = repository.bulkUpsertToTempCollection(cpType, successData);
        int successCount = bulkResult.total();

        LocalDateTime endTime = LocalDateTime.now();
        CrawlSummary summary = new CrawlSummary(cpType, results.size(), successCount, failureCount, startTime, endTime);

        log.info("Crawl completed for {}: total={}, success={}, failure={}",
                cpType, summary.totalCount(), summary.successCount(), summary.failureCount());

        return summary;
    }

    public Map<CpType, CrawlSummary> crawlAll() {
        log.info("Starting crawl for all CP types");

        Map<CpType, CrawlSummary> summaries = new HashMap<>();

        for (CpType cpType : CpType.values()) {
            CrawlSummary summary = crawlByCpType(cpType);
            summaries.put(cpType, summary);
        }

        log.info("Crawl completed for all CP types");
        return summaries;
    }

    public record CrawlSummary(
            CpType cpType,
            int totalCount,
            int successCount,
            int failureCount,
            LocalDateTime startTime,
            LocalDateTime endTime
    ) {
        public long durationSeconds() {
            return java.time.Duration.between(startTime, endTime).getSeconds();
        }
    }
}
