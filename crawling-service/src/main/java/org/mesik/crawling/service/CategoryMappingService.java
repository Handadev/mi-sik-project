package org.mesik.crawling.service;

import org.mesik.crawling.domain.enums.MainCategory;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * foodType을 MainCategory로 매핑하는 서비스
 */
@Service
public class CategoryMappingService {

    // 카테고리별 키워드 매핑 (순서가 우선순위를 나타냄)
    private static final Map<MainCategory, Set<String>> CATEGORY_KEYWORDS;

    // 카테고리 우선순위 (인덱스가 낮을수록 높은 우선순위)
    private static final List<MainCategory> CATEGORY_PRIORITY = Arrays.asList(
            MainCategory.KOREAN,
            MainCategory.JAPANESE,
            MainCategory.CHINESE,
            MainCategory.WESTERN,
            MainCategory.ASIAN,
            MainCategory.CAFE,
            MainCategory.MEAT,
            MainCategory.SEAFOOD,
            MainCategory.OTHER
    );

    static {
        CATEGORY_KEYWORDS = new LinkedHashMap<>();

        // 한식 (짧은 단어 "탕"은 제외 - 다른 요리의 부분 매칭 방지)
        CATEGORY_KEYWORDS.put(MainCategory.KOREAN, Set.of(
                "한식", "한정식", "국밥", "백반", "찌개", "비빔밥", "삼계탕",
                "냉면", "칼국수", "족발", "보쌈", "막국수", "감자탕", "순대", "수육",
                "전골", "불고기", "설렁탕", "해장국", "곰탕", "육개장", "된장찌개",
                "김치찌개", "반찬", "쌈밥", "청국장", "추어탕", "떡", "떡국", "만둣국",
                "잔치국수", "수제비", "콩나물국", "순두부찌개", "묵", "한식당"
        ));

        // 일식
        CATEGORY_KEYWORDS.put(MainCategory.JAPANESE, Set.of(
                "일식", "스시", "초밥", "라멘", "우동", "오마카세", "돈카츠",
                "일본가정식", "카이세키", "이자카야", "야키토리", "덴푸라", "소바",
                "가츠동", "규동", "텐동", "사시미", "롤", "일본", "회전초밥",
                "철판요리", "모밀", "메밀", "규카츠", "카레", "일본식카레"
        ));

        // 중식
        CATEGORY_KEYWORDS.put(MainCategory.CHINESE, Set.of(
                "중식", "딤섬", "마라", "짜장면", "짬뽕", "훠궈", "양꼬치",
                "중화요리", "탕수육", "만두", "짜장", "유린기", "깐풍기",
                "라조기", "팔보채", "마파두부", "볶음밥", "울면", "군만두",
                "중국", "사천", "베이징", "상해", "광동"
        ));

        // 양식
        CATEGORY_KEYWORDS.put(MainCategory.WESTERN, Set.of(
                "양식", "파스타", "스테이크", "피자", "햄버거", "프렌치", "이탈리안",
                "브런치", "비스트로", "그릴", "리조또", "샐러드", "오믈렛",
                "수프", "스프", "바게트", "와인바", "와인",
                "미국식", "유럽", "지중해", "멕시칸", "타코", "부리또"
        ));

        // 아시안
        CATEGORY_KEYWORDS.put(MainCategory.ASIAN, Set.of(
                "태국", "베트남", "인도", "동남아", "쌀국수", "커리", "타이",
                "분짜", "반미", "팟타이", "똠양꿍", "나시고렝", "포", "월남쌈",
                "스프링롤", "탄두리", "난", "마살라", "인도네시아", "말레이시아",
                "싱가포르", "아시아", "에스닉"
        ));

        // 카페
        CATEGORY_KEYWORDS.put(MainCategory.CAFE, Set.of(
                "카페", "디저트", "베이커리", "케이크", "커피", "빵", "아이스크림",
                "마카롱", "크로와상", "타르트", "쿠키", "브라우니", "파이",
                "젤라또", "와플", "팬케이크", "티", "티룸", "차", "음료",
                "주스", "스무디", "베이글", "도넛", "페이스트리"
        ));

        // 고기
        CATEGORY_KEYWORDS.put(MainCategory.MEAT, Set.of(
                "삼겹살", "갈비", "고기구이", "BBQ", "바베큐", "한우", "소고기",
                "돼지고기", "곱창", "닭갈비", "치킨", "닭요리", "육류", "구이",
                "양고기", "오리", "오리고기", "숯불", "연탄", "무한리필",
                "정육", "정육식당", "막창", "대창", "껍데기", "뒷고기",
                "항정살", "목살", "갈매기살", "꽃등심", "안창살", "부채살"
        ));

        // 해산물
        CATEGORY_KEYWORDS.put(MainCategory.SEAFOOD, Set.of(
                "회", "해산물", "조개", "생선", "횟집", "해물", "굴", "새우",
                "게", "장어", "복어", "광어", "우럭", "연어", "참치", "대게",
                "킹크랩", "랍스타", "전복", "문어", "낙지", "오징어",
                "조개구이", "아귀", "가자미", "방어", "도미"
        ));

        // 기타
        CATEGORY_KEYWORDS.put(MainCategory.OTHER, Set.of(
                "분식", "야식", "퓨전", "기타", "세계요리", "뷔페"
        ));
    }

    /**
     * 단일 foodType을 MainCategory로 매핑
     * @param foodType 음식 종류
     * @return 매핑된 MainCategory (매핑 실패 시 OTHER)
     */
    public MainCategory mapToMainCategory(String foodType) {
        if (foodType == null || foodType.isBlank()) {
            return MainCategory.OTHER;
        }

        String normalizedType = foodType.trim();

        // 우선순위: 정확한 매칭 > 키워드 포함 > 키워드가 입력값에 포함
        for (Map.Entry<MainCategory, Set<String>> entry : CATEGORY_KEYWORDS.entrySet()) {
            for (String keyword : entry.getValue()) {
                // 정확한 매칭 (대소문자 무관)
                if (normalizedType.equalsIgnoreCase(keyword)) {
                    return entry.getKey();
                }
            }
        }

        // 입력값이 키워드를 포함하는 경우
        for (Map.Entry<MainCategory, Set<String>> entry : CATEGORY_KEYWORDS.entrySet()) {
            for (String keyword : entry.getValue()) {
                if (normalizedType.toLowerCase().contains(keyword.toLowerCase())) {
                    return entry.getKey();
                }
            }
        }

        return MainCategory.OTHER;
    }

    /**
     * 여러 foodTypes에서 대표 MainCategory 결정
     * 가장 많이 등장하는 카테고리 반환, 동점 시 우선순위가 높은 카테고리 반환
     * @param foodTypes 음식 종류 목록
     * @return 대표 MainCategory
     */
    public MainCategory determineMainCategory(List<String> foodTypes) {
        if (foodTypes == null || foodTypes.isEmpty()) {
            return MainCategory.OTHER;
        }

        // 각 카테고리별 빈도 계산
        Map<MainCategory, Integer> categoryCount = new EnumMap<>(MainCategory.class);
        for (MainCategory category : MainCategory.values()) {
            categoryCount.put(category, 0);
        }

        for (String foodType : foodTypes) {
            MainCategory category = mapToMainCategory(foodType);
            categoryCount.merge(category, 1, Integer::sum);
        }

        // OTHER는 다른 카테고리가 있으면 무시
        int nonOtherTotal = categoryCount.entrySet().stream()
                .filter(e -> e.getKey() != MainCategory.OTHER)
                .mapToInt(Map.Entry::getValue)
                .sum();

        if (nonOtherTotal == 0) {
            return MainCategory.OTHER;
        }

        // 가장 많은 빈도의 카테고리 찾기 (OTHER 제외)
        int maxCount = categoryCount.entrySet().stream()
                .filter(e -> e.getKey() != MainCategory.OTHER)
                .mapToInt(Map.Entry::getValue)
                .max()
                .orElse(0);

        // 동점인 카테고리들 중 우선순위가 높은 것 선택
        for (MainCategory category : CATEGORY_PRIORITY) {
            if (category != MainCategory.OTHER && categoryCount.get(category) == maxCount) {
                return category;
            }
        }

        return MainCategory.OTHER;
    }
}
