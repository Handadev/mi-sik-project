package org.mesik.restaurant.config.converter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mesik.restaurant.domain.enums.ParkingStatus;

import static org.assertj.core.api.Assertions.assertThat;

class ParkingStatusReadConverterTest {

    private ParkingStatusReadConverter converter;

    @BeforeEach
    void setUp() {
        converter = new ParkingStatusReadConverter();
    }

    @Test
    @DisplayName("enum 이름으로 변환")
    void convertFromEnumName() {
        assertThat(converter.convert("AVAILABLE")).isEqualTo(ParkingStatus.AVAILABLE);
        assertThat(converter.convert("NOT_AVAILABLE")).isEqualTo(ParkingStatus.NOT_AVAILABLE);
    }

    @Test
    @DisplayName("Y/N 형식으로 변환")
    void convertFromYN() {
        assertThat(converter.convert("Y")).isEqualTo(ParkingStatus.AVAILABLE);
        assertThat(converter.convert("N")).isEqualTo(ParkingStatus.NOT_AVAILABLE);
        assertThat(converter.convert("YES")).isEqualTo(ParkingStatus.AVAILABLE);
        assertThat(converter.convert("NO")).isEqualTo(ParkingStatus.NOT_AVAILABLE);
    }

    @Test
    @DisplayName("소문자도 변환")
    void convertLowerCase() {
        assertThat(converter.convert("available")).isEqualTo(ParkingStatus.AVAILABLE);
        assertThat(converter.convert("y")).isEqualTo(ParkingStatus.AVAILABLE);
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
        assertThat(converter.convert("MAYBE")).isNull();
    }
}
