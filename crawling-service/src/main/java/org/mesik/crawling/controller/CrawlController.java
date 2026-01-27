package org.mesik.crawling.controller;

import lombok.RequiredArgsConstructor;
import org.mesik.crawling.domain.CpType;
import org.mesik.crawling.service.CrawlService;
import org.mesik.crawling.service.CrawlService.CrawlSummary;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/crawl")
@RequiredArgsConstructor
public class CrawlController {

    private final CrawlService crawlService;

    @PostMapping("/blue-ribbon")
    public ResponseEntity<CrawlSummary> crawlBlueRibbon() {
        CrawlSummary summary = crawlService.crawlByCpType(CpType.BLUE_RIBBON);
        return ResponseEntity.ok(summary);
    }

    @PostMapping("/sik-sin")
    public ResponseEntity<CrawlSummary> crawlSikSin() {
        CrawlSummary summary = crawlService.crawlByCpType(CpType.SIK_SIN);
        return ResponseEntity.ok(summary);
    }

    @PostMapping("/michelin")
    public ResponseEntity<CrawlSummary> crawlMichelin() {
        CrawlSummary summary = crawlService.crawlByCpType(CpType.MICHELIN);
        return ResponseEntity.ok(summary);
    }

    @PostMapping("/all")
    public ResponseEntity<Map<CpType, CrawlSummary>> crawlAll() {
        Map<CpType, CrawlSummary> summaries = crawlService.crawlAll();
        return ResponseEntity.ok(summaries);
    }
}
