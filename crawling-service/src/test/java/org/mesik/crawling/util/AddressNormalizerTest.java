package org.mesik.crawling.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class AddressNormalizerTest {

    private final AddressNormalizer addressNormalizer = new AddressNormalizer();

    @Test
    @DisplayName("도로명 주소 정규화 - 층수 제거")
    void normalize_RoadAddress_ShouldRemoveFloorInfo() {
        // given
        String address = "서울 강남구 도산대로72길 16 지하1층";

        // when
        String normalized = addressNormalizer.normalize(address);

        // then
        assertThat(normalized).isEqualTo("서울 강남구 도산대로72길 16");
    }

    @Test
    @DisplayName("도로명 주소 정규화 - 호수 제거")
    void normalize_RoadAddress_ShouldRemoveUnitNumber() {
        // given
        String address = "서울 마포구 와우산로 123 2층 201호";

        // when
        String normalized = addressNormalizer.normalize(address);

        // then
        assertThat(normalized).isEqualTo("서울 마포구 와우산로 123");
    }

    @Test
    @DisplayName("지번 주소 정규화 - 상세 주소 제거")
    void normalize_LotAddress_ShouldRemoveDetailAddress() {
        // given
        String address = "서울 종로구 인사동 12-3 3층";

        // when
        String normalized = addressNormalizer.normalize(address);

        // then
        assertThat(normalized).isEqualTo("서울 종로구 인사동 12-3");
    }

    @ParameterizedTest
    @DisplayName("다양한 층수 표기 정규화")
    @CsvSource({
            "'서울 강남구 테헤란로 123 1층', '서울 강남구 테헤란로 123'",
            "'서울 강남구 테헤란로 123 B1층', '서울 강남구 테헤란로 123'",
            "'서울 강남구 테헤란로 123 지하1층', '서울 강남구 테헤란로 123'",
            "'서울 강남구 테헤란로 123 지상2층', '서울 강남구 테헤란로 123'",
            "'서울 강남구 테헤란로 123 옥상', '서울 강남구 테헤란로 123'"
    })
    void normalize_VariousFloorFormats(String input, String expected) {
        // when
        String normalized = addressNormalizer.normalize(input);

        // then
        assertThat(normalized).isEqualTo(expected);
    }

    @ParameterizedTest
    @DisplayName("건물명 포함 주소 정규화")
    @CsvSource({
            "'서울 강남구 테헤란로 123 삼성타워 5층', '서울 강남구 테헤란로 123'",
            "'서울 강남구 테헤란로 123 (역삼동, 삼성빌딩)', '서울 강남구 테헤란로 123'"
    })
    void normalize_AddressWithBuildingName(String input, String expected) {
        // when
        String normalized = addressNormalizer.normalize(input);

        // then
        assertThat(normalized).isEqualTo(expected);
    }

    @Test
    @DisplayName("이미 정규화된 주소는 그대로 반환")
    void normalize_AlreadyNormalized_ShouldReturnSame() {
        // given
        String address = "서울 강남구 도산대로72길 16";

        // when
        String normalized = addressNormalizer.normalize(address);

        // then
        assertThat(normalized).isEqualTo(address);
    }

    @Test
    @DisplayName("null 입력 시 빈 문자열 반환")
    void normalize_NullInput_ShouldReturnEmptyString() {
        // when
        String normalized = addressNormalizer.normalize(null);

        // then
        assertThat(normalized).isEmpty();
    }

    @Test
    @DisplayName("빈 문자열 입력 시 빈 문자열 반환")
    void normalize_EmptyInput_ShouldReturnEmptyString() {
        // when
        String normalized = addressNormalizer.normalize("");

        // then
        assertThat(normalized).isEmpty();
    }

    @Test
    @DisplayName("공백 정규화")
    void normalize_ShouldNormalizeWhitespace() {
        // given
        String address = "서울  강남구   테헤란로 123";

        // when
        String normalized = addressNormalizer.normalize(address);

        // then
        assertThat(normalized).isEqualTo("서울 강남구 테헤란로 123");
    }
}
