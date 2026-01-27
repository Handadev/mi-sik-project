package org.mesik.crawling.batch.tasklet;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.crawling.domain.CpType;
import org.mesik.crawling.service.DataSetService;
import org.mesik.crawling.service.DataSetService.SyncSummary;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.StepContribution;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DataSyncTaskletTest {

    @Mock
    private DataSetService dataSetService;

    @Mock
    private StepContribution stepContribution;

    @Mock
    private ChunkContext chunkContext;

    private DataSyncTasklet dataSyncTasklet;

    @BeforeEach
    void setUp() {
        dataSyncTasklet = new DataSyncTasklet(dataSetService, CpType.BLUE_RIBBON);
    }

    @Test
    @DisplayName("execute - DataSetService를 호출하고 FINISHED를 반환해야 함")
    void execute_shouldCallDataSetServiceAndReturnFinished() throws Exception {
        // given
        SyncSummary summary = new SyncSummary(
            CpType.BLUE_RIBBON, 100, 95, 5,
            LocalDateTime.now(), LocalDateTime.now()
        );
        when(dataSetService.syncByCpType(CpType.BLUE_RIBBON)).thenReturn(summary);

        // when
        RepeatStatus result = dataSyncTasklet.execute(stepContribution, chunkContext);

        // then
        assertThat(result).isEqualTo(RepeatStatus.FINISHED);
        verify(dataSetService).syncByCpType(CpType.BLUE_RIBBON);
    }

    @Test
    @DisplayName("execute - 동기화 결과가 저장되어야 함")
    void execute_shouldStoreSummary() throws Exception {
        // given
        SyncSummary summary = new SyncSummary(
            CpType.BLUE_RIBBON, 100, 95, 5,
            LocalDateTime.now(), LocalDateTime.now()
        );
        when(dataSetService.syncByCpType(CpType.BLUE_RIBBON)).thenReturn(summary);

        // when
        dataSyncTasklet.execute(stepContribution, chunkContext);

        // then
        assertThat(dataSyncTasklet.getLastSummary()).isEqualTo(summary);
    }

    @Test
    @DisplayName("execute - SIK_SIN 타입으로 동기화해야 함")
    void execute_shouldSyncSikSinType() throws Exception {
        // given
        DataSyncTasklet sikSinTasklet = new DataSyncTasklet(dataSetService, CpType.SIK_SIN);
        SyncSummary summary = new SyncSummary(
            CpType.SIK_SIN, 200, 190, 10,
            LocalDateTime.now(), LocalDateTime.now()
        );
        when(dataSetService.syncByCpType(CpType.SIK_SIN)).thenReturn(summary);

        // when
        RepeatStatus result = sikSinTasklet.execute(stepContribution, chunkContext);

        // then
        assertThat(result).isEqualTo(RepeatStatus.FINISHED);
        verify(dataSetService).syncByCpType(CpType.SIK_SIN);
    }

    @Test
    @DisplayName("getCpType - 설정된 CpType을 반환해야 함")
    void getCpType_shouldReturnConfiguredCpType() {
        assertThat(dataSyncTasklet.getCpType()).isEqualTo(CpType.BLUE_RIBBON);
    }
}
