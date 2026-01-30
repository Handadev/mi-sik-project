package org.mesik.crawling.converter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.crawling.domain.CpType;
import org.mesik.crawling.domain.dto.cp.SikSinRawData;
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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("SikSinConverter 테스트")
class SikSinConverterTest {

    @Mock
    private H3IndexGenerator h3IndexGenerator;

    @Mock
    private AddressNormalizer addressNormalizer;

    @Mock
    private CategoryMappingService categoryMappingService;

    private SikSinConverter converter;

    @BeforeEach
    void setUp() {
        converter = new SikSinConverter(h3IndexGenerator, addressNormalizer, categoryMappingService);
    }

    @Test
    @DisplayName("CP 타입이 SIK_SIN이어야 한다")
    void shouldReturnSikSinCpType() {
        assertThat(converter.getCpType()).isEqualTo(CpType.SIK_SIN);
    }

    @Test
    @DisplayName("SikSinRawData를 Restaurant으로 변환할 수 있어야 한다")
    void shouldConvertSikSinRawDataToRestaurant() {
        // given
        List<SikSinRawData.MenuItem> menu = List.of(
                new SikSinRawData.MenuItem("불고기", 25000L)
        );

        SikSinRawData rawData = new SikSinRawData(
                98765L, "맛있는 식당", "서울 강남구 역삼동 456", "서울 강남구 테헤란로 123",
                37.5065, 127.0536, 2, 4.5, "한식", "Y", "N", menu, "서울특별시"
        );

        Restaurant.H3Index mockH3Index = Restaurant.H3Index.builder()
                .resFive("85283473fffffff")
                .build();

        when(h3IndexGenerator.generate(anyDouble(), anyDouble())).thenReturn(mockH3Index);
        when(addressNormalizer.normalize(anyString())).thenReturn("서울 강남구 테헤란로 123");
        when(categoryMappingService.determineMainCategory(any())).thenReturn(MainCategory.KOREAN);

        // when
        Restaurant restaurant = converter.convert(rawData);

        // then
        assertThat(restaurant).isNotNull();
        assertThat(restaurant.getName()).isEqualTo("맛있는 식당");
        assertThat(restaurant.getCpId().getSikSinId()).isEqualTo(98765L);
        assertThat(restaurant.getScore().getSikSinScore().getSikSinCount()).isEqualTo(2);
        assertThat(restaurant.getScore().getSikSinScore().getUserScore()).isEqualTo(4.5);
        assertThat(restaurant.getParkingYn()).isEqualTo("AVAILABLE");
        assertThat(restaurant.getMainCategory()).isEqualTo(MainCategory.KOREAN);
    }
}
