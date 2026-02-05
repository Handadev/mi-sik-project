package org.mesik.crawling.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.crawling.crawler.CrawlResult;
import org.mesik.crawling.crawler.Crawler;
import org.mesik.crawling.domain.CpType;
import org.mesik.crawling.repository.DynamicCollectionRepository;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("CrawlService 테스트")
class CrawlServiceTest {

    @Mock
    private Crawler blueRibbonCrawler;

    @Mock
    private Crawler sikSinCrawler;

    @Mock
    private Crawler michelinCrawler;

    @Mock
    private DynamicCollectionRepository repository;

    private CrawlService crawlService;

    @BeforeEach
    void setUp() {
        List<Crawler> crawlers = List.of(blueRibbonCrawler, sikSinCrawler, michelinCrawler);
        crawlService = new CrawlService(crawlers, repository);
    }

    @Test
    @DisplayName("특정 CP 타입의 크롤링을 실행할 수 있어야 한다")
    void shouldExecuteCrawlForSpecificCpType() {
        // given
        when(blueRibbonCrawler.getCpType()).thenReturn(CpType.BLUE_RIBBON);
        when(blueRibbonCrawler.crawl()).thenReturn(List.of(
                CrawlResult.success(CpType.BLUE_RIBBON, 1L, Map.of("name", "Restaurant 1")),
                CrawlResult.success(CpType.BLUE_RIBBON, 2L, Map.of("name", "Restaurant 2"))
        ));
        when(repository.bulkUpsertToTempCollection(eq(CpType.BLUE_RIBBON), any()))
                .thenReturn(new DynamicCollectionRepository.BulkUpsertResult(2, 2, 0));

        // when
        var result = crawlService.crawlByCpType(CpType.BLUE_RIBBON);

        // then
        assertThat(result.totalCount()).isEqualTo(2);
        assertThat(result.successCount()).isEqualTo(2);
        assertThat(result.failureCount()).isEqualTo(0);
        verify(repository).bulkUpsertToTempCollection(eq(CpType.BLUE_RIBBON), any());
    }

    @Test
    @DisplayName("크롤링 결과 중 실패한 항목을 처리할 수 있어야 한다")
    void shouldHandleFailedCrawlResults() {
        // given
        when(sikSinCrawler.getCpType()).thenReturn(CpType.SIK_SIN);
        when(sikSinCrawler.crawl()).thenReturn(List.of(
                CrawlResult.success(CpType.SIK_SIN, 1L, Map.of("name", "Restaurant 1")),
                CrawlResult.failure(CpType.SIK_SIN, 2L, "Page not found")
        ));
        when(repository.bulkUpsertToTempCollection(eq(CpType.SIK_SIN), any()))
                .thenReturn(new DynamicCollectionRepository.BulkUpsertResult(1, 1, 0));

        // when
        var result = crawlService.crawlByCpType(CpType.SIK_SIN);

        // then
        assertThat(result.totalCount()).isEqualTo(2);
        assertThat(result.successCount()).isEqualTo(1);
        assertThat(result.failureCount()).isEqualTo(1);
        verify(repository).bulkUpsertToTempCollection(eq(CpType.SIK_SIN), any());
    }

    @Test
    @DisplayName("모든 CP의 크롤링을 실행할 수 있어야 한다")
    void shouldExecuteCrawlForAllCpTypes() {
        // given
        when(blueRibbonCrawler.getCpType()).thenReturn(CpType.BLUE_RIBBON);
        when(sikSinCrawler.getCpType()).thenReturn(CpType.SIK_SIN);
        when(michelinCrawler.getCpType()).thenReturn(CpType.MICHELIN);

        when(blueRibbonCrawler.crawl()).thenReturn(List.of(
                CrawlResult.success(CpType.BLUE_RIBBON, 1L, Map.of("name", "BR1"))
        ));
        when(sikSinCrawler.crawl()).thenReturn(List.of(
                CrawlResult.success(CpType.SIK_SIN, 1L, Map.of("name", "SS1"))
        ));
        when(michelinCrawler.crawl()).thenReturn(List.of(
                CrawlResult.success(CpType.MICHELIN, 1L, Map.of("name", "MC1"))
        ));
        when(repository.bulkUpsertToTempCollection(any(), any()))
                .thenReturn(new DynamicCollectionRepository.BulkUpsertResult(1, 1, 0));

        // when
        var results = crawlService.crawlAll();

        // then
        assertThat(results).hasSize(3);
        verify(blueRibbonCrawler).crawl();
        verify(sikSinCrawler).crawl();
        verify(michelinCrawler).crawl();
    }
}
