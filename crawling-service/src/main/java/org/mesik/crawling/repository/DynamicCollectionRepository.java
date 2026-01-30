package org.mesik.crawling.repository;

import com.mongodb.bulk.BulkWriteResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bson.Document;
import org.mesik.crawling.domain.CpType;
import org.springframework.data.mongodb.core.BulkOperations;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Repository
@RequiredArgsConstructor
public class DynamicCollectionRepository {

    private final MongoTemplate mongoTemplate;

    public void saveToTempCollection(CpType cpType, Long id, Map<String, Object> rawData) {
        String collectionName = cpType.getTempCollectionName();
        log.debug("Saving to temp collection: {} with id: {}", collectionName, id);

        Document document = new Document(rawData);
        document.put("_id", id);
        document.put("status", "PENDING");
        document.put("updatedAt", LocalDateTime.now());

        if (!mongoTemplate.exists(Query.query(Criteria.where("_id").is(id)), collectionName)) {
            document.put("createdAt", LocalDateTime.now());
        }

        mongoTemplate.save(document, collectionName);
    }

    public BulkUpsertResult bulkUpsertToTempCollection(CpType cpType, List<Map<String, Object>> dataList) {
        if (dataList == null || dataList.isEmpty()) {
            return new BulkUpsertResult(0, 0, 0);
        }

        String collectionName = cpType.getTempCollectionName();
        log.debug("Bulk upserting {} items to temp collection: {}", dataList.size(), collectionName);

        BulkOperations bulkOps = mongoTemplate.bulkOps(BulkOperations.BulkMode.UNORDERED, collectionName);
        LocalDateTime now = LocalDateTime.now();

        for (Map<String, Object> data : dataList) {
            Object id = data.get("_id");
            if (id == null) {
                log.warn("Skipping document without _id");
                continue;
            }

            Query query = Query.query(Criteria.where("_id").is(id));

            Update update = new Update();
            for (Map.Entry<String, Object> entry : data.entrySet()) {
                if (!"_id".equals(entry.getKey())) {
                    update.set(entry.getKey(), entry.getValue());
                }
            }
            update.set("status", "PENDING");
            update.set("updatedAt", now);
            update.setOnInsert("createdAt", now);

            bulkOps.upsert(query, update);
        }

        BulkWriteResult result = bulkOps.execute();

        int matched = result.getMatchedCount();
        int modified = result.getModifiedCount();
        int upserted = result.getUpserts().size();

        log.info("Bulk upsert completed for {}: matched={}, modified={}, inserted={}",
                collectionName, matched, modified, upserted);

        return new BulkUpsertResult(matched, modified, upserted);
    }

    public record BulkUpsertResult(int matched, int modified, int inserted) {
        public int total() {
            return modified + inserted;
        }
    }

    public Optional<Document> findById(CpType cpType, Long id, boolean fromTemp) {
        String collectionName = fromTemp ? cpType.getTempCollectionName() : cpType.getCollectionName();
        Document result = mongoTemplate.findById(id, Document.class, collectionName);
        return Optional.ofNullable(result);
    }

    public List<Document> findAll(CpType cpType, boolean fromTemp) {
        String collectionName = fromTemp ? cpType.getTempCollectionName() : cpType.getCollectionName();
        return mongoTemplate.findAll(Document.class, collectionName);
    }

    public List<Document> findByStatus(CpType cpType, String status) {
        String collectionName = cpType.getTempCollectionName();
        Query query = Query.query(Criteria.where("status").is(status));
        return mongoTemplate.find(query, Document.class, collectionName);
    }

    public void updateStatus(CpType cpType, Long id, String status) {
        String collectionName = cpType.getTempCollectionName();
        Query query = Query.query(Criteria.where("_id").is(id));
        Update update = Update.update("status", status).set("updatedAt", LocalDateTime.now());
        mongoTemplate.updateFirst(query, update, collectionName);
    }

    public long countByStatus(CpType cpType, String status) {
        String collectionName = cpType.getTempCollectionName();
        Query query = Query.query(Criteria.where("status").is(status));
        return mongoTemplate.count(query, collectionName);
    }

    public void deleteFromTempCollection(CpType cpType, Long id) {
        String collectionName = cpType.getTempCollectionName();
        Query query = Query.query(Criteria.where("_id").is(id));
        mongoTemplate.remove(query, collectionName);
    }

    public void clearTempCollection(CpType cpType) {
        String collectionName = cpType.getTempCollectionName();
        mongoTemplate.dropCollection(collectionName);
        log.info("Cleared temp collection: {}", collectionName);
    }
}
