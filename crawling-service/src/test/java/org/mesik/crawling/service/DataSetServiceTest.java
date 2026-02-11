package org.mesik.crawling.service;

import org.bson.Document;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.crawling.converter.BlueRibbonConverter;
import org.mesik.crawling.converter.MichelinConverter;
import org.mesik.crawling.converter.RestaurantConverter;
import org.mesik.crawling.converter.SikSinConverter;
import org.mesik.crawling.domain.CpType;
import org.mesik.crawling.domain.dto.cp.BlueRibbonRawData;
import org.mesik.crawling.domain.entity.Restaurant;
import org.mesik.crawling.repository.DynamicCollectionRepository;
import org.mesik.crawling.repository.H3IndexRepository;
import org.mesik.crawling.repository.RestaurantDetailRepository;
import org.mesik.crawling.repository.RestaurantGeoRepository;
import org.mesik.crawling.repository.RestaurantRepository;
import org.mesik.crawling.util.H3IndexGenerator;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("DataSetService 테스트")
class DataSetServiceTest {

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
    private H3IndexGenerator h3IndexGenerator;

    @Mock
    private DuplicateDetector duplicateDetector;

    @Mock
    private MergeDataService mergeDataService;

    @Mock
    private BlueRibbonConverter blueRibbonConverter;

    @Mock
    private SikSinConverter sikSinConverter;

    @Mock
    private MichelinConverter michelinConverter;

    private DataSetService dataSetService;

    @BeforeEach
    void setUp() {
        List<RestaurantConverter<?>> converters = List.of(
                blueRibbonConverter,
                sikSinConverter,
                michelinConverter
        );
        dataSetService = new DataSetServiceImpl(
                dynamicRepository,
                restaurantRepository,
                geoRepository,
                detailRepository,
                h3IndexRepository,
                h3IndexGenerator,
                duplicateDetector,
                mergeDataService,
                converters
        );
    }

    @Test
    @DisplayName("블루리본 데이터를 restaurant 컬렉션으로 동기화할 수 있어야 한다")
    void shouldSyncBlueRibbonDataToRestaurantCollection() {
        // given
        Document doc = createBlueRibbonDocument(1L, "테스트 레스토랑");
        when(dynamicRepository.findBySyncStatus(CpType.BLUE_RIBBON, "PENDING")).thenReturn(List.of(doc));

        when(blueRibbonConverter.getCpType()).thenReturn(CpType.BLUE_RIBBON);

        BlueRibbonRawData rawData = createBlueRibbonRawData(1L, "테스트 레스토랑");
        when(blueRibbonConverter.fromDocument(anyMap())).thenReturn(rawData);

        Restaurant restaurant = createRestaurant("테스트 레스토랑", 1L);
        when(blueRibbonConverter.convert(rawData)).thenReturn(restaurant);

        when(restaurantRepository.save(any(Restaurant.class))).thenReturn(restaurant);

        // when
        DataSetService.SyncSummary summary = dataSetService.syncByCpType(CpType.BLUE_RIBBON);

        // then
        assertThat(summary.cpType()).isEqualTo(CpType.BLUE_RIBBON);
        assertThat(summary.totalCount()).isEqualTo(1);
        assertThat(summary.successCount()).isEqualTo(1);
        assertThat(summary.failureCount()).isEqualTo(0);

        verify(restaurantRepository).save(any(Restaurant.class));
        verify(dynamicRepository).updateSyncStatus(CpType.BLUE_RIBBON, 1L, "PROCESSED");
    }

    @Test
    @DisplayName("PENDING 상태의 데이터만 동기화해야 한다")
    void shouldSyncPendingStatusOnly() {
        // given
        Document doc1 = createBlueRibbonDocument(1L, "레스토랑1");
        Document doc2 = createBlueRibbonDocument(2L, "레스토랑2");
        when(dynamicRepository.findBySyncStatus(CpType.BLUE_RIBBON, "PENDING")).thenReturn(List.of(doc1, doc2));

        when(blueRibbonConverter.getCpType()).thenReturn(CpType.BLUE_RIBBON);

        BlueRibbonRawData rawData1 = createBlueRibbonRawData(1L, "레스토랑1");
        BlueRibbonRawData rawData2 = createBlueRibbonRawData(2L, "레스토랑2");

        when(blueRibbonConverter.fromDocument(argThat(map -> map != null && Long.valueOf(1L).equals(map.get("_id")))))
                .thenReturn(rawData1);
        when(blueRibbonConverter.fromDocument(argThat(map -> map != null && Long.valueOf(2L).equals(map.get("_id")))))
                .thenReturn(rawData2);

        Restaurant restaurant1 = createRestaurant("레스토랑1", 1L);
        Restaurant restaurant2 = createRestaurant("레스토랑2", 2L);

        when(blueRibbonConverter.convert(rawData1)).thenReturn(restaurant1);
        when(blueRibbonConverter.convert(rawData2)).thenReturn(restaurant2);

        when(restaurantRepository.save(any(Restaurant.class))).thenAnswer(inv -> inv.getArgument(0));

        // when
        DataSetService.SyncSummary summary = dataSetService.syncPendingOnly(CpType.BLUE_RIBBON);

        // then
        assertThat(summary.totalCount()).isEqualTo(2);
        assertThat(summary.successCount()).isEqualTo(2);
        verify(restaurantRepository, times(2)).save(any(Restaurant.class));
    }

    @Test
    @DisplayName("변환 성공 시 상태를 PROCESSED로 업데이트해야 한다")
    void shouldUpdateStatusToProcessedOnSuccess() {
        // given
        Document doc = createBlueRibbonDocument(1L, "테스트 레스토랑");
        when(dynamicRepository.findBySyncStatus(CpType.BLUE_RIBBON, "PENDING")).thenReturn(List.of(doc));

        when(blueRibbonConverter.getCpType()).thenReturn(CpType.BLUE_RIBBON);

        BlueRibbonRawData rawData = createBlueRibbonRawData(1L, "테스트 레스토랑");
        when(blueRibbonConverter.fromDocument(anyMap())).thenReturn(rawData);

        Restaurant restaurant = createRestaurant("테스트 레스토랑", 1L);
        when(blueRibbonConverter.convert(rawData)).thenReturn(restaurant);

        when(restaurantRepository.save(any(Restaurant.class))).thenReturn(restaurant);

        // when
        dataSetService.syncByCpType(CpType.BLUE_RIBBON);

        // then
        verify(dynamicRepository).updateSyncStatus(CpType.BLUE_RIBBON, 1L, "PROCESSED");
    }

    @Test
    @DisplayName("변환 실패 시 상태를 FAILED로 업데이트해야 한다")
    void shouldUpdateStatusToFailedOnError() {
        // given
        Document doc = createBlueRibbonDocument(1L, "테스트 레스토랑");
        when(dynamicRepository.findBySyncStatus(CpType.BLUE_RIBBON, "PENDING")).thenReturn(List.of(doc));

        when(blueRibbonConverter.getCpType()).thenReturn(CpType.BLUE_RIBBON);
        when(blueRibbonConverter.fromDocument(anyMap())).thenThrow(new RuntimeException("Conversion error"));

        // when
        DataSetService.SyncSummary summary = dataSetService.syncByCpType(CpType.BLUE_RIBBON);

        // then
        assertThat(summary.totalCount()).isEqualTo(1);
        assertThat(summary.successCount()).isEqualTo(0);
        assertThat(summary.failureCount()).isEqualTo(1);
        verify(dynamicRepository).updateSyncStatus(CpType.BLUE_RIBBON, 1L, "FAILED");
    }

    @Test
    @DisplayName("빈 temp 컬렉션을 처리할 수 있어야 한다")
    void shouldHandleEmptyTempCollection() {
        // given
        when(dynamicRepository.findBySyncStatus(CpType.BLUE_RIBBON, "PENDING")).thenReturn(Collections.emptyList());
        when(blueRibbonConverter.getCpType()).thenReturn(CpType.BLUE_RIBBON);

        // when
        DataSetService.SyncSummary summary = dataSetService.syncByCpType(CpType.BLUE_RIBBON);

        // then
        assertThat(summary.totalCount()).isZero();
        assertThat(summary.successCount()).isZero();
        assertThat(summary.failureCount()).isZero();
        verify(restaurantRepository, never()).save(any());
    }

    @Test
    @DisplayName("올바른 동기화 상태를 반환해야 한다")
    void shouldReturnCorrectSyncStatus() {
        // given
        when(dynamicRepository.countBySyncStatus(CpType.BLUE_RIBBON, "PENDING")).thenReturn(5L);
        when(dynamicRepository.countBySyncStatus(CpType.BLUE_RIBBON, "PROCESSED")).thenReturn(10L);
        when(dynamicRepository.countBySyncStatus(CpType.BLUE_RIBBON, "FAILED")).thenReturn(2L);

        // when
        DataSetService.SyncStatus status = dataSetService.getSyncStatus(CpType.BLUE_RIBBON);

        // then
        assertThat(status.cpType()).isEqualTo(CpType.BLUE_RIBBON);
        assertThat(status.pendingCount()).isEqualTo(5L);
        assertThat(status.processedCount()).isEqualTo(10L);
        assertThat(status.failedCount()).isEqualTo(2L);
        assertThat(status.totalCount()).isEqualTo(17L);
    }

    @Test
    @DisplayName("모든 CP 타입의 데이터를 동기화할 수 있어야 한다")
    void shouldSyncAllCpTypes() {
        // given
        when(blueRibbonConverter.getCpType()).thenReturn(CpType.BLUE_RIBBON);
        when(sikSinConverter.getCpType()).thenReturn(CpType.SIK_SIN);
        when(michelinConverter.getCpType()).thenReturn(CpType.MICHELIN);

        when(dynamicRepository.findBySyncStatus(any(CpType.class), eq("PENDING"))).thenReturn(Collections.emptyList());

        // when
        Map<CpType, DataSetService.SyncSummary> summaries = dataSetService.syncAll();

        // then
        assertThat(summaries).hasSize(3);
        assertThat(summaries).containsKeys(CpType.BLUE_RIBBON, CpType.SIK_SIN, CpType.MICHELIN);

        // syncAll 완료 후 finalize 호출 확인
        verify(h3IndexRepository).finalizeSync();
        verify(detailRepository).finalizeSync();
    }

    // ========== 중복 감지 및 병합 관련 테스트 ==========

    @Test
    @DisplayName("신규 데이터 저장 시 Redis 캐시 데이터를 등록해야 한다")
    void shouldRegisterCacheDataOnNewInsert() {
        // given
        Document doc = createBlueRibbonDocument(1L, "신규 레스토랑");
        when(dynamicRepository.findBySyncStatus(CpType.BLUE_RIBBON, "PENDING")).thenReturn(List.of(doc));

        when(blueRibbonConverter.getCpType()).thenReturn(CpType.BLUE_RIBBON);

        BlueRibbonRawData rawData = createBlueRibbonRawData(1L, "신규 레스토랑");
        when(blueRibbonConverter.fromDocument(anyMap())).thenReturn(rawData);

        String restaurantId = UUID.randomUUID().toString();
        Restaurant restaurant = createRestaurantWithCoordinates("신규 레스토랑", 1L, 127.0, 37.5);
        restaurant = Restaurant.builder()
                .id(restaurantId)
                .name(restaurant.getName())
                .cpId(restaurant.getCpId())
                .address(restaurant.getAddress())
                .coordinates(restaurant.getCoordinates())
                .build();

        when(blueRibbonConverter.convert(rawData)).thenReturn(restaurant);
        when(duplicateDetector.findDuplicate(any(Restaurant.class))).thenReturn(Optional.empty());
        when(restaurantRepository.save(any(Restaurant.class))).thenReturn(restaurant);
        when(h3IndexGenerator.generateAtResolution(eq(37.5), eq(127.0), anyInt())).thenReturn("fake_h3_index");

        // when
        DataSetService.SyncSummary summary = dataSetService.syncByCpType(CpType.BLUE_RIBBON);

        // then
        assertThat(summary.insertCount()).isEqualTo(1);
        assertThat(summary.mergeCount()).isEqualTo(0);

        // Redis Geo 등록
        verify(geoRepository).addLocation(eq(restaurantId), eq(127.0), eq(37.5));
        // Detail Hash 저장 (:new finalize용 + live DuplicateDetector 조회용)
        verify(detailRepository).save(any(), eq(":new"));
        verify(detailRepository).save(any(), eq(""));
        // H3 SET 등록 (4개 해상도)
        verify(h3IndexRepository, times(4)).addToSet(anyInt(), eq("fake_h3_index"), eq(restaurantId), eq(":new"));
    }

    @Test
    @DisplayName("중복 감지 시 기존 데이터와 병합 후 저장해야 한다")
    void shouldMergeWithExistingDataWhenDuplicateDetected() {
        // given
        Document doc = createBlueRibbonDocument(1L, "중복 레스토랑");
        when(dynamicRepository.findBySyncStatus(CpType.BLUE_RIBBON, "PENDING")).thenReturn(List.of(doc));

        when(blueRibbonConverter.getCpType()).thenReturn(CpType.BLUE_RIBBON);

        BlueRibbonRawData rawData = createBlueRibbonRawData(1L, "중복 레스토랑");
        when(blueRibbonConverter.fromDocument(anyMap())).thenReturn(rawData);

        Restaurant incomingRestaurant = createRestaurantWithCoordinates("중복 레스토랑", 1L, 127.0, 37.5);
        when(blueRibbonConverter.convert(rawData)).thenReturn(incomingRestaurant);

        // 기존에 존재하는 레스토랑
        Restaurant existingRestaurant = Restaurant.builder()
                .id("existing-id")
                .name("기존 레스토랑")
                .address("서울시 강남구 테헤란로 100")
                .phone("02-1111-1111")
                .build();

        DuplicateDetector.DuplicateResult duplicateResult =
                new DuplicateDetector.DuplicateResult("existing-id", 0.85, 0.92);
        when(duplicateDetector.findDuplicate(any(Restaurant.class))).thenReturn(Optional.of(duplicateResult));
        when(restaurantRepository.findById("existing-id")).thenReturn(Optional.of(existingRestaurant));

        // 병합된 결과
        Restaurant mergedRestaurant = Restaurant.builder()
                .id("existing-id")
                .name("기존 레스토랑")
                .address("서울시 강남구 테헤란로 100")
                .phone("02-1111-1111")
                .cpId(Restaurant.CpId.builder().blueRibbonId(1L).build())
                .coordinates(new GeoJsonPoint(127.0, 37.5))
                .build();
        when(mergeDataService.merge(existingRestaurant, incomingRestaurant)).thenReturn(mergedRestaurant);
        when(restaurantRepository.save(mergedRestaurant)).thenReturn(mergedRestaurant);
        when(h3IndexGenerator.generateAtResolution(eq(37.5), eq(127.0), anyInt())).thenReturn("fake_h3");

        // when
        DataSetService.SyncSummary summary = dataSetService.syncByCpType(CpType.BLUE_RIBBON);

        // then
        assertThat(summary.insertCount()).isEqualTo(0);
        assertThat(summary.mergeCount()).isEqualTo(1);
        assertThat(summary.successCount()).isEqualTo(1);

        verify(mergeDataService).merge(existingRestaurant, incomingRestaurant);
        verify(restaurantRepository).save(mergedRestaurant);
        verify(geoRepository).addLocation(eq("existing-id"), eq(127.0), eq(37.5));
    }

    @Test
    @DisplayName("좌표가 없는 데이터는 중복 감지 없이 바로 저장해야 한다")
    void shouldSaveDirectlyWhenNoCoordinates() {
        // given
        Document doc = createBlueRibbonDocument(1L, "좌표없는 레스토랑");
        when(dynamicRepository.findBySyncStatus(CpType.BLUE_RIBBON, "PENDING")).thenReturn(List.of(doc));

        when(blueRibbonConverter.getCpType()).thenReturn(CpType.BLUE_RIBBON);

        BlueRibbonRawData rawData = createBlueRibbonRawData(1L, "좌표없는 레스토랑");
        when(blueRibbonConverter.fromDocument(anyMap())).thenReturn(rawData);

        // 좌표 없는 레스토랑
        Restaurant restaurant = createRestaurant("좌표없는 레스토랑", 1L);
        when(blueRibbonConverter.convert(rawData)).thenReturn(restaurant);
        when(restaurantRepository.save(any(Restaurant.class))).thenReturn(restaurant);

        // when
        DataSetService.SyncSummary summary = dataSetService.syncByCpType(CpType.BLUE_RIBBON);

        // then
        assertThat(summary.successCount()).isEqualTo(1);
        assertThat(summary.insertCount()).isEqualTo(1);

        // 중복 감지 호출 안 됨
        verify(duplicateDetector, never()).findDuplicate(any());
        // Redis Geo 등록 안 됨
        verify(geoRepository, never()).addLocation(anyString(), anyDouble(), anyDouble());
        // 바로 저장
        verify(restaurantRepository).save(any(Restaurant.class));
    }

    @Test
    @DisplayName("SyncSummary에 insertCount와 mergeCount가 정확히 집계되어야 한다")
    void shouldCountInsertAndMergeCorrectly() {
        // given: 3개 데이터 - 1개 신규, 1개 중복, 1개 좌표없음
        Document doc1 = createBlueRibbonDocument(1L, "신규");
        Document doc2 = createBlueRibbonDocument(2L, "중복");
        Document doc3 = createBlueRibbonDocument(3L, "좌표없음");

        when(dynamicRepository.findBySyncStatus(CpType.BLUE_RIBBON, "PENDING"))
                .thenReturn(List.of(doc1, doc2, doc3));

        when(blueRibbonConverter.getCpType()).thenReturn(CpType.BLUE_RIBBON);

        // 각각의 raw data
        BlueRibbonRawData rawData1 = createBlueRibbonRawData(1L, "신규");
        BlueRibbonRawData rawData2 = createBlueRibbonRawData(2L, "중복");
        BlueRibbonRawData rawData3 = createBlueRibbonRawData(3L, "좌표없음");

        when(blueRibbonConverter.fromDocument(argThat(map -> map != null && Long.valueOf(1L).equals(map.get("_id")))))
                .thenReturn(rawData1);
        when(blueRibbonConverter.fromDocument(argThat(map -> map != null && Long.valueOf(2L).equals(map.get("_id")))))
                .thenReturn(rawData2);
        when(blueRibbonConverter.fromDocument(argThat(map -> map != null && Long.valueOf(3L).equals(map.get("_id")))))
                .thenReturn(rawData3);

        // 레스토랑 변환
        Restaurant restaurant1 = createRestaurantWithCoordinates("신규", 1L, 127.0, 37.5);
        Restaurant restaurant2 = createRestaurantWithCoordinates("중복", 2L, 127.1, 37.6);
        Restaurant restaurant3 = createRestaurant("좌표없음", 3L); // 좌표 없음

        when(blueRibbonConverter.convert(rawData1)).thenReturn(restaurant1);
        when(blueRibbonConverter.convert(rawData2)).thenReturn(restaurant2);
        when(blueRibbonConverter.convert(rawData3)).thenReturn(restaurant3);

        // 중복 감지 결과
        when(duplicateDetector.findDuplicate(restaurant1)).thenReturn(Optional.empty()); // 신규
        Restaurant existingForDoc2 = Restaurant.builder().id("existing-2").name("기존2").build();
        when(duplicateDetector.findDuplicate(restaurant2))
                .thenReturn(Optional.of(new DuplicateDetector.DuplicateResult("existing-2", 0.9, 0.95)));
        when(restaurantRepository.findById("existing-2")).thenReturn(Optional.of(existingForDoc2));

        // 병합 결과
        Restaurant merged2 = Restaurant.builder()
                .id("existing-2")
                .name("기존2")
                .cpId(Restaurant.CpId.builder().blueRibbonId(2L).build())
                .coordinates(new GeoJsonPoint(127.1, 37.6))
                .build();
        when(mergeDataService.merge(existingForDoc2, restaurant2)).thenReturn(merged2);

        when(restaurantRepository.save(any(Restaurant.class))).thenAnswer(inv -> inv.getArgument(0));
        when(h3IndexGenerator.generateAtResolution(anyDouble(), anyDouble(), anyInt())).thenReturn("fake_h3");

        // when
        DataSetService.SyncSummary summary = dataSetService.syncByCpType(CpType.BLUE_RIBBON);

        // then
        assertThat(summary.totalCount()).isEqualTo(3);
        assertThat(summary.successCount()).isEqualTo(3);
        assertThat(summary.insertCount()).isEqualTo(2); // 신규 + 좌표없음
        assertThat(summary.mergeCount()).isEqualTo(1);  // 중복
        assertThat(summary.failureCount()).isEqualTo(0);
    }

    private Document createBlueRibbonDocument(Long id, String name) {
        Document doc = new Document();
        doc.put("_id", id);
        doc.put("headerInfo", Map.of("nameKR", name, "ribbonType", "3"));
        doc.put("defaultInfo", Map.of("phone", "02-1234-5678"));
        doc.put("juso", Map.of("roadAddrPart1", "서울시 강남구 테헤란로 123", "siNm", "서울"));
        doc.put("gps", Map.of("latitude", 37.5, "longitude", 127.0));
        doc.put("syncStatus", "PENDING");
        return doc;
    }

    private BlueRibbonRawData createBlueRibbonRawData(Long id, String name) {
        return new BlueRibbonRawData(
                id,
                new BlueRibbonRawData.HeaderInfo(name, "3"),
                new BlueRibbonRawData.DefaultInfo("02-1234-5678", null, null),
                new BlueRibbonRawData.Juso("서울시 강남구 테헤란로 123", null, "서울"),
                new BlueRibbonRawData.Gps(37.5, 127.0),
                null,
                null
        );
    }

    private Restaurant createRestaurant(String name, Long blueRibbonId) {
        return Restaurant.builder()
                .id(UUID.randomUUID().toString())
                .name(name)
                .cpId(Restaurant.CpId.builder().blueRibbonId(blueRibbonId).build())
                .address("서울시 강남구 테헤란로 123")
                .build();
    }

    private Restaurant createRestaurantWithCoordinates(String name, Long blueRibbonId, double lng, double lat) {
        return Restaurant.builder()
                .id(UUID.randomUUID().toString())
                .name(name)
                .cpId(Restaurant.CpId.builder().blueRibbonId(blueRibbonId).build())
                .address("서울시 강남구 테헤란로 123")
                .coordinates(new GeoJsonPoint(lng, lat))
                .build();
    }
}
