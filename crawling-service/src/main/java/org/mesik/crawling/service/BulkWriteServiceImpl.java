package org.mesik.crawling.service;

import com.mongodb.bulk.BulkWriteResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.crawling.domain.entity.Restaurant;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.BulkOperations;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * MongoDB Bulk Write 배치 처리 서비스 구현
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BulkWriteServiceImpl implements BulkWriteService {

    private static final String DEFAULT_COLLECTION = "restaurant";

    private final MongoTemplate mongoTemplate;

    @Value("${crawling.batch-size:1000}")
    private int batchSize;

    @Override
    public org.mesik.crawling.domain.dto.BulkWriteResult bulkUpsert(List<Restaurant> restaurants, String collectionName) {
        if (restaurants == null || restaurants.isEmpty()) {
            log.debug("Empty or null restaurant list provided, returning empty result");
            return org.mesik.crawling.domain.dto.BulkWriteResult.empty();
        }

        log.info("Starting bulk upsert of {} restaurants to collection: {}", restaurants.size(), collectionName);
        long startTime = System.currentTimeMillis();
        org.mesik.crawling.domain.dto.BulkWriteResult totalResult = org.mesik.crawling.domain.dto.BulkWriteResult.empty();

        // 배치 단위로 분할 처리
        List<List<Restaurant>> batches = partitionList(restaurants, batchSize);
        log.debug("Split into {} batches with batch size {}", batches.size(), batchSize);

        for (int i = 0; i < batches.size(); i++) {
            List<Restaurant> batch = batches.get(i);
            log.debug("Processing batch {}/{} with {} items", i + 1, batches.size(), batch.size());
            org.mesik.crawling.domain.dto.BulkWriteResult batchResult = processBatch(batch, collectionName);
            totalResult = totalResult.add(batchResult);
        }

        long processingTime = System.currentTimeMillis() - startTime;
        log.info("Bulk upsert completed: inserted={}, modified={}, matched={}, totalProcessed={}, timeMs={}",
            totalResult.insertedCount(), totalResult.modifiedCount(), totalResult.matchedCount(),
            totalResult.totalProcessed(), processingTime);

        return new org.mesik.crawling.domain.dto.BulkWriteResult(
            totalResult.insertedCount(),
            totalResult.modifiedCount(),
            totalResult.matchedCount(),
            totalResult.deletedCount(),
            totalResult.totalProcessed(),
            processingTime
        );
    }

    @Override
    public org.mesik.crawling.domain.dto.BulkWriteResult bulkUpsert(List<Restaurant> restaurants) {
        return bulkUpsert(restaurants, DEFAULT_COLLECTION);
    }

    @Override
    public int getBatchSize() {
        return batchSize;
    }

    /**
     * 단일 배치 처리
     */
    private org.mesik.crawling.domain.dto.BulkWriteResult processBatch(List<Restaurant> batch, String collectionName) {
        BulkOperations bulkOps = mongoTemplate.bulkOps(
            BulkOperations.BulkMode.UNORDERED,
            Restaurant.class,
            collectionName
        );

        for (Restaurant restaurant : batch) {
            Query query = buildQuery(restaurant);
            Update update = buildUpdateFromRestaurant(restaurant);
            bulkOps.upsert(query, update);
        }

        BulkWriteResult result = bulkOps.execute();

        return new org.mesik.crawling.domain.dto.BulkWriteResult(
            result.getInsertedCount(),
            result.getModifiedCount(),
            result.getMatchedCount(),
            result.getDeletedCount(),
            batch.size(),
            0
        );
    }

    /**
     * Restaurant에서 쿼리 빌드
     * ID가 있으면 _id로 매칭, 없으면 cpId 기반 매칭
     */
    private Query buildQuery(Restaurant restaurant) {
        if (restaurant.getId() != null) {
            return Query.query(Criteria.where("_id").is(restaurant.getId()));
        }
        return buildCpIdQuery(restaurant);
    }

    /**
     * cpId 기반 쿼리 빌드
     * blueRibbonId, sikSinId, michelinId 중 존재하는 값으로 OR 조건 생성
     */
    private Query buildCpIdQuery(Restaurant restaurant) {
        Restaurant.CpId cpId = restaurant.getCpId();
        List<Criteria> criteriaList = new ArrayList<>();

        if (cpId != null) {
            if (cpId.getBlueRibbonId() != null) {
                criteriaList.add(Criteria.where("cpId.blueRibbonId").is(cpId.getBlueRibbonId()));
            }
            if (cpId.getSikSinId() != null) {
                criteriaList.add(Criteria.where("cpId.sikSinId").is(cpId.getSikSinId()));
            }
            if (cpId.getMichelinId() != null) {
                criteriaList.add(Criteria.where("cpId.michelinId").is(cpId.getMichelinId()));
            }
        }

        if (criteriaList.isEmpty()) {
            // cpId가 없는 경우 이름과 주소로 매칭 시도
            if (restaurant.getName() != null && restaurant.getAddress() != null) {
                return Query.query(
                    Criteria.where("name").is(restaurant.getName())
                        .and("address").is(restaurant.getAddress())
                );
            }
            // 최후의 수단: 빈 쿼리 (항상 새로 삽입됨)
            log.warn("No identifying fields found for restaurant: {}", restaurant.getName());
            return Query.query(Criteria.where("_id").is(java.util.UUID.randomUUID().toString()));
        }

        // OR 조건으로 cpId 매칭
        return Query.query(new Criteria().orOperator(criteriaList.toArray(new Criteria[0])));
    }

    /**
     * Restaurant를 Update로 변환 ($set 사용)
     */
    private Update buildUpdateFromRestaurant(Restaurant restaurant) {
        Update update = new Update();

        // 기본 필드
        if (restaurant.getName() != null) {
            update.set("name", restaurant.getName());
        }
        if (restaurant.getAddress() != null) {
            update.set("address", restaurant.getAddress());
        }
        if (restaurant.getCoordinates() != null) {
            update.set("coordinates", restaurant.getCoordinates());
        }
        if (restaurant.getPhone() != null) {
            update.set("phone", restaurant.getPhone());
        }
        if (restaurant.getFoodTypes() != null) {
            update.set("foodTypes", restaurant.getFoodTypes());
        }
        if (restaurant.getParkingYn() != null) {
            update.set("parkingYn", restaurant.getParkingYn());
        }
        if (restaurant.getValetYn() != null) {
            update.set("valetYn", restaurant.getValetYn());
        }
        if (restaurant.getProvince() != null) {
            update.set("province", restaurant.getProvince());
        }

        // 중첩 객체
        if (restaurant.getCpId() != null) {
            Restaurant.CpId cpId = restaurant.getCpId();
            if (cpId.getBlueRibbonId() != null) {
                update.set("cpId.blueRibbonId", cpId.getBlueRibbonId());
            }
            if (cpId.getSikSinId() != null) {
                update.set("cpId.sikSinId", cpId.getSikSinId());
            }
            if (cpId.getMichelinId() != null) {
                update.set("cpId.michelinId", cpId.getMichelinId());
            }
        }

        if (restaurant.getSite() != null) {
            Restaurant.Site site = restaurant.getSite();
            if (site.getRestaurantSite() != null) {
                update.set("site.restaurantSite", site.getRestaurantSite());
            }
            if (site.getBlueRibbonSite() != null) {
                update.set("site.blueRibbonSite", site.getBlueRibbonSite());
            }
            if (site.getSikSinSite() != null) {
                update.set("site.sikSinSite", site.getSikSinSite());
            }
            if (site.getMichelinSite() != null) {
                update.set("site.michelinSite", site.getMichelinSite());
            }
        }

        if (restaurant.getScore() != null) {
            Restaurant.Score score = restaurant.getScore();
            if (score.getBlueRibbonScore() != null) {
                update.set("score.blueRibbonScore", score.getBlueRibbonScore());
            }
            if (score.getSikSinScore() != null) {
                update.set("score.sikSinScore", score.getSikSinScore());
            }
            if (score.getMichelinScore() != null) {
                update.set("score.michelinScore", score.getMichelinScore());
            }
        }

        if (restaurant.getOperatingHour() != null) {
            update.set("operatingHour", restaurant.getOperatingHour());
        }

        if (restaurant.getH3Index() != null) {
            update.set("h3Index", restaurant.getH3Index());
        }

        if (restaurant.getMenu() != null) {
            Restaurant.Menu menu = restaurant.getMenu();
            if (menu.getBlueRibbonMenu() != null) {
                update.set("menu.blueRibbonMenu", menu.getBlueRibbonMenu());
            }
            if (menu.getSikSinMenu() != null) {
                update.set("menu.sikSinMenu", menu.getSikSinMenu());
            }
        }

        // 타임스탬프 - currentDate() 사용
        update.currentDate("updatedAt");
        update.setOnInsert("createdAt", java.time.LocalDateTime.now());

        return update;
    }

    /**
     * 리스트를 지정된 크기로 분할
     */
    private <T> List<List<T>> partitionList(List<T> list, int size) {
        List<List<T>> partitions = new ArrayList<>();
        for (int i = 0; i < list.size(); i += size) {
            int end = Math.min(i + size, list.size());
            partitions.add(list.subList(i, end));
        }
        return partitions;
    }
}
