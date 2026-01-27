package org.mesik.crawling.batch.config;

import org.mesik.crawling.config.ScheduleProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableScheduling
@EnableConfigurationProperties(ScheduleProperties.class)
public class BatchConfig {
}
