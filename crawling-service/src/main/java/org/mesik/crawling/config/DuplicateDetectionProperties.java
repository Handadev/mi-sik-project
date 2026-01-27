package org.mesik.crawling.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "duplicate.detection")
public record DuplicateDetectionProperties(
    int radiusMeters,
    double nameSimilarityThreshold,
    double addressSimilarityThreshold
) {}
