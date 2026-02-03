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
    @DisplayName("리본 타입 변환")
    void convertRibbonTypes() {
        assertThat(converter.convert("RIBBON_ONE")).isEqualTo(RibbonType.RIBBON_ONE);
        assertThat(converter.convert("RIBBON_TWO")).isEqualTo(RibbonType.RIBBON_TWO);
        assertThat(converter.convert("RIBBON_THREE")).isEqualTo(RibbonType.RIBBON_THREE);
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
        assertThat(converter.convert("RIBBON_FOUR")).isNull();
    }
}
