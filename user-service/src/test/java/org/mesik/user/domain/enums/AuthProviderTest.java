package org.mesik.user.domain.enums;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("AuthProvider Enum 테스트")
class AuthProviderTest {

    @Test
    @DisplayName("LOCAL 값이 존재해야 한다")
    void should_have_local_value() {
        AuthProvider provider = AuthProvider.LOCAL;
        assertThat(provider.name()).isEqualTo("LOCAL");
    }

    @Test
    @DisplayName("GOOGLE 값이 존재해야 한다")
    void should_have_google_value() {
        AuthProvider provider = AuthProvider.GOOGLE;
        assertThat(provider.name()).isEqualTo("GOOGLE");
    }

    @Test
    @DisplayName("LOCAL_GOOGLE 값이 존재해야 한다")
    void should_have_local_google_value() {
        AuthProvider provider = AuthProvider.LOCAL_GOOGLE;
        assertThat(provider.name()).isEqualTo("LOCAL_GOOGLE");
    }

    @Test
    @DisplayName("AuthProvider는 3개의 값만 가져야 한다")
    void should_have_exactly_three_values() {
        assertThat(AuthProvider.values()).hasSize(3);
    }

    @ParameterizedTest
    @CsvSource({"LOCAL", "GOOGLE", "LOCAL_GOOGLE"})
    @DisplayName("문자열로부터 Enum 변환이 가능해야 한다")
    void should_convert_from_string(String value) {
        AuthProvider provider = AuthProvider.valueOf(value);
        assertThat(provider).isNotNull();
    }
}
