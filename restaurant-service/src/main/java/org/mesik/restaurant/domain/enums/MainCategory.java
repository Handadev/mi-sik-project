package org.mesik.restaurant.domain.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 음식 대분류 카테고리
 * foodTypes를 9개의 대분류로 그룹화
 */
@Getter
@RequiredArgsConstructor
public enum MainCategory {
    KOREAN("korean", "한식"),
    JAPANESE("japanese", "일식"),
    CHINESE("chinese", "중식"),
    WESTERN("western", "양식"),
    ASIAN("asian", "아시안"),
    CAFE("cafe", "카페"),
    MEAT("meat", "고기"),
    SEAFOOD("seafood", "해산물"),
    OTHER("other", "기타");

    private final String code;
    private final String label;

    /**
     * 코드로 MainCategory를 찾음
     * @param code 카테고리 코드 (대소문자 무관)
     * @return 해당하는 MainCategory, 없으면 OTHER
     */
    public static MainCategory fromCode(String code) {
        if (code == null || code.isBlank()) {
            return OTHER;
        }
        String lowerCode = code.toLowerCase();
        for (MainCategory category : values()) {
            if (category.code.equals(lowerCode)) {
                return category;
            }
        }
        return OTHER;
    }
}
