package org.mesik.crawling.batch.scheduler;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.crawling.config.ScheduleProperties;
import org.mesik.crawling.domain.CpType;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.launch.JobOperator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CrawlSchedulerTest {

    @Mock
    private JobOperator jobOperator;

    @Mock
    private Job blueRibbonCrawlJob;

    @Mock
    private Job sikSinCrawlJob;

    @Mock
    private Job michelinCrawlJob;

    @Mock
    private JobExecution jobExecution;

    private ScheduleProperties enabledProperties;
    private ScheduleProperties disabledProperties;

    @BeforeEach
    void setUp() {
        enabledProperties = new ScheduleProperties(true, "0 0 2 ? * SUN", "0 0 3 ? * SUN", "0 0 4 ? * SUN");
        disabledProperties = new ScheduleProperties(false, "0 0 2 ? * SUN", "0 0 3 ? * SUN", "0 0 4 ? * SUN");
    }

    @Test
    @DisplayName("runBlueRibbonCrawl - 스케줄 활성화 시 Job이 실행되어야 함")
    void runBlueRibbonCrawl_whenEnabled_shouldLaunchJob() throws Exception {
        // given
        CrawlScheduler scheduler = new CrawlScheduler(
            jobOperator, blueRibbonCrawlJob, sikSinCrawlJob, michelinCrawlJob, enabledProperties
        );
        when(jobOperator.start(eq(blueRibbonCrawlJob), any(JobParameters.class))).thenReturn(jobExecution);

        // when
        scheduler.runBlueRibbonCrawl();

        // then
        verify(jobOperator).start(eq(blueRibbonCrawlJob), any(JobParameters.class));
    }

    @Test
    @DisplayName("runBlueRibbonCrawl - 스케줄 비활성화 시 Job이 실행되지 않아야 함")
    void runBlueRibbonCrawl_whenDisabled_shouldNotLaunchJob() throws Exception {
        // given
        CrawlScheduler scheduler = new CrawlScheduler(
            jobOperator, blueRibbonCrawlJob, sikSinCrawlJob, michelinCrawlJob, disabledProperties
        );

        // when
        scheduler.runBlueRibbonCrawl();

        // then
        verify(jobOperator, never()).start(any(Job.class), any(JobParameters.class));
    }

    @Test
    @DisplayName("runSikSinCrawl - 스케줄 활성화 시 Job이 실행되어야 함")
    void runSikSinCrawl_whenEnabled_shouldLaunchJob() throws Exception {
        // given
        CrawlScheduler scheduler = new CrawlScheduler(
            jobOperator, blueRibbonCrawlJob, sikSinCrawlJob, michelinCrawlJob, enabledProperties
        );
        when(jobOperator.start(eq(sikSinCrawlJob), any(JobParameters.class))).thenReturn(jobExecution);

        // when
        scheduler.runSikSinCrawl();

        // then
        verify(jobOperator).start(eq(sikSinCrawlJob), any(JobParameters.class));
    }

    @Test
    @DisplayName("runMichelinCrawl - 스케줄 활성화 시 Job이 실행되어야 함")
    void runMichelinCrawl_whenEnabled_shouldLaunchJob() throws Exception {
        // given
        CrawlScheduler scheduler = new CrawlScheduler(
            jobOperator, blueRibbonCrawlJob, sikSinCrawlJob, michelinCrawlJob, enabledProperties
        );
        when(jobOperator.start(eq(michelinCrawlJob), any(JobParameters.class))).thenReturn(jobExecution);

        // when
        scheduler.runMichelinCrawl();

        // then
        verify(jobOperator).start(eq(michelinCrawlJob), any(JobParameters.class));
    }

    @Test
    @DisplayName("runCrawlManually - BLUE_RIBBON 타입으로 수동 실행")
    void runCrawlManually_blueRibbon_shouldLaunchJob() throws Exception {
        // given
        CrawlScheduler scheduler = new CrawlScheduler(
            jobOperator, blueRibbonCrawlJob, sikSinCrawlJob, michelinCrawlJob, disabledProperties
        );
        when(jobOperator.start(eq(blueRibbonCrawlJob), any(JobParameters.class))).thenReturn(jobExecution);

        // when
        JobExecution result = scheduler.runCrawlManually(CpType.BLUE_RIBBON);

        // then
        assertThat(result).isEqualTo(jobExecution);
        verify(jobOperator).start(eq(blueRibbonCrawlJob), any(JobParameters.class));
    }

    @Test
    @DisplayName("runCrawlManually - SIK_SIN 타입으로 수동 실행")
    void runCrawlManually_sikSin_shouldLaunchJob() throws Exception {
        // given
        CrawlScheduler scheduler = new CrawlScheduler(
            jobOperator, blueRibbonCrawlJob, sikSinCrawlJob, michelinCrawlJob, disabledProperties
        );
        when(jobOperator.start(eq(sikSinCrawlJob), any(JobParameters.class))).thenReturn(jobExecution);

        // when
        JobExecution result = scheduler.runCrawlManually(CpType.SIK_SIN);

        // then
        assertThat(result).isEqualTo(jobExecution);
        verify(jobOperator).start(eq(sikSinCrawlJob), any(JobParameters.class));
    }

    @Test
    @DisplayName("runCrawlManually - MICHELIN 타입으로 수동 실행")
    void runCrawlManually_michelin_shouldLaunchJob() throws Exception {
        // given
        CrawlScheduler scheduler = new CrawlScheduler(
            jobOperator, blueRibbonCrawlJob, sikSinCrawlJob, michelinCrawlJob, disabledProperties
        );
        when(jobOperator.start(eq(michelinCrawlJob), any(JobParameters.class))).thenReturn(jobExecution);

        // when
        JobExecution result = scheduler.runCrawlManually(CpType.MICHELIN);

        // then
        assertThat(result).isEqualTo(jobExecution);
        verify(jobOperator).start(eq(michelinCrawlJob), any(JobParameters.class));
    }

    @Test
    @DisplayName("runCrawlManually - JobParameters에 타임스탬프가 포함되어야 함")
    void runCrawlManually_shouldIncludeTimestampInJobParameters() throws Exception {
        // given
        CrawlScheduler scheduler = new CrawlScheduler(
            jobOperator, blueRibbonCrawlJob, sikSinCrawlJob, michelinCrawlJob, disabledProperties
        );
        when(jobOperator.start(eq(blueRibbonCrawlJob), any(JobParameters.class))).thenReturn(jobExecution);
        ArgumentCaptor<JobParameters> parametersCaptor = ArgumentCaptor.forClass(JobParameters.class);

        // when
        scheduler.runCrawlManually(CpType.BLUE_RIBBON);

        // then
        verify(jobOperator).start(eq(blueRibbonCrawlJob), parametersCaptor.capture());
        JobParameters capturedParams = parametersCaptor.getValue();
        assertThat(capturedParams.getLong("timestamp")).isNotNull();
    }

    @Test
    @DisplayName("isScheduleEnabled - 설정에 따라 반환값 확인")
    void isScheduleEnabled_shouldReturnConfiguredValue() {
        // given
        CrawlScheduler enabledScheduler = new CrawlScheduler(
            jobOperator, blueRibbonCrawlJob, sikSinCrawlJob, michelinCrawlJob, enabledProperties
        );
        CrawlScheduler disabledScheduler = new CrawlScheduler(
            jobOperator, blueRibbonCrawlJob, sikSinCrawlJob, michelinCrawlJob, disabledProperties
        );

        // then
        assertThat(enabledScheduler.isScheduleEnabled()).isTrue();
        assertThat(disabledScheduler.isScheduleEnabled()).isFalse();
    }
}
