package org.mesik.crawling.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.crawling.crawler.BaseCrawler;
import org.mesik.crawling.crawler.CrawlResult;
import org.mesik.crawling.domain.CpType;
import org.mesik.crawling.repository.DynamicCollectionRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class CrawlService {

    private final List<BaseCrawler> crawlers;
    private final DynamicCollectionRepository repository;

    public CrawlSummary crawlByCpType(CpType cpType) {
        log.info("Starting crawl for CP type: {}", cpType);

        Optional<BaseCrawler> crawlerOpt = crawlers.stream()
                .filter(c -> c.getCpType() == cpType)
                .findFirst();

        if (crawlerOpt.isEmpty()) {
            log.error("No crawler found for CP type: {}", cpType);
            return new CrawlSummary(cpType, 0, 0, 0, LocalDateTime.now(), LocalDateTime.now());
        }

        LocalDateTime startTime = LocalDateTime.now();
        BaseCrawler crawler = crawlerOpt.get();
        List<CrawlResult> results = crawler.crawl();

        int successCount = 0;
        int failureCount = 0;

        for (CrawlResult result : results) {
            if (result.success()) {
                repository.saveToTempCollection(cpType, result.cpId(), result.rawData());
                successCount++;
            } else {
                log.warn("Crawl failed for {} id={}: {}", cpType, result.cpId(), result.errorMessage());
                failureCount++;
            }
        }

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
