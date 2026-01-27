package org.mesik.crawling.batch.tasklet;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.crawling.domain.CpType;
import org.mesik.crawling.service.CrawlService;
import org.mesik.crawling.service.CrawlService.CrawlSummary;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.StepContribution;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;

@Slf4j
@RequiredArgsConstructor
public class CrawlTasklet implements Tasklet {

    private final CrawlService crawlService;
    @Getter
    private final CpType cpType;

    @Getter
    private CrawlSummary lastSummary;

    @Override
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
        log.info("Starting crawl tasklet for CP type: {}", cpType);

        lastSummary = crawlService.crawlByCpType(cpType);

        log.info("Crawl tasklet completed for {}: total={}, success={}, failure={}",
                cpType, lastSummary.totalCount(), lastSummary.successCount(), lastSummary.failureCount());

        return RepeatStatus.FINISHED;
    }
}
