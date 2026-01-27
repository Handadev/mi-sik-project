package org.mesik.crawling.batch.tasklet;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.crawling.domain.CpType;
import org.mesik.crawling.service.DataSetService;
import org.mesik.crawling.service.DataSetService.SyncSummary;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.StepContribution;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;

@Slf4j
@RequiredArgsConstructor
public class DataSyncTasklet implements Tasklet {

    private final DataSetService dataSetService;
    @Getter
    private final CpType cpType;

    @Getter
    private SyncSummary lastSummary;

    @Override
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
        log.info("Starting data sync tasklet for CP type: {}", cpType);

        lastSummary = dataSetService.syncByCpType(cpType);

        log.info("Data sync tasklet completed for {}: total={}, success={}, failure={}",
                cpType, lastSummary.totalCount(), lastSummary.successCount(), lastSummary.failureCount());

        return RepeatStatus.FINISHED;
    }
}
