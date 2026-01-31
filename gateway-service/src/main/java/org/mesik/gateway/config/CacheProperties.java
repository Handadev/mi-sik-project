package org.mesik.gateway.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * 캐시 TTL 설정 프로퍼티.
 * application.yml의 cache.ttl 섹션과 바인딩됩니다.
 */
@Component("cacheProperties")
@ConfigurationProperties(prefix = "cache")
public class CacheProperties {

    private TtlProperties ttl = new TtlProperties();

    public TtlProperties getTtl() {
        return ttl;
    }

    public void setTtl(TtlProperties ttl) {
        this.ttl = ttl;
    }

    /**
     * TTL 계층별 설정.
     * - Hot: 자주 변경되는 데이터 (Rate Limit 카운터, JWT 검증)
     * - Warm: 간헐적으로 변경되는 데이터 (사용자 프로필, 레스토랑 상세)
     * - Cold: 거의 변경되지 않는 데이터 (인기 목록, 지역 캐시)
     */
    public static class TtlProperties {

        private Duration hot = Duration.ofMinutes(5);
        private Duration warm = Duration.ofMinutes(30);
        private Duration cold = Duration.ofHours(2);

        public Duration getHot() {
            return hot;
        }

        public void setHot(Duration hot) {
            this.hot = hot;
        }

        public Duration getWarm() {
            return warm;
        }

        public void setWarm(Duration warm) {
            this.warm = warm;
        }

        public Duration getCold() {
            return cold;
        }

        public void setCold(Duration cold) {
            this.cold = cold;
        }
    }
}
