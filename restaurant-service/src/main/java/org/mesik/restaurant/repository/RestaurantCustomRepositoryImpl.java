package org.mesik.restaurant.repository;

import lombok.RequiredArgsConstructor;
import org.bson.Document;
import org.mesik.restaurant.domain.document.Restaurant;
import org.mesik.restaurant.domain.enums.MainCategory;
import org.mesik.restaurant.dto.request.NearbySearchRequest;
import org.mesik.restaurant.dto.request.SearchRequest;
import org.mesik.restaurant.dto.response.CategoryResponse;
import org.mesik.restaurant.dto.response.MainCategoryResponse;
import org.mesik.restaurant.dto.response.RestaurantListWithCount;
import org.mesik.restaurant.dto.response.RestaurantWithDistance;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.geo.Distance;
import org.springframework.data.geo.Metrics;
import org.springframework.data.geo.Point;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationOperation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.NearQuery;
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
    public Flux<Restaurant> findNearby(double longitude, double latitude, double maxDistanceMeters, Pageable pageable) {
        Point point = new Point(longitude, latitude);
        Distance distance = new Distance(maxDistanceMeters / 1000.0, Metrics.KILOMETERS);

        Query query = new Query(
                Criteria.where("coordinates").nearSphere(point).maxDistance(distance.getNormalizedValue())
        );

        query.skip(pageable.getOffset());
        query.limit(pageable.getPageSize());

        return mongoTemplate.find(query, Restaurant.class);
    }

    @Override
    public Flux<RestaurantWithDistance> findNearbyWithDistance(NearbySearchRequest request, Pageable pageable) {
        Point point = new Point(request.lng(), request.lat());
        double maxDistanceMeters = request.radius() != null ? request.radius() : 1000;

        List<AggregationOperation> operations = new ArrayList<>();

        // $geoNear stage - 거리 계산 및 거리 필터링
        Document geoNearDoc = new Document()
                .append("near", new Document("type", "Point")
                        .append("coordinates", List.of(request.lng(), request.lat())))
                .append("distanceField", "distance")
                .append("maxDistance", maxDistanceMeters)
                .append("spherical", true);

        operations.add(context -> new Document("$geoNear", geoNearDoc));

        // 카테고리 필터
        if (request.category() != null && !request.category().isBlank()) {
            operations.add(Aggregation.match(Criteria.where("foodTypes").is(request.category())));
        }

        // 평점 필터
        if (request.minRating() != null) {
            operations.add(Aggregation.match(
                    Criteria.where("score.sikSinScore.userScore").gte(request.minRating())
            ));
        }

        // 정렬
        String sortField = request.sort();
        if ("rating".equals(sortField)) {
            operations.add(Aggregation.sort(Sort.Direction.DESC, "score.sikSinScore.userScore"));
        }
        // distance 정렬은 $geoNear가 기본으로 적용

        // 페이지네이션
        operations.add(Aggregation.skip(pageable.getOffset()));
        operations.add(Aggregation.limit(pageable.getPageSize()));

        Aggregation aggregation = Aggregation.newAggregation(operations);

        return mongoTemplate.aggregate(aggregation, "restaurant", Document.class)
                .map(this::mapToRestaurantWithDistance);
    }

    private RestaurantWithDistance mapToRestaurantWithDistance(Document doc) {
        Double distance = doc.getDouble("distance");

        // Document를 Restaurant로 변환
        Restaurant restaurant = mongoTemplate.getConverter().read(Restaurant.class, doc);

        return RestaurantWithDistance.of(restaurant, distance);
    }

    @Override
    public Mono<RestaurantListWithCount> findNearbyWithCount(NearbySearchRequest request, Pageable pageable) {
        double maxDistanceMeters = request.radius() != null ? request.radius() : 1000;

        // $geoNear 기본 문서
        Document geoNearDoc = new Document()
                .append("near", new Document("type", "Point")
                        .append("coordinates", List.of(request.lng(), request.lat())))
                .append("distanceField", "distance")
                .append("maxDistance", maxDistanceMeters)
                .append("spherical", true);

        // 필터 조건 빌드
        List<Document> matchConditions = new ArrayList<>();

        if (request.category() != null && !request.category().isBlank()) {
            matchConditions.add(new Document("foodTypes", request.category()));
        }

        if (request.minRating() != null) {
            matchConditions.add(new Document("score.sikSinScore.userScore",
                    new Document("$gte", request.minRating())));
        }

        // $facet 파이프라인 빌드
        List<Document> dataPipeline = new ArrayList<>();
        List<Document> countPipeline = new ArrayList<>();

        // match 조건 추가
        if (!matchConditions.isEmpty()) {
            Document matchStage = new Document("$match",
                    matchConditions.size() == 1 ? matchConditions.getFirst() :
                            new Document("$and", matchConditions));
            dataPipeline.add(matchStage);
            countPipeline.add(matchStage);
        }

        // 정렬
        String sortField = request.sort();
        if ("rating".equals(sortField)) {
            dataPipeline.add(new Document("$sort", new Document("score.sikSinScore.userScore", -1)));
        }
        // distance 정렬은 $geoNear가 기본으로 적용

        // 페이지네이션 (data만)
        dataPipeline.add(new Document("$skip", (int) pageable.getOffset()));
        dataPipeline.add(new Document("$limit", pageable.getPageSize()));

        // 카운트 (count만)
        countPipeline.add(new Document("$count", "count"));

        // $facet 스테이지
        Document facetStage = new Document("$facet", new Document()
                .append("data", dataPipeline)
                .append("totalCount", countPipeline));

        // 전체 aggregation 파이프라인
        List<Document> pipeline = List.of(
                new Document("$geoNear", geoNearDoc),
                facetStage
        );

        return mongoTemplate.getCollection("restaurant")
                .flatMapMany(collection -> collection.aggregate(pipeline, Document.class))
                .next()
                .map(this::mapToRestaurantListWithCount)
                .defaultIfEmpty(RestaurantListWithCount.empty());
    }

    @SuppressWarnings("unchecked")
    private RestaurantListWithCount mapToRestaurantListWithCount(Document facetResult) {
        List<Document> dataList = facetResult.getList("data", Document.class, List.of());
        List<Document> countList = facetResult.getList("totalCount", Document.class, List.of());

        long totalCount = countList.isEmpty() ? 0L : countList.getFirst().getInteger("count", 0);

        List<RestaurantWithDistance> restaurants = dataList.stream()
                .map(this::mapToRestaurantWithDistance)
                .toList();

        return RestaurantListWithCount.of(restaurants, totalCount);
    }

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
    public Mono<Long> countNearby(double longitude, double latitude, double maxDistanceMeters) {
        Point point = new Point(longitude, latitude);
        Distance distance = new Distance(maxDistanceMeters / 1000.0, Metrics.KILOMETERS);

        Query query = new Query(
                Criteria.where("coordinates").nearSphere(point).maxDistance(distance.getNormalizedValue())
        );

        return mongoTemplate.count(query, Restaurant.class);
    }

    @Override
    public Mono<Long> countNearbyWithFilters(NearbySearchRequest request) {
        double maxDistanceMeters = request.radius() != null ? request.radius() : 1000;

        List<AggregationOperation> operations = new ArrayList<>();

        // $geoNear stage
        Document geoNearDoc = new Document()
                .append("near", new Document("type", "Point")
                        .append("coordinates", List.of(request.lng(), request.lat())))
                .append("distanceField", "distance")
                .append("maxDistance", maxDistanceMeters)
                .append("spherical", true);

        operations.add(context -> new Document("$geoNear", geoNearDoc));

        // 카테고리 필터
        if (request.category() != null && !request.category().isBlank()) {
            operations.add(Aggregation.match(Criteria.where("foodTypes").is(request.category())));
        }

        // 평점 필터
        if (request.minRating() != null) {
            operations.add(Aggregation.match(
                    Criteria.where("score.sikSinScore.userScore").gte(request.minRating())
            ));
        }

        // count
        operations.add(Aggregation.count().as("total"));

        Aggregation aggregation = Aggregation.newAggregation(operations);

        return mongoTemplate.aggregate(aggregation, "restaurant", Document.class)
                .map(doc -> doc.getInteger("total").longValue())
                .next()
                .defaultIfEmpty(0L);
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
