package org.mesik.restaurant.repository;

import org.mesik.restaurant.domain.document.Restaurant;
import org.mesik.restaurant.dto.request.NearbySearchRequest;
import org.mesik.restaurant.dto.request.SearchRequest;
import org.mesik.restaurant.dto.response.CategoryResponse;
import org.mesik.restaurant.dto.response.MainCategoryResponse;
import org.mesik.restaurant.dto.response.RestaurantListWithCount;
import org.mesik.restaurant.dto.response.RestaurantWithDistance;
import org.springframework.data.domain.Pageable;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public interface RestaurantCustomRepository {

    Flux<Restaurant> findNearby(double longitude, double latitude, double maxDistanceMeters, Pageable pageable);

    Flux<RestaurantWithDistance> findNearbyWithDistance(NearbySearchRequest request, Pageable pageable);

    /**
     * $facet 쿼리로 근처 레스토랑 목록과 총 개수를 함께 조회합니다.
     * 단일 쿼리로 데이터와 카운트를 모두 가져와 성능을 최적화합니다.
     *
     * @param request  검색 요청
     * @param pageable 페이지 정보
     * @return 레스토랑 목록과 총 개수
     */
    Mono<RestaurantListWithCount> findNearbyWithCount(NearbySearchRequest request, Pageable pageable);

    Flux<Restaurant> searchByKeyword(String keyword, Pageable pageable);

    Flux<Restaurant> searchWithFilters(SearchRequest request, Pageable pageable);

    Flux<Restaurant> findPopular(Pageable pageable);

    Flux<Restaurant> findPopularSorted(Pageable pageable);

    Mono<List<CategoryResponse.CategoryItem>> findAllCategories();

    Mono<List<MainCategoryResponse.MainCategoryItem>> findAllMainCategories();

    Mono<Long> countNearby(double longitude, double latitude, double maxDistanceMeters);

    Mono<Long> countNearbyWithFilters(NearbySearchRequest request);

    Mono<Long> countByKeyword(String keyword);

    Mono<Long> countWithFilters(SearchRequest request);

    Mono<Long> countAll();

    Mono<Boolean> updateRating(String restaurantId, double avgRating, long reviewCount);
}
