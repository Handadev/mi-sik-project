package org.mesik.crawling.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.crawling.domain.CpType;
import org.mesik.crawling.service.DataSetService;
import org.mesik.crawling.service.DataSetService.SyncStatus;
import org.mesik.crawling.service.DataSetService.SyncSummary;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("DataSetController 테스트")
class DataSetControllerTest {

    @Mock
    private DataSetService dataSetService;

    private DataSetController controller;

    @BeforeEach
    void setUp() {
        controller = new DataSetController(dataSetService);
    }

    @Test
    @DisplayName("POST /api/v1/dataset/sync/blue-ribbon - 블루리본 동기화")
    void shouldSyncBlueRibbon() {
        // given
        LocalDateTime now = LocalDateTime.now();
        SyncSummary summary = new SyncSummary(CpType.BLUE_RIBBON, 10, 8, 2, now, now.plusSeconds(5));
        when(dataSetService.syncByCpType(CpType.BLUE_RIBBON)).thenReturn(summary);

        // when
        ResponseEntity<SyncSummary> response = controller.syncBlueRibbon();

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().cpType()).isEqualTo(CpType.BLUE_RIBBON);
        assertThat(response.getBody().totalCount()).isEqualTo(10);
        assertThat(response.getBody().successCount()).isEqualTo(8);
        assertThat(response.getBody().failureCount()).isEqualTo(2);
    }

    @Test
    @DisplayName("POST /api/v1/dataset/sync/sik-sin - 식신 동기화")
    void shouldSyncSikSin() {
        // given
        LocalDateTime now = LocalDateTime.now();
        SyncSummary summary = new SyncSummary(CpType.SIK_SIN, 20, 18, 2, now, now.plusSeconds(10));
        when(dataSetService.syncByCpType(CpType.SIK_SIN)).thenReturn(summary);

        // when
        ResponseEntity<SyncSummary> response = controller.syncSikSin();

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().cpType()).isEqualTo(CpType.SIK_SIN);
        assertThat(response.getBody().totalCount()).isEqualTo(20);
    }

    @Test
    @DisplayName("POST /api/v1/dataset/sync/michelin - 미슐랭 동기화")
    void shouldSyncMichelin() {
        // given
        LocalDateTime now = LocalDateTime.now();
        SyncSummary summary = new SyncSummary(CpType.MICHELIN, 5, 5, 0, now, now.plusSeconds(3));
        when(dataSetService.syncByCpType(CpType.MICHELIN)).thenReturn(summary);

        // when
        ResponseEntity<SyncSummary> response = controller.syncMichelin();

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().cpType()).isEqualTo(CpType.MICHELIN);
        assertThat(response.getBody().totalCount()).isEqualTo(5);
    }

    @Test
    @DisplayName("POST /api/v1/dataset/sync/all - 전체 동기화")
    void shouldSyncAll() {
        // given
        LocalDateTime now = LocalDateTime.now();
        Map<CpType, SyncSummary> summaries = Map.of(
                CpType.BLUE_RIBBON, new SyncSummary(CpType.BLUE_RIBBON, 10, 10, 0, now, now.plusSeconds(5)),
                CpType.SIK_SIN, new SyncSummary(CpType.SIK_SIN, 20, 18, 2, now, now.plusSeconds(10)),
                CpType.MICHELIN, new SyncSummary(CpType.MICHELIN, 5, 5, 0, now, now.plusSeconds(3))
        );
        when(dataSetService.syncAll()).thenReturn(summaries);

        // when
        ResponseEntity<Map<CpType, SyncSummary>> response = controller.syncAll();

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody()).containsKeys(CpType.BLUE_RIBBON, CpType.SIK_SIN, CpType.MICHELIN);
    }

    @Test
    @DisplayName("POST /api/v1/dataset/sync/blue-ribbon/pending - PENDING만 동기화")
    void shouldSyncPendingOnly() {
        // given
        LocalDateTime now = LocalDateTime.now();
        SyncSummary summary = new SyncSummary(CpType.BLUE_RIBBON, 5, 5, 0, now, now.plusSeconds(2));
        when(dataSetService.syncPendingOnly(CpType.BLUE_RIBBON)).thenReturn(summary);

        // when
        ResponseEntity<SyncSummary> response = controller.syncBlueRibbonPending();

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().cpType()).isEqualTo(CpType.BLUE_RIBBON);
        assertThat(response.getBody().totalCount()).isEqualTo(5);
    }

    @Test
    @DisplayName("GET /api/v1/dataset/status/blue-ribbon - 상태 조회")
    void shouldGetSyncStatus() {
        // given
        SyncStatus status = new SyncStatus(CpType.BLUE_RIBBON, 5, 10, 2);
        when(dataSetService.getSyncStatus(CpType.BLUE_RIBBON)).thenReturn(status);

        // when
        ResponseEntity<SyncStatus> response = controller.getBlueRibbonStatus();

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().cpType()).isEqualTo(CpType.BLUE_RIBBON);
        assertThat(response.getBody().pendingCount()).isEqualTo(5);
        assertThat(response.getBody().processedCount()).isEqualTo(10);
        assertThat(response.getBody().failedCount()).isEqualTo(2);
        assertThat(response.getBody().totalCount()).isEqualTo(17);
    }

    @Test
    @DisplayName("GET /api/v1/dataset/status/sik-sin - 식신 상태 조회")
    void shouldGetSikSinStatus() {
        // given
        SyncStatus status = new SyncStatus(CpType.SIK_SIN, 0, 20, 0);
        when(dataSetService.getSyncStatus(CpType.SIK_SIN)).thenReturn(status);

        // when
        ResponseEntity<SyncStatus> response = controller.getSikSinStatus();

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().cpType()).isEqualTo(CpType.SIK_SIN);
    }

    @Test
    @DisplayName("GET /api/v1/dataset/status/michelin - 미슐랭 상태 조회")
    void shouldGetMichelinStatus() {
        // given
        SyncStatus status = new SyncStatus(CpType.MICHELIN, 3, 15, 1);
        when(dataSetService.getSyncStatus(CpType.MICHELIN)).thenReturn(status);

        // when
        ResponseEntity<SyncStatus> response = controller.getMichelinStatus();

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().cpType()).isEqualTo(CpType.MICHELIN);
    }
}
