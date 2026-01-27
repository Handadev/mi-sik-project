package org.mesik.user.service;

import org.mesik.user.dto.response.FavoriteDTO;
import org.mesik.user.dto.response.FavoriteListResponse;
import reactor.core.publisher.Mono;

public interface FavoriteService {

    /**
     * 즐겨찾기 추가
     * - 이미 존재하면 무시 (멱등성 보장)
     * - 최대 100개 제한
     */
    Mono<Void> addFavorite(Long userId, String restaurantId);

    /**
     * 즐겨찾기 삭제
     * - 존재하지 않아도 에러 없이 완료 (멱등성 보장)
     */
    Mono<Void> removeFavorite(Long userId, String restaurantId);

    /**
     * 즐겨찾기 목록 조회 (페이지네이션)
     */
    Mono<FavoriteListResponse> getFavorites(Long userId, int page, int size);

    /**
     * 즐겨찾기 여부 확인
     */
    Mono<Boolean> isFavorite(Long userId, String restaurantId);

    /**
     * 사용자의 즐겨찾기 개수 조회
     */
    Mono<Long> getFavoriteCount(Long userId);
}
