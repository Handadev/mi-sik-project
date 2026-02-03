package org.mesik.restaurant.config.converter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mesik.restaurant.domain.enums.MichelinType;

import static org.assertj.core.api.Assertions.assertThat;

class MichelinTypeReadConverterTest {

    private MichelinTypeReadConverter converter;

    @BeforeEach
    void setUp() {
        converter = new MichelinTypeReadConverter();
    }

    @Test
    @DisplayName("스타 등급 변환")
    void convertStarTypes() {
        assertThat(converter.convert("ONE_STAR")).isEqualTo(MichelinType.ONE_STAR);
        assertThat(converter.convert("TWO_STARS")).isEqualTo(MichelinType.TWO_STAR);
        assertThat(converter.convert("THREE_STARS")).isEqualTo(MichelinType.THREE_STAR);
    }

    @Test
    @DisplayName("빕 구르망 변환")
    void convertBibGourmand() {
        assertThat(converter.convert("BIB_GOURMAND")).isEqualTo(MichelinType.BIB_GOURMAND);
    }

    @Test
    @DisplayName("미슐랭 셀렉션 변환")
    void convertSelected() {
        assertThat(converter.convert("selected")).isEqualTo(MichelinType.SELECTED);
    }

    @Test
    @DisplayName("null 또는 빈 문자열은 null 반환")
    void convertNullOrEmpty() {
        assertThat(converter.convert(null)).isNull();
        assertThat(converter.convert("")).isNull();
        assertThat(converter.convert("  ")).isNull();
    }

    @Test
    @DisplayName("알 수 없는 값은 null 반환")
    void convertUnknownValue() {
        assertThat(converter.convert("UNKNOWN")).isNull();
        assertThat(converter.convert("INVALID")).isNull();
    }
}
