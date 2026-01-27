package org.mesik.crawling.repository;

import java.util.List;

public interface RestaurantGeoRepository {

    /**
     * 레스토랑 위치를 Redis Geo에 추가
     *
     * @param restaurantId 레스토랑 ID
     * @param longitude 경도
     * @param latitude 위도
     */
    void addLocation(String restaurantId, double longitude, double latitude);

    /**
     * 지정된 좌표 반경 내의 레스토랑 ID 목록 조회
     *
     * @param longitude 경도
     * @param latitude 위도
     * @param radiusMeters 반경 (미터)
     * @return 반경 내 레스토랑 ID 목록
     */
    List<String> findNearby(double longitude, double latitude, double radiusMeters);

    /**
     * 레스토랑 위치를 Redis Geo에서 제거
     *
     * @param restaurantId 레스토랑 ID
     */
    void removeLocation(String restaurantId);

    /**
     * 모든 레스토랑 위치 정보 삭제
     */
    void clearAll();
}
