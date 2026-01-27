package org.mesik.crawling.service;

import org.mesik.crawling.domain.dto.BulkWriteResult;
import org.mesik.crawling.domain.entity.Restaurant;

import java.util.List;

/**
 * MongoDB Bulk Write 배치 처리 서비스
 */
public interface BulkWriteService {

    /**
     * 레스토랑 목록을 배치로 upsert
     * @param restaurants 저장할 레스토랑 목록
     * @param collectionName 대상 컬렉션명
     * @return BulkWriteResult 결과
     */
    BulkWriteResult bulkUpsert(List<Restaurant> restaurants, String collectionName);

    /**
     * 레스토랑 목록을 기본 컬렉션에 배치 upsert
     * @param restaurants 저장할 레스토랑 목록
     * @return BulkWriteResult 결과
     */
    BulkWriteResult bulkUpsert(List<Restaurant> restaurants);

    /**
     * 배치 크기 설정 (기본값: 1000)
     * @return 배치 크기
     */
    int getBatchSize();
}
