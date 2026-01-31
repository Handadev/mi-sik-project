package org.mesik.restaurant.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("CacheProperties 테스트")
class CachePropertiesTest {

    @Test
    @DisplayName("기본값 확인 - Hot TTL은 5분")
    void defaultHotTtl_isFiveMinutes() {
        CacheProperties properties = new CacheProperties();

        assertThat(properties.getTtl().getHot()).isEqualTo(Duration.ofMinutes(5));
    }

    @Test
    @DisplayName("기본값 확인 - Warm TTL은 30분")
    void defaultWarmTtl_isThirtyMinutes() {
        CacheProperties properties = new CacheProperties();

        assertThat(properties.getTtl().getWarm()).isEqualTo(Duration.ofMinutes(30));
    }

    @Test
    @DisplayName("기본값 확인 - Cold TTL은 2시간")
    void defaultColdTtl_isTwoHours() {
        CacheProperties properties = new CacheProperties();

        assertThat(properties.getTtl().getCold()).isEqualTo(Duration.ofHours(2));
    }

    @Test
    @DisplayName("TTL 설정값 변경 가능")
    void ttlValues_areConfigurable() {
        CacheProperties properties = new CacheProperties();
        CacheProperties.TtlProperties ttl = properties.getTtl();

        ttl.setHot(Duration.ofMinutes(10));
        ttl.setWarm(Duration.ofHours(1));
        ttl.setCold(Duration.ofHours(4));

        assertThat(ttl.getHot()).isEqualTo(Duration.ofMinutes(10));
        assertThat(ttl.getWarm()).isEqualTo(Duration.ofHours(1));
        assertThat(ttl.getCold()).isEqualTo(Duration.ofHours(4));
    }
}
