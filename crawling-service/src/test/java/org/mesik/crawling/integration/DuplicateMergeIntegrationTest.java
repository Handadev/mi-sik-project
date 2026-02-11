package org.mesik.crawling.integration;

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
import org.mesik.crawling.service.DuplicateDetector;
import org.mesik.crawling.service.MergeDataService;
import org.mesik.crawling.service.MergeDataServiceImpl;
import org.mesik.crawling.util.AddressNormalizer;
import org.mesik.crawling.util.StringSimilarityUtil;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.when;

/**
 * 중복 감지 + 병합 통합 테스트
 * DuplicateDetector와 MergeDataService의 통합 시나리오 검증
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("중복 감지 + 병합 통합 테스트")
class DuplicateMergeIntegrationTest {

    @Mock
    private RestaurantGeoRepository geoRepository;

    @Mock
    private RestaurantDetailRepository detailRepository;

    @Mock
    private CpIdIndexRepository cpIdIndexRepository;

    private DuplicateDetector duplicateDetector;
    private MergeDataService mergeDataService;
    private StringSimilarityUtil similarityUtil;
    private DuplicateDetectionProperties properties;
    private AddressNormalizer addressNormalizer;

    @BeforeEach
    void setUp() {
        similarityUtil = new StringSimilarityUtil();
        properties = new DuplicateDetectionProperties(100, 0.75, 0.90, null);
        addressNormalizer = new AddressNormalizer();

        duplicateDetector = new DuplicateDetector(
                geoRepository, detailRepository, cpIdIndexRepository, similarityUtil, properties
        );
        mergeDataService = new MergeDataServiceImpl();
    }

    @Nested
    @DisplayName("신규 레스토랑 처리")
    class NewRestaurantProcessing {

        @Test
        @DisplayName("주변에 유사한 레스토랑이 없으면 신규로 처리해야 한다")
        void shouldTreatAsNewWhenNoNearbyRestaurants() {
            // given
            Restaurant newRestaurant = createRestaurant(
                    "새로운맛집", "서울 강남구 도산대로 123", 127.05, 37.52
            );

            when(geoRepository.findNearby(anyDouble(), anyDouble(), anyDouble()))
                    .thenReturn(List.of());

            // when
            Optional<DuplicateDetector.DuplicateResult> result = duplicateDetector.findDuplicate(newRestaurant);

            // then
            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("이름이 다르면 신규로 처리해야 한다")
        void shouldTreatAsNewWhenNamesDiffer() {
            // given
            RestaurantDetailInfo existingDetail = createDetailInfo(
                    "existing-id", "완전히다른맛집", "서울 강남구 도산대로 123"
            );

            Restaurant newRestaurant = createRestaurant(
                    "새로운맛집", "서울 강남구 도산대로 123", 127.051, 37.521
            );

            when(geoRepository.findNearby(anyDouble(), anyDouble(), anyDouble()))
                    .thenReturn(List.of("existing-id"));
            when(detailRepository.findByIds(List.of("existing-id")))
                    .thenReturn(List.of(existingDetail));

            // when
            Optional<DuplicateDetector.DuplicateResult> result = duplicateDetector.findDuplicate(newRestaurant);

            // then
            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("주소가 다르면 신규로 처리해야 한다")
        void shouldTreatAsNewWhenAddressesDiffer() {
            // given
            RestaurantDetailInfo existingDetail = createDetailInfo(
                    "existing-id", "좋은맛집", "서울 서초구 반포대로 999"
            );

            Restaurant newRestaurant = createRestaurant(
                    "좋은맛집", "서울 강남구 도산대로 123", 127.051, 37.521
            );

            when(geoRepository.findNearby(anyDouble(), anyDouble(), anyDouble()))
                    .thenReturn(List.of("existing-id"));
            when(detailRepository.findByIds(List.of("existing-id")))
                    .thenReturn(List.of(existingDetail));

            // when
            Optional<DuplicateDetector.DuplicateResult> result = duplicateDetector.findDuplicate(newRestaurant);

            // then
            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("중복 감지 및 병합")
    class DuplicateDetectionAndMerge {

        @Test
        @DisplayName("동일 레스토랑이 감지되면 중복 결과를 반환해야 한다")
        void shouldDetectDuplicateRestaurant() {
            // given
            RestaurantDetailInfo existingDetail = createDetailInfo(
                    "existing-id", "맛있는식당", "서울 강남구 도산대로 123"
            );

            Restaurant newRestaurant = createRestaurant(
                    "맛있는 식당", "서울 강남구 도산대로 123", 127.051, 37.521
            );

            when(geoRepository.findNearby(anyDouble(), anyDouble(), anyDouble()))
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
        @DisplayName("중복 감지 후 Null-fill 병합이 정상 동작해야 한다")
        void shouldMergeWithNullFillStrategy() {
            // given - 기존 레스토랑 (일부 정보만 있음)
            Restaurant existingRestaurant = createRestaurant(
                    "맛있는식당", "서울 강남구 도산대로 123", 127.05, 37.52
            );
            existingRestaurant.setId("existing-id");
            existingRestaurant.setPhone("02-1234-5678");
            existingRestaurant.setParkingYn(null);  // null
            existingRestaurant.setFoodTypes(List.of("한식"));

            RestaurantDetailInfo existingDetail = createDetailInfo(
                    "existing-id", "맛있는식당", "서울 강남구 도산대로 123"
            );

            // given - 새로운 레스토랑 (다른 정보 있음)
            Restaurant newRestaurant = createRestaurant(
                    "맛있는 식당", "서울 강남구 도산대로 123", 127.051, 37.521
            );
            newRestaurant.setPhone(null);  // null
            newRestaurant.setParkingYn("Y");
            newRestaurant.setFoodTypes(List.of("양식"));

            Restaurant.CpId newCpId = Restaurant.CpId.builder()
                    .sikSinId(100L)
                    .build();
            newRestaurant.setCpId(newCpId);

            when(geoRepository.findNearby(anyDouble(), anyDouble(), anyDouble()))
                    .thenReturn(List.of("existing-id"));
            when(detailRepository.findByIds(List.of("existing-id")))
                    .thenReturn(List.of(existingDetail));

            // when - 중복 감지
            Optional<DuplicateDetector.DuplicateResult> duplicateResult = duplicateDetector.findDuplicate(newRestaurant);

            // then - 중복 감지 확인
            assertThat(duplicateResult).isPresent();

            // when - 병합
            Restaurant mergedRestaurant = mergeDataService.merge(existingRestaurant, newRestaurant);

            // then - Null-fill 병합 확인
            assertThat(mergedRestaurant.getName()).isEqualTo("맛있는식당");  // 기존 값 유지
            assertThat(mergedRestaurant.getPhone()).isEqualTo("02-1234-5678");  // 기존 값 유지 (incoming은 null)
            assertThat(mergedRestaurant.getParkingYn()).isEqualTo("Y");  // incoming으로 채움 (기존은 null)
            assertThat(mergedRestaurant.getFoodTypes()).containsExactlyInAnyOrder("한식", "양식");  // 합집합
        }

        @Test
        @DisplayName("여러 CP의 데이터가 병합되어야 한다")
        void shouldMergeCpIdsFromMultipleSources() {
            // given
            Restaurant restaurant1 = createRestaurant("맛집", "서울 강남구", 127.05, 37.52);
            Restaurant.CpId cpId1 = Restaurant.CpId.builder()
                    .blueRibbonId(1L)
                    .build();
            restaurant1.setCpId(cpId1);

            Restaurant.BlueRibbonScore brScore = Restaurant.BlueRibbonScore.builder()
                    .ribbonCount("3")
                    .build();
            Restaurant.Score score1 = Restaurant.Score.builder()
                    .blueRibbonScore(brScore)
                    .build();
            restaurant1.setScore(score1);

            Restaurant restaurant2 = createRestaurant("맛집", "서울 강남구", 127.05, 37.52);
            Restaurant.CpId cpId2 = Restaurant.CpId.builder()
                    .sikSinId(2L)
                    .build();
            restaurant2.setCpId(cpId2);

            Restaurant.SikSinScore ssScore = Restaurant.SikSinScore.builder()
                    .sikSinCount(100)
                    .userScore(4.8)
                    .build();
            Restaurant.Score score2 = Restaurant.Score.builder()
                    .sikSinScore(ssScore)
                    .build();
            restaurant2.setScore(score2);

            Restaurant restaurant3 = createRestaurant("맛집", "서울 강남구", 127.05, 37.52);
            Restaurant.CpId cpId3 = Restaurant.CpId.builder()
                    .michelinId(3L)
                    .build();
            restaurant3.setCpId(cpId3);

            Restaurant.MichelinScore mcScore = Restaurant.MichelinScore.builder()
                    .michelinType("STAR_1")
                    .isGreenStar(true)
                    .build();
            Restaurant.Score score3 = Restaurant.Score.builder()
                    .michelinScore(mcScore)
                    .build();
            restaurant3.setScore(score3);

            // when
            Restaurant merged = mergeDataService.mergeAll(List.of(restaurant1, restaurant2, restaurant3));

            // then - CP ID 병합 확인
            assertThat(merged.getCpId().getBlueRibbonId()).isEqualTo(1L);
            assertThat(merged.getCpId().getSikSinId()).isEqualTo(2L);
            assertThat(merged.getCpId().getMichelinId()).isEqualTo(3L);

            // then - Score 병합 확인
            assertThat(merged.getScore().getBlueRibbonScore().getRibbonCount()).isEqualTo("3");
            assertThat(merged.getScore().getSikSinScore().getUserScore()).isEqualTo(4.8);
            assertThat(merged.getScore().getMichelinScore().getMichelinType()).isEqualTo("STAR_1");
        }
    }

    @Nested
    @DisplayName("주소 정규화 통합")
    class AddressNormalizationIntegration {

        @Test
        @DisplayName("층수, 호수가 달라도 같은 건물이면 중복으로 감지해야 한다")
        void shouldDetectDuplicateWithDifferentFloorOrUnit() {
            // given - 원본 주소 (층수/호수 포함)
            String existingOriginalAddr = "서울 강남구 도산대로 123 지하1층";
            String newOriginalAddr = "서울 강남구 도산대로 123 2층 201호";

            // 정규화된 주소 (층수/호수 제거됨)
            String existingNormalizedAddr = addressNormalizer.normalize(existingOriginalAddr);
            String newNormalizedAddr = addressNormalizer.normalize(newOriginalAddr);

            RestaurantDetailInfo existingDetail = createDetailInfo(
                    "existing-id", "좋은맛집", existingNormalizedAddr
            );

            Restaurant newRestaurant = createRestaurantWithNormalizedAddress(
                    "좋은맛집", newOriginalAddr, newNormalizedAddr, 127.051, 37.521
            );

            when(geoRepository.findNearby(anyDouble(), anyDouble(), anyDouble()))
                    .thenReturn(List.of("existing-id"));
            when(detailRepository.findByIds(List.of("existing-id")))
                    .thenReturn(List.of(existingDetail));

            // when
            Optional<DuplicateDetector.DuplicateResult> result = duplicateDetector.findDuplicate(newRestaurant);

            // then
            assertThat(result).isPresent();
            assertThat(result.get().addressSimilarity()).isGreaterThanOrEqualTo(0.90);
        }

        @Test
        @DisplayName("건물명이 달라도 같은 주소면 중복으로 감지해야 한다")
        void shouldDetectDuplicateWithDifferentBuildingName() {
            // given - 원본 주소 (건물명/층수 포함)
            String existingOriginalAddr = "서울 강남구 도산대로 123 A빌딩";
            String newOriginalAddr = "서울 강남구 도산대로 123 에이빌딩 1층";

            // 정규화된 주소 (건물명/층수 제거됨)
            String existingNormalizedAddr = addressNormalizer.normalize(existingOriginalAddr);
            String newNormalizedAddr = addressNormalizer.normalize(newOriginalAddr);

            RestaurantDetailInfo existingDetail = createDetailInfo(
                    "existing-id", "맛있는식당", existingNormalizedAddr
            );

            Restaurant newRestaurant = createRestaurantWithNormalizedAddress(
                    "맛있는식당", newOriginalAddr, newNormalizedAddr, 127.051, 37.521
            );

            when(geoRepository.findNearby(anyDouble(), anyDouble(), anyDouble()))
                    .thenReturn(List.of("existing-id"));
            when(detailRepository.findByIds(List.of("existing-id")))
                    .thenReturn(List.of(existingDetail));

            // when
            Optional<DuplicateDetector.DuplicateResult> result = duplicateDetector.findDuplicate(newRestaurant);

            // then
            assertThat(result).isPresent();
        }
    }

    @Nested
    @DisplayName("foodTypes 병합")
    class FoodTypesMergeIntegration {

        @Test
        @DisplayName("여러 CP의 foodTypes가 합집합으로 병합되어야 한다")
        void shouldMergeFoodTypesAsUnion() {
            // given
            Restaurant existing = createRestaurant("맛집", "서울", 127.0, 37.5);
            existing.setFoodTypes(List.of("한식", "분식"));

            Restaurant incoming = createRestaurant("맛집", "서울", 127.0, 37.5);
            incoming.setFoodTypes(List.of("한식", "양식", "일식"));

            // when
            Restaurant merged = mergeDataService.merge(existing, incoming);

            // then
            assertThat(merged.getFoodTypes()).containsExactlyInAnyOrder("한식", "분식", "양식", "일식");
        }

        @Test
        @DisplayName("null foodTypes는 무시되어야 한다")
        void shouldIgnoreNullFoodTypes() {
            // given
            Restaurant existing = createRestaurant("맛집", "서울", 127.0, 37.5);
            existing.setFoodTypes(List.of("한식"));

            Restaurant incoming = createRestaurant("맛집", "서울", 127.0, 37.5);
            incoming.setFoodTypes(null);

            // when
            Restaurant merged = mergeDataService.merge(existing, incoming);

            // then
            assertThat(merged.getFoodTypes()).containsExactly("한식");
        }

        @Test
        @DisplayName("빈 foodTypes는 무시되어야 한다")
        void shouldIgnoreEmptyFoodTypes() {
            // given
            Restaurant existing = createRestaurant("맛집", "서울", 127.0, 37.5);
            existing.setFoodTypes(List.of("한식", "양식"));

            Restaurant incoming = createRestaurant("맛집", "서울", 127.0, 37.5);
            incoming.setFoodTypes(List.of());

            // when
            Restaurant merged = mergeDataService.merge(existing, incoming);

            // then
            assertThat(merged.getFoodTypes()).containsExactlyInAnyOrder("한식", "양식");
        }
    }

    @Nested
    @DisplayName("Cross-CP-Type 중복 감지")
    class CrossCpTypeDuplicateDetection {

        @Test
        @DisplayName("블루리본에서 저장된 레스토랑이 식신 sync 시 CP ID로 중복 감지되어야 한다")
        void shouldDetectDuplicateByCpIdAcrossCpTypes() {
            // given - 블루리본에서 먼저 저장된 "로마옥" (CP ID 인덱스에 등록됨)
            when(cpIdIndexRepository.findByCpIds(null, 200L, null))
                    .thenReturn(Optional.of("existing-romaok-id"));

            // 식신에서 들어온 "로마옥"
            Restaurant sikSinRomaok = Restaurant.builder()
                    .name("로마옥")
                    .address("서울 중구 을지로3길 24")
                    .normalizedAddress("서울 중구 을지로3길 24")
                    .coordinates(new GeoJsonPoint(126.991, 37.566))
                    .cpId(Restaurant.CpId.builder().sikSinId(200L).build())
                    .build();

            // when
            Optional<DuplicateDetector.DuplicateResult> result = duplicateDetector.findDuplicate(sikSinRomaok);

            // then - CP ID 매칭으로 중복 감지
            assertThat(result).isPresent();
            assertThat(result.get().existingRestaurantId()).isEqualTo("existing-romaok-id");
            assertThat(result.get().nameSimilarity()).isEqualTo(1.0);
            assertThat(result.get().addressSimilarity()).isEqualTo(1.0);
        }

        @Test
        @DisplayName("블루리본에서 저장된 레스토랑이 식신 sync 시 Geo+이름+주소로 중복 감지되어야 한다")
        void shouldDetectDuplicateByGeoNameAddressAcrossCpTypes() {
            // given - 블루리본에서 먼저 저장된 "로마옥" (live 키에 Detail Hash 저장됨)
            RestaurantDetailInfo existingDetail = new RestaurantDetailInfo(
                    "existing-romaok-id",
                    "로마옥",
                    "서울 중구 을지로3길 24",
                    37.566, 126.991,
                    List.of("중식"),
                    null,
                    100L, null, null,
                    null, null, null, null, null, null, null
            );

            // CP ID 인덱스에는 없음 (cross-CP이므로 sikSinId로 조회 불가)
            when(cpIdIndexRepository.findByCpIds(null, 200L, null))
                    .thenReturn(Optional.empty());

            // Geo 반경 검색에서 발견
            when(geoRepository.findNearby(anyDouble(), anyDouble(), anyDouble()))
                    .thenReturn(List.of("existing-romaok-id"));
            when(detailRepository.findByIds(List.of("existing-romaok-id")))
                    .thenReturn(List.of(existingDetail));

            // 식신에서 들어온 "로마옥"
            Restaurant sikSinRomaok = Restaurant.builder()
                    .name("로마옥")
                    .address("서울 중구 을지로3길 24")
                    .normalizedAddress("서울 중구 을지로3길 24")
                    .coordinates(new GeoJsonPoint(126.991, 37.566))
                    .cpId(Restaurant.CpId.builder().sikSinId(200L).build())
                    .build();

            // when
            Optional<DuplicateDetector.DuplicateResult> result = duplicateDetector.findDuplicate(sikSinRomaok);

            // then - Geo + 이름 + 주소 매칭으로 중복 감지
            assertThat(result).isPresent();
            assertThat(result.get().existingRestaurantId()).isEqualTo("existing-romaok-id");
            assertThat(result.get().nameSimilarity()).isGreaterThanOrEqualTo(0.75);
            assertThat(result.get().addressSimilarity()).isGreaterThanOrEqualTo(0.90);
        }
    }

    @Nested
    @DisplayName("복수 후보 중 최적 선택")
    class BestCandidateSelection {

        @Test
        @DisplayName("여러 후보 중 가장 유사한 레스토랑을 선택해야 한다")
        void shouldSelectMostSimilarRestaurant() {
            // given
            RestaurantDetailInfo existingDetail1 = createDetailInfo(
                    "existing-1", "좋은맛집", "서울 강남구 도산대로 100"
            );
            RestaurantDetailInfo existingDetail2 = createDetailInfo(
                    "existing-2", "좋은맛집", "서울 강남구 도산대로 123"
            );

            Restaurant newRestaurant = createRestaurant(
                    "좋은맛집", "서울 강남구 도산대로 123", 127.052, 37.522
            );

            when(geoRepository.findNearby(anyDouble(), anyDouble(), anyDouble()))
                    .thenReturn(List.of("existing-1", "existing-2"));
            when(detailRepository.findByIds(List.of("existing-1", "existing-2")))
                    .thenReturn(List.of(existingDetail1, existingDetail2));

            // when
            Optional<DuplicateDetector.DuplicateResult> result = duplicateDetector.findDuplicate(newRestaurant);

            // then - 주소가 완전히 일치하는 existing-2가 선택되어야 함
            assertThat(result).isPresent();
            assertThat(result.get().existingRestaurantId()).isEqualTo("existing-2");
            assertThat(result.get().addressSimilarity()).isEqualTo(1.0);
        }
    }

    // Helper methods
    private Restaurant createRestaurant(String name, String address, double longitude, double latitude) {
        return Restaurant.builder()
                .name(name)
                .address(address)
                .normalizedAddress(address)
                .coordinates(new GeoJsonPoint(longitude, latitude))
                .build();
    }

    private Restaurant createRestaurantWithNormalizedAddress(String name, String address, String normalizedAddress,
                                                              double longitude, double latitude) {
        return Restaurant.builder()
                .name(name)
                .address(address)
                .normalizedAddress(normalizedAddress)
                .coordinates(new GeoJsonPoint(longitude, latitude))
                .build();
    }

    private RestaurantDetailInfo createDetailInfo(String id, String name, String address) {
        return new RestaurantDetailInfo(
                id,
                name,
                address,
                37.52,
                127.05,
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
