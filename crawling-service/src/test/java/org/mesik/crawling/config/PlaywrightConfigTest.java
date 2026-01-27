package org.mesik.crawling.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@DisplayName("PlaywrightConfig 테스트")
class PlaywrightConfigTest {

    @Autowired
    private PlaywrightProperties playwrightProperties;

    @Test
    @DisplayName("Playwright 속성이 올바르게 바인딩되어야 한다")
    void shouldBindPlaywrightProperties() {
        assertThat(playwrightProperties).isNotNull();
        assertThat(playwrightProperties.getBrowser()).isNotNull();
        assertThat(playwrightProperties.getBrowser().isHeadless()).isTrue();
        assertThat(playwrightProperties.getBrowser().getType()).isEqualTo("chromium");
    }

    @Test
    @DisplayName("타임아웃 설정이 올바르게 로드되어야 한다")
    void shouldLoadTimeoutSettings() {
        assertThat(playwrightProperties.getTimeout()).isNotNull();
        assertThat(playwrightProperties.getTimeout().getNavigation()).isGreaterThan(0);
        assertThat(playwrightProperties.getTimeout().getElement()).isGreaterThan(0);
    }
}
