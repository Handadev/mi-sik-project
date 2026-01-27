package org.mesik.crawling.util;

import info.debatty.java.stringsimilarity.JaroWinkler;
import info.debatty.java.stringsimilarity.NormalizedLevenshtein;
import org.springframework.stereotype.Component;

/**
 * 문자열 유사도 계산 유틸리티
 * JaroWinkler: 이름 비교에 적합 (접두어 가중치)
 * Levenshtein: 주소 비교에 적합 (편집 거리 기반)
 */
@Component
public class StringSimilarityUtil {

    private final JaroWinkler jaroWinkler = new JaroWinkler();
    private final NormalizedLevenshtein levenshtein = new NormalizedLevenshtein();

    /**
     * JaroWinkler 유사도 계산
     * 접두어가 동일한 문자열에 더 높은 점수를 부여
     *
     * @param s1 첫 번째 문자열
     * @param s2 두 번째 문자열
     * @return 유사도 (0.0 ~ 1.0)
     */
    public double jaroWinklerSimilarity(String s1, String s2) {
        if (s1 == null || s2 == null || s1.isEmpty() || s2.isEmpty()) {
            return 0.0;
        }
        return jaroWinkler.similarity(s1, s2);
    }

    /**
     * Normalized Levenshtein 유사도 계산
     * 편집 거리를 문자열 길이로 정규화
     *
     * @param s1 첫 번째 문자열
     * @param s2 두 번째 문자열
     * @return 유사도 (0.0 ~ 1.0)
     */
    public double levenshteinSimilarity(String s1, String s2) {
        if (s1 == null || s2 == null || s1.isEmpty() || s2.isEmpty()) {
            return 0.0;
        }
        // NormalizedLevenshtein은 거리를 반환하므로 1에서 빼서 유사도로 변환
        return 1.0 - levenshtein.distance(s1, s2);
    }
}
