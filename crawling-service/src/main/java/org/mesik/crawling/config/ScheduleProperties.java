package org.mesik.crawling.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "crawling.schedule")
public record ScheduleProperties(
    boolean enabled,
    String blueRibbon,
    String sikSin,
    String michelin
) {}
