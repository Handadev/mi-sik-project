package org.mesik.gateway.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 요청 크기 제한 설정
 * PRD 8.2.2 요청 검증 - max request body: 10MB
 */
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "request-size-limit")
public class RequestSizeLimitProperties {

    /**
     * 최대 요청 크기 (bytes)
     * 기본값: 10MB
     */
    private long maxRequestSizeBytes = 10 * 1024 * 1024;

    /**
     * 크기 제한에서 제외할 경로 패턴
     * 예: /api/v1/reviews/images/**
     */
    private String[] excludePaths = new String[]{};
}
