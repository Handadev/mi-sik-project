package org.mesik.crawling.batch.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.crawling.config.ScheduleProperties;
import org.mesik.crawling.domain.CpType;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class CrawlScheduler {

    private final JobOperator jobOperator;
    private final Job blueRibbonCrawlJob;
    private final Job sikSinCrawlJob;
    private final Job michelinCrawlJob;
    private final ScheduleProperties scheduleProperties;

    @Scheduled(cron = "${crawling.schedule.blue-ribbon}")
    public void runBlueRibbonCrawl() {
        if (!scheduleProperties.enabled()) {
            log.debug("Scheduled crawl is disabled, skipping Blue Ribbon crawl");
            return;
        }

        log.info("Starting scheduled Blue Ribbon crawl");
        launchJob(blueRibbonCrawlJob, CpType.BLUE_RIBBON);
    }

    @Scheduled(cron = "${crawling.schedule.sik-sin}")
    public void runSikSinCrawl() {
        if (!scheduleProperties.enabled()) {
            log.debug("Scheduled crawl is disabled, skipping SikSin crawl");
            return;
        }

        log.info("Starting scheduled SikSin crawl");
        launchJob(sikSinCrawlJob, CpType.SIK_SIN);
    }

    @Scheduled(cron = "${crawling.schedule.michelin}")
    public void runMichelinCrawl() {
        if (!scheduleProperties.enabled()) {
            log.debug("Scheduled crawl is disabled, skipping Michelin crawl");
            return;
        }

        log.info("Starting scheduled Michelin crawl");
        launchJob(michelinCrawlJob, CpType.MICHELIN);
    }

    public JobExecution runCrawlManually(CpType cpType) {
        log.info("Starting manual crawl for CP type: {}", cpType);

        Job job = switch (cpType) {
            case BLUE_RIBBON -> blueRibbonCrawlJob;
            case SIK_SIN -> sikSinCrawlJob;
            case MICHELIN -> michelinCrawlJob;
        };

        return launchJob(job, cpType);
    }

    public boolean isScheduleEnabled() {
        return scheduleProperties.enabled();
    }

    private JobExecution launchJob(Job job, CpType cpType) {
        try {
            JobParameters jobParameters = new JobParametersBuilder()
                    .addLong("timestamp", System.currentTimeMillis())
                    .addString("cpType", cpType.name())
                    .toJobParameters();

            JobExecution execution = jobOperator.start(job, jobParameters);
            log.info("Job '{}' launched with execution id: {}", job.getName(), execution.getId());
            return execution;
        } catch (Exception e) {
            log.error("Failed to launch job '{}' for CP type {}: {}", job.getName(), cpType, e.getMessage());
            throw new RuntimeException("Failed to launch crawl job", e);
        }
    }
}
