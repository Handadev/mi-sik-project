package org.mesik.crawling.crawler;

import org.mesik.crawling.domain.CpType;

import java.util.Map;

public record CrawlResult(
        CpType cpType,
        Long cpId,
        Map<String, Object> rawData,
        boolean success,
        String errorMessage
) {
    public static CrawlResult success(CpType cpType, Long cpId, Map<String, Object> rawData) {
        return new CrawlResult(cpType, cpId, rawData, true, null);
    }

    public static CrawlResult failure(CpType cpType, Long cpId, String errorMessage) {
        return new CrawlResult(cpType, cpId, null, false, errorMessage);
    }
}
