package org.mesik.crawling.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "duplicate.detection")
public record DuplicateDetectionProperties(
    int radiusMeters,
    double nameSimilarityThreshold,
    double addressSimilarityThreshold,
    MichelinProperties michelin
) {
    public record MichelinProperties(
        double nameSimilarityThreshold,
        boolean skipAddressCheck
    ) {}

    public MichelinProperties michelinOrDefault() {
        return michelin != null ? michelin
            : new MichelinProperties(0.85, true);
    }
}
