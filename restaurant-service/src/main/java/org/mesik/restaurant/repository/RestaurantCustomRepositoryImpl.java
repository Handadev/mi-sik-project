package org.mesik.restaurant.repository;

import lombok.RequiredArgsConstructor;
import org.bson.Document;
import org.mesik.restaurant.domain.document.Restaurant;
import org.mesik.restaurant.dto.request.NearbySearchRequest;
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
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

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
}
