package org.mesik.crawling.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class StringSimilarityUtilTest {

    private final StringSimilarityUtil similarityUtil = new StringSimilarityUtil();

    @Test
    @DisplayName("JaroWinkler - 동일한 문자열은 1.0 반환")
    void jaroWinkler_IdenticalStrings_ShouldReturnOne() {
        // given
        String s1 = "맛있는 식당";
        String s2 = "맛있는 식당";

        // when
        double similarity = similarityUtil.jaroWinklerSimilarity(s1, s2);

        // then
        assertThat(similarity).isEqualTo(1.0);
    }

    @Test
    @DisplayName("JaroWinkler - 완전히 다른 문자열은 낮은 값 반환")
    void jaroWinkler_DifferentStrings_ShouldReturnLowValue() {
        // given
        String s1 = "맛있는 식당";
        String s2 = "커피숍";

        // when
        double similarity = similarityUtil.jaroWinklerSimilarity(s1, s2);

        // then
        assertThat(similarity).isLessThan(0.5);
    }

    @Test
    @DisplayName("JaroWinkler - 유사한 문자열은 높은 값 반환")
    void jaroWinkler_SimilarStrings_ShouldReturnHighValue() {
        // given
        String s1 = "맛있는 식당";
        String s2 = "맛있는 식당 본점";

        // when
        double similarity = similarityUtil.jaroWinklerSimilarity(s1, s2);

        // then
        assertThat(similarity).isGreaterThan(0.75);
    }

    @Test
    @DisplayName("JaroWinkler - 접두어가 같으면 높은 점수")
    void jaroWinkler_CommonPrefix_ShouldReturnHigherScore() {
        // given
        String s1 = "서울맛집";
        String s2 = "서울맛집 강남점";

        // when
        double similarity = similarityUtil.jaroWinklerSimilarity(s1, s2);

        // then
        assertThat(similarity).isGreaterThan(0.8);
    }

    @Test
    @DisplayName("Levenshtein - 동일한 문자열은 1.0 반환")
    void levenshtein_IdenticalStrings_ShouldReturnOne() {
        // given
        String s1 = "서울 강남구 테헤란로 123";
        String s2 = "서울 강남구 테헤란로 123";

        // when
        double similarity = similarityUtil.levenshteinSimilarity(s1, s2);

        // then
        assertThat(similarity).isEqualTo(1.0);
    }

    @Test
    @DisplayName("Levenshtein - 완전히 다른 문자열은 낮은 값 반환")
    void levenshtein_DifferentStrings_ShouldReturnLowValue() {
        // given
        String s1 = "서울 강남구 테헤란로 123";
        String s2 = "부산 해운대구 달맞이길 456";

        // when
        double similarity = similarityUtil.levenshteinSimilarity(s1, s2);

        // then
        assertThat(similarity).isLessThan(0.5);
    }

    @Test
    @DisplayName("Levenshtein - 유사한 주소는 높은 값 반환")
    void levenshtein_SimilarAddresses_ShouldReturnHighValue() {
        // given
        String s1 = "서울 강남구 테헤란로 123";
        String s2 = "서울 강남구 테헤란로 123번길";

        // when
        double similarity = similarityUtil.levenshteinSimilarity(s1, s2);

        // then
        assertThat(similarity).isGreaterThan(0.85);
    }

    @Test
    @DisplayName("JaroWinkler - null 입력 시 0.0 반환")
    void jaroWinkler_NullInput_ShouldReturnZero() {
        // when
        double similarity1 = similarityUtil.jaroWinklerSimilarity(null, "test");
        double similarity2 = similarityUtil.jaroWinklerSimilarity("test", null);
        double similarity3 = similarityUtil.jaroWinklerSimilarity(null, null);

        // then
        assertThat(similarity1).isEqualTo(0.0);
        assertThat(similarity2).isEqualTo(0.0);
        assertThat(similarity3).isEqualTo(0.0);
    }

    @Test
    @DisplayName("Levenshtein - null 입력 시 0.0 반환")
    void levenshtein_NullInput_ShouldReturnZero() {
        // when
        double similarity1 = similarityUtil.levenshteinSimilarity(null, "test");
        double similarity2 = similarityUtil.levenshteinSimilarity("test", null);
        double similarity3 = similarityUtil.levenshteinSimilarity(null, null);

        // then
        assertThat(similarity1).isEqualTo(0.0);
        assertThat(similarity2).isEqualTo(0.0);
        assertThat(similarity3).isEqualTo(0.0);
    }

    @Test
    @DisplayName("JaroWinkler - 빈 문자열 입력 시 0.0 반환")
    void jaroWinkler_EmptyInput_ShouldReturnZero() {
        // when
        double similarity1 = similarityUtil.jaroWinklerSimilarity("", "test");
        double similarity2 = similarityUtil.jaroWinklerSimilarity("test", "");

        // then
        assertThat(similarity1).isEqualTo(0.0);
        assertThat(similarity2).isEqualTo(0.0);
    }

    @Test
    @DisplayName("Levenshtein - 빈 문자열 입력 시 0.0 반환")
    void levenshtein_EmptyInput_ShouldReturnZero() {
        // when
        double similarity1 = similarityUtil.levenshteinSimilarity("", "test");
        double similarity2 = similarityUtil.levenshteinSimilarity("test", "");

        // then
        assertThat(similarity1).isEqualTo(0.0);
        assertThat(similarity2).isEqualTo(0.0);
    }
}
