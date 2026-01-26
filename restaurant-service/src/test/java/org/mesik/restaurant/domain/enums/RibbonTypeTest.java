package org.mesik.restaurant.domain.enums;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("RibbonType 테스트")
class RibbonTypeTest {

    @Test
    @DisplayName("RibbonType은 3개의 값을 가진다")
    void shouldHaveThreeValues() {
        // given & when
        RibbonType[] values = RibbonType.values();

        // then
        assertThat(values).hasSize(3);
    }

    @Test
    @DisplayName("RIBBON_ONE은 1개의 리본을 나타낸다")
    void ribbonOneShouldRepresentOneRibbon() {
        // given
        RibbonType ribbonType = RibbonType.RIBBON_ONE;

        // then
        assertThat(ribbonType.getRibbonCount()).isEqualTo(1);
        assertThat(ribbonType.getDescription()).isEqualTo("리본 1개");
    }

    @Test
    @DisplayName("RIBBON_TWO는 2개의 리본을 나타낸다")
    void ribbonTwoShouldRepresentTwoRibbons() {
        // given
        RibbonType ribbonType = RibbonType.RIBBON_TWO;

        // then
        assertThat(ribbonType.getRibbonCount()).isEqualTo(2);
        assertThat(ribbonType.getDescription()).isEqualTo("리본 2개");
    }

    @Test
    @DisplayName("RIBBON_THREE는 3개의 리본을 나타낸다")
    void ribbonThreeShouldRepresentThreeRibbons() {
        // given
        RibbonType ribbonType = RibbonType.RIBBON_THREE;

        // then
        assertThat(ribbonType.getRibbonCount()).isEqualTo(3);
        assertThat(ribbonType.getDescription()).isEqualTo("리본 3개");
    }
}
