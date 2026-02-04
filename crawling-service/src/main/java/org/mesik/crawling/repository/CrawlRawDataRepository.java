package org.mesik.crawling.repository;

import org.mesik.crawling.domain.entity.CrawlRawData;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface CrawlRawDataRepository extends MongoRepository<CrawlRawData, Long> {

    List<CrawlRawData> findBySyncStatus(String syncStatus);

    long countBySyncStatus(String syncStatus);
}
