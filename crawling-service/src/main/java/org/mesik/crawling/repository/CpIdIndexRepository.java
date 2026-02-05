package org.mesik.crawling.repository;

import org.mesik.crawling.domain.dto.RestaurantMarkerInfo;

import java.util.Optional;

public interface CpIdIndexRepository {

    /**
     * 마커 정보의 CP ID들을 인덱스에 저장
     *
     * @param markerInfo 저장할 마커 정보
     */
    void saveIndex(RestaurantMarkerInfo markerInfo);

    /**
     * CP ID로 기존 레스토랑 ID 조회
     * 조회 우선순위: blueRibbonId > sikSinId > michelinId
     *
     * @param blueRibbonId 블루리본 ID (nullable)
     * @param sikSinId 식신 ID (nullable)
     * @param michelinId 미슐랭 ID (nullable)
     * @return 매칭되는 레스토랑 ID (없으면 empty)
     */
    Optional<String> findByCpIds(Long blueRibbonId, Long sikSinId, Long michelinId);

    /**
     * 마커 정보의 CP ID들을 인덱스에서 삭제
     *
     * @param markerInfo 삭제할 마커 정보
     */
    void deleteIndex(RestaurantMarkerInfo markerInfo);

    /**
     * 모든 CP ID 인덱스 삭제
     */
    void clearAll();
}
