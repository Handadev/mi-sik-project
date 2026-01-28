package org.mesik.adminstatisticsagent.repository;

import org.mesik.adminstatisticsagent.entity.QueryHistory;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface QueryHistoryRepository extends ReactiveCrudRepository<QueryHistory, Long> {

    Mono<QueryHistory> findByQueryId(String queryId);

    Flux<QueryHistory> findByAdminIdOrderByCreatedAtDesc(Long adminId);

    @Query("SELECT * FROM query_history WHERE admin_id = :adminId ORDER BY created_at DESC LIMIT :limit")
    Flux<QueryHistory> findRecentByAdminId(Long adminId, int limit);

    @Query("SELECT * FROM query_history ORDER BY created_at DESC LIMIT :limit")
    Flux<QueryHistory> findRecent(int limit);
}
