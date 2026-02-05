package org.mesik.admin.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("CookieProperties 테스트")
class CookiePropertiesTest {

    @Test
    @DisplayName("기본값이 올바르게 설정된다")
    void should_have_correct_default_values() {
        CookieProperties properties = new CookieProperties();

        assertThat(properties.isSecure()).isFalse();
        assertThat(properties.getSameSite()).isEqualTo("Lax");
    }

    @Test
    @DisplayName("secure 속성을 설정할 수 있다")
    void should_set_secure_property() {
        CookieProperties properties = new CookieProperties();

        properties.setSecure(true);

        assertThat(properties.isSecure()).isTrue();
    }

    @Test
    @DisplayName("sameSite 속성을 설정할 수 있다")
    void should_set_sameSite_property() {
        CookieProperties properties = new CookieProperties();

        properties.setSameSite("None");

        assertThat(properties.getSameSite()).isEqualTo("None");
    }
}
