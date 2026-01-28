package org.mesik.admin.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("OtpProperties 테스트")
class OtpPropertiesTest {

    @Test
    @DisplayName("기본 issuer는 MatzipAdmin이다")
    void should_have_default_issuer() {
        OtpProperties properties = new OtpProperties();

        assertThat(properties.getIssuer()).isEqualTo("MatzipAdmin");
    }

    @Test
    @DisplayName("기본 time-step은 30초이다")
    void should_have_default_time_step() {
        OtpProperties properties = new OtpProperties();

        assertThat(properties.getTimeStep()).isEqualTo(30);
    }

    @Test
    @DisplayName("기본 code-digits는 6자리이다")
    void should_have_default_code_digits() {
        OtpProperties properties = new OtpProperties();

        assertThat(properties.getCodeDigits()).isEqualTo(6);
    }
}
