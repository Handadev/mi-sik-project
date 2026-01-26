package org.mesik.restaurant.domain.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ParkingStatus {

    AVAILABLE(true, "주차 가능"),
    NOT_AVAILABLE(false, "주차 불가");

    private final boolean available;
    private final String description;
}
