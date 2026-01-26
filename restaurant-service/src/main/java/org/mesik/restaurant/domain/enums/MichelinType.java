package org.mesik.restaurant.domain.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum MichelinType {

    ONE_STAR(1, "미슐랭 1스타"),
    TWO_STAR(2, "미슐랭 2스타"),
    THREE_STAR(3, "미슐랭 3스타");

    private final int starCount;
    private final String description;
}
