package org.mesik.review.cache;

public final class ReviewCacheKeys {

    private ReviewCacheKeys() {
        // 유틸리티 클래스이므로 인스턴스 생성 방지
    }

    private static final String PREFIX = "review:";
    private static final String RESTAURANT_PREFIX = PREFIX + "restaurant:";

    public static String restaurantRating(String restaurantId) {
        return RESTAURANT_PREFIX + restaurantId + ":rating";
    }

    public static String restaurantReviews(String restaurantId, int page) {
        return RESTAURANT_PREFIX + restaurantId + ":reviews:page:" + page;
    }

    public static String restaurantReviewsPattern(String restaurantId) {
        return RESTAURANT_PREFIX + restaurantId + ":reviews:*";
    }
}
