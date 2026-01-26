package org.mesik.user.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = JwtPropertiesTest.TestConfig.class)
@TestPropertySource(properties = {
        "jwt.private-key=dGVzdC1wcml2YXRlLWtleQ==",
        "jwt.public-key=dGVzdC1wdWJsaWMta2V5",
        "jwt.access-token-expiry=15m",
        "jwt.refresh-token-expiry=7d"
})
@DisplayName("JwtProperties 테스트")
class JwtPropertiesTest {

    @EnableConfigurationProperties(JwtProperties.class)
    static class TestConfig {
    }

    @Autowired
    private JwtProperties jwtProperties;

    @Test
    @DisplayName("JWT 설정이 올바르게 바인딩된다")
    void should_bind_jwt_properties() {
        assertThat(jwtProperties).isNotNull();
        assertThat(jwtProperties.getPrivateKey()).isEqualTo("dGVzdC1wcml2YXRlLWtleQ==");
        assertThat(jwtProperties.getPublicKey()).isEqualTo("dGVzdC1wdWJsaWMta2V5");
    }

    @Test
    @DisplayName("Access Token 만료 시간이 15분으로 설정된다")
    void should_set_access_token_expiry_to_15_minutes() {
        assertThat(jwtProperties.getAccessTokenExpiry()).isEqualTo(Duration.ofMinutes(15));
    }

    @Test
    @DisplayName("Refresh Token 만료 시간이 7일로 설정된다")
    void should_set_refresh_token_expiry_to_7_days() {
        assertThat(jwtProperties.getRefreshTokenExpiry()).isEqualTo(Duration.ofDays(7));
    }

    @Test
    @DisplayName("Access Token 만료 시간을 초 단위로 반환한다")
    void should_return_access_token_expiry_in_seconds() {
        assertThat(jwtProperties.getAccessTokenExpirySeconds()).isEqualTo(900L);
    }
}
