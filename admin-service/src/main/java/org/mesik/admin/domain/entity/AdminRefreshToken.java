package org.mesik.admin.domain.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Table("admin_refresh_tokens")
@Getter
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class AdminRefreshToken {

    @Id
    private Long id;

    @Column("admin_id")
    private Long adminId;

    @Column("token")
    private String token;

    @Column("expires_at")
    private LocalDateTime expiresAt;

    @Column("last_activity_at")
    private LocalDateTime lastActivityAt;

    @Column("created_at")
    private LocalDateTime createdAt;

    public boolean isExpired() {
        return expiresAt.isBefore(LocalDateTime.now());
    }

    public boolean isInactive(int inactivityMinutes) {
        return lastActivityAt.plusMinutes(inactivityMinutes).isBefore(LocalDateTime.now());
    }

    public AdminRefreshToken updateLastActivity() {
        return this.toBuilder()
                .lastActivityAt(LocalDateTime.now())
                .build();
    }
}
