package org.mesik.admin.domain.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.mesik.admin.domain.enums.ReportReason;
import org.mesik.admin.domain.enums.ReportStatus;
import org.mesik.admin.domain.enums.ReportTargetType;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;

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
    private String targetId;

    @Column("reason")
    private ReportReason reason;

    @Column("description")
    private String description;

    @Column("status")
    @Builder.Default
    private ReportStatus status = ReportStatus.PENDING;

    @Column("processed_by")
    private Long processedBy;

    @Column("processed_at")
    private Instant processedAt;

    @Column("resolution_note")
    private String resolutionNote;

    @CreatedDate
    @Column("created_at")
    private Instant createdAt;

    @LastModifiedDate
    @Column("updated_at")
    private Instant updatedAt;

    public void resolve(Long adminId, String resolutionNote) {
        this.status = ReportStatus.RESOLVED;
        this.processedBy = adminId;
        this.processedAt = Instant.now();
        this.resolutionNote = resolutionNote;
    }

    public void reject(Long adminId, String resolutionNote) {
        this.status = ReportStatus.REJECTED;
        this.processedBy = adminId;
        this.processedAt = Instant.now();
        this.resolutionNote = resolutionNote;
    }

    public boolean isPending() {
        return this.status == ReportStatus.PENDING;
    }
}
