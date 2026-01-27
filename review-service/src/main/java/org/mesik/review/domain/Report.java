package org.mesik.review.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.mesik.review.domain.enums.ReportReason;
import org.mesik.review.domain.enums.ReportStatus;
import org.mesik.review.domain.enums.ReportTargetType;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Table("reports")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Report {

    @Id
    private Long id;

    @Column("reporter_id")
    private Long reporterId;

    @Column("target_type")
    private ReportTargetType targetType;

    @Column("target_id")
    private Long targetId;

    private ReportReason reason;

    private String description;

    private ReportStatus status;

    @Column("admin_note")
    private String adminNote;

    @Column("created_at")
    private LocalDateTime createdAt;

    @Column("resolved_at")
    private LocalDateTime resolvedAt;
}
