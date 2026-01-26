package org.mesik.gateway.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Rate Limiting 설정 프로퍼티
 * application.yml의 rate-limit 섹션 매핑
 */
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "rate-limit")
public class RateLimitProperties {

    /**
     * 비인증 사용자 분당 요청 제한 (IP 기반)
     */
    private int anonymousRequestsPerMinute = 60;

    /**
     * 인증 사용자 분당 요청 제한 (사용자 ID 기반)
     */
    private int authenticatedRequestsPerMinute = 120;

    /**
     * 관리자 AI 통계 분당 요청 제한 (관리자 ID 기반)
     */
    private int adminAiRequestsPerMinute = 10;

    /**
     * Rate Limit 리셋 주기 (초)
     */
    private int resetIntervalSeconds = 60;

    /**
     * Rate Limiting 제외 경로
     */
    private String[] excludePaths = {
            "/actuator/**"
    };
}
