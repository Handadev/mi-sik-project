package org.mesik.crawling.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mesik.crawling.domain.entity.Restaurant;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("H3IndexGenerator 테스트")
class H3IndexGeneratorTest {

    private H3IndexGenerator h3IndexGenerator;

    @BeforeEach
    void setUp() {
        h3IndexGenerator = new H3IndexGenerator();
    }

    @Test
    @DisplayName("유효한 좌표로 H3 인덱스를 생성할 수 있어야 한다")
    void shouldGenerateH3IndexWithValidCoordinates() {
        // given
        Double latitude = 37.5665;  // 서울
        Double longitude = 126.9780;

        // when
        Restaurant.H3Index h3Index = h3IndexGenerator.generate(latitude, longitude);

        // then
        assertThat(h3Index).isNotNull();
        assertThat(h3Index.getResFive()).isNotBlank();
        assertThat(h3Index.getResSix()).isNotBlank();
        assertThat(h3Index.getResSeven()).isNotBlank();
        assertThat(h3Index.getResEight()).isNotBlank();
    }

    @Test
    @DisplayName("4개 해상도(5~8)의 인덱스가 모두 생성되어야 한다")
    void shouldGenerateAllFourResolutions() {
        // given
        Double latitude = 37.5665;
        Double longitude = 126.9780;

        // when
        Restaurant.H3Index h3Index = h3IndexGenerator.generate(latitude, longitude);

        // then
        assertThat(h3Index.getResFive()).startsWith("8");  // H3 인덱스는 숫자로 시작
        assertThat(h3Index.getResSix()).startsWith("8");
        assertThat(h3Index.getResSeven()).startsWith("8");
        assertThat(h3Index.getResEight()).startsWith("8");
    }

    @Test
    @DisplayName("latitude가 null이면 null을 반환해야 한다")
    void shouldReturnNullWhenLatitudeIsNull() {
        // given
        Double latitude = null;
        Double longitude = 126.9780;

        // when
        Restaurant.H3Index h3Index = h3IndexGenerator.generate(latitude, longitude);

        // then
        assertThat(h3Index).isNull();
    }

    @Test
    @DisplayName("longitude가 null이면 null을 반환해야 한다")
    void shouldReturnNullWhenLongitudeIsNull() {
        // given
        Double latitude = 37.5665;
        Double longitude = null;

        // when
        Restaurant.H3Index h3Index = h3IndexGenerator.generate(latitude, longitude);

        // then
        assertThat(h3Index).isNull();
    }

    @Test
    @DisplayName("특정 해상도의 인덱스만 생성할 수 있어야 한다")
    void shouldGenerateIndexAtSpecificResolution() {
        // given
        Double latitude = 37.5665;
        Double longitude = 126.9780;
        int resolution = 7;

        // when
        String h3Index = h3IndexGenerator.generateAtResolution(latitude, longitude, resolution);

        // then
        assertThat(h3Index).isNotBlank();
    }

    @Test
    @DisplayName("특정 해상도에서 좌표가 null이면 null을 반환해야 한다")
    void shouldReturnNullAtResolutionWhenCoordinatesAreNull() {
        // when
        String h3Index = h3IndexGenerator.generateAtResolution(null, 126.9780, 7);

        // then
        assertThat(h3Index).isNull();
    }

    @Test
    @DisplayName("유효한 H3 인덱스를 검증할 수 있어야 한다")
    void shouldValidateH3Index() {
        // given
        Double latitude = 37.5665;
        Double longitude = 126.9780;
        String h3Index = h3IndexGenerator.generateAtResolution(latitude, longitude, 7);

        // when
        boolean isValid = h3IndexGenerator.isValid(h3Index);

        // then
        assertThat(isValid).isTrue();
    }

    @Test
    @DisplayName("잘못된 H3 인덱스를 검증하면 false를 반환해야 한다")
    void shouldReturnFalseForInvalidH3Index() {
        // given
        String invalidIndex = "invalid-h3-index";

        // when
        boolean isValid = h3IndexGenerator.isValid(invalidIndex);

        // then
        assertThat(isValid).isFalse();
    }

    @Test
    @DisplayName("null H3 인덱스를 검증하면 false를 반환해야 한다")
    void shouldReturnFalseForNullH3Index() {
        // when
        boolean isValid = h3IndexGenerator.isValid(null);

        // then
        assertThat(isValid).isFalse();
    }

    @Test
    @DisplayName("빈 문자열 H3 인덱스를 검증하면 false를 반환해야 한다")
    void shouldReturnFalseForBlankH3Index() {
        // when
        boolean isValid = h3IndexGenerator.isValid("  ");

        // then
        assertThat(isValid).isFalse();
    }
}
