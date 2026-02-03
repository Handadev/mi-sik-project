package org.mesik.restaurant.config.converter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mesik.restaurant.domain.enums.RibbonType;

import static org.assertj.core.api.Assertions.assertThat;

class RibbonTypeReadConverterTest {

    private RibbonTypeReadConverter converter;

    @BeforeEach
    void setUp() {
        converter = new RibbonTypeReadConverter();
    }

    @Test
    @DisplayName("enum 이름으로 변환")
    void convertFromEnumName() {
        assertThat(converter.convert("RIBBON_ONE")).isEqualTo(RibbonType.RIBBON_ONE);
        assertThat(converter.convert("RIBBON_TWO")).isEqualTo(RibbonType.RIBBON_TWO);
        assertThat(converter.convert("RIBBON_THREE")).isEqualTo(RibbonType.RIBBON_THREE);
    }

    @Test
    @DisplayName("다양한 형식으로 변환")
    void convertFromVariousFormats() {
        // 숫자 포함
        assertThat(converter.convert("1")).isEqualTo(RibbonType.RIBBON_ONE);
        assertThat(converter.convert("2")).isEqualTo(RibbonType.RIBBON_TWO);
        assertThat(converter.convert("3")).isEqualTo(RibbonType.RIBBON_THREE);

        // 소문자
        assertThat(converter.convert("ribbon_one")).isEqualTo(RibbonType.RIBBON_ONE);
        assertThat(converter.convert("ribbon_two")).isEqualTo(RibbonType.RIBBON_TWO);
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
        assertThat(converter.convert("ZERO")).isNull();
    }
}
