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
import org.mesik.crawling.repository.RestaurantRepository;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Map;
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
        dataSetService = new DataSetServiceImpl(dynamicRepository, restaurantRepository, converters);
    }

    @Test
    @DisplayName("블루리본 데이터를 restaurant 컬렉션으로 동기화할 수 있어야 한다")
    void shouldSyncBlueRibbonDataToRestaurantCollection() {
        // given
        Document doc = createBlueRibbonDocument(1L, "테스트 레스토랑");
        when(dynamicRepository.findByStatus(CpType.BLUE_RIBBON, "PENDING")).thenReturn(List.of(doc));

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
        verify(dynamicRepository).updateStatus(CpType.BLUE_RIBBON, 1L, "PROCESSED");
    }

    @Test
    @DisplayName("PENDING 상태의 데이터만 동기화해야 한다")
    void shouldSyncPendingStatusOnly() {
        // given
        Document doc1 = createBlueRibbonDocument(1L, "레스토랑1");
        Document doc2 = createBlueRibbonDocument(2L, "레스토랑2");
        when(dynamicRepository.findByStatus(CpType.BLUE_RIBBON, "PENDING")).thenReturn(List.of(doc1, doc2));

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
        when(dynamicRepository.findByStatus(CpType.BLUE_RIBBON, "PENDING")).thenReturn(List.of(doc));

        when(blueRibbonConverter.getCpType()).thenReturn(CpType.BLUE_RIBBON);

        BlueRibbonRawData rawData = createBlueRibbonRawData(1L, "테스트 레스토랑");
        when(blueRibbonConverter.fromDocument(anyMap())).thenReturn(rawData);

        Restaurant restaurant = createRestaurant("테스트 레스토랑", 1L);
        when(blueRibbonConverter.convert(rawData)).thenReturn(restaurant);

        when(restaurantRepository.save(any(Restaurant.class))).thenReturn(restaurant);

        // when
        dataSetService.syncByCpType(CpType.BLUE_RIBBON);

        // then
        verify(dynamicRepository).updateStatus(CpType.BLUE_RIBBON, 1L, "PROCESSED");
    }

    @Test
    @DisplayName("변환 실패 시 상태를 FAILED로 업데이트해야 한다")
    void shouldUpdateStatusToFailedOnError() {
        // given
        Document doc = createBlueRibbonDocument(1L, "테스트 레스토랑");
        when(dynamicRepository.findByStatus(CpType.BLUE_RIBBON, "PENDING")).thenReturn(List.of(doc));

        when(blueRibbonConverter.getCpType()).thenReturn(CpType.BLUE_RIBBON);
        when(blueRibbonConverter.fromDocument(anyMap())).thenThrow(new RuntimeException("Conversion error"));

        // when
        DataSetService.SyncSummary summary = dataSetService.syncByCpType(CpType.BLUE_RIBBON);

        // then
        assertThat(summary.totalCount()).isEqualTo(1);
        assertThat(summary.successCount()).isEqualTo(0);
        assertThat(summary.failureCount()).isEqualTo(1);
        verify(dynamicRepository).updateStatus(CpType.BLUE_RIBBON, 1L, "FAILED");
    }

    @Test
    @DisplayName("빈 temp 컬렉션을 처리할 수 있어야 한다")
    void shouldHandleEmptyTempCollection() {
        // given
        when(dynamicRepository.findByStatus(CpType.BLUE_RIBBON, "PENDING")).thenReturn(Collections.emptyList());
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
        when(dynamicRepository.countByStatus(CpType.BLUE_RIBBON, "PENDING")).thenReturn(5L);
        when(dynamicRepository.countByStatus(CpType.BLUE_RIBBON, "PROCESSED")).thenReturn(10L);
        when(dynamicRepository.countByStatus(CpType.BLUE_RIBBON, "FAILED")).thenReturn(2L);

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

        when(dynamicRepository.findByStatus(any(CpType.class), eq("PENDING"))).thenReturn(Collections.emptyList());

        // when
        Map<CpType, DataSetService.SyncSummary> summaries = dataSetService.syncAll();

        // then
        assertThat(summaries).hasSize(3);
        assertThat(summaries).containsKeys(CpType.BLUE_RIBBON, CpType.SIK_SIN, CpType.MICHELIN);
    }

    private Document createBlueRibbonDocument(Long id, String name) {
        Document doc = new Document();
        doc.put("_id", id);
        doc.put("headerInfo", Map.of("nameKR", name, "ribbonType", "3"));
        doc.put("defaultInfo", Map.of("phone", "02-1234-5678"));
        doc.put("juso", Map.of("roadAddrPart1", "서울시 강남구 테헤란로 123", "siNm", "서울"));
        doc.put("gps", Map.of("latitude", 37.5, "longitude", 127.0));
        doc.put("status", "PENDING");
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
}
