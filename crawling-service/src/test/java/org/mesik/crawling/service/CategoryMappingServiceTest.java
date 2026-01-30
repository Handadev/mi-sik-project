package org.mesik.crawling.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mesik.crawling.domain.enums.MainCategory;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("CategoryMappingService 테스트")
class CategoryMappingServiceTest {

    private CategoryMappingService categoryMappingService;

    @BeforeEach
    void setUp() {
        categoryMappingService = new CategoryMappingService();
    }

    @Nested
    @DisplayName("mapToMainCategory - 단일 foodType 매핑")
    class MapToMainCategoryTest {

        @ParameterizedTest
        @CsvSource({
                "한식, KOREAN",
                "한정식, KOREAN",
                "국밥, KOREAN",
                "백반, KOREAN",
                "찌개, KOREAN",
                "비빔밥, KOREAN",
                "삼계탕, KOREAN",
                "냉면, KOREAN",
                "칼국수, KOREAN",
                "족발, KOREAN",
                "보쌈, KOREAN",
                "막국수, KOREAN"
        })
        @DisplayName("한식 관련 키워드는 KOREAN으로 매핑되어야 한다")
        void shouldMapKoreanKeywords(String foodType, MainCategory expected) {
            assertThat(categoryMappingService.mapToMainCategory(foodType)).isEqualTo(expected);
        }

        @ParameterizedTest
        @CsvSource({
                "일식, JAPANESE",
                "스시, JAPANESE",
                "초밥, JAPANESE",
                "라멘, JAPANESE",
                "우동, JAPANESE",
                "오마카세, JAPANESE",
                "돈카츠, JAPANESE",
                "일본가정식, JAPANESE",
                "카이세키, JAPANESE",
                "이자카야, JAPANESE",
                "야키토리, JAPANESE",
                "덴푸라, JAPANESE",
                "소바, JAPANESE"
        })
        @DisplayName("일식 관련 키워드는 JAPANESE로 매핑되어야 한다")
        void shouldMapJapaneseKeywords(String foodType, MainCategory expected) {
            assertThat(categoryMappingService.mapToMainCategory(foodType)).isEqualTo(expected);
        }

        @ParameterizedTest
        @CsvSource({
                "중식, CHINESE",
                "딤섬, CHINESE",
                "마라, CHINESE",
                "짜장면, CHINESE",
                "짬뽕, CHINESE",
                "훠궈, CHINESE",
                "양꼬치, CHINESE",
                "중화요리, CHINESE",
                "탕수육, CHINESE",
                "만두, CHINESE"
        })
        @DisplayName("중식 관련 키워드는 CHINESE로 매핑되어야 한다")
        void shouldMapChineseKeywords(String foodType, MainCategory expected) {
            assertThat(categoryMappingService.mapToMainCategory(foodType)).isEqualTo(expected);
        }

        @ParameterizedTest
        @CsvSource({
                "양식, WESTERN",
                "파스타, WESTERN",
                "스테이크, WESTERN",
                "피자, WESTERN",
                "햄버거, WESTERN",
                "프렌치, WESTERN",
                "이탈리안, WESTERN",
                "브런치, WESTERN",
                "비스트로, WESTERN",
                "그릴, WESTERN"
        })
        @DisplayName("양식 관련 키워드는 WESTERN으로 매핑되어야 한다")
        void shouldMapWesternKeywords(String foodType, MainCategory expected) {
            assertThat(categoryMappingService.mapToMainCategory(foodType)).isEqualTo(expected);
        }

        @ParameterizedTest
        @CsvSource({
                "태국, ASIAN",
                "베트남, ASIAN",
                "인도, ASIAN",
                "동남아, ASIAN",
                "쌀국수, ASIAN",
                "커리, ASIAN",
                "타이, ASIAN",
                "분짜, ASIAN",
                "반미, ASIAN",
                "팟타이, ASIAN"
        })
        @DisplayName("아시안 관련 키워드는 ASIAN으로 매핑되어야 한다")
        void shouldMapAsianKeywords(String foodType, MainCategory expected) {
            assertThat(categoryMappingService.mapToMainCategory(foodType)).isEqualTo(expected);
        }

        @ParameterizedTest
        @CsvSource({
                "카페, CAFE",
                "디저트, CAFE",
                "베이커리, CAFE",
                "케이크, CAFE",
                "커피, CAFE",
                "빵, CAFE",
                "아이스크림, CAFE"
        })
        @DisplayName("카페 관련 키워드는 CAFE로 매핑되어야 한다")
        void shouldMapCafeKeywords(String foodType, MainCategory expected) {
            assertThat(categoryMappingService.mapToMainCategory(foodType)).isEqualTo(expected);
        }

        @ParameterizedTest
        @CsvSource({
                "삼겹살, MEAT",
                "갈비, MEAT",
                "고기구이, MEAT",
                "BBQ, MEAT",
                "바베큐, MEAT",
                "한우, MEAT",
                "소고기, MEAT",
                "돼지고기, MEAT",
                "곱창, MEAT",
                "닭갈비, MEAT",
                "치킨, MEAT",
                "닭요리, MEAT"
        })
        @DisplayName("고기 관련 키워드는 MEAT로 매핑되어야 한다")
        void shouldMapMeatKeywords(String foodType, MainCategory expected) {
            assertThat(categoryMappingService.mapToMainCategory(foodType)).isEqualTo(expected);
        }

        @ParameterizedTest
        @CsvSource({
                "회, SEAFOOD",
                "해산물, SEAFOOD",
                "조개, SEAFOOD",
                "생선, SEAFOOD",
                "횟집, SEAFOOD",
                "해물, SEAFOOD",
                "굴, SEAFOOD",
                "새우, SEAFOOD",
                "게, SEAFOOD",
                "장어, SEAFOOD",
                "복어, SEAFOOD"
        })
        @DisplayName("해산물 관련 키워드는 SEAFOOD로 매핑되어야 한다")
        void shouldMapSeafoodKeywords(String foodType, MainCategory expected) {
            assertThat(categoryMappingService.mapToMainCategory(foodType)).isEqualTo(expected);
        }

        @ParameterizedTest
        @CsvSource({
                "분식, OTHER",
                "야식, OTHER",
                "퓨전, OTHER",
                "알수없음, OTHER"
        })
        @DisplayName("기타 또는 알 수 없는 키워드는 OTHER로 매핑되어야 한다")
        void shouldMapOtherKeywords(String foodType, MainCategory expected) {
            assertThat(categoryMappingService.mapToMainCategory(foodType)).isEqualTo(expected);
        }

        @Test
        @DisplayName("null 또는 빈 문자열은 OTHER를 반환해야 한다")
        void shouldReturnOtherForNullOrEmpty() {
            assertThat(categoryMappingService.mapToMainCategory(null)).isEqualTo(MainCategory.OTHER);
            assertThat(categoryMappingService.mapToMainCategory("")).isEqualTo(MainCategory.OTHER);
            assertThat(categoryMappingService.mapToMainCategory("   ")).isEqualTo(MainCategory.OTHER);
        }
    }

    @Nested
    @DisplayName("determineMainCategory - 여러 foodTypes에서 대표 카테고리 결정")
    class DetermineMainCategoryTest {

        @Test
        @DisplayName("빈 리스트는 OTHER를 반환해야 한다")
        void shouldReturnOtherForEmptyList() {
            assertThat(categoryMappingService.determineMainCategory(Collections.emptyList()))
                    .isEqualTo(MainCategory.OTHER);
            assertThat(categoryMappingService.determineMainCategory(null))
                    .isEqualTo(MainCategory.OTHER);
        }

        @Test
        @DisplayName("단일 foodType은 해당 카테고리를 반환해야 한다")
        void shouldReturnCategoryForSingleFoodType() {
            assertThat(categoryMappingService.determineMainCategory(List.of("스시")))
                    .isEqualTo(MainCategory.JAPANESE);
        }

        @Test
        @DisplayName("가장 많이 등장하는 카테고리를 반환해야 한다")
        void shouldReturnMostFrequentCategory() {
            List<String> foodTypes = Arrays.asList("스시", "우동", "라멘", "파스타");
            assertThat(categoryMappingService.determineMainCategory(foodTypes))
                    .isEqualTo(MainCategory.JAPANESE);
        }

        @Test
        @DisplayName("동점일 경우 우선순위가 높은 카테고리를 반환해야 한다")
        void shouldReturnHigherPriorityOnTie() {
            // 한식 1개, 일식 1개인 경우 우선순위에 따라 결정
            List<String> foodTypes = Arrays.asList("한식", "스시");
            MainCategory result = categoryMappingService.determineMainCategory(foodTypes);
            // 한식이 일식보다 우선순위가 높음
            assertThat(result).isEqualTo(MainCategory.KOREAN);
        }

        @Test
        @DisplayName("OTHER만 있는 경우 OTHER를 반환해야 한다")
        void shouldReturnOtherWhenAllOther() {
            List<String> foodTypes = Arrays.asList("분식", "야식", "알수없음");
            assertThat(categoryMappingService.determineMainCategory(foodTypes))
                    .isEqualTo(MainCategory.OTHER);
        }

        @Test
        @DisplayName("OTHER와 다른 카테고리가 섞인 경우 OTHER가 아닌 카테고리를 반환해야 한다")
        void shouldPreferNonOtherCategory() {
            List<String> foodTypes = Arrays.asList("분식", "한식", "야식");
            assertThat(categoryMappingService.determineMainCategory(foodTypes))
                    .isEqualTo(MainCategory.KOREAN);
        }
    }
}
