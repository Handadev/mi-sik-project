package org.mesik.crawling.repository;

import org.mesik.crawling.domain.dto.RestaurantMarkerInfo;

import java.util.List;
import java.util.Optional;

public interface RestaurantMarkerRepository {

    /**
     * 마커 정보를 Redis Hash에 저장
     *
     * @param markerInfo 저장할 마커 정보
     */
    void save(RestaurantMarkerInfo markerInfo);

    /**
     * ID로 마커 정보 조회
     *
     * @param restaurantId 레스토랑 ID
     * @return 마커 정보 (없으면 empty)
     */
    Optional<RestaurantMarkerInfo> findById(String restaurantId);

    /**
     * 여러 ID로 마커 정보 일괄 조회 (Pipeline 사용)
     *
     * @param restaurantIds 레스토랑 ID 목록
     * @return 마커 정보 목록
     */
    List<RestaurantMarkerInfo> findByIds(List<String> restaurantIds);

    /**
     * 마커 정보 삭제
     *
     * @param restaurantId 레스토랑 ID
     */
    void delete(String restaurantId);

    /**
     * 모든 마커 정보 삭제
     */
    void clearAll();
}
