package org.mesik.gateway.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * HTTP 클라이언트 설정 프로퍼티.
 * application.yml의 http-client 섹션과 바인딩됩니다.
 */
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "http-client")
public class GatewayHttpClientProperties {

    /**
     * 최대 연결 수
     */
    private int maxConnections = 500;

    /**
     * 유휴 연결 최대 유지 시간 (초)
     */
    private int maxIdleTimeSeconds = 30;

    /**
     * 연결 타임아웃 (밀리초)
     */
    private int connectTimeoutMs = 3000;

    /**
     * 응답 타임아웃 (밀리초)
     */
    private int responseTimeoutMs = 5000;

    /**
     * 읽기 타임아웃 (초)
     */
    private int readTimeoutSeconds = 10;

    /**
     * 쓰기 타임아웃 (초)
     */
    private int writeTimeoutSeconds = 10;
}
