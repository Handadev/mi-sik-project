package org.mesik.crawling.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.crawling.config.DuplicateDetectionProperties;
import org.mesik.crawling.config.DuplicateDetectionProperties.MichelinProperties;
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
import static org.mockito.Mockito.when;

/**
 * 미슐랭 데이터 중복 감지 테스트
 *
 * 미슐랭 데이터는 주소를 제공하지 않아 normalizedAddress가 빈 문자열임.
 * 따라서 주소 검사를 스킵하고, 이름 유사도 임계값을 높여(0.85) 중복 감지.
 */
@ExtendWith(MockitoExtension.class)
class DuplicateDetectorMichelinTest {

    @Mock
    private RestaurantGeoRepository geoRepository;

    @Mock
    private RestaurantDetailRepository detailRepository;

    @Mock
    private CpIdIndexRepository cpIdIndexRepository;

    private StringSimilarityUtil similarityUtil;
    private DuplicateDetector duplicateDetector;

    private static final double LONGITUDE = 127.0276;
    private static final double LATITUDE = 37.4979;

    @BeforeEach
    void setUp() {
        similarityUtil = new StringSimilarityUtil();
    }

    @Nested
    @DisplayName("미슐랭 데이터 식별")
    class MichelinDataIdentification {

        @Test
        @DisplayName("michelinId가 있으면 미슐랭 데이터로 식별")
        void shouldIdentifyAsMichelinData_whenMichelinIdExists() {
            // given
            DuplicateDetectionProperties properties = new DuplicateDetectionProperties(
                    100, 0.75, 0.90, new MichelinProperties(0.85, true)
            );
            duplicateDetector = new DuplicateDetector(
                    geoRepository, detailRepository, cpIdIndexRepository, similarityUtil, properties
            );

            Restaurant michelinRestaurant = createMichelinRestaurant(
                    "michelin-id", "버드나무 집", ""
            );
            RestaurantDetailInfo existingDetail = createDetailInfo(
                    "existing-id", "버드나무 집", "서울 강남구 테헤란로 123"
            );

            when(geoRepository.findNearby(eq(LONGITUDE), eq(LATITUDE), eq(100.0)))
                    .thenReturn(List.of("existing-id"));
            when(detailRepository.findByIds(List.of("existing-id")))
                    .thenReturn(List.of(existingDetail));

            // when
            Optional<DuplicateDetector.DuplicateResult> result =
                    duplicateDetector.findDuplicate(michelinRestaurant);

            // then - 미슐랭 데이터는 주소 검사를 스킵하므로 중복 감지됨
            assertThat(result).isPresent();
            assertThat(result.get().existingRestaurantId()).isEqualTo("existing-id");
        }

        @Test
        @DisplayName("michelinId가 없으면 일반 데이터로 처리 (주소 검사 수행)")
        void shouldNotIdentifyAsMichelinData_whenMichelinIdIsNull() {
            // given
            DuplicateDetectionProperties properties = new DuplicateDetectionProperties(
                    100, 0.75, 0.90, new MichelinProperties(0.85, true)
            );
            duplicateDetector = new DuplicateDetector(
                    geoRepository, detailRepository, cpIdIndexRepository, similarityUtil, properties
            );

            // 블루리본 데이터 (michelinId 없음, 주소도 없음)
            Restaurant blueRibbonRestaurant = createBlueRibbonRestaurant(
                    "blue-id", "맛있는 식당", ""
            );
            RestaurantDetailInfo existingDetail = createDetailInfo(
                    "existing-id", "맛있는 식당", "서울 강남구 테헤란로 123"
            );

            when(geoRepository.findNearby(eq(LONGITUDE), eq(LATITUDE), eq(100.0)))
                    .thenReturn(List.of("existing-id"));
            when(detailRepository.findByIds(List.of("existing-id")))
                    .thenReturn(List.of(existingDetail));

            // when
            Optional<DuplicateDetector.DuplicateResult> result =
                    duplicateDetector.findDuplicate(blueRibbonRestaurant);

            // then - 일반 데이터는 주소 검사를 수행하므로 중복 감지 실패
            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("미슐랭 주소 검사 스킵")
    class MichelinAddressCheckSkip {

        @Test
        @DisplayName("미슐랭 데이터는 주소가 빈 문자열이어도 중복 감지 가능")
        void shouldSkipAddressCheck_whenMichelinDataHasEmptyAddress() {
            // given
            DuplicateDetectionProperties properties = new DuplicateDetectionProperties(
                    100, 0.75, 0.90, new MichelinProperties(0.85, true)
            );
            duplicateDetector = new DuplicateDetector(
                    geoRepository, detailRepository, cpIdIndexRepository, similarityUtil, properties
            );

            Restaurant michelinRestaurant = createMichelinRestaurant(
                    "michelin-id", "정식당", ""  // 미슐랭: 주소 없음
            );
            RestaurantDetailInfo existingDetail = createDetailInfo(
                    "existing-id", "정식당", "서울 강남구 선릉로 123"
            );

            when(geoRepository.findNearby(eq(LONGITUDE), eq(LATITUDE), eq(100.0)))
                    .thenReturn(List.of("existing-id"));
            when(detailRepository.findByIds(List.of("existing-id")))
                    .thenReturn(List.of(existingDetail));

            // when
            Optional<DuplicateDetector.DuplicateResult> result =
                    duplicateDetector.findDuplicate(michelinRestaurant);

            // then
            assertThat(result).isPresent();
            assertThat(result.get().existingRestaurantId()).isEqualTo("existing-id");
        }

        @Test
        @DisplayName("skipAddressCheck가 false면 미슐랭도 주소 검사 수행")
        void shouldPerformAddressCheck_whenSkipAddressCheckIsFalse() {
            // given
            DuplicateDetectionProperties properties = new DuplicateDetectionProperties(
                    100, 0.75, 0.90, new MichelinProperties(0.85, false)
            );
            duplicateDetector = new DuplicateDetector(
                    geoRepository, detailRepository, cpIdIndexRepository, similarityUtil, properties
            );

            Restaurant michelinRestaurant = createMichelinRestaurant(
                    "michelin-id", "정식당", ""  // 주소 없음
            );
            RestaurantDetailInfo existingDetail = createDetailInfo(
                    "existing-id", "정식당", "서울 강남구 선릉로 123"
            );

            when(geoRepository.findNearby(eq(LONGITUDE), eq(LATITUDE), eq(100.0)))
                    .thenReturn(List.of("existing-id"));
            when(detailRepository.findByIds(List.of("existing-id")))
                    .thenReturn(List.of(existingDetail));

            // when
            Optional<DuplicateDetector.DuplicateResult> result =
                    duplicateDetector.findDuplicate(michelinRestaurant);

            // then - skipAddressCheck=false면 주소 검사 실패로 중복 감지 안 됨
            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("미슐랭 이름 임계값")
    class MichelinNameThreshold {

        @Test
        @DisplayName("미슐랭은 더 높은 이름 임계값(0.85) 적용")
        void shouldApplyHigherNameThreshold_forMichelinData() {
            // given
            DuplicateDetectionProperties properties = new DuplicateDetectionProperties(
                    100, 0.75, 0.90, new MichelinProperties(0.85, true)
            );
            duplicateDetector = new DuplicateDetector(
                    geoRepository, detailRepository, cpIdIndexRepository, similarityUtil, properties
            );

            // 이름 유사도: "정식당" vs "정식당 본점 강남" = ~0.77 (0.75 이상, 0.85 미만)
            Restaurant michelinRestaurant = createMichelinRestaurant(
                    "michelin-id", "정식당", ""
            );
            RestaurantDetailInfo existingDetail = createDetailInfo(
                    "existing-id", "정식당 본점 강남", "서울 강남구 테헤란로 123"
            );

            when(geoRepository.findNearby(eq(LONGITUDE), eq(LATITUDE), eq(100.0)))
                    .thenReturn(List.of("existing-id"));
            when(detailRepository.findByIds(List.of("existing-id")))
                    .thenReturn(List.of(existingDetail));

            // when
            Optional<DuplicateDetector.DuplicateResult> result =
                    duplicateDetector.findDuplicate(michelinRestaurant);

            // then - 미슐랭 임계값 0.85 미만이므로 중복 감지 실패
            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("미슐랭 이름 정확 매칭 시 중복 감지 성공")
        void shouldDetectDuplicate_whenMichelinNameExactMatch() {
            // given
            DuplicateDetectionProperties properties = new DuplicateDetectionProperties(
                    100, 0.75, 0.90, new MichelinProperties(0.85, true)
            );
            duplicateDetector = new DuplicateDetector(
                    geoRepository, detailRepository, cpIdIndexRepository, similarityUtil, properties
            );

            // 이름 정확 일치
            Restaurant michelinRestaurant = createMichelinRestaurant(
                    "michelin-id", "버드나무 집", ""
            );
            RestaurantDetailInfo existingDetail = createDetailInfo(
                    "existing-id", "버드나무 집", "서울 강남구 테헤란로 123"
            );

            when(geoRepository.findNearby(eq(LONGITUDE), eq(LATITUDE), eq(100.0)))
                    .thenReturn(List.of("existing-id"));
            when(detailRepository.findByIds(List.of("existing-id")))
                    .thenReturn(List.of(existingDetail));

            // when
            Optional<DuplicateDetector.DuplicateResult> result =
                    duplicateDetector.findDuplicate(michelinRestaurant);

            // then
            assertThat(result).isPresent();
            assertThat(result.get().nameSimilarity()).isEqualTo(1.0);
        }
    }

    @Nested
    @DisplayName("일반 데이터 기존 로직 유지")
    class NormalDataLegacyBehavior {

        @Test
        @DisplayName("블루리본 데이터는 주소 검사 수행")
        void blueRibbonData_shouldPerformAddressCheck() {
            // given
            DuplicateDetectionProperties properties = new DuplicateDetectionProperties(
                    100, 0.75, 0.90, new MichelinProperties(0.85, true)
            );
            duplicateDetector = new DuplicateDetector(
                    geoRepository, detailRepository, cpIdIndexRepository, similarityUtil, properties
            );

            Restaurant blueRibbonRestaurant = createBlueRibbonRestaurant(
                    "blue-id", "맛있는 식당", "서울 강남구 테헤란로 123"
            );
            RestaurantDetailInfo existingDetail = createDetailInfo(
                    "existing-id", "맛있는 식당", "서울 마포구 와우산로 456"
            );

            when(geoRepository.findNearby(eq(LONGITUDE), eq(LATITUDE), eq(100.0)))
                    .thenReturn(List.of("existing-id"));
            when(detailRepository.findByIds(List.of("existing-id")))
                    .thenReturn(List.of(existingDetail));

            // when
            Optional<DuplicateDetector.DuplicateResult> result =
                    duplicateDetector.findDuplicate(blueRibbonRestaurant);

            // then - 주소가 다르면 중복 감지 실패
            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("블루리본 데이터는 낮은 이름 임계값(0.75) 적용")
        void blueRibbonData_shouldApplyLowerNameThreshold() {
            // given
            DuplicateDetectionProperties properties = new DuplicateDetectionProperties(
                    100, 0.75, 0.90, new MichelinProperties(0.85, true)
            );
            duplicateDetector = new DuplicateDetector(
                    geoRepository, detailRepository, cpIdIndexRepository, similarityUtil, properties
            );

            // 이름 유사도 ~0.80
            Restaurant blueRibbonRestaurant = createBlueRibbonRestaurant(
                    "blue-id", "버드나무 집", "서울 강남구 테헤란로 123"
            );
            RestaurantDetailInfo existingDetail = createDetailInfo(
                    "existing-id", "버드나무집 본점", "서울 강남구 테헤란로 123"
            );

            when(geoRepository.findNearby(eq(LONGITUDE), eq(LATITUDE), eq(100.0)))
                    .thenReturn(List.of("existing-id"));
            when(detailRepository.findByIds(List.of("existing-id")))
                    .thenReturn(List.of(existingDetail));

            // when
            Optional<DuplicateDetector.DuplicateResult> result =
                    duplicateDetector.findDuplicate(blueRibbonRestaurant);

            // then - 일반 데이터 임계값 0.75 이상이므로 중복 감지 성공
            assertThat(result).isPresent();
        }

        @Test
        @DisplayName("식신 데이터도 기존 로직 유지")
        void sikSinData_shouldUseLegacyLogic() {
            // given
            DuplicateDetectionProperties properties = new DuplicateDetectionProperties(
                    100, 0.75, 0.90, new MichelinProperties(0.85, true)
            );
            duplicateDetector = new DuplicateDetector(
                    geoRepository, detailRepository, cpIdIndexRepository, similarityUtil, properties
            );

            Restaurant sikSinRestaurant = createSikSinRestaurant(
                    "siksin-id", "맛있는 식당", "서울 강남구 테헤란로 123"
            );
            RestaurantDetailInfo existingDetail = createDetailInfo(
                    "existing-id", "맛있는 식당", "서울 강남구 테헤란로 123"
            );

            when(geoRepository.findNearby(eq(LONGITUDE), eq(LATITUDE), eq(100.0)))
                    .thenReturn(List.of("existing-id"));
            when(detailRepository.findByIds(List.of("existing-id")))
                    .thenReturn(List.of(existingDetail));

            // when
            Optional<DuplicateDetector.DuplicateResult> result =
                    duplicateDetector.findDuplicate(sikSinRestaurant);

            // then
            assertThat(result).isPresent();
            assertThat(result.get().existingRestaurantId()).isEqualTo("existing-id");
        }
    }

    @Nested
    @DisplayName("MichelinProperties 기본값")
    class MichelinPropertiesDefaults {

        @Test
        @DisplayName("michelin 설정이 null이면 기본값 사용")
        void shouldUseDefaultValues_whenMichelinPropertiesIsNull() {
            // given
            DuplicateDetectionProperties properties = new DuplicateDetectionProperties(
                    100, 0.75, 0.90, null
            );
            duplicateDetector = new DuplicateDetector(
                    geoRepository, detailRepository, cpIdIndexRepository, similarityUtil, properties
            );

            Restaurant michelinRestaurant = createMichelinRestaurant(
                    "michelin-id", "정식당", ""
            );
            RestaurantDetailInfo existingDetail = createDetailInfo(
                    "existing-id", "정식당", "서울 강남구 선릉로 123"
            );

            when(geoRepository.findNearby(eq(LONGITUDE), eq(LATITUDE), eq(100.0)))
                    .thenReturn(List.of("existing-id"));
            when(detailRepository.findByIds(List.of("existing-id")))
                    .thenReturn(List.of(existingDetail));

            // when
            Optional<DuplicateDetector.DuplicateResult> result =
                    duplicateDetector.findDuplicate(michelinRestaurant);

            // then - 기본값(skipAddressCheck=true)으로 중복 감지 성공
            assertThat(result).isPresent();
        }
    }

    // Helper methods

    private Restaurant createMichelinRestaurant(String id, String name, String normalizedAddress) {
        return Restaurant.builder()
                .id(id)
                .name(name)
                .normalizedAddress(normalizedAddress)
                .coordinates(new GeoJsonPoint(LONGITUDE, LATITUDE))
                .cpId(Restaurant.CpId.builder().michelinId(12345L).build())
                .build();
    }

    private Restaurant createBlueRibbonRestaurant(String id, String name, String normalizedAddress) {
        return Restaurant.builder()
                .id(id)
                .name(name)
                .normalizedAddress(normalizedAddress)
                .coordinates(new GeoJsonPoint(LONGITUDE, LATITUDE))
                .cpId(Restaurant.CpId.builder().blueRibbonId(12345L).build())
                .build();
    }

    private Restaurant createSikSinRestaurant(String id, String name, String normalizedAddress) {
        return Restaurant.builder()
                .id(id)
                .name(name)
                .normalizedAddress(normalizedAddress)
                .coordinates(new GeoJsonPoint(LONGITUDE, LATITUDE))
                .cpId(Restaurant.CpId.builder().sikSinId(12345L).build())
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
