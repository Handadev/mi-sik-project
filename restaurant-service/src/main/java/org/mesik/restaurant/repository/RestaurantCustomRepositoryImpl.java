package org.mesik.restaurant.repository;

import lombok.RequiredArgsConstructor;
import org.mesik.restaurant.domain.document.Restaurant;
import org.springframework.data.domain.Pageable;
import org.springframework.data.geo.Distance;
import org.springframework.data.geo.Metrics;
import org.springframework.data.geo.Point;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.TextCriteria;
import org.springframework.data.mongodb.core.query.TextQuery;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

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
