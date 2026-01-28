package org.mesik.adminstatisticsagent.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

/**
 * 질의 히스토리 Entity (R2DBC)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table("query_history")
public class QueryHistory {

    @Id
    private Long id;

    @Column("query_id")
    private String queryId;

    @Column("admin_id")
    private Long adminId;

    @Column("query")
    private String query;

    @Column("answer")
    private String answer;

    @Column("tool_used")
    private String toolUsed;

    @Column("chart_spec")
    private String chartSpec;

    @Column("processing_time_ms")
    private Long processingTimeMs;

    @Column("created_at")
    private LocalDateTime createdAt;
}
