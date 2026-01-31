package org.mesik.restaurant.config;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.restaurant.domain.document.Restaurant;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.index.Index;

/**
 * Restaurant 컬렉션 인덱스 설정.
 * H3 지역 검색, 평점+카테고리 복합 검색에 필요한 인덱스를 생성합니다.
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class RestaurantIndexConfig {

    private final ReactiveMongoTemplate mongoTemplate;

    /**
     * 애플리케이션 시작 시 필요한 인덱스를 생성합니다.
     */
    @PostConstruct
    public void ensureIndexes() {
        log.info("Creating MongoDB indexes for Restaurant collection...");

        // H3 해상도 7 인덱스 (지역 검색용)
        mongoTemplate.indexOps(Restaurant.class)
                .ensureIndex(new Index()
                        .on("h3Index.resSeven", Sort.Direction.ASC)
                        .named("h3_res7_idx"))
                .doOnSuccess(name -> log.info("Created index: {}", name))
                .doOnError(error -> log.error("Failed to create h3_res7_idx", error))
                .subscribe();

        // H3 해상도 6 인덱스 (광역 검색용)
        mongoTemplate.indexOps(Restaurant.class)
                .ensureIndex(new Index()
                        .on("h3Index.resSix", Sort.Direction.ASC)
                        .named("h3_res6_idx"))
                .doOnSuccess(name -> log.info("Created index: {}", name))
                .doOnError(error -> log.error("Failed to create h3_res6_idx", error))
                .subscribe();

        // 평점+카테고리 복합 인덱스 (인기 레스토랑 검색용)
        mongoTemplate.indexOps(Restaurant.class)
                .ensureIndex(new Index()
                        .on("avgRating", Sort.Direction.DESC)
                        .on("foodTypes", Sort.Direction.ASC)
                        .named("rating_category_idx"))
                .doOnSuccess(name -> log.info("Created index: {}", name))
                .doOnError(error -> log.error("Failed to create rating_category_idx", error))
                .subscribe();

        // 리뷰 수 인덱스 (인기순 정렬용)
        mongoTemplate.indexOps(Restaurant.class)
                .ensureIndex(new Index()
                        .on("reviewCount", Sort.Direction.DESC)
                        .named("review_count_idx"))
                .doOnSuccess(name -> log.info("Created index: {}", name))
                .doOnError(error -> log.error("Failed to create review_count_idx", error))
                .subscribe();

        // 지역+평점 복합 인덱스 (지역별 인기 레스토랑 검색용)
        mongoTemplate.indexOps(Restaurant.class)
                .ensureIndex(new Index()
                        .on("province", Sort.Direction.ASC)
                        .on("avgRating", Sort.Direction.DESC)
                        .named("province_rating_idx"))
                .doOnSuccess(name -> log.info("Created index: {}", name))
                .doOnError(error -> log.error("Failed to create province_rating_idx", error))
                .subscribe();

        log.info("MongoDB index creation initiated");
    }
}
