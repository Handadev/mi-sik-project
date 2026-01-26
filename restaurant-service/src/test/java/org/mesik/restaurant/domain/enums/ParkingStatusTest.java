package org.mesik.restaurant.domain.enums;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("ParkingStatus 테스트")
class ParkingStatusTest {

    @Test
    @DisplayName("ParkingStatus는 2개의 값을 가진다")
    void shouldHaveTwoValues() {
        // given & when
        ParkingStatus[] values = ParkingStatus.values();

        // then
        assertThat(values).hasSize(2);
    }

    @Test
    @DisplayName("AVAILABLE은 주차 가능을 나타낸다")
    void availableShouldRepresentParkingAvailable() {
        // given
        ParkingStatus parkingStatus = ParkingStatus.AVAILABLE;

        // then
        assertThat(parkingStatus.isAvailable()).isTrue();
        assertThat(parkingStatus.getDescription()).isEqualTo("주차 가능");
    }

    @Test
    @DisplayName("NOT_AVAILABLE은 주차 불가를 나타낸다")
    void notAvailableShouldRepresentParkingNotAvailable() {
        // given
        ParkingStatus parkingStatus = ParkingStatus.NOT_AVAILABLE;

        // then
        assertThat(parkingStatus.isAvailable()).isFalse();
        assertThat(parkingStatus.getDescription()).isEqualTo("주차 불가");
    }
}
