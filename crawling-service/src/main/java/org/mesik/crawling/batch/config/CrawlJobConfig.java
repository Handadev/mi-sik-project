package org.mesik.crawling.batch.config;

import lombok.RequiredArgsConstructor;
import org.mesik.crawling.batch.listener.JobCompletionListener;
import org.mesik.crawling.batch.tasklet.CrawlTasklet;
import org.mesik.crawling.batch.tasklet.DataSyncTasklet;
import org.mesik.crawling.domain.CpType;
import org.mesik.crawling.service.CrawlService;
import org.mesik.crawling.service.DataSetService;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
@RequiredArgsConstructor
public class CrawlJobConfig {

    private final JobRepository jobRepository;
    private final PlatformTransactionManager transactionManager;
    private final CrawlService crawlService;
    private final DataSetService dataSetService;
    private final JobCompletionListener jobCompletionListener;

    // ========== Blue Ribbon ==========

    @Bean
    public CrawlTasklet blueRibbonCrawlTasklet() {
        return new CrawlTasklet(crawlService, CpType.BLUE_RIBBON);
    }

    @Bean
    public DataSyncTasklet blueRibbonSyncTasklet() {
        return new DataSyncTasklet(dataSetService, CpType.BLUE_RIBBON);
    }

    @Bean
    public Step blueRibbonCrawlStep() {
        return new StepBuilder("blueRibbonCrawlStep", jobRepository)
                .tasklet(blueRibbonCrawlTasklet(), transactionManager)
                .build();
    }

    @Bean
    public Step blueRibbonSyncStep() {
        return new StepBuilder("blueRibbonSyncStep", jobRepository)
                .tasklet(blueRibbonSyncTasklet(), transactionManager)
                .build();
    }

    @Bean
    public Job blueRibbonCrawlJob() {
        return new JobBuilder("blueRibbonCrawlJob", jobRepository)
                .listener(jobCompletionListener)
                .start(blueRibbonCrawlStep())
                .next(blueRibbonSyncStep())
                .build();
    }

    // ========== SikSin ==========

    @Bean
    public CrawlTasklet sikSinCrawlTasklet() {
        return new CrawlTasklet(crawlService, CpType.SIK_SIN);
    }

    @Bean
    public DataSyncTasklet sikSinSyncTasklet() {
        return new DataSyncTasklet(dataSetService, CpType.SIK_SIN);
    }

    @Bean
    public Step sikSinCrawlStep() {
        return new StepBuilder("sikSinCrawlStep", jobRepository)
                .tasklet(sikSinCrawlTasklet(), transactionManager)
                .build();
    }

    @Bean
    public Step sikSinSyncStep() {
        return new StepBuilder("sikSinSyncStep", jobRepository)
                .tasklet(sikSinSyncTasklet(), transactionManager)
                .build();
    }

    @Bean
    public Job sikSinCrawlJob() {
        return new JobBuilder("sikSinCrawlJob", jobRepository)
                .listener(jobCompletionListener)
                .start(sikSinCrawlStep())
                .next(sikSinSyncStep())
                .build();
    }

    // ========== Michelin ==========

    @Bean
    public CrawlTasklet michelinCrawlTasklet() {
        return new CrawlTasklet(crawlService, CpType.MICHELIN);
    }

    @Bean
    public DataSyncTasklet michelinSyncTasklet() {
        return new DataSyncTasklet(dataSetService, CpType.MICHELIN);
    }

    @Bean
    public Step michelinCrawlStep() {
        return new StepBuilder("michelinCrawlStep", jobRepository)
                .tasklet(michelinCrawlTasklet(), transactionManager)
                .build();
    }

    @Bean
    public Step michelinSyncStep() {
        return new StepBuilder("michelinSyncStep", jobRepository)
                .tasklet(michelinSyncTasklet(), transactionManager)
                .build();
    }

    @Bean
    public Job michelinCrawlJob() {
        return new JobBuilder("michelinCrawlJob", jobRepository)
                .listener(jobCompletionListener)
                .start(michelinCrawlStep())
                .next(michelinSyncStep())
                .build();
    }
}
