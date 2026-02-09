package org.mesik.crawling.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.crawling.config.DuplicateDetectionProperties;
import org.mesik.crawling.domain.dto.RestaurantDetailInfo;
import org.mesik.crawling.domain.entity.Restaurant;
import org.mesik.crawling.repository.CpIdIndexRepository;
import org.mesik.crawling.repository.RestaurantDetailRepository;
import org.mesik.crawling.repository.RestaurantGeoRepository;
import org.mesik.crawling.util.StringSimilarityUtil;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DuplicateDetectorTest {

    @Mock
    private RestaurantGeoRepository geoRepository;

    @Mock
    private RestaurantDetailRepository detailRepository;

    @Mock
    private CpIdIndexRepository cpIdIndexRepository;

    private StringSimilarityUtil similarityUtil;
    private DuplicateDetectionProperties properties;
    private DuplicateDetector duplicateDetector;

    // 테스트 좌표
    private static final double LONGITUDE = 127.0276;
    private static final double LATITUDE = 37.4979;

    @BeforeEach
    void setUp() {
        similarityUtil = new StringSimilarityUtil();
        properties = new DuplicateDetectionProperties(100, 0.75, 0.90, null);

        duplicateDetector = new DuplicateDetector(
                geoRepository,
                detailRepository,
                cpIdIndexRepository,
                similarityUtil,
                properties
        );
    }

    @Test
    @DisplayName("신규 레스토랑 - 반경 내 레스토랑 없음")
    void findDuplicate_NoNearbyRestaurants_ShouldReturnEmpty() {
        // given
        Restaurant newRestaurant = createRestaurant("new-id", "맛있는 식당", "서울 강남구 테헤란로 123");

        when(geoRepository.findNearby(eq(LONGITUDE), eq(LATITUDE), eq(100.0)))
                .thenReturn(Collections.emptyList());

        // when
        Optional<DuplicateDetector.DuplicateResult> result = duplicateDetector.findDuplicate(newRestaurant);

        // then
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("신규 레스토랑 - 이름 유사도 미달")
    void findDuplicate_NameSimilarityBelowThreshold_ShouldReturnEmpty() {
        // given
        Restaurant newRestaurant = createRestaurant("new-id", "맛있는 식당", "서울 강남구 테헤란로 123");
        RestaurantDetailInfo existingDetail = createDetailInfo("existing-id", "완전히 다른 가게", "서울 강남구 테헤란로 123");

        when(geoRepository.findNearby(eq(LONGITUDE), eq(LATITUDE), eq(100.0)))
                .thenReturn(List.of("existing-id"));
        when(detailRepository.findByIds(List.of("existing-id")))
                .thenReturn(List.of(existingDetail));

        // when
        Optional<DuplicateDetector.DuplicateResult> result = duplicateDetector.findDuplicate(newRestaurant);

        // then
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("신규 레스토랑 - 주소 유사도 미달")
    void findDuplicate_AddressSimilarityBelowThreshold_ShouldReturnEmpty() {
        // given
        Restaurant newRestaurant = createRestaurant("new-id", "맛있는 식당", "서울 강남구 테헤란로 123");
        RestaurantDetailInfo existingDetail = createDetailInfo("existing-id", "맛있는 식당 본점", "서울 마포구 와우산로 456");

        when(geoRepository.findNearby(eq(LONGITUDE), eq(LATITUDE), eq(100.0)))
                .thenReturn(List.of("existing-id"));
        when(detailRepository.findByIds(List.of("existing-id")))
                .thenReturn(List.of(existingDetail));

        // when
        Optional<DuplicateDetector.DuplicateResult> result = duplicateDetector.findDuplicate(newRestaurant);

        // then
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("중복 감지 - 이름+주소 모두 유사")
    void findDuplicate_BothNameAndAddressSimilar_ShouldReturnDuplicateResult() {
        // given
        Restaurant newRestaurant = createRestaurant("new-id", "맛있는 식당", "서울 강남구 테헤란로 123");
        RestaurantDetailInfo existingDetail = createDetailInfo("existing-id", "맛있는 식당 본점", "서울 강남구 테헤란로 123");

        when(geoRepository.findNearby(eq(LONGITUDE), eq(LATITUDE), eq(100.0)))
                .thenReturn(List.of("existing-id"));
        when(detailRepository.findByIds(List.of("existing-id")))
                .thenReturn(List.of(existingDetail));

        // when
        Optional<DuplicateDetector.DuplicateResult> result = duplicateDetector.findDuplicate(newRestaurant);

        // then
        assertThat(result).isPresent();
        assertThat(result.get().existingRestaurantId()).isEqualTo("existing-id");
        assertThat(result.get().nameSimilarity()).isGreaterThanOrEqualTo(0.75);
        assertThat(result.get().addressSimilarity()).isGreaterThanOrEqualTo(0.90);
    }

    @Test
    @DisplayName("여러 후보 중 가장 유사한 레스토랑 선택")
    void findDuplicate_MultipleCandidates_ShouldReturnMostSimilar() {
        // given
        Restaurant newRestaurant = createRestaurant("new-id", "맛있는 식당", "서울 강남구 테헤란로 123");

        RestaurantDetailInfo candidate1 = createDetailInfo("candidate-1", "맛있는 식당 강남점", "서울 강남구 테헤란로 123");
        RestaurantDetailInfo candidate2 = createDetailInfo("candidate-2", "맛있는 식당", "서울 강남구 테헤란로 123");

        when(geoRepository.findNearby(eq(LONGITUDE), eq(LATITUDE), eq(100.0)))
                .thenReturn(List.of("candidate-1", "candidate-2"));
        when(detailRepository.findByIds(List.of("candidate-1", "candidate-2")))
                .thenReturn(List.of(candidate1, candidate2));

        // when
        Optional<DuplicateDetector.DuplicateResult> result = duplicateDetector.findDuplicate(newRestaurant);

        // then
        assertThat(result).isPresent();
        // 이름이 완전히 동일한 candidate-2가 선택되어야 함
        assertThat(result.get().existingRestaurantId()).isEqualTo("candidate-2");
    }

    @Test
    @DisplayName("좌표가 없는 레스토랑은 빈 결과 반환")
    void findDuplicate_NoCoordinates_ShouldReturnEmpty() {
        // given
        Restaurant newRestaurant = Restaurant.builder()
                .id("new-id")
                .name("맛있는 식당")
                .address("서울 강남구 테헤란로 123")
                .coordinates(null)
                .build();

        // when
        Optional<DuplicateDetector.DuplicateResult> result = duplicateDetector.findDuplicate(newRestaurant);

        // then
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("마커 정보를 찾을 수 없는 경우 건너뜀")
    void findDuplicate_MarkerInfoNotFound_ShouldSkip() {
        // given
        Restaurant newRestaurant = createRestaurant("new-id", "맛있는 식당", "서울 강남구 테헤란로 123");

        when(geoRepository.findNearby(eq(LONGITUDE), eq(LATITUDE), eq(100.0)))
                .thenReturn(List.of("non-existent-id"));
        when(detailRepository.findByIds(List.of("non-existent-id")))
                .thenReturn(Collections.emptyList());

        // when
        Optional<DuplicateDetector.DuplicateResult> result = duplicateDetector.findDuplicate(newRestaurant);

        // then
        assertThat(result).isEmpty();
    }

    private Restaurant createRestaurant(String id, String name, String normalizedAddress) {
        return Restaurant.builder()
                .id(id)
                .name(name)
                .normalizedAddress(normalizedAddress)
                .coordinates(new GeoJsonPoint(LONGITUDE, LATITUDE))
                .build();
    }

    private RestaurantDetailInfo createDetailInfo(String id, String name, String normalizedAddress) {
        return new RestaurantDetailInfo(
                id,
                name,
                normalizedAddress,
                LATITUDE,
                LONGITUDE,
                List.of(),
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null
        );
    }
}
