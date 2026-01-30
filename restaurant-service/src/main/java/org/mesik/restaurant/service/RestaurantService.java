package org.mesik.restaurant.service;

import lombok.RequiredArgsConstructor;
import org.mesik.restaurant.domain.document.Restaurant;
import org.mesik.restaurant.dto.request.NearbySearchRequest;
import org.mesik.restaurant.dto.request.PopularRequest;
import org.mesik.restaurant.dto.request.SearchRequest;
import org.mesik.restaurant.dto.response.CategoryResponse;
import org.mesik.restaurant.dto.response.MainCategoryResponse;
import org.mesik.restaurant.dto.response.PageInfo;
import org.mesik.restaurant.dto.response.RestaurantListResponse;
import org.mesik.restaurant.dto.response.RestaurantResponse;
import org.mesik.restaurant.dto.response.RestaurantWithDistance;
import org.mesik.restaurant.exception.BusinessException;
import org.mesik.restaurant.exception.ErrorCode;
import org.mesik.restaurant.repository.RestaurantCustomRepository;
import org.mesik.restaurant.repository.RestaurantRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final RestaurantCustomRepository restaurantCustomRepository;

    public Mono<Restaurant> findById(String id) {
        return restaurantRepository.findById(id)
                .switchIfEmpty(Mono.error(new BusinessException(ErrorCode.RESTAURANT_NOT_FOUND)));
    }

    public Mono<RestaurantListResponse> findNearby(NearbySearchRequest request) {
        Pageable pageable = PageRequest.of(request.page(), request.size());

        Mono<List<RestaurantResponse>> contentMono = restaurantCustomRepository
                .findNearbyWithDistance(request, pageable)
                .map(rwd -> RestaurantResponse.from(rwd.restaurant(), rwd.distance()))
                .collectList();

        Mono<Long> countMono = restaurantCustomRepository.countNearbyWithFilters(request);

        return Mono.zip(contentMono, countMono)
                .map(tuple -> {
                    List<RestaurantResponse> content = tuple.getT1();
                    Long totalElements = tuple.getT2();
                    PageInfo pageInfo = PageInfo.of(request.page(), request.size(), totalElements);
                    return RestaurantListResponse.of(content, pageInfo);
                });
    }

    public Mono<RestaurantListResponse> search(SearchRequest request) {
        Pageable pageable = PageRequest.of(request.page(), request.size());

        Mono<List<RestaurantResponse>> contentMono = restaurantCustomRepository
                .searchWithFilters(request, pageable)
                .map(RestaurantResponse::from)
                .collectList();

        Mono<Long> countMono = restaurantCustomRepository.countWithFilters(request);

        return Mono.zip(contentMono, countMono)
                .map(tuple -> {
                    List<RestaurantResponse> content = tuple.getT1();
                    Long totalElements = tuple.getT2();
                    PageInfo pageInfo = PageInfo.of(request.page(), request.size(), totalElements);
                    return RestaurantListResponse.of(content, pageInfo);
                });
    }

    public Mono<List<CategoryResponse.CategoryItem>> getCategories() {
        return restaurantCustomRepository.findAllCategories();
    }

    public Mono<List<MainCategoryResponse.MainCategoryItem>> getMainCategories() {
        return restaurantCustomRepository.findAllMainCategories();
    }

    public Mono<RestaurantListResponse> getPopular(PopularRequest request) {
        Pageable pageable = PageRequest.of(request.page(), request.size());

        Mono<List<RestaurantResponse>> contentMono = restaurantCustomRepository
                .findPopularSorted(pageable)
                .map(RestaurantResponse::from)
                .collectList();

        Mono<Long> countMono = restaurantCustomRepository.countAll();

        return Mono.zip(contentMono, countMono)
                .map(tuple -> {
                    List<RestaurantResponse> content = tuple.getT1();
                    Long totalElements = tuple.getT2();
                    PageInfo pageInfo = PageInfo.of(request.page(), request.size(), totalElements);
                    return RestaurantListResponse.of(content, pageInfo);
                });
    }

    public Mono<Boolean> updateRestaurantRating(String restaurantId, double avgRating, long reviewCount) {
        if (avgRating < 0.0 || avgRating > 5.0) {
            return Mono.error(new IllegalArgumentException("평점은 0.0에서 5.0 사이여야 합니다"));
        }
        return restaurantRepository.existsById(restaurantId)
                .flatMap(exists -> {
                    if (!exists) {
                        return Mono.just(false);
                    }
                    return restaurantCustomRepository.updateRating(restaurantId, avgRating, reviewCount);
                });
    }
}
