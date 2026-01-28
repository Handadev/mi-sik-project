package org.mesik.admin.domain.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.mesik.admin.domain.enums.AdminRole;
import org.mesik.admin.domain.enums.AdminStatus;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Table("admins")
@Getter
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class Admin {

    @Id
    private Long id;

    @Column("email")
    private String email;

    @Column("password")
    private String password;

    @Column("name")
    private String name;

    @Column("otp_secret")
    private String otpSecret;

    @Column("otp_enabled")
    private Boolean otpEnabled;

    @Column("email_verified")
    private Boolean emailVerified;

    @Column("email_verify_token")
    private String emailVerifyToken;

    @Column("email_verify_expires_at")
    private LocalDateTime emailVerifyExpiresAt;

    @Column("role")
    private AdminRole role;

    @Column("status")
    private AdminStatus status;

    @Column("login_fail_count")
    private Integer loginFailCount;

    @Column("locked_until")
    private LocalDateTime lockedUntil;

    @Column("last_login_at")
    private LocalDateTime lastLoginAt;

    @Column("created_at")
    private LocalDateTime createdAt;

    @Column("updated_at")
    private LocalDateTime updatedAt;

    private static final int MAX_LOGIN_FAIL_COUNT = 5;
    private static final int LOCK_DURATION_MINUTES = 30;

    public boolean isLocked() {
        return lockedUntil != null && lockedUntil.isAfter(LocalDateTime.now());
    }

    public boolean isActive() {
        return status == AdminStatus.ACTIVE;
    }

    public Admin incrementLoginFailCount() {
        int newCount = (loginFailCount != null ? loginFailCount : 0) + 1;
        LocalDateTime newLockedUntil = null;

        if (newCount >= MAX_LOGIN_FAIL_COUNT) {
            newLockedUntil = LocalDateTime.now().plusMinutes(LOCK_DURATION_MINUTES);
        }

        return this.toBuilder()
                .loginFailCount(newCount)
                .lockedUntil(newLockedUntil)
                .build();
    }

    public Admin resetLoginFailCount() {
        return this.toBuilder()
                .loginFailCount(0)
                .lockedUntil(null)
                .build();
    }

    public Admin updateLastLoginAt() {
        return this.toBuilder()
                .lastLoginAt(LocalDateTime.now())
                .build();
    }

    public Admin enableOtp(String otpSecret) {
        return this.toBuilder()
                .otpSecret(otpSecret)
                .otpEnabled(true)
                .build();
    }

    public Admin verifyEmail() {
        return this.toBuilder()
                .emailVerified(true)
                .emailVerifyToken(null)
                .emailVerifyExpiresAt(null)
                .build();
    }
}
