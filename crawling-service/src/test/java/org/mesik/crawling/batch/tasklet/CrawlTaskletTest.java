package org.mesik.crawling.batch.tasklet;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.crawling.domain.CpType;
import org.mesik.crawling.service.CrawlService;
import org.mesik.crawling.service.CrawlService.CrawlSummary;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.StepContribution;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CrawlTaskletTest {

    @Mock
    private CrawlService crawlService;

    @Mock
    private StepContribution stepContribution;

    @Mock
    private ChunkContext chunkContext;

    private CrawlTasklet crawlTasklet;

    @BeforeEach
    void setUp() {
        crawlTasklet = new CrawlTasklet(crawlService, CpType.BLUE_RIBBON);
    }

    @Test
    @DisplayName("execute - CrawlService를 호출하고 FINISHED를 반환해야 함")
    void execute_shouldCallCrawlServiceAndReturnFinished() throws Exception {
        // given
        CrawlSummary summary = new CrawlSummary(
            CpType.BLUE_RIBBON, 100, 95, 5,
            LocalDateTime.now(), LocalDateTime.now()
        );
        when(crawlService.crawlByCpType(CpType.BLUE_RIBBON)).thenReturn(summary);

        // when
        RepeatStatus result = crawlTasklet.execute(stepContribution, chunkContext);

        // then
        assertThat(result).isEqualTo(RepeatStatus.FINISHED);
        verify(crawlService).crawlByCpType(CpType.BLUE_RIBBON);
    }

    @Test
    @DisplayName("execute - 크롤링 결과가 ExecutionContext에 저장되어야 함")
    void execute_shouldStoreSummaryInExecutionContext() throws Exception {
        // given
        CrawlSummary summary = new CrawlSummary(
            CpType.BLUE_RIBBON, 100, 95, 5,
            LocalDateTime.now(), LocalDateTime.now()
        );
        when(crawlService.crawlByCpType(CpType.BLUE_RIBBON)).thenReturn(summary);

        // when
        crawlTasklet.execute(stepContribution, chunkContext);

        // then
        assertThat(crawlTasklet.getLastSummary()).isEqualTo(summary);
    }

    @Test
    @DisplayName("execute - SIK_SIN 타입으로 크롤링해야 함")
    void execute_shouldCrawlSikSinType() throws Exception {
        // given
        CrawlTasklet sikSinTasklet = new CrawlTasklet(crawlService, CpType.SIK_SIN);
        CrawlSummary summary = new CrawlSummary(
            CpType.SIK_SIN, 200, 190, 10,
            LocalDateTime.now(), LocalDateTime.now()
        );
        when(crawlService.crawlByCpType(CpType.SIK_SIN)).thenReturn(summary);

        // when
        RepeatStatus result = sikSinTasklet.execute(stepContribution, chunkContext);

        // then
        assertThat(result).isEqualTo(RepeatStatus.FINISHED);
        verify(crawlService).crawlByCpType(CpType.SIK_SIN);
    }

    @Test
    @DisplayName("execute - MICHELIN 타입으로 크롤링해야 함")
    void execute_shouldCrawlMichelinType() throws Exception {
        // given
        CrawlTasklet michelinTasklet = new CrawlTasklet(crawlService, CpType.MICHELIN);
        CrawlSummary summary = new CrawlSummary(
            CpType.MICHELIN, 50, 48, 2,
            LocalDateTime.now(), LocalDateTime.now()
        );
        when(crawlService.crawlByCpType(CpType.MICHELIN)).thenReturn(summary);

        // when
        RepeatStatus result = michelinTasklet.execute(stepContribution, chunkContext);

        // then
        assertThat(result).isEqualTo(RepeatStatus.FINISHED);
        verify(crawlService).crawlByCpType(CpType.MICHELIN);
    }

    @Test
    @DisplayName("getCpType - 설정된 CpType을 반환해야 함")
    void getCpType_shouldReturnConfiguredCpType() {
        assertThat(crawlTasklet.getCpType()).isEqualTo(CpType.BLUE_RIBBON);
    }
}
