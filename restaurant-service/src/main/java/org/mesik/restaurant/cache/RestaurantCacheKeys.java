package org.mesik.restaurant.cache;

/**
 * Restaurant 서비스의 캐시 키 유틸리티.
 * 레스토랑 상세, H3 지역, 인기 목록, 검색 결과 관련 캐시 키를 생성합니다.
 */
public final class RestaurantCacheKeys {

    public static final String TTL_PREFIX = "restaurant:";
    private static final String H3_PREFIX = TTL_PREFIX + "h3:";
    private static final String POPULAR_PREFIX = TTL_PREFIX + "popular:";
    private static final String SEARCH_PREFIX = TTL_PREFIX + "search:";
    private static final String MARKER_H3_PREFIX = TTL_PREFIX + "markers:h3:";
    private static final String VIEWPORT_H3_PREFIX = TTL_PREFIX + "viewport:h3:";

    private RestaurantCacheKeys() {
        // 유틸리티 클래스이므로 인스턴스 생성 방지
    }

    /**
     * 레스토랑 상세 캐시 키를 생성합니다.
     *
     * @param restaurantId 레스토랑 ID
     * @return restaurant:{id} 형식의 캐시 키
     * @throws IllegalArgumentException restaurantId가 null이거나 빈 문자열인 경우
     */
    public static String restaurantDetail(String restaurantId) {
        validateNotBlank(restaurantId, "Restaurant ID");
        return TTL_PREFIX + restaurantId;
    }

    /**
     * H3 기반 지역별 레스토랑 목록 캐시 키를 생성합니다.
     *
     * @param h3Index H3 인덱스
     * @return restaurant:h3:{h3Index} 형식의 캐시 키
     * @throws IllegalArgumentException h3Index가 null이거나 빈 문자열인 경우
     */
    public static String h3Region(String h3Index) {
        validateNotBlank(h3Index, "H3 index");
        return H3_PREFIX + h3Index;
    }

    /**
     * 카테고리별 인기 레스토랑 캐시 키를 생성합니다.
     *
     * @param category 카테고리명
     * @return restaurant:popular:{category} 형식의 캐시 키
     * @throws IllegalArgumentException category가 null이거나 빈 문자열인 경우
     */
    public static String popularByCategory(String category) {
        validateNotBlank(category, "Category");
        return POPULAR_PREFIX + category;
    }

    /**
     * 검색 결과 캐시 키를 생성합니다.
     *
     * @param queryHash 검색 쿼리 해시값
     * @return restaurant:search:{queryHash} 형식의 캐시 키
     * @throws IllegalArgumentException queryHash가 null이거나 빈 문자열인 경우
     */
    public static String searchResult(String queryHash) {
        validateNotBlank(queryHash, "Query hash");
        return SEARCH_PREFIX + queryHash;
    }

    /**
     * H3 인덱스 + 페이지 기반 지역별 레스토랑 목록 캐시 키를 생성합니다.
     *
     * @param h3Index H3 인덱스
     * @param page    페이지 번호 (0부터 시작)
     * @return restaurant:h3:{h3Index}:page:{page} 형식의 캐시 키
     * @throws IllegalArgumentException h3Index가 null이거나 빈 문자열인 경우, 또는 page가 음수인 경우
     */
    public static String h3RegionWithPage(String h3Index, int page) {
        validateNotBlank(h3Index, "H3 index");
        if (page < 0) {
            throw new IllegalArgumentException("Page must not be negative");
        }
        return H3_PREFIX + h3Index + ":page:" + page;
    }

    /**
     * H3 인덱스 기반 캐시 패턴을 생성합니다.
     * 해당 H3 인덱스의 모든 페이지 캐시를 삭제할 때 사용합니다.
     *
     * @param h3Index H3 인덱스
     * @return restaurant:h3:{h3Index}:* 형식의 패턴
     * @throws IllegalArgumentException h3Index가 null이거나 빈 문자열인 경우
     */
    public static String h3RegionPattern(String h3Index) {
        validateNotBlank(h3Index, "H3 index");
        return H3_PREFIX + h3Index + ":*";
    }

    /**
     * H3 인덱스 기반 마커 캐시 키를 생성합니다.
     *
     * @param resolution H3 해상도 (5-8)
     * @param h3Index    H3 인덱스
     * @return restaurant:markers:h3:{resolution}:{h3Index} 형식의 캐시 키
     * @throws IllegalArgumentException h3Index가 null이거나 빈 문자열인 경우, 또는 resolution이 유효 범위 밖인 경우
     */
    public static String markerH3(int resolution, String h3Index) {
        validateNotBlank(h3Index, "H3 index");
        if (resolution < 5 || resolution > 8) {
            throw new IllegalArgumentException("Resolution must be between 5 and 8");
        }
        return MARKER_H3_PREFIX + resolution + ":" + h3Index;
    }

    /**
     * H3 인덱스 기반 마커 캐시 패턴을 생성합니다.
     * 해당 H3 인덱스의 모든 해상도 마커 캐시를 삭제할 때 사용합니다.
     *
     * @param h3Index H3 인덱스
     * @return restaurant:markers:h3:*:{h3Index} 형식의 패턴
     * @throws IllegalArgumentException h3Index가 null이거나 빈 문자열인 경우
     */
    public static String markerH3Pattern(String h3Index) {
        validateNotBlank(h3Index, "H3 index");
        return MARKER_H3_PREFIX + "*:" + h3Index;
    }

    /**
     * H3 인덱스 기반 뷰포트 캐시 키를 생성합니다.
     *
     * @param resolution H3 해상도 (5-8)
     * @param h3Index    H3 인덱스
     * @return restaurant:viewport:h3:{resolution}:{h3Index} 형식의 캐시 키
     * @throws IllegalArgumentException h3Index가 null이거나 빈 문자열인 경우, 또는 resolution이 유효 범위 밖인 경우
     */
    public static String viewportH3(int resolution, String h3Index) {
        validateNotBlank(h3Index, "H3 index");
        if (resolution < 5 || resolution > 8) {
            throw new IllegalArgumentException("Resolution must be between 5 and 8");
        }
        return VIEWPORT_H3_PREFIX + resolution + ":" + h3Index;
    }

    /**
     * H3 인덱스 기반 뷰포트 캐시 패턴을 생성합니다.
     * 해당 H3 인덱스의 모든 해상도 뷰포트 캐시를 삭제할 때 사용합니다.
     *
     * @param h3Index H3 인덱스
     * @return restaurant:viewport:h3:*:{h3Index} 형식의 패턴
     * @throws IllegalArgumentException h3Index가 null이거나 빈 문자열인 경우
     */
    public static String viewportH3Pattern(String h3Index) {
        validateNotBlank(h3Index, "H3 index");
        return VIEWPORT_H3_PREFIX + "*:" + h3Index;
    }

    private static void validateNotBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be null or blank");
        }
    }
}
