package org.mesik.crawling.util;

import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

/**
 * 주소 정규화 유틸리티
 * 도로명 + 건물번호까지만 추출하여 중복 감지에 사용
 */
@Component
public class AddressNormalizer {

    // 층수 패턴: 1층, B1층, 지하1층, 지상2층, 옥상 등
    private static final Pattern FLOOR_PATTERN = Pattern.compile(
            "\\s+(지하|지상|B)?\\d*층|\\s+옥상"
    );

    // 호수 패턴: 101호, 201호 등
    private static final Pattern UNIT_PATTERN = Pattern.compile(
            "\\s+\\d+호"
    );

    // 괄호 내용 패턴: (역삼동, 삼성빌딩) 등
    private static final Pattern PARENTHESIS_PATTERN = Pattern.compile(
            "\\s*\\([^)]*\\)"
    );

    // 건물명 패턴: 삼성타워, 삼성빌딩 등 (층수 앞에 오는 경우)
    private static final Pattern BUILDING_NAME_PATTERN = Pattern.compile(
            "\\s+[가-힣a-zA-Z]+(?:타워|빌딩|센터|프라자|몰|상가)(?=\\s|$)"
    );

    // 도로명 주소 패턴: 도로명 + 건물번호
    // "도산대로72길 16" 같은 패턴도 처리 (로 + 숫자 + 길 + 건물번호)
    private static final Pattern ROAD_ADDRESS_PATTERN = Pattern.compile(
            "^(.+?(?:로\\d*길|로|길)\\s*\\d+(?:-\\d+)?).*$"
    );

    // 지번 주소 패턴: 동/리 + 번지
    private static final Pattern LOT_ADDRESS_PATTERN = Pattern.compile(
            "^(.+?(?:동|리|가)\\s*\\d+(?:-\\d+)?).*$"
    );

    // 다중 공백 패턴
    private static final Pattern MULTI_SPACE_PATTERN = Pattern.compile(
            "\\s{2,}"
    );

    /**
     * 주소를 정규화합니다.
     * 도로명/건물번호 또는 동/번지까지만 추출하고 층수, 호수, 건물명 등을 제거합니다.
     *
     * @param address 원본 주소
     * @return 정규화된 주소
     */
    public String normalize(String address) {
        if (address == null || address.isBlank()) {
            return "";
        }

        String normalized = address.trim();

        // 1. 괄호 내용 제거
        normalized = PARENTHESIS_PATTERN.matcher(normalized).replaceAll("");

        // 2. 건물명 제거
        normalized = BUILDING_NAME_PATTERN.matcher(normalized).replaceAll("");

        // 3. 호수 제거
        normalized = UNIT_PATTERN.matcher(normalized).replaceAll("");

        // 4. 층수 제거
        normalized = FLOOR_PATTERN.matcher(normalized).replaceAll("");

        // 5. 다중 공백 정규화
        normalized = MULTI_SPACE_PATTERN.matcher(normalized).replaceAll(" ");

        // 6. 도로명 주소 패턴 매칭 시도
        var roadMatcher = ROAD_ADDRESS_PATTERN.matcher(normalized);
        if (roadMatcher.matches()) {
            return roadMatcher.group(1).trim();
        }

        // 7. 지번 주소 패턴 매칭 시도
        var lotMatcher = LOT_ADDRESS_PATTERN.matcher(normalized);
        if (lotMatcher.matches()) {
            return lotMatcher.group(1).trim();
        }

        // 8. 패턴 매칭 실패 시 정규화된 주소 그대로 반환
        return normalized.trim();
    }
}
