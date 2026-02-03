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
    @DisplayName("enum 이름으로 변환")
    void convertFromEnumName() {
        assertThat(converter.convert("ONE_STAR")).isEqualTo(MichelinType.ONE_STAR);
        assertThat(converter.convert("TWO_STAR")).isEqualTo(MichelinType.TWO_STAR);
        assertThat(converter.convert("THREE_STAR")).isEqualTo(MichelinType.THREE_STAR);
    }

    @Test
    @DisplayName("다양한 형식으로 변환")
    void convertFromVariousFormats() {
        // STAR_N 형식
        assertThat(converter.convert("STAR_1")).isEqualTo(MichelinType.ONE_STAR);
        assertThat(converter.convert("STAR_2")).isEqualTo(MichelinType.TWO_STAR);
        assertThat(converter.convert("STAR_3")).isEqualTo(MichelinType.THREE_STAR);

        // 숫자만
        assertThat(converter.convert("1")).isEqualTo(MichelinType.ONE_STAR);
        assertThat(converter.convert("2")).isEqualTo(MichelinType.TWO_STAR);
        assertThat(converter.convert("3")).isEqualTo(MichelinType.THREE_STAR);
    }

    @Test
    @DisplayName("null 또는 빈 문자열은 null 반환")
    void convertNullOrEmpty() {
        assertThat(converter.convert(null)).isNull();
        assertThat(converter.convert("")).isNull();
        assertThat(converter.convert("  ")).isNull();
    }

    @Test
    @DisplayName("미슐랭 등급이 아닌 값은 null 반환")
    void convertNonStarValue() {
        assertThat(converter.convert("selected")).isNull();
        assertThat(converter.convert("bib_gourmand")).isNull();
        assertThat(converter.convert("UNKNOWN")).isNull();
    }
}
