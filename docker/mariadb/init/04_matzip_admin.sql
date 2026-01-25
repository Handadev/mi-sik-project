-- matzip_admin 스키마: 관리자 관련 테이블
USE matzip_admin;

-- 관리자 테이블
CREATE TABLE IF NOT EXISTS admins (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    name VARCHAR(50) NOT NULL,
    otp_secret VARCHAR(32),                         -- TOTP Secret Key (Base32)
    otp_enabled BOOLEAN DEFAULT FALSE,              -- OTP 등록 완료 여부
    email_verified BOOLEAN DEFAULT FALSE,
    email_verify_token VARCHAR(255),
    email_verify_expires_at TIMESTAMP,
    role VARCHAR(20) DEFAULT 'ADMIN',               -- Java Enum: AdminRole (SUPER_ADMIN, ADMIN, VIEWER)
    status VARCHAR(20) DEFAULT 'ACTIVE',            -- Java Enum: AdminStatus (ACTIVE, SUSPENDED, DELETED)
    last_login_at TIMESTAMP,
    login_fail_count INT DEFAULT 0,                 -- 로그인 실패 횟수 (5회 초과 시 잠금)
    locked_until TIMESTAMP,                         -- 계정 잠금 해제 시간
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    INDEX idx_email (email),
    INDEX idx_status (status),
    INDEX idx_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 관리자 로그인 이력 테이블
CREATE TABLE IF NOT EXISTS admin_login_history (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    admin_id BIGINT NOT NULL,
    login_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    ip_address VARCHAR(45),                         -- IPv6 지원
    user_agent VARCHAR(500),
    login_result VARCHAR(20) NOT NULL,              -- Java Enum: LoginResult (SUCCESS, FAIL_PASSWORD, FAIL_OTP, LOCKED)

    FOREIGN KEY (admin_id) REFERENCES admins(id) ON DELETE CASCADE,
    INDEX idx_admin (admin_id),
    INDEX idx_login_at (login_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 관리자 Refresh Token 테이블
CREATE TABLE IF NOT EXISTS admin_refresh_tokens (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    admin_id BIGINT NOT NULL,
    token VARCHAR(500) NOT NULL,
    expires_at TIMESTAMP NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (admin_id) REFERENCES admins(id) ON DELETE CASCADE,
    UNIQUE KEY uk_token (token),
    INDEX idx_admin (admin_id),
    INDEX idx_expires (expires_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
