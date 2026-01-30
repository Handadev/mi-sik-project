package org.mesik.crawling.domain;

public enum CpType {
    BLUE_RIBBON("blueRibbon"),
    SIK_SIN("sikSin"),
    MICHELIN("michelin");

    private final String tempCollectionName;

    CpType(String baseName) {
        this.tempCollectionName = baseName + "_temp";
    }

    public String getTempCollectionName() {
        return tempCollectionName;
    }
}
