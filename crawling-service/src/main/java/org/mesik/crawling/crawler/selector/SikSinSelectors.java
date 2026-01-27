package org.mesik.crawling.crawler.selector;

public final class SikSinSelectors {

    private SikSinSelectors() {
    }

    public static final String BASE_URL = "https://www.siksinhot.com";
    public static final String LIST_URL = BASE_URL + "/search";

    // 목록 페이지
    public static final String RESTAURANT_LIST = ".listTy1";
    public static final String RESTAURANT_ITEM = ".listTy1 li";
    public static final String RESTAURANT_LINK = ".listTy1 li a";
    public static final String PAGINATION = ".paging";
    public static final String NEXT_PAGE = ".paging .next";

    // 상세 페이지
    public static final String RESTAURANT_NAME = ".tit_h1, h1.store-name";
    public static final String BEST_ORD = ".best-ord, .siksin-score";
    public static final String USER_SCORE = ".score, .user-rating";
    public static final String ADDRESS = ".addr, .store-address";
    public static final String ADDRESS_ROAD = ".addr-road";
    public static final String ADDRESS_JIBUN = ".addr-jibun";

    // 좌표
    public static final String LATITUDE = "input[name='lat'], #lat";
    public static final String LONGITUDE = "input[name='lng'], #lng";

    // 상세 정보
    public static final String PHONE = ".tel, .store-tel";
    public static final String PARKING = ".parking-info, .info-parking";
    public static final String VALET = ".valet-info, .info-valet";
    public static final String FOOD_TYPE = ".cate, .food-category";
    public static final String PROVINCE = ".region";

    // 메뉴
    public static final String MENU_LIST = ".menu-list, .menuList";
    public static final String MENU_ITEM = ".menu-item, .menuItem";
    public static final String MENU_NAME = ".menu-name, .menuNm";
    public static final String MENU_PRICE = ".menu-price, .price";

    // 식신 점수 (1~3)
    public static final int SCORE_MIN = 1;
    public static final int SCORE_MAX = 3;
}
