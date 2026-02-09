package org.mesik.crawling.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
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

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("DuplicateDetector CP ID 검사 테스트")
class DuplicateDetectorCpIdTest {

    @Mock
    private RestaurantGeoRepository geoRepository;

    @Mock
    private RestaurantDetailRepository detailRepository;

    @Mock
    private CpIdIndexRepository cpIdIndexRepository;

    private StringSimilarityUtil similarityUtil;
    private DuplicateDetectionProperties properties;
    private DuplicateDetector duplicateDetector;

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

    @Nested
    @DisplayName("CP ID 기반 중복 감지 (Step 0)")
    class CpIdBasedDuplicateDetection {

        @Test
        @DisplayName("blueRibbonId가 일치하면 즉시 중복으로 감지한다")
        void shouldDetectDuplicateImmediately_whenBlueRibbonIdMatches() {
            // given
            Restaurant newRestaurant = Restaurant.builder()
                    .id("new-id")
                    .name("새로운 식당")
                    .normalizedAddress("서울 강남구 테헤란로 123")
                    .coordinates(new GeoJsonPoint(LONGITUDE, LATITUDE))
                    .cpId(Restaurant.CpId.builder().blueRibbonId(12345L).build())
                    .build();

            when(cpIdIndexRepository.findByCpIds(12345L, null, null))
                    .thenReturn(Optional.of("existing-id"));

            // when
            Optional<DuplicateDetector.DuplicateResult> result = duplicateDetector.findDuplicate(newRestaurant);

            // then
            assertThat(result).isPresent();
            assertThat(result.get().existingRestaurantId()).isEqualTo("existing-id");
            assertThat(result.get().nameSimilarity()).isEqualTo(1.0);
            assertThat(result.get().addressSimilarity()).isEqualTo(1.0);

            // Geo 검색은 호출되지 않아야 함
            verify(geoRepository, never()).findNearby(anyDouble(), anyDouble(), anyDouble());
        }

        @Test
        @DisplayName("sikSinId가 일치하면 즉시 중복으로 감지한다")
        void shouldDetectDuplicateImmediately_whenSikSinIdMatches() {
            // given
            Restaurant newRestaurant = Restaurant.builder()
                    .id("new-id")
                    .name("새로운 식당")
                    .normalizedAddress("서울 강남구 테헤란로 123")
                    .coordinates(new GeoJsonPoint(LONGITUDE, LATITUDE))
                    .cpId(Restaurant.CpId.builder().sikSinId(67890L).build())
                    .build();

            when(cpIdIndexRepository.findByCpIds(null, 67890L, null))
                    .thenReturn(Optional.of("existing-id"));

            // when
            Optional<DuplicateDetector.DuplicateResult> result = duplicateDetector.findDuplicate(newRestaurant);

            // then
            assertThat(result).isPresent();
            assertThat(result.get().existingRestaurantId()).isEqualTo("existing-id");
        }

        @Test
        @DisplayName("michelinId가 일치하면 즉시 중복으로 감지한다")
        void shouldDetectDuplicateImmediately_whenMichelinIdMatches() {
            // given
            Restaurant newRestaurant = Restaurant.builder()
                    .id("new-id")
                    .name("미슐랭 식당")
                    .normalizedAddress("")  // 미슐랭은 주소가 없을 수 있음
                    .coordinates(new GeoJsonPoint(LONGITUDE, LATITUDE))
                    .cpId(Restaurant.CpId.builder().michelinId(11111L).build())
                    .build();

            when(cpIdIndexRepository.findByCpIds(null, null, 11111L))
                    .thenReturn(Optional.of("existing-id"));

            // when
            Optional<DuplicateDetector.DuplicateResult> result = duplicateDetector.findDuplicate(newRestaurant);

            // then
            assertThat(result).isPresent();
            assertThat(result.get().existingRestaurantId()).isEqualTo("existing-id");
        }

        @Test
        @DisplayName("좌표가 없는 미슐랭 데이터도 CP ID로 중복 감지 가능하다")
        void shouldDetectDuplicate_evenWithoutCoordinates_whenCpIdMatches() {
            // given
            Restaurant newRestaurant = Restaurant.builder()
                    .id("new-id")
                    .name("미슐랭 식당")
                    .normalizedAddress("")
                    .coordinates(null)  // 좌표 없음
                    .cpId(Restaurant.CpId.builder().michelinId(11111L).build())
                    .build();

            when(cpIdIndexRepository.findByCpIds(null, null, 11111L))
                    .thenReturn(Optional.of("existing-id"));

            // when
            Optional<DuplicateDetector.DuplicateResult> result = duplicateDetector.findDuplicate(newRestaurant);

            // then
            assertThat(result).isPresent();
            assertThat(result.get().existingRestaurantId()).isEqualTo("existing-id");
        }
    }

    @Nested
    @DisplayName("CP ID 불일치 시 기존 Geo 로직으로 Fallback")
    class FallbackToGeoLogic {

        @Test
        @DisplayName("CP ID가 일치하지 않으면 기존 Geo 로직으로 중복 감지한다")
        void shouldFallbackToGeoLogic_whenCpIdDoesNotMatch() {
            // given
            Restaurant newRestaurant = Restaurant.builder()
                    .id("new-id")
                    .name("맛있는 식당")
                    .normalizedAddress("서울 강남구 테헤란로 123")
                    .coordinates(new GeoJsonPoint(LONGITUDE, LATITUDE))
                    .cpId(Restaurant.CpId.builder().blueRibbonId(12345L).build())
                    .build();

            // CP ID 인덱스에 없음
            when(cpIdIndexRepository.findByCpIds(12345L, null, null))
                    .thenReturn(Optional.empty());

            // Geo 검색으로 후보 발견
            when(geoRepository.findNearby(eq(LONGITUDE), eq(LATITUDE), eq(100.0)))
                    .thenReturn(List.of("existing-id"));

            RestaurantDetailInfo existingDetail = new RestaurantDetailInfo(
                    "existing-id",
                    "맛있는 식당 본점",
                    "서울 강남구 테헤란로 123",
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
            when(detailRepository.findByIds(List.of("existing-id")))
                    .thenReturn(List.of(existingDetail));

            // when
            Optional<DuplicateDetector.DuplicateResult> result = duplicateDetector.findDuplicate(newRestaurant);

            // then
            assertThat(result).isPresent();
            assertThat(result.get().existingRestaurantId()).isEqualTo("existing-id");

            // Geo 검색이 호출되어야 함
            verify(geoRepository).findNearby(anyDouble(), anyDouble(), anyDouble());
        }

        @Test
        @DisplayName("cpId가 null이면 기존 Geo 로직으로 중복 감지한다")
        void shouldUseGeoLogic_whenCpIdIsNull() {
            // given
            Restaurant newRestaurant = Restaurant.builder()
                    .id("new-id")
                    .name("맛있는 식당")
                    .normalizedAddress("서울 강남구 테헤란로 123")
                    .coordinates(new GeoJsonPoint(LONGITUDE, LATITUDE))
                    .cpId(null)
                    .build();

            // Geo 검색으로 후보 발견
            when(geoRepository.findNearby(eq(LONGITUDE), eq(LATITUDE), eq(100.0)))
                    .thenReturn(List.of("existing-id"));

            RestaurantDetailInfo existingDetail = new RestaurantDetailInfo(
                    "existing-id",
                    "맛있는 식당",
                    "서울 강남구 테헤란로 123",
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
            when(detailRepository.findByIds(List.of("existing-id")))
                    .thenReturn(List.of(existingDetail));

            // when
            Optional<DuplicateDetector.DuplicateResult> result = duplicateDetector.findDuplicate(newRestaurant);

            // then
            assertThat(result).isPresent();

            // CP ID 검색은 호출되지 않아야 함
            verify(cpIdIndexRepository, never()).findByCpIds(any(), any(), any());
            // Geo 검색이 호출되어야 함
            verify(geoRepository).findNearby(anyDouble(), anyDouble(), anyDouble());
        }

        @Test
        @DisplayName("CP ID 불일치 + Geo 불일치 시 빈 결과 반환")
        void shouldReturnEmpty_whenBothCpIdAndGeoDoNotMatch() {
            // given
            Restaurant newRestaurant = Restaurant.builder()
                    .id("new-id")
                    .name("완전 새로운 식당")
                    .normalizedAddress("서울 강남구 테헤란로 123")
                    .coordinates(new GeoJsonPoint(LONGITUDE, LATITUDE))
                    .cpId(Restaurant.CpId.builder().blueRibbonId(12345L).build())
                    .build();

            // CP ID 인덱스에 없음
            when(cpIdIndexRepository.findByCpIds(12345L, null, null))
                    .thenReturn(Optional.empty());

            // Geo 검색 결과 없음
            when(geoRepository.findNearby(eq(LONGITUDE), eq(LATITUDE), eq(100.0)))
                    .thenReturn(List.of());

            // when
            Optional<DuplicateDetector.DuplicateResult> result = duplicateDetector.findDuplicate(newRestaurant);

            // then
            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("좌표 없는 경우 처리")
    class NoCoordinatesHandling {

        @Test
        @DisplayName("좌표가 없고 CP ID도 일치하지 않으면 빈 결과 반환")
        void shouldReturnEmpty_whenNoCoordinatesAndNoCpIdMatch() {
            // given
            Restaurant newRestaurant = Restaurant.builder()
                    .id("new-id")
                    .name("미슐랭 식당")
                    .normalizedAddress("")
                    .coordinates(null)
                    .cpId(Restaurant.CpId.builder().michelinId(99999L).build())
                    .build();

            when(cpIdIndexRepository.findByCpIds(null, null, 99999L))
                    .thenReturn(Optional.empty());

            // when
            Optional<DuplicateDetector.DuplicateResult> result = duplicateDetector.findDuplicate(newRestaurant);

            // then
            assertThat(result).isEmpty();

            // Geo 검색은 좌표가 없으므로 호출되지 않아야 함
            verify(geoRepository, never()).findNearby(anyDouble(), anyDouble(), anyDouble());
        }

        @Test
        @DisplayName("좌표가 없고 cpId도 없으면 빈 결과 반환")
        void shouldReturnEmpty_whenNoCoordinatesAndNoCpId() {
            // given
            Restaurant newRestaurant = Restaurant.builder()
                    .id("new-id")
                    .name("식당")
                    .normalizedAddress("")
                    .coordinates(null)
                    .cpId(null)
                    .build();

            // when
            Optional<DuplicateDetector.DuplicateResult> result = duplicateDetector.findDuplicate(newRestaurant);

            // then
            assertThat(result).isEmpty();
        }
    }
}
