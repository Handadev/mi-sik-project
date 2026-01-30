package org.mesik.crawling.domain.enums;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("MainCategory Enum 테스트")
class MainCategoryTest {

    @Test
    @DisplayName("9개의 대분류 카테고리가 정의되어 있어야 한다")
    void shouldHaveNineCategories() {
        assertThat(MainCategory.values()).hasSize(9);
    }

    @ParameterizedTest
    @CsvSource({
            "KOREAN, 한식",
            "JAPANESE, 일식",
            "CHINESE, 중식",
            "WESTERN, 양식",
            "ASIAN, 아시안",
            "CAFE, 카페",
            "MEAT, 고기",
            "SEAFOOD, 해산물",
            "OTHER, 기타"
    })
    @DisplayName("각 카테고리는 올바른 한글 라벨을 가져야 한다")
    void shouldHaveCorrectLabel(MainCategory category, String expectedLabel) {
        assertThat(category.getLabel()).isEqualTo(expectedLabel);
    }

    @ParameterizedTest
    @CsvSource({
            "KOREAN, korean",
            "JAPANESE, japanese",
            "CHINESE, chinese",
            "WESTERN, western",
            "ASIAN, asian",
            "CAFE, cafe",
            "MEAT, meat",
            "SEAFOOD, seafood",
            "OTHER, other"
    })
    @DisplayName("각 카테고리는 올바른 코드를 가져야 한다")
    void shouldHaveCorrectCode(MainCategory category, String expectedCode) {
        assertThat(category.getCode()).isEqualTo(expectedCode);
    }

    @ParameterizedTest
    @CsvSource({
            "korean, KOREAN",
            "KOREAN, KOREAN",
            "japanese, JAPANESE",
            "JAPANESE, JAPANESE",
            "other, OTHER"
    })
    @DisplayName("코드로 카테고리를 찾을 수 있어야 한다")
    void shouldFindByCode(String code, MainCategory expectedCategory) {
        assertThat(MainCategory.fromCode(code)).isEqualTo(expectedCategory);
    }

    @Test
    @DisplayName("잘못된 코드는 OTHER를 반환해야 한다")
    void shouldReturnOtherForInvalidCode() {
        assertThat(MainCategory.fromCode("invalid")).isEqualTo(MainCategory.OTHER);
        assertThat(MainCategory.fromCode(null)).isEqualTo(MainCategory.OTHER);
        assertThat(MainCategory.fromCode("")).isEqualTo(MainCategory.OTHER);
    }
}
