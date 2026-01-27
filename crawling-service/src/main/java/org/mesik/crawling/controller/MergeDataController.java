package org.mesik.crawling.controller;

import lombok.RequiredArgsConstructor;
import org.mesik.crawling.domain.dto.MergeRequest;
import org.mesik.crawling.domain.entity.Restaurant;
import org.mesik.crawling.service.MergeDataService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 레스토랑 데이터 병합 API 컨트롤러
 */
@RestController
@RequestMapping("/api/v1/crawling/merge")
@RequiredArgsConstructor
public class MergeDataController {

    private final MergeDataService mergeDataService;

    /**
     * 두 레스토랑 데이터를 병합
     * POST /api/v1/crawling/merge
     *
     * @param request 병합 요청 (existing, incoming)
     * @return 병합된 레스토랑
     */
    @PostMapping
    public ResponseEntity<Restaurant> merge(@RequestBody MergeRequest request) {
        Restaurant merged = mergeDataService.merge(request.existing(), request.incoming());
        return ResponseEntity.ok(merged);
    }

    /**
     * 여러 레스토랑 데이터를 배치 병합
     * POST /api/v1/crawling/merge/batch
     *
     * @param restaurants 병합할 레스토랑 목록
     * @return 병합된 레스토랑
     */
    @PostMapping("/batch")
    public ResponseEntity<Restaurant> mergeBatch(@RequestBody List<Restaurant> restaurants) {
        Restaurant merged = mergeDataService.mergeAll(restaurants);
        if (merged == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(merged);
    }
}
