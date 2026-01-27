package org.mesik.crawling.service;

import org.mesik.crawling.domain.entity.Restaurant;

import java.util.List;

/**
 * 레스토랑 데이터 병합 서비스
 * Null-fill 전략을 사용하여 여러 CP(Content Provider) 데이터를 통합
 */
public interface MergeDataService {

    /**
     * 두 레스토랑 데이터를 Null-fill 전략으로 병합
     * @param existing 기존 레스토랑
     * @param incoming 새로 들어온 레스토랑
     * @return 병합된 레스토랑
     */
    Restaurant merge(Restaurant existing, Restaurant incoming);

    /**
     * 여러 레스토랑 데이터를 하나로 병합
     * @param restaurants 병합할 레스토랑 목록
     * @return 병합된 레스토랑
     */
    Restaurant mergeAll(List<Restaurant> restaurants);

    /**
     * foodTypes 합집합 병합
     * @param existing 기존 foodTypes
     * @param incoming 새로운 foodTypes
     * @return 합집합으로 병합된 foodTypes (중복 제거)
     */
    List<String> mergeFoodTypes(List<String> existing, List<String> incoming);
}
