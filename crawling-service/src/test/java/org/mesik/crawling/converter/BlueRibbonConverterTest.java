package org.mesik.crawling.converter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.crawling.domain.CpType;
import org.mesik.crawling.domain.dto.cp.BlueRibbonRawData;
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
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("BlueRibbonConverter 테스트")
class BlueRibbonConverterTest {

    @Mock
    private H3IndexGenerator h3IndexGenerator;

    @Mock
    private AddressNormalizer addressNormalizer;

    @Mock
    private CategoryMappingService categoryMappingService;

    private BlueRibbonConverter converter;

    @BeforeEach
    void setUp() {
        converter = new BlueRibbonConverter(h3IndexGenerator, addressNormalizer, categoryMappingService);
    }

    @Test
    @DisplayName("CP 타입이 BLUE_RIBBON이어야 한다")
    void shouldReturnBlueRibbonCpType() {
        assertThat(converter.getCpType()).isEqualTo(CpType.BLUE_RIBBON);
    }

    @Test
    @DisplayName("BlueRibbonRawData를 Restaurant으로 변환할 수 있어야 한다")
    void shouldConvertBlueRibbonRawDataToRestaurant() {
        // given
        BlueRibbonRawData rawData = new BlueRibbonRawData(
                12345L,
                new BlueRibbonRawData.HeaderInfo("봉래헌", "RIBBON_THREE"),
                new BlueRibbonRawData.DefaultInfo("02-1234-5678", "https://example.com", null),
                new BlueRibbonRawData.Juso("서울 강서구 방화대로 94", null, "서울특별시"),
                new BlueRibbonRawData.Gps(37.5665, 126.9780),
                new BlueRibbonRawData.StatusInfo("발레 파킹", "한정식 코스"),
                List.of("한식", "한정식")
        );

        Restaurant.H3Index mockH3Index = Restaurant.H3Index.builder()
                .resFive("85283473fffffff")
                .resSix("862834707ffffff")
                .resSeven("87283470bffffff")
                .resEight("882834701ffffff")
                .build();

        when(h3IndexGenerator.generate(anyDouble(), anyDouble())).thenReturn(mockH3Index);
        when(addressNormalizer.normalize(anyString())).thenReturn("서울 강서구 방화대로 94");
        when(categoryMappingService.determineMainCategory(any())).thenReturn(MainCategory.KOREAN);

        // when
        Restaurant restaurant = converter.convert(rawData);

        // then
        assertThat(restaurant).isNotNull();
        assertThat(restaurant.getName()).isEqualTo("봉래헌");
        assertThat(restaurant.getCpId().getBlueRibbonId()).isEqualTo(12345L);
        assertThat(restaurant.getScore().getBlueRibbonScore().getRibbonCount()).isEqualTo("RIBBON_THREE");
        assertThat(restaurant.getPhone()).isEqualTo("02-1234-5678");
        assertThat(restaurant.getFoodTypes()).containsExactly("한식", "한정식");
        assertThat(restaurant.getMainCategory()).isEqualTo(MainCategory.KOREAN);
        assertThat(restaurant.getH3Index()).isNotNull();
    }

    @Test
    @DisplayName("좌표가 없는 경우에도 변환할 수 있어야 한다")
    void shouldConvertWithoutCoordinates() {
        // given
        BlueRibbonRawData rawData = new BlueRibbonRawData(
                1L,
                new BlueRibbonRawData.HeaderInfo("테스트 식당", "RIBBON_ONE"),
                null, null, null, null, null
        );
        when(addressNormalizer.normalize(any())).thenReturn("");
        when(categoryMappingService.determineMainCategory(any())).thenReturn(MainCategory.OTHER);

        // when
        Restaurant restaurant = converter.convert(rawData);

        // then
        assertThat(restaurant).isNotNull();
        assertThat(restaurant.getName()).isEqualTo("테스트 식당");
        assertThat(restaurant.getCoordinates()).isNull();
        assertThat(restaurant.getMainCategory()).isEqualTo(MainCategory.OTHER);
    }
}
