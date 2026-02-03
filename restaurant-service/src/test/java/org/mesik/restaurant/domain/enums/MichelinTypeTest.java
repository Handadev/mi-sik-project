package org.mesik.restaurant.domain.enums;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("MichelinType 테스트")
class MichelinTypeTest {

    @Test
    @DisplayName("MichelinType은 5개의 값을 가진다")
    void shouldHaveFiveValues() {
        // given & when
        MichelinType[] values = MichelinType.values();

        // then
        assertThat(values).hasSize(5);
    }

    @Test
    @DisplayName("ONE_STAR는 1스타를 나타낸다")
    void oneStarShouldRepresentOneStar() {
        // given
        MichelinType michelinType = MichelinType.ONE_STAR;

        // then
        assertThat(michelinType.getStarCount()).isEqualTo(1);
        assertThat(michelinType.getDescription()).isEqualTo("미슐랭 1스타");
    }

    @Test
    @DisplayName("TWO_STAR는 2스타를 나타낸다")
    void twoStarShouldRepresentTwoStars() {
        // given
        MichelinType michelinType = MichelinType.TWO_STAR;

        // then
        assertThat(michelinType.getStarCount()).isEqualTo(2);
        assertThat(michelinType.getDescription()).isEqualTo("미슐랭 2스타");
    }

    @Test
    @DisplayName("THREE_STAR는 3스타를 나타낸다")
    void threeStarShouldRepresentThreeStars() {
        // given
        MichelinType michelinType = MichelinType.THREE_STAR;

        // then
        assertThat(michelinType.getStarCount()).isEqualTo(3);
        assertThat(michelinType.getDescription()).isEqualTo("미슐랭 3스타");
    }

    @Test
    @DisplayName("BIB_GOURMAND는 빕 구르망을 나타낸다")
    void bibGourmandShouldRepresentBibGourmand() {
        // given
        MichelinType michelinType = MichelinType.BIB_GOURMAND;

        // then
        assertThat(michelinType.getStarCount()).isEqualTo(0);
        assertThat(michelinType.getDescription()).isEqualTo("빕 구르망");
    }

    @Test
    @DisplayName("SELECTED는 미슐랭 셀렉션을 나타낸다")
    void selectedShouldRepresentSelected() {
        // given
        MichelinType michelinType = MichelinType.SELECTED;

        // then
        assertThat(michelinType.getStarCount()).isEqualTo(0);
        assertThat(michelinType.getDescription()).isEqualTo("미슐랭 셀렉션");
    }
}
