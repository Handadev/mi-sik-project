package org.mesik.restaurant.repository;

import lombok.RequiredArgsConstructor;
import org.bson.Document;
import org.mesik.restaurant.domain.document.Restaurant;
import org.mesik.restaurant.domain.enums.MainCategory;
import org.mesik.restaurant.dto.request.SearchRequest;
import org.mesik.restaurant.dto.response.CategoryResponse;
import org.mesik.restaurant.dto.response.MainCategoryResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

import java.util.ArrayList;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class RestaurantCustomRepositoryImpl implements RestaurantCustomRepository {

    private final ReactiveMongoTemplate mongoTemplate;

    @Override
    public Flux<Restaurant> searchByKeyword(String keyword, Pageable pageable) {
        Query query = new Query(
                new Criteria().orOperator(
                        Criteria.where("name").regex(keyword, "i"),
                        Criteria.where("address").regex(keyword, "i")
                )
        );

        query.skip(pageable.getOffset());
        query.limit(pageable.getPageSize());

        return mongoTemplate.find(query, Restaurant.class);
    }

    @Override
    public Flux<Restaurant> findPopular(Pageable pageable) {
        Query query = new Query();
        query.skip(pageable.getOffset());
        query.limit(pageable.getPageSize());

        return mongoTemplate.find(query, Restaurant.class);
    }

    @Override
    public Mono<Long> countByKeyword(String keyword) {
        Query query = new Query(
                new Criteria().orOperator(
                        Criteria.where("name").regex(keyword, "i"),
                        Criteria.where("address").regex(keyword, "i")
                )
        );

        return mongoTemplate.count(query, Restaurant.class);
    }

    @Override
    public Flux<Restaurant> searchWithFilters(SearchRequest request, Pageable pageable) {
        Query query = buildSearchQuery(request);

        // 정렬 (기본값: rating)
        String sortField = request.sort() != null ? request.sort() : "rating";
        if ("rating".equals(sortField)) {
            query.with(Sort.by(Sort.Direction.DESC, "score.sikSinScore.userScore"));
        }

        query.skip(pageable.getOffset());
        query.limit(pageable.getPageSize());

        return mongoTemplate.find(query, Restaurant.class);
    }

    @Override
    public Mono<Long> countWithFilters(SearchRequest request) {
        Query query = buildSearchQuery(request);
        return mongoTemplate.count(query, Restaurant.class);
    }

    private Query buildSearchQuery(SearchRequest request) {
        List<Criteria> criteriaList = new ArrayList<>();

        // 키워드 검색 (이름 또는 주소)
        if (request.q() != null && !request.q().isBlank()) {
            criteriaList.add(new Criteria().orOperator(
                    Criteria.where("name").regex(request.q(), "i"),
                    Criteria.where("address").regex(request.q(), "i")
            ));
        }

        // 카테고리 필터 (foodTypes)
        if (request.category() != null && !request.category().isBlank()) {
            criteriaList.add(Criteria.where("foodTypes").is(request.category()));
        }

        // 대분류 카테고리 필터 (mainCategory)
        if (request.mainCategory() != null && !request.mainCategory().isBlank()) {
            MainCategory mainCat = MainCategory.fromCode(request.mainCategory());
            criteriaList.add(Criteria.where("mainCategory").is(mainCat));
        }

        // 지역 필터
        if (request.province() != null && !request.province().isBlank()) {
            criteriaList.add(Criteria.where("province").is(request.province()));
        }

        // 평점 필터
        if (request.minRating() != null) {
            criteriaList.add(Criteria.where("score.sikSinScore.userScore").gte(request.minRating()));
        }

        Query query = new Query();
        if (!criteriaList.isEmpty()) {
            query.addCriteria(new Criteria().andOperator(criteriaList.toArray(new Criteria[0])));
        }

        return query;
    }

    @Override
    public Flux<Restaurant> findPopularSorted(Pageable pageable) {
        Query query = new Query();
        query.with(Sort.by(Sort.Direction.DESC, "score.sikSinScore.userScore"));
        query.skip(pageable.getOffset());
        query.limit(pageable.getPageSize());

        return mongoTemplate.find(query, Restaurant.class);
    }

    @Override
    public Mono<List<CategoryResponse.CategoryItem>> findAllCategories() {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.unwind("foodTypes"),
                Aggregation.group("foodTypes").count().as("count"),
                Aggregation.project()
                        .and("_id").as("name")
                        .and("count").as("count"),
                Aggregation.sort(Sort.Direction.DESC, "count")
        );

        return mongoTemplate.aggregate(aggregation, "restaurant", Document.class)
                .map(doc -> new CategoryResponse.CategoryItem(
                        doc.getString("name"),
                        doc.getInteger("count").longValue()
                ))
                .collectList();
    }

    @Override
    public Mono<Long> countAll() {
        return mongoTemplate.count(new Query(), Restaurant.class);
    }

    @Override
    public Mono<List<MainCategoryResponse.MainCategoryItem>> findAllMainCategories() {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("mainCategory").exists(true).ne(null)),
                Aggregation.group("mainCategory").count().as("count"),
                Aggregation.sort(Sort.Direction.DESC, "count")
        );

        return mongoTemplate.aggregate(aggregation, "restaurant", Document.class)
                .map(doc -> {
                    String categoryName = doc.getString("_id");
                    MainCategory category = MainCategory.valueOf(categoryName);
                    long count = doc.getInteger("count").longValue();
                    return MainCategoryResponse.MainCategoryItem.of(category, count);
                })
                .collectList();
    }

    @Override
    public Mono<Boolean> updateRating(String restaurantId, double avgRating, long reviewCount) {
        Query query = new Query(Criteria.where("_id").is(restaurantId));
        Update update = new Update()
                .set("avgRating", avgRating)
                .set("reviewCount", reviewCount)
                .set("ratingUpdatedAt", LocalDateTime.now());
        return mongoTemplate.updateFirst(query, update, Restaurant.class)
                .map(result -> result.getModifiedCount() > 0);
    }
}
