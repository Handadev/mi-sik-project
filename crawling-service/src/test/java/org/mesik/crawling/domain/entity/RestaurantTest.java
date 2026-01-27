package org.mesik.crawling.domain.entity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Restaurant 엔티티 테스트")
class RestaurantTest {

    @Test
    @DisplayName("Restaurant 엔티티를 생성할 수 있어야 한다")
    void shouldCreateRestaurant() {
        // given
        Restaurant.CpId cpId = Restaurant.CpId.builder()
                .blueRibbonId(123L)
                .sikSinId(456L)
                .michelinId(789L)
                .build();

        Restaurant.Score score = Restaurant.Score.builder()
                .blueRibbonScore(Restaurant.BlueRibbonScore.builder()
                        .ribbonCount("RIBBON_THREE")
                        .build())
                .sikSinScore(Restaurant.SikSinScore.builder()
                        .sikSinCount(3)
                        .userScore(4.5)
                        .build())
                .michelinScore(Restaurant.MichelinScore.builder()
                        .michelinType("THREE_STAR")
                        .isGreenStar(true)
                        .build())
                .build();

        Restaurant.H3Index h3Index = Restaurant.H3Index.builder()
                .resFive("85283473fffffff")
                .resSix("862834707ffffff")
                .resSeven("87283470bffffff")
                .resEight("882834701ffffff")
                .build();

        // when
        Restaurant restaurant = Restaurant.builder()
                .id("uuid-123")
                .cpId(cpId)
                .name("가온")
                .address("서울특별시 강남구 도산대로72길 16")
                .coordinates(new GeoJsonPoint(127.0473, 37.5172))
                .phone("02-1234-5678")
                .foodTypes(List.of("한식", "한정식"))
                .parkingYn("AVAILABLE")
                .valetYn("AVAILABLE")
                .province("SEOUL")
                .score(score)
                .h3Index(h3Index)
                .build();

        // then
        assertThat(restaurant.getId()).isEqualTo("uuid-123");
        assertThat(restaurant.getName()).isEqualTo("가온");
        assertThat(restaurant.getCpId().getBlueRibbonId()).isEqualTo(123L);
        assertThat(restaurant.getScore().getMichelinScore().getMichelinType()).isEqualTo("THREE_STAR");
        assertThat(restaurant.getH3Index().getResFive()).isNotBlank();
    }

    @Test
    @DisplayName("일부 CP ID만 설정할 수 있어야 한다")
    void shouldAllowPartialCpId() {
        // when
        Restaurant.CpId cpId = Restaurant.CpId.builder()
                .blueRibbonId(123L)
                .build();

        // then
        assertThat(cpId.getBlueRibbonId()).isEqualTo(123L);
        assertThat(cpId.getSikSinId()).isNull();
        assertThat(cpId.getMichelinId()).isNull();
    }
}
