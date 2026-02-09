package org.mesik.crawling.integration;

import org.bson.Document;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.crawling.converter.BlueRibbonConverter;
import org.mesik.crawling.converter.RestaurantConverter;
import org.mesik.crawling.crawler.CrawlResult;
import org.mesik.crawling.crawler.Crawler;
import org.mesik.crawling.domain.CpType;
import org.mesik.crawling.domain.entity.Restaurant;
import org.mesik.crawling.repository.DynamicCollectionRepository;
import org.mesik.crawling.repository.H3IndexRepository;
import org.mesik.crawling.repository.RestaurantDetailRepository;
import org.mesik.crawling.repository.RestaurantGeoRepository;
import org.mesik.crawling.repository.RestaurantRepository;
import org.mesik.crawling.service.CategoryMappingService;
import org.mesik.crawling.service.CrawlService;
import org.mesik.crawling.service.DataSetService;
import org.mesik.crawling.service.DataSetServiceImpl;
import org.mesik.crawling.service.DuplicateDetector;
import org.mesik.crawling.service.MergeDataService;
import org.mesik.crawling.util.AddressNormalizer;
import org.mesik.crawling.util.H3IndexGenerator;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * E2E 크롤링 통합 테스트
 * 크롤링 → temp 저장 → 동기화 → Restaurant 변환 전체 플로우 검증
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("E2E 크롤링 통합 테스트")
class CrawlE2EIntegrationTest {

    @Mock
    private Crawler blueRibbonCrawler;

    @Mock
    private DynamicCollectionRepository dynamicRepository;

    @Mock
    private RestaurantRepository restaurantRepository;

    @Mock
    private RestaurantGeoRepository geoRepository;

    @Mock
    private RestaurantDetailRepository detailRepository;

    @Mock
    private H3IndexRepository h3IndexRepository;

    @Mock
    private DuplicateDetector duplicateDetector;

    @Mock
    private MergeDataService mergeDataService;

    private CrawlService crawlService;
    private DataSetService dataSetService;
    private BlueRibbonConverter blueRibbonConverter;

    @BeforeEach
    void setUp() {
        H3IndexGenerator h3Generator = new H3IndexGenerator();
        AddressNormalizer addressNormalizer = new AddressNormalizer();
        CategoryMappingService categoryMappingService = new CategoryMappingService();
        blueRibbonConverter = new BlueRibbonConverter(h3Generator, addressNormalizer, categoryMappingService);

        List<Crawler> crawlers = List.of(blueRibbonCrawler);
        crawlService = new CrawlService(crawlers, dynamicRepository);

        List<RestaurantConverter<?>> converters = List.of(blueRibbonConverter);
        dataSetService = new DataSetServiceImpl(
                dynamicRepository,
                restaurantRepository,
                geoRepository,
                detailRepository,
                h3IndexRepository,
                h3Generator,
                duplicateDetector,
                mergeDataService,
                converters
        );

        // 기본 동작: 중복 없음 (신규 데이터로 처리)
        lenient().when(duplicateDetector.findDuplicate(any(Restaurant.class)))
                .thenReturn(Optional.empty());

        // 기본 동작: save() 호출 시 입력값 그대로 반환
        lenient().when(restaurantRepository.save(any(Restaurant.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Nested
    @DisplayName("크롤링 → 저장 플로우")
    class CrawlToStoreFlow {

        @Test
        @DisplayName("크롤링 성공 데이터가 temp 컬렉션에 저장되어야 한다")
        void shouldSaveCrawlDataToTempCollection() {
            // given
            Map<String, Object> rawData = createBlueRibbonRawData(1L, "맛집1", "서울 강남구 도산대로 123");

            when(blueRibbonCrawler.getCpType()).thenReturn(CpType.BLUE_RIBBON);
            when(blueRibbonCrawler.crawl()).thenReturn(List.of(
                    CrawlResult.success(CpType.BLUE_RIBBON, 1L, rawData)
            ));
            when(dynamicRepository.bulkUpsertToTempCollection(eq(CpType.BLUE_RIBBON), any()))
                    .thenReturn(new DynamicCollectionRepository.BulkUpsertResult(1, 1, 0));

            // when
            CrawlService.CrawlSummary summary = crawlService.crawlByCpType(CpType.BLUE_RIBBON);

            // then
            assertThat(summary.successCount()).isEqualTo(1);
            assertThat(summary.failureCount()).isEqualTo(0);

            @SuppressWarnings("unchecked")
            ArgumentCaptor<List<Map<String, Object>>> dataCaptor = ArgumentCaptor.forClass(List.class);
            verify(dynamicRepository).bulkUpsertToTempCollection(eq(CpType.BLUE_RIBBON), dataCaptor.capture());

            List<Map<String, Object>> savedDataList = dataCaptor.getValue();
            assertThat(savedDataList).hasSize(1);
            @SuppressWarnings("unchecked")
            Map<String, Object> headerInfo = (Map<String, Object>) savedDataList.get(0).get("headerInfo");
            assertThat(headerInfo.get("nameKR")).isEqualTo("맛집1");
        }

        @Test
        @DisplayName("여러 건의 크롤링 결과가 bulk 저장되어야 한다")
        void shouldSaveMultipleCrawlResults() {
            // given
            List<CrawlResult> crawlResults = List.of(
                    CrawlResult.success(CpType.BLUE_RIBBON, 1L, createBlueRibbonRawData(1L, "맛집1", "주소1")),
                    CrawlResult.success(CpType.BLUE_RIBBON, 2L, createBlueRibbonRawData(2L, "맛집2", "주소2")),
                    CrawlResult.success(CpType.BLUE_RIBBON, 3L, createBlueRibbonRawData(3L, "맛집3", "주소3"))
            );

            when(blueRibbonCrawler.getCpType()).thenReturn(CpType.BLUE_RIBBON);
            when(blueRibbonCrawler.crawl()).thenReturn(crawlResults);
            when(dynamicRepository.bulkUpsertToTempCollection(eq(CpType.BLUE_RIBBON), any()))
                    .thenReturn(new DynamicCollectionRepository.BulkUpsertResult(3, 3, 0));

            // when
            CrawlService.CrawlSummary summary = crawlService.crawlByCpType(CpType.BLUE_RIBBON);

            // then
            assertThat(summary.totalCount()).isEqualTo(3);
            assertThat(summary.successCount()).isEqualTo(3);

            @SuppressWarnings("unchecked")
            ArgumentCaptor<List<Map<String, Object>>> dataCaptor = ArgumentCaptor.forClass(List.class);
            verify(dynamicRepository).bulkUpsertToTempCollection(eq(CpType.BLUE_RIBBON), dataCaptor.capture());
            assertThat(dataCaptor.getValue()).hasSize(3);
        }

        @Test
        @DisplayName("크롤링 실패 건은 저장하지 않아야 한다")
        void shouldNotSaveFailedCrawlResults() {
            // given
            when(blueRibbonCrawler.getCpType()).thenReturn(CpType.BLUE_RIBBON);
            when(blueRibbonCrawler.crawl()).thenReturn(List.of(
                    CrawlResult.success(CpType.BLUE_RIBBON, 1L, createBlueRibbonRawData(1L, "맛집1", "주소1")),
                    CrawlResult.failure(CpType.BLUE_RIBBON, 2L, "Connection timeout")
            ));
            when(dynamicRepository.bulkUpsertToTempCollection(eq(CpType.BLUE_RIBBON), any()))
                    .thenReturn(new DynamicCollectionRepository.BulkUpsertResult(1, 1, 0));

            // when
            CrawlService.CrawlSummary summary = crawlService.crawlByCpType(CpType.BLUE_RIBBON);

            // then
            assertThat(summary.successCount()).isEqualTo(1);
            assertThat(summary.failureCount()).isEqualTo(1);

            @SuppressWarnings("unchecked")
            ArgumentCaptor<List<Map<String, Object>>> dataCaptor = ArgumentCaptor.forClass(List.class);
            verify(dynamicRepository).bulkUpsertToTempCollection(any(), dataCaptor.capture());
            // 성공한 건만 저장되어야 함
            assertThat(dataCaptor.getValue()).hasSize(1);
        }
    }

    @Nested
    @DisplayName("동기화 플로우")
    class SyncFlow {

        @Test
        @DisplayName("temp 컬렉션의 데이터가 Restaurant으로 변환되어 저장되어야 한다")
        void shouldConvertAndSaveAsRestaurant() {
            // given
            Document doc = createBlueRibbonDocument(1L, "맛집1", "서울 강남구 도산대로 123", 127.05, 37.52);

            when(dynamicRepository.findBySyncStatus(CpType.BLUE_RIBBON, "PENDING"))
                    .thenReturn(List.of(doc));

            // when
            DataSetService.SyncSummary summary = dataSetService.syncByCpType(CpType.BLUE_RIBBON);

            // then
            assertThat(summary.successCount()).isEqualTo(1);

            ArgumentCaptor<Restaurant> restaurantCaptor = ArgumentCaptor.forClass(Restaurant.class);
            verify(restaurantRepository).save(restaurantCaptor.capture());

            Restaurant savedRestaurant = restaurantCaptor.getValue();
            assertThat(savedRestaurant.getName()).isEqualTo("맛집1");
            assertThat(savedRestaurant.getAddress()).isEqualTo("서울 강남구 도산대로 123");
            assertThat(savedRestaurant.getCpId().getBlueRibbonId()).isEqualTo(1L);
        }

        @Test
        @DisplayName("동기화 성공 후 상태가 PROCESSED로 변경되어야 한다")
        void shouldUpdateStatusToProcessedAfterSync() {
            // given
            Document doc = createBlueRibbonDocument(1L, "맛집1", "서울 강남구", 127.05, 37.52);

            when(dynamicRepository.findBySyncStatus(CpType.BLUE_RIBBON, "PENDING"))
                    .thenReturn(List.of(doc));

            // when
            dataSetService.syncByCpType(CpType.BLUE_RIBBON);

            // then
            verify(dynamicRepository).updateSyncStatus(CpType.BLUE_RIBBON, 1L, "PROCESSED");
        }

        @Test
        @DisplayName("변환 중 예외 발생 시 상태가 FAILED로 변경되어야 한다")
        void shouldUpdateStatusToFailedOnConversionError() {
            // given - 변환기가 예외를 던지도록 유도 (null _id로 extractId 실패 유도는 어려우므로
            // restaurantRepository.save()가 예외를 던지도록 설정)
            Document doc = createBlueRibbonDocument(1L, "맛집1", "서울 강남구", 127.05, 37.52);

            when(dynamicRepository.findBySyncStatus(CpType.BLUE_RIBBON, "PENDING"))
                    .thenReturn(List.of(doc));
            doThrow(new RuntimeException("Save failed"))
                    .when(restaurantRepository).save(any(Restaurant.class));

            // when
            DataSetService.SyncSummary summary = dataSetService.syncByCpType(CpType.BLUE_RIBBON);

            // then
            assertThat(summary.failureCount()).isEqualTo(1);
            assertThat(summary.successCount()).isEqualTo(0);
            verify(dynamicRepository).updateSyncStatus(CpType.BLUE_RIBBON, 1L, "FAILED");
        }
    }

    @Nested
    @DisplayName("크롤링 → 동기화 전체 E2E 플로우")
    class FullE2EFlow {

        @Test
        @DisplayName("크롤링 후 동기화까지 전체 플로우가 정상 동작해야 한다")
        void shouldExecuteFullE2EFlow() {
            // given - 크롤링 데이터 준비
            Map<String, Object> rawData = createBlueRibbonRawData(100L, "유명맛집", "서울 강남구 테헤란로 123");
            rawData.put("longitude", 127.05);
            rawData.put("latitude", 37.52);

            when(blueRibbonCrawler.getCpType()).thenReturn(CpType.BLUE_RIBBON);
            when(blueRibbonCrawler.crawl()).thenReturn(List.of(
                    CrawlResult.success(CpType.BLUE_RIBBON, 100L, rawData)
            ));

            // 저장된 데이터를 캡처하여 동기화에 사용
            List<Map<String, Object>> savedDataList = new ArrayList<>();
            when(dynamicRepository.bulkUpsertToTempCollection(any(), any()))
                    .thenAnswer(invocation -> {
                        @SuppressWarnings("unchecked")
                        List<Map<String, Object>> dataList = invocation.getArgument(1);
                        savedDataList.addAll(dataList);
                        return new DynamicCollectionRepository.BulkUpsertResult(dataList.size(), dataList.size(), 0);
                    });

            // when - Phase 1: 크롤링 실행
            CrawlService.CrawlSummary crawlSummary = crawlService.crawlByCpType(CpType.BLUE_RIBBON);

            // then - 크롤링 검증
            assertThat(crawlSummary.successCount()).isEqualTo(1);
            assertThat(savedDataList).hasSize(1);

            // given - Phase 2: 동기화를 위한 Mock 설정
            Document doc = createBlueRibbonDocument(100L, "유명맛집", "서울 강남구 테헤란로 123", 127.05, 37.52);
            when(dynamicRepository.findBySyncStatus(CpType.BLUE_RIBBON, "PENDING"))
                    .thenReturn(List.of(doc));

            // when - Phase 2: 동기화 실행
            DataSetService.SyncSummary syncSummary = dataSetService.syncByCpType(CpType.BLUE_RIBBON);

            // then - 동기화 검증
            assertThat(syncSummary.successCount()).isEqualTo(1);

            ArgumentCaptor<Restaurant> restaurantCaptor = ArgumentCaptor.forClass(Restaurant.class);
            verify(restaurantRepository).save(restaurantCaptor.capture());

            Restaurant finalRestaurant = restaurantCaptor.getValue();
            assertThat(finalRestaurant.getName()).isEqualTo("유명맛집");
            assertThat(finalRestaurant.getAddress()).isEqualTo("서울 강남구 테헤란로 123");
            assertThat(finalRestaurant.getCpId().getBlueRibbonId()).isEqualTo(100L);

            // H3 인덱스가 생성되었는지 확인
            assertThat(finalRestaurant.getH3Index()).isNotNull();
            assertThat(finalRestaurant.getH3Index().getResFive()).isNotNull();
        }

        @Test
        @DisplayName("여러 CP의 크롤링 및 동기화가 독립적으로 처리되어야 한다")
        void shouldProcessMultipleCpTypesIndependently() {
            // given
            when(blueRibbonCrawler.getCpType()).thenReturn(CpType.BLUE_RIBBON);
            when(blueRibbonCrawler.crawl()).thenReturn(List.of(
                    CrawlResult.success(CpType.BLUE_RIBBON, 1L, createBlueRibbonRawData(1L, "블루리본맛집", "주소1"))
            ));
            when(dynamicRepository.bulkUpsertToTempCollection(eq(CpType.BLUE_RIBBON), any()))
                    .thenReturn(new DynamicCollectionRepository.BulkUpsertResult(1, 1, 0));

            // when
            CrawlService.CrawlSummary crawlSummary = crawlService.crawlByCpType(CpType.BLUE_RIBBON);

            // then
            assertThat(crawlSummary.cpType()).isEqualTo(CpType.BLUE_RIBBON);
            assertThat(crawlSummary.successCount()).isEqualTo(1);

            // 다른 CP 타입에 영향 없음 확인
            verify(dynamicRepository, never()).bulkUpsertToTempCollection(eq(CpType.SIK_SIN), any());
            verify(dynamicRepository, never()).bulkUpsertToTempCollection(eq(CpType.MICHELIN), any());
        }
    }

    // Helper methods
    private Map<String, Object> createBlueRibbonRawData(Long id, String name, String address) {
        Map<String, Object> data = new HashMap<>();
        data.put("_id", id);
        data.put("headerInfo", Map.of("nameKR", name, "ribbonType", "3"));
        data.put("juso", Map.of("roadAddrPart1", address, "siNm", "서울"));
        data.put("gps", Map.of("longitude", 127.05, "latitude", 37.52));
        data.put("defaultInfo", Map.of("phone", "02-1234-5678"));
        return data;
    }

    private Document createBlueRibbonDocument(Long id, String name, String address, Double longitude, Double latitude) {
        Document headerInfo = new Document()
                .append("nameKR", name)
                .append("ribbonType", "3");

        Document juso = new Document()
                .append("roadAddrPart1", address)
                .append("siNm", "서울");

        Document gps = new Document()
                .append("longitude", longitude)
                .append("latitude", latitude);

        Document defaultInfo = new Document()
                .append("phone", "02-1234-5678");

        return new Document()
                .append("_id", id)
                .append("headerInfo", headerInfo)
                .append("juso", juso)
                .append("gps", gps)
                .append("defaultInfo", defaultInfo)
                .append("syncStatus", "PENDING");
    }
}
