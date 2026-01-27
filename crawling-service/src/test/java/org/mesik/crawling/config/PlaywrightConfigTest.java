package org.mesik.crawling.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("PlaywrightConfig 테스트")
class PlaywrightConfigTest {

    @Test
    @DisplayName("Playwright 속성 기본값이 올바르게 설정되어야 한다")
    void shouldHaveCorrectDefaultValues() {
        PlaywrightProperties properties = new PlaywrightProperties();

        assertThat(properties.getBrowser()).isNotNull();
        assertThat(properties.getBrowser().isHeadless()).isTrue();
        assertThat(properties.getBrowser().getType()).isEqualTo("chromium");
    }

    @Test
    @DisplayName("타임아웃 기본값이 올바르게 설정되어야 한다")
    void shouldHaveCorrectDefaultTimeouts() {
        PlaywrightProperties properties = new PlaywrightProperties();

        assertThat(properties.getTimeout()).isNotNull();
        assertThat(properties.getTimeout().getNavigation()).isEqualTo(30000);
        assertThat(properties.getTimeout().getElement()).isEqualTo(10000);
    }

    @Test
    @DisplayName("속성값을 변경할 수 있어야 한다")
    void shouldAllowPropertyChanges() {
        PlaywrightProperties properties = new PlaywrightProperties();

        properties.getBrowser().setHeadless(false);
        properties.getBrowser().setType("firefox");
        properties.getTimeout().setNavigation(60000);

        assertThat(properties.getBrowser().isHeadless()).isFalse();
        assertThat(properties.getBrowser().getType()).isEqualTo("firefox");
        assertThat(properties.getTimeout().getNavigation()).isEqualTo(60000);
    }
}
