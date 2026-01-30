package org.mesik.crawling.converter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.crawling.domain.CpType;
import org.mesik.crawling.domain.dto.cp.MichelinRawData;
import org.mesik.crawling.domain.entity.Restaurant;
import org.mesik.crawling.domain.enums.MainCategory;
import org.mesik.crawling.service.CategoryMappingService;
import org.mesik.crawling.util.AddressNormalizer;
import org.mesik.crawling.util.H3IndexGenerator;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("MichelinConverter 테스트")
class MichelinConverterTest {

    @Mock
    private H3IndexGenerator h3IndexGenerator;

    @Mock
    private AddressNormalizer addressNormalizer;

    @Mock
    private CategoryMappingService categoryMappingService;

    private MichelinConverter converter;

    @BeforeEach
    void setUp() {
        converter = new MichelinConverter(h3IndexGenerator, addressNormalizer, categoryMappingService);
    }

    @Test
    @DisplayName("CP 타입이 MICHELIN이어야 한다")
    void shouldReturnMichelinCpType() {
        assertThat(converter.getCpType()).isEqualTo(CpType.MICHELIN);
    }

    @Test
    @DisplayName("MichelinRawData를 Restaurant으로 변환할 수 있어야 한다")
    void shouldConvertMichelinRawDataToRestaurant() {
        // given
        MichelinRawData rawData = new MichelinRawData(
                11223344L,
                "가온",
                new MichelinRawData.GeoLoc(37.5172, 127.0473),
                new MichelinRawData.City("Seoul"),
                List.of(new MichelinRawData.Cuisine("Korean")),
                "THREE_STAR",
                "green_star",
                "https://guide.michelin.com/kr/ko/restaurant/gaon"
        );

        Restaurant.H3Index mockH3Index = Restaurant.H3Index.builder()
                .resFive("85283473fffffff")
                .build();

        when(h3IndexGenerator.generate(anyDouble(), anyDouble())).thenReturn(mockH3Index);
        when(addressNormalizer.normalize(any())).thenReturn("");
        when(categoryMappingService.determineMainCategory(any())).thenReturn(MainCategory.KOREAN);

        // when
        Restaurant restaurant = converter.convert(rawData);

        // then
        assertThat(restaurant).isNotNull();
        assertThat(restaurant.getName()).isEqualTo("가온");
        assertThat(restaurant.getCpId().getMichelinId()).isEqualTo(11223344L);
        assertThat(restaurant.getScore().getMichelinScore().getMichelinType()).isEqualTo("THREE_STAR");
        assertThat(restaurant.getScore().getMichelinScore().getIsGreenStar()).isTrue();
        assertThat(restaurant.getProvince()).isEqualTo("SEOUL");
        assertThat(restaurant.getMainCategory()).isEqualTo(MainCategory.KOREAN);
    }

    @Test
    @DisplayName("그린 스타가 없는 경우 false로 설정되어야 한다")
    void shouldSetGreenStarToFalseWhenNotPresent() {
        // given
        MichelinRawData rawData = new MichelinRawData(
                1L, "Restaurant", null, null, null, "ONE_STAR", null, null
        );
        when(addressNormalizer.normalize(any())).thenReturn("");
        when(categoryMappingService.determineMainCategory(any())).thenReturn(MainCategory.OTHER);

        // when
        Restaurant restaurant = converter.convert(rawData);

        // then
        assertThat(restaurant.getScore().getMichelinScore().getIsGreenStar()).isFalse();
        assertThat(restaurant.getMainCategory()).isEqualTo(MainCategory.OTHER);
    }
}
