package org.mesik.crawling.crawler.selector;

public final class MichelinSelectors {

    private MichelinSelectors() {
    }

    public static final String BASE_URL = "https://guide.michelin.com";
    public static final String KOREA_URL = BASE_URL + "/kr/ko/restaurants";
    public static final String SEOUL_URL = KOREA_URL + "/seoul-region";
    public static final String BUSAN_URL = KOREA_URL + "/busan-region";

    // 목록 페이지
    public static final String RESTAURANT_LIST = ".restaurant-list, .js-restaurant__list";
    public static final String RESTAURANT_ITEM = ".restaurant-item, .card__menu";
    public static final String RESTAURANT_LINK = ".restaurant-item a, .card__menu a";
    public static final String PAGINATION = ".pagination";
    public static final String NEXT_PAGE = ".pagination__next, .pagination .next";
    public static final String LOAD_MORE = ".btn-load-more, .js-load-more";

    // 상세 페이지
    public static final String RESTAURANT_NAME = ".restaurant-details__heading, h1.restaurant-name";
    public static final String MICHELIN_AWARD = ".michelin-award, .distinction-icon";
    public static final String GREEN_STAR = ".green-star, .sustainable-icon";
    public static final String ADDRESS = ".restaurant-details__address, .address";
    public static final String CITY = ".city-name, .location-city";

    // 좌표 (JSON-LD or data attributes)
    public static final String JSON_LD = "script[type='application/ld+json']";
    public static final String GEOLOC_LAT = "data-lat";
    public static final String GEOLOC_LNG = "data-lng";

    // 상세 정보
    public static final String CUISINES = ".cuisine-tag, .restaurant-details__cuisine";
    public static final String PRICE_RANGE = ".price-range, .restaurant-details__price";
    public static final String DESCRIPTION = ".restaurant-details__description";
    public static final String URL = "link[rel='canonical']";

    // 미슐랭 어워드 타입
    public static final String ONE_STAR = "1-star";
    public static final String TWO_STAR = "2-star";
    public static final String THREE_STAR = "3-star";
    public static final String BIB_GOURMAND = "bib-gourmand";
    public static final String PLATE = "plate";
}
