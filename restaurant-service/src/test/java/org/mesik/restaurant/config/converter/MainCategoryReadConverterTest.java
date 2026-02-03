package org.mesik.restaurant.config.converter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mesik.restaurant.domain.enums.MainCategory;

import static org.assertj.core.api.Assertions.assertThat;

class MainCategoryReadConverterTest {

    private MainCategoryReadConverter converter;

    @BeforeEach
    void setUp() {
        converter = new MainCategoryReadConverter();
    }

    @Test
    @DisplayName("enum 이름으로 변환")
    void convertFromEnumName() {
        assertThat(converter.convert("KOREAN")).isEqualTo(MainCategory.KOREAN);
        assertThat(converter.convert("JAPANESE")).isEqualTo(MainCategory.JAPANESE);
        assertThat(converter.convert("WESTERN")).isEqualTo(MainCategory.WESTERN);
    }

    @Test
    @DisplayName("code로 변환")
    void convertFromCode() {
        assertThat(converter.convert("korean")).isEqualTo(MainCategory.KOREAN);
        assertThat(converter.convert("japanese")).isEqualTo(MainCategory.JAPANESE);
        assertThat(converter.convert("chinese")).isEqualTo(MainCategory.CHINESE);
        assertThat(converter.convert("western")).isEqualTo(MainCategory.WESTERN);
        assertThat(converter.convert("asian")).isEqualTo(MainCategory.ASIAN);
        assertThat(converter.convert("cafe")).isEqualTo(MainCategory.CAFE);
        assertThat(converter.convert("meat")).isEqualTo(MainCategory.MEAT);
        assertThat(converter.convert("seafood")).isEqualTo(MainCategory.SEAFOOD);
    }

    @Test
    @DisplayName("null 또는 빈 문자열은 null 반환")
    void convertNullOrEmpty() {
        assertThat(converter.convert(null)).isNull();
        assertThat(converter.convert("")).isNull();
        assertThat(converter.convert("  ")).isNull();
    }

    @Test
    @DisplayName("알 수 없는 값은 OTHER 반환")
    void convertUnknownValue() {
        assertThat(converter.convert("UNKNOWN")).isEqualTo(MainCategory.OTHER);
        assertThat(converter.convert("random")).isEqualTo(MainCategory.OTHER);
    }
}
