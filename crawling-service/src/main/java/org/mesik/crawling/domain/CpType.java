package org.mesik.crawling.domain;

public enum CpType {
    BLUE_RIBBON("blueRibbon"),
    SIK_SIN("sikSin"),
    MICHELIN("michelin");

    private final String collectionName;

    CpType(String collectionName) {
        this.collectionName = collectionName;
    }

    public String getCollectionName() {
        return collectionName;
    }

    public String getTempCollectionName() {
        return collectionName + "_temp";
    }
}
