package org.mesik.crawling.repository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bson.Document;
import org.mesik.crawling.domain.CpType;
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

    public void bulkSaveToTempCollection(CpType cpType, List<Map<String, Object>> dataList) {
        String collectionName = cpType.getTempCollectionName();
        log.debug("Bulk saving {} items to temp collection: {}", dataList.size(), collectionName);

        for (Map<String, Object> data : dataList) {
            Document document = new Document(data);
            document.put("status", "PENDING");
            document.put("updatedAt", LocalDateTime.now());

            Object id = data.get("_id");
            if (id != null && !mongoTemplate.exists(Query.query(Criteria.where("_id").is(id)), collectionName)) {
                document.put("createdAt", LocalDateTime.now());
            }

            mongoTemplate.save(document, collectionName);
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
