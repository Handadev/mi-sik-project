package org.mesik.restaurant.repository;

import org.mesik.restaurant.domain.document.Restaurant;
import org.mesik.restaurant.dto.request.SearchRequest;
import org.mesik.restaurant.dto.response.CategoryResponse;
import org.mesik.restaurant.dto.response.MainCategoryResponse;
import org.springframework.data.domain.Pageable;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public interface RestaurantCustomRepository {

    Flux<Restaurant> searchByKeyword(String keyword, Pageable pageable);

    Flux<Restaurant> searchWithFilters(SearchRequest request, Pageable pageable);

    Flux<Restaurant> findPopular(Pageable pageable);

    Flux<Restaurant> findPopularSorted(Pageable pageable);

    Mono<List<CategoryResponse.CategoryItem>> findAllCategories();

    Mono<List<MainCategoryResponse.MainCategoryItem>> findAllMainCategories();

    Mono<Long> countByKeyword(String keyword);

    Mono<Long> countWithFilters(SearchRequest request);

    Mono<Long> countAll();

    Mono<Boolean> updateRating(String restaurantId, double avgRating, long reviewCount);
}
