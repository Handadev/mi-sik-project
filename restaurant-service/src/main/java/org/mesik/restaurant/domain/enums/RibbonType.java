package org.mesik.restaurant.domain.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum RibbonType {

    RIBBON_ONE(1, "리본 1개"),
    RIBBON_TWO(2, "리본 2개"),
    RIBBON_THREE(3, "리본 3개");

    private final int ribbonCount;
    private final String description;
}
