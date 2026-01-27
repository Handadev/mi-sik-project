package org.mesik.crawling.domain.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mesik.crawling.domain.dto.cp.SikSinRawData;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("SikSinRawData 테스트")
class SikSinRawDataTest {

    @Test
    @DisplayName("SikSinRawData를 생성할 수 있어야 한다")
    void shouldCreateSikSinRawData() {
        // given
        List<SikSinRawData.MenuItem> menu = List.of(
                new SikSinRawData.MenuItem("불고기", 25000L),
                new SikSinRawData.MenuItem("된장찌개", 10000L)
        );

        // when
        SikSinRawData rawData = new SikSinRawData(
                98765L,
                "맛있는 식당",
                "서울 강남구 테헤란로 123",
                "서울 강남구 역삼동 456",
                37.5065,
                127.0536,
                2,
                4.5,
                "한식",
                "Y",
                "N",
                menu,
                "서울특별시"
        );

        // then
        assertThat(rawData.id()).isEqualTo(98765L);
        assertThat(rawData.pname()).isEqualTo("맛있는 식당");
        assertThat(rawData.bestOrd()).isEqualTo(2);
        assertThat(rawData.score()).isEqualTo(4.5);
        assertThat(rawData.parkingYn()).isEqualTo("Y");
        assertThat(rawData.menu()).hasSize(2);
        assertThat(rawData.menu().get(0).menuNm()).isEqualTo("불고기");
    }

    @Test
    @DisplayName("null 메뉴 리스트를 허용해야 한다")
    void shouldAllowNullMenuList() {
        // when
        SikSinRawData rawData = new SikSinRawData(
                1L, "식당", null, null, null, null, null, null, null, null, null, null, null
        );

        // then
        assertThat(rawData.menu()).isNull();
    }
}
