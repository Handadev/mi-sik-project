package org.mesik.crawling.batch.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.crawling.batch.listener.JobCompletionListener;
import org.mesik.crawling.batch.tasklet.CrawlTasklet;
import org.mesik.crawling.batch.tasklet.DataSyncTasklet;
import org.mesik.crawling.domain.CpType;
import org.mesik.crawling.service.CrawlService;
import org.mesik.crawling.service.DataSetService;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.transaction.PlatformTransactionManager;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class CrawlJobConfigTest {

    @Mock
    private JobRepository jobRepository;

    @Mock
    private PlatformTransactionManager transactionManager;

    @Mock
    private CrawlService crawlService;

    @Mock
    private DataSetService dataSetService;

    @Mock
    private JobCompletionListener jobCompletionListener;

    @Test
    @DisplayName("blueRibbonCrawlTasklet - BLUE_RIBBON 타입의 Tasklet 생성")
    void blueRibbonCrawlTasklet_shouldCreateTaskletWithBlueRibbonType() {
        // given
        CrawlJobConfig config = new CrawlJobConfig(
            jobRepository, transactionManager, crawlService, dataSetService, jobCompletionListener
        );

        // when
        CrawlTasklet tasklet = config.blueRibbonCrawlTasklet();

        // then
        assertThat(tasklet).isNotNull();
        assertThat(tasklet.getCpType()).isEqualTo(CpType.BLUE_RIBBON);
    }

    @Test
    @DisplayName("blueRibbonSyncTasklet - BLUE_RIBBON 타입의 DataSyncTasklet 생성")
    void blueRibbonSyncTasklet_shouldCreateSyncTasklet() {
        // given
        CrawlJobConfig config = new CrawlJobConfig(
            jobRepository, transactionManager, crawlService, dataSetService, jobCompletionListener
        );

        // when
        DataSyncTasklet tasklet = config.blueRibbonSyncTasklet();

        // then
        assertThat(tasklet).isNotNull();
        assertThat(tasklet.getCpType()).isEqualTo(CpType.BLUE_RIBBON);
    }

    @Test
    @DisplayName("sikSinCrawlTasklet - SIK_SIN 타입의 Tasklet 생성")
    void sikSinCrawlTasklet_shouldCreateTaskletWithSikSinType() {
        // given
        CrawlJobConfig config = new CrawlJobConfig(
            jobRepository, transactionManager, crawlService, dataSetService, jobCompletionListener
        );

        // when
        CrawlTasklet tasklet = config.sikSinCrawlTasklet();

        // then
        assertThat(tasklet).isNotNull();
        assertThat(tasklet.getCpType()).isEqualTo(CpType.SIK_SIN);
    }

    @Test
    @DisplayName("michelinCrawlTasklet - MICHELIN 타입의 Tasklet 생성")
    void michelinCrawlTasklet_shouldCreateTaskletWithMichelinType() {
        // given
        CrawlJobConfig config = new CrawlJobConfig(
            jobRepository, transactionManager, crawlService, dataSetService, jobCompletionListener
        );

        // when
        CrawlTasklet tasklet = config.michelinCrawlTasklet();

        // then
        assertThat(tasklet).isNotNull();
        assertThat(tasklet.getCpType()).isEqualTo(CpType.MICHELIN);
    }

    @Test
    @DisplayName("blueRibbonCrawlJob - Job 이름이 올바르게 설정되어야 함")
    void blueRibbonCrawlJob_shouldHaveCorrectName() {
        // given
        CrawlJobConfig config = new CrawlJobConfig(
            jobRepository, transactionManager, crawlService, dataSetService, jobCompletionListener
        );

        // when
        Job job = config.blueRibbonCrawlJob();

        // then
        assertThat(job).isNotNull();
        assertThat(job.getName()).isEqualTo("blueRibbonCrawlJob");
    }

    @Test
    @DisplayName("sikSinCrawlJob - Job 이름이 올바르게 설정되어야 함")
    void sikSinCrawlJob_shouldHaveCorrectName() {
        // given
        CrawlJobConfig config = new CrawlJobConfig(
            jobRepository, transactionManager, crawlService, dataSetService, jobCompletionListener
        );

        // when
        Job job = config.sikSinCrawlJob();

        // then
        assertThat(job).isNotNull();
        assertThat(job.getName()).isEqualTo("sikSinCrawlJob");
    }

    @Test
    @DisplayName("michelinCrawlJob - Job 이름이 올바르게 설정되어야 함")
    void michelinCrawlJob_shouldHaveCorrectName() {
        // given
        CrawlJobConfig config = new CrawlJobConfig(
            jobRepository, transactionManager, crawlService, dataSetService, jobCompletionListener
        );

        // when
        Job job = config.michelinCrawlJob();

        // then
        assertThat(job).isNotNull();
        assertThat(job.getName()).isEqualTo("michelinCrawlJob");
    }
}
