package org.mesik.admin.domain.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.mesik.admin.domain.enums.LoginResult;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Table("admin_login_histories")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminLoginHistory {

    @Id
    private Long id;

    @Column("admin_id")
    private Long adminId;

    @Column("result")
    private LoginResult result;

    @Column("ip_address")
    private String ipAddress;

    @Column("user_agent")
    private String userAgent;

    @Column("created_at")
    private LocalDateTime createdAt;
}
