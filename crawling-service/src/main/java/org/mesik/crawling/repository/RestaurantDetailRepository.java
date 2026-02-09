package org.mesik.crawling.repository;

import org.mesik.crawling.domain.dto.RestaurantDetailInfo;

import java.util.List;
import java.util.Optional;

public interface RestaurantDetailRepository {

    /**
     * 레스토랑 상세 정보를 Redis Hash에 저장
     *
     * @param detailInfo 저장할 상세 정보
     * @param suffix     키 접미사 (":new" 또는 "")
     */
    void save(RestaurantDetailInfo detailInfo, String suffix);

    /**
     * ID로 상세 정보 조회
     *
     * @param restaurantId 레스토랑 ID
     * @return 상세 정보 (없으면 empty)
     */
    Optional<RestaurantDetailInfo> findById(String restaurantId);

    /**
     * 여러 ID로 상세 정보 일괄 조회 (Pipeline 사용)
     *
     * @param restaurantIds 레스토랑 ID 목록
     * @return 상세 정보 목록
     */
    List<RestaurantDetailInfo> findByIds(List<String> restaurantIds);

    /**
     * 상세 정보 삭제
     *
     * @param restaurantId 레스토랑 ID
     */
    void delete(String restaurantId);

    /**
     * 모든 상세 정보 삭제
     */
    void clearAll();

    /**
     * :new 접미사 키들을 본키로 RENAME하고, 고아 키를 정리
     */
    void finalizeSync();
}
