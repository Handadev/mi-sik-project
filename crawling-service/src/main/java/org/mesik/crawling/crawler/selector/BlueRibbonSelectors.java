package org.mesik.crawling.crawler.selector;

public final class BlueRibbonSelectors {

    private BlueRibbonSelectors() {
    }

    public static final String BASE_URL = "https://www.bluer.co.kr";
    public static final String LIST_URL = BASE_URL + "/restaurant/list";

    // 목록 페이지
    public static final String RESTAURANT_LIST = ".restaurant-list";
    public static final String RESTAURANT_ITEM = ".restaurant-item";
    public static final String RESTAURANT_LINK = ".restaurant-item a";
    public static final String PAGINATION = ".pagination";
    public static final String NEXT_PAGE = ".pagination .next";

    // 상세 페이지
    public static final String RESTAURANT_NAME = ".restaurant-name, h1.name";
    public static final String RIBBON_TYPE = ".ribbon-badge, .ribbon-icon";
    public static final String ADDRESS = ".address, .location";
    public static final String PHONE = ".phone, .tel";
    public static final String WEBSITE = ".website a, .homepage a";
    public static final String INSTAGRAM = ".instagram a, a[href*='instagram']";

    // 좌표
    public static final String MAP_CONTAINER = "#map, .map-container";
    public static final String LATITUDE_ATTR = "data-lat";
    public static final String LONGITUDE_ATTR = "data-lng";

    // 상세 정보
    public static final String PARKING = ".parking, .info-parking";
    public static final String MENU_INFO = ".menu-info, .menu-list";
    public static final String FOOD_TYPE = ".category, .food-type";
    public static final String PROVINCE = ".region, .province";

    // 리본 타입 텍스트 매핑
    public static final String RIBBON_ONE = "1";
    public static final String RIBBON_TWO = "2";
    public static final String RIBBON_THREE = "3";
}
