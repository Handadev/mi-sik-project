package org.mesik.crawling.domain.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mesik.crawling.domain.dto.cp.MichelinRawData;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("MichelinRawData 테스트")
class MichelinRawDataTest {

    @Test
    @DisplayName("MichelinRawData를 생성할 수 있어야 한다")
    void shouldCreateMichelinRawData() {
        // given
        MichelinRawData.GeoLoc geoLoc = new MichelinRawData.GeoLoc(37.5172, 127.0473);
        MichelinRawData.City city = new MichelinRawData.City("Seoul");
        List<MichelinRawData.Cuisine> cuisines = List.of(
                new MichelinRawData.Cuisine("Korean"),
                new MichelinRawData.Cuisine("Contemporary")
        );

        // when
        MichelinRawData rawData = new MichelinRawData(
                11223344L,
                "가온",
                geoLoc,
                city,
                cuisines,
                "THREE_STAR",
                "green_star",
                "https://guide.michelin.com/kr/ko/restaurant/gaon"
        );

        // then
        assertThat(rawData.id()).isEqualTo(11223344L);
        assertThat(rawData.name()).isEqualTo("가온");
        assertThat(rawData.michelinAward()).isEqualTo("THREE_STAR");
        assertThat(rawData.greenStar()).isEqualTo("green_star");
        assertThat(rawData.geoloc().lat()).isEqualTo(37.5172);
        assertThat(rawData.cuisines()).hasSize(2);
    }

    @Test
    @DisplayName("그린 스타가 없는 경우 null을 허용해야 한다")
    void shouldAllowNullGreenStar() {
        // when
        MichelinRawData rawData = new MichelinRawData(
                1L, "Restaurant", null, null, null, "ONE_STAR", null, null
        );

        // then
        assertThat(rawData.greenStar()).isNull();
    }
}
