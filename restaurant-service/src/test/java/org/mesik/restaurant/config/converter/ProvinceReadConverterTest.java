package org.mesik.restaurant.config.converter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mesik.restaurant.domain.enums.Province;

import static org.assertj.core.api.Assertions.assertThat;

class ProvinceReadConverterTest {

    private ProvinceReadConverter converter;

    @BeforeEach
    void setUp() {
        converter = new ProvinceReadConverter();
    }

    @Test
    @DisplayName("enum 이름으로 변환")
    void convertFromEnumName() {
        assertThat(converter.convert("SEOUL")).isEqualTo(Province.SEOUL);
        assertThat(converter.convert("JEONNAM")).isEqualTo(Province.JEONNAM);
        assertThat(converter.convert("GYEONGGI")).isEqualTo(Province.GYEONGGI);
    }

    @Test
    @DisplayName("한글 이름으로 변환")
    void convertFromKoreanName() {
        assertThat(converter.convert("서울특별시")).isEqualTo(Province.SEOUL);
        assertThat(converter.convert("전라남도")).isEqualTo(Province.JEONNAM);
        assertThat(converter.convert("경기도")).isEqualTo(Province.GYEONGGI);
        assertThat(converter.convert("부산광역시")).isEqualTo(Province.BUSAN);
        assertThat(converter.convert("제주특별자치도")).isEqualTo(Province.JEJU);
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
        assertThat(converter.convert("알수없는지역")).isNull();
    }
}
