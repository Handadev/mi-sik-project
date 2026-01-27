package org.mesik.crawling.batch.listener;

import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.listener.JobExecutionListener;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Slf4j
@Component
public class JobCompletionListener implements JobExecutionListener {

    @Override
    public void beforeJob(JobExecution jobExecution) {
        log.info("Job '{}' starting... Parameters: {}",
                jobExecution.getJobInstance().getJobName(),
                jobExecution.getJobParameters());
    }

    @Override
    public void afterJob(JobExecution jobExecution) {
        BatchStatus status = jobExecution.getStatus();
        String jobName = jobExecution.getJobInstance().getJobName();

        Duration duration = Duration.between(
            jobExecution.getStartTime(),
            jobExecution.getEndTime() != null ? jobExecution.getEndTime() : java.time.LocalDateTime.now()
        );

        if (status == BatchStatus.COMPLETED) {
            log.info("Job '{}' completed successfully in {} seconds",
                    jobName, duration.getSeconds());
        } else if (status == BatchStatus.FAILED) {
            log.error("Job '{}' failed after {} seconds. Failures: {}",
                    jobName, duration.getSeconds(),
                    jobExecution.getAllFailureExceptions());
        } else {
            log.warn("Job '{}' finished with status: {} in {} seconds",
                    jobName, status, duration.getSeconds());
        }
    }
}
