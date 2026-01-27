package org.mesik.crawling.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("PlaywrightHelper 테스트")
class PlaywrightHelperTest {

    @Test
    @DisplayName("null 문자열에서 Double 파싱 시 null 반환")
    void shouldReturnNullWhenParsingNullDouble() {
        Double result = PlaywrightHelper.parseDoubleSafe(null);
        assertThat(result).isNull();
    }

    @Test
    @DisplayName("빈 문자열에서 Double 파싱 시 null 반환")
    void shouldReturnNullWhenParsingEmptyDouble() {
        Double result = PlaywrightHelper.parseDoubleSafe("  ");
        assertThat(result).isNull();
    }

    @Test
    @DisplayName("유효한 문자열에서 Double 파싱 성공")
    void shouldParseValidDouble() {
        Double result = PlaywrightHelper.parseDoubleSafe("37.5665");
        assertThat(result).isEqualTo(37.5665);
    }

    @Test
    @DisplayName("숫자가 아닌 문자가 포함된 문자열에서 Double 추출")
    void shouldExtractDoubleFromMixedString() {
        Double result = PlaywrightHelper.parseDoubleSafe("약 37.5점");
        assertThat(result).isEqualTo(37.5);
    }

    @Test
    @DisplayName("null 문자열에서 Long 파싱 시 null 반환")
    void shouldReturnNullWhenParsingNullLong() {
        Long result = PlaywrightHelper.parseLongSafe(null);
        assertThat(result).isNull();
    }

    @Test
    @DisplayName("빈 문자열에서 Long 파싱 시 null 반환")
    void shouldReturnNullWhenParsingEmptyLong() {
        Long result = PlaywrightHelper.parseLongSafe("  ");
        assertThat(result).isNull();
    }

    @Test
    @DisplayName("유효한 문자열에서 Long 파싱 성공")
    void shouldParseValidLong() {
        Long result = PlaywrightHelper.parseLongSafe("12345");
        assertThat(result).isEqualTo(12345L);
    }

    @Test
    @DisplayName("숫자가 아닌 문자가 포함된 문자열에서 Long 추출")
    void shouldExtractLongFromMixedString() {
        Long result = PlaywrightHelper.parseLongSafe("ID: 12345호");
        assertThat(result).isEqualTo(12345L);
    }

    @Test
    @DisplayName("숫자가 없는 문자열에서 Long 파싱 시 null 반환")
    void shouldReturnNullWhenNoNumbers() {
        Long result = PlaywrightHelper.parseLongSafe("abc");
        assertThat(result).isNull();
    }
}
