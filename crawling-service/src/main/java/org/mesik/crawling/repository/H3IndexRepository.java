package org.mesik.crawling.repository;

import java.util.List;
import java.util.Set;

public interface H3IndexRepository {

    /**
     * H3 SET에 레스토랑 ID를 추가
     *
     * @param resolution   H3 해상도 (5-8)
     * @param h3Index      H3 셀 주소
     * @param restaurantId 레스토랑 ID
     * @param suffix       키 접미사 (":new" 또는 "")
     */
    void addToSet(int resolution, String h3Index, String restaurantId, String suffix);

    /**
     * H3 SET의 모든 레스토랑 ID 조회
     *
     * @param resolution H3 해상도
     * @param h3Index    H3 셀 주소
     * @return 레스토랑 ID 집합
     */
    Set<String> getMembers(int resolution, String h3Index);

    /**
     * :new 접미사 키들을 본키로 RENAME
     * 고아 키(이전 sync 때 있었지만 새로운 sync에 없는 키) 정리
     */
    void finalizeSync();

    /**
     * 모든 H3 인덱스 키 삭제
     */
    void clearAll();

    /**
     * :new 접미사가 붙은 모든 H3 키 목록 조회
     *
     * @return :new 키 목록
     */
    Set<String> findAllNewKeys();

    /**
     * 기존(본키) H3 키 목록 조회
     *
     * @return 본키 목록
     */
    Set<String> findAllCurrentKeys();
}
