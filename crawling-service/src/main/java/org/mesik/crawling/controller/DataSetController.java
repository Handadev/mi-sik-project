package org.mesik.crawling.controller;

import lombok.RequiredArgsConstructor;
import org.mesik.crawling.domain.CpType;
import org.mesik.crawling.service.DataSetService;
import org.mesik.crawling.service.DataSetService.SyncStatus;
import org.mesik.crawling.service.DataSetService.SyncSummary;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/dataset")
@RequiredArgsConstructor
public class DataSetController {

    private final DataSetService dataSetService;

    @PostMapping("/sync/blue-ribbon")
    public ResponseEntity<SyncSummary> syncBlueRibbon() {
        SyncSummary summary = dataSetService.syncByCpType(CpType.BLUE_RIBBON);
        return ResponseEntity.ok(summary);
    }

    @PostMapping("/sync/sik-sin")
    public ResponseEntity<SyncSummary> syncSikSin() {
        SyncSummary summary = dataSetService.syncByCpType(CpType.SIK_SIN);
        return ResponseEntity.ok(summary);
    }

    @PostMapping("/sync/michelin")
    public ResponseEntity<SyncSummary> syncMichelin() {
        SyncSummary summary = dataSetService.syncByCpType(CpType.MICHELIN);
        return ResponseEntity.ok(summary);
    }

    @PostMapping("/sync/all")
    public ResponseEntity<Map<CpType, SyncSummary>> syncAll() {
        Map<CpType, SyncSummary> summaries = dataSetService.syncAll();
        return ResponseEntity.ok(summaries);
    }

    @PostMapping("/sync/blue-ribbon/pending")
    public ResponseEntity<SyncSummary> syncBlueRibbonPending() {
        SyncSummary summary = dataSetService.syncPendingOnly(CpType.BLUE_RIBBON);
        return ResponseEntity.ok(summary);
    }

    @PostMapping("/sync/sik-sin/pending")
    public ResponseEntity<SyncSummary> syncSikSinPending() {
        SyncSummary summary = dataSetService.syncPendingOnly(CpType.SIK_SIN);
        return ResponseEntity.ok(summary);
    }

    @PostMapping("/sync/michelin/pending")
    public ResponseEntity<SyncSummary> syncMichelinPending() {
        SyncSummary summary = dataSetService.syncPendingOnly(CpType.MICHELIN);
        return ResponseEntity.ok(summary);
    }

    @GetMapping("/status/blue-ribbon")
    public ResponseEntity<SyncStatus> getBlueRibbonStatus() {
        SyncStatus status = dataSetService.getSyncStatus(CpType.BLUE_RIBBON);
        return ResponseEntity.ok(status);
    }

    @GetMapping("/status/sik-sin")
    public ResponseEntity<SyncStatus> getSikSinStatus() {
        SyncStatus status = dataSetService.getSyncStatus(CpType.SIK_SIN);
        return ResponseEntity.ok(status);
    }

    @GetMapping("/status/michelin")
    public ResponseEntity<SyncStatus> getMichelinStatus() {
        SyncStatus status = dataSetService.getSyncStatus(CpType.MICHELIN);
        return ResponseEntity.ok(status);
    }
}
