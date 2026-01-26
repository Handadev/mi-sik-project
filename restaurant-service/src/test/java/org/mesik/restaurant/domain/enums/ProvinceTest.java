package org.mesik.restaurant.domain.enums;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Province 테스트")
class ProvinceTest {

    @Test
    @DisplayName("Province는 17개의 시/도를 가진다")
    void shouldHaveSeventeenProvinces() {
        // given & when
        Province[] values = Province.values();

        // then
        assertThat(values).hasSize(17);
    }

    @Test
    @DisplayName("SEOUL은 서울특별시를 나타낸다")
    void seoulShouldRepresentSeoulMetropolitan() {
        // given
        Province province = Province.SEOUL;

        // then
        assertThat(province.getKoreanName()).isEqualTo("서울특별시");
        assertThat(province.getCode()).isEqualTo("11");
    }

    @Test
    @DisplayName("BUSAN은 부산광역시를 나타낸다")
    void busanShouldRepresentBusanMetropolitan() {
        // given
        Province province = Province.BUSAN;

        // then
        assertThat(province.getKoreanName()).isEqualTo("부산광역시");
        assertThat(province.getCode()).isEqualTo("26");
    }

    @Test
    @DisplayName("JEJU는 제주특별자치도를 나타낸다")
    void jejuShouldRepresentJejuProvince() {
        // given
        Province province = Province.JEJU;

        // then
        assertThat(province.getKoreanName()).isEqualTo("제주특별자치도");
        assertThat(province.getCode()).isEqualTo("50");
    }

    @Test
    @DisplayName("한국어 이름으로 Province를 찾을 수 있다")
    void shouldFindProvinceByKoreanName() {
        // when
        Province found = Province.findByKoreanName("서울특별시");

        // then
        assertThat(found).isEqualTo(Province.SEOUL);
    }

    @Test
    @DisplayName("존재하지 않는 한국어 이름으로 조회하면 null을 반환한다")
    void shouldReturnNullForUnknownKoreanName() {
        // when
        Province found = Province.findByKoreanName("존재하지않는지역");

        // then
        assertThat(found).isNull();
    }
}
