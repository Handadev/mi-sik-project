package org.mesik.admin.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("JwtProperties 테스트")
class JwtPropertiesTest {

    @Test
    @DisplayName("기본 Access Token 만료 시간은 30분이다")
    void should_have_default_access_token_expiry_30_minutes() {
        JwtProperties properties = new JwtProperties();

        assertThat(properties.getAccessTokenExpiry()).isEqualTo(Duration.ofMinutes(30));
    }

    @Test
    @DisplayName("기본 Temp Token 만료 시간은 5분이다")
    void should_have_default_temp_token_expiry_5_minutes() {
        JwtProperties properties = new JwtProperties();

        assertThat(properties.getTempTokenExpiry()).isEqualTo(Duration.ofMinutes(5));
    }

    @Test
    @DisplayName("기본 Refresh Token 만료 시간은 1일이다")
    void should_have_default_refresh_token_expiry_1_day() {
        JwtProperties properties = new JwtProperties();

        assertThat(properties.getRefreshTokenExpiry()).isEqualTo(Duration.ofDays(1));
    }

    @Test
    @DisplayName("비활성 타임아웃 기본값은 30분이다")
    void should_have_default_inactivity_timeout_30_minutes() {
        JwtProperties properties = new JwtProperties();

        assertThat(properties.getInactivityTimeout()).isEqualTo(Duration.ofMinutes(30));
    }

    @Test
    @DisplayName("Access Token 만료 시간을 초 단위로 반환한다")
    void should_return_access_token_expiry_in_seconds() {
        JwtProperties properties = new JwtProperties();

        assertThat(properties.getAccessTokenExpirySeconds()).isEqualTo(1800L);
    }

    @Test
    @DisplayName("Temp Token 만료 시간을 초 단위로 반환한다")
    void should_return_temp_token_expiry_in_seconds() {
        JwtProperties properties = new JwtProperties();

        assertThat(properties.getTempTokenExpirySeconds()).isEqualTo(300L);
    }
}
