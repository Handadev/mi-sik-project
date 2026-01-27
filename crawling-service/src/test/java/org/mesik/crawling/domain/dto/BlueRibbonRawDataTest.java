package org.mesik.crawling.domain.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mesik.crawling.domain.dto.cp.BlueRibbonRawData;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("BlueRibbonRawData 테스트")
class BlueRibbonRawDataTest {

    @Test
    @DisplayName("BlueRibbonRawData를 API 응답으로 생성할 수 있어야 한다")
    void shouldCreateBlueRibbonRawDataFromApiResponse() {
        // given
        BlueRibbonRawData.HeaderInfo headerInfo = new BlueRibbonRawData.HeaderInfo(
                "봉래헌", "RIBBON_THREE"
        );
        BlueRibbonRawData.DefaultInfo defaultInfo = new BlueRibbonRawData.DefaultInfo(
                "02-1234-5678", "https://example.com", "https://instagram.com/test"
        );
        BlueRibbonRawData.Juso juso = new BlueRibbonRawData.Juso(
                "서울 강서구 방화대로 94", "서울 강서구 방화동 123", "서울특별시"
        );
        BlueRibbonRawData.Gps gps = new BlueRibbonRawData.Gps(37.5665, 126.9780);
        BlueRibbonRawData.StatusInfo statusInfo = new BlueRibbonRawData.StatusInfo(
                "발레 파킹", "한정식 코스"
        );

        // when
        BlueRibbonRawData rawData = new BlueRibbonRawData(
                12345L, headerInfo, defaultInfo, juso, gps, statusInfo, List.of("한식", "한정식")
        );

        // then
        assertThat(rawData.id()).isEqualTo(12345L);
        assertThat(rawData.headerInfo().nameKR()).isEqualTo("봉래헌");
        assertThat(rawData.headerInfo().ribbonType()).isEqualTo("RIBBON_THREE");
        assertThat(rawData.gps().latitude()).isEqualTo(37.5665);
        assertThat(rawData.foodTypes()).containsExactly("한식", "한정식");
    }

    @Test
    @DisplayName("null 값을 허용해야 한다")
    void shouldAllowNullValues() {
        // when
        BlueRibbonRawData rawData = new BlueRibbonRawData(
                1L, null, null, null, null, null, null
        );

        // then
        assertThat(rawData.id()).isEqualTo(1L);
        assertThat(rawData.headerInfo()).isNull();
    }

    @Test
    @DisplayName("ribbonType이 RIBBON_ONE, RIBBON_TWO, RIBBON_THREE 중 하나여야 한다")
    void shouldHaveValidRibbonType() {
        // given
        List<String> validTypes = List.of("RIBBON_ONE", "RIBBON_TWO", "RIBBON_THREE");

        // when/then
        for (String type : validTypes) {
            BlueRibbonRawData.HeaderInfo headerInfo = new BlueRibbonRawData.HeaderInfo("테스트", type);
            assertThat(headerInfo.ribbonType()).isEqualTo(type);
        }
    }
}
