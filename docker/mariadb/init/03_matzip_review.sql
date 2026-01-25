-- matzip_review 스키마: 리뷰 관련 테이블
USE matzip_review;

-- 리뷰 테이블
CREATE TABLE IF NOT EXISTS reviews (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,                        -- matzip_user.users.id 참조 (애플리케이션 레벨)
    restaurant_id VARCHAR(50) NOT NULL,             -- MongoDB ObjectId 참조
    rating TINYINT NOT NULL CHECK (rating BETWEEN 1 AND 5),
    content TEXT,
    visit_date DATE,
    like_count INT DEFAULT 0,
    status VARCHAR(20) DEFAULT 'ACTIVE',            -- Java Enum: ReviewStatus (ACTIVE, HIDDEN, DELETED)
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    INDEX idx_restaurant (restaurant_id),
    INDEX idx_user (user_id),
    INDEX idx_created (created_at DESC),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 리뷰 이미지 테이블
CREATE TABLE IF NOT EXISTS review_images (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    review_id BIGINT NOT NULL,
    image_url VARCHAR(500) NOT NULL,
    image_order TINYINT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (review_id) REFERENCES reviews(id) ON DELETE CASCADE,
    INDEX idx_review (review_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 리뷰 좋아요 테이블
CREATE TABLE IF NOT EXISTS review_likes (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,                        -- matzip_user.users.id 참조 (애플리케이션 레벨)
    review_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (review_id) REFERENCES reviews(id) ON DELETE CASCADE,
    UNIQUE KEY uk_user_review (user_id, review_id),
    INDEX idx_review (review_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 신고 테이블
CREATE TABLE IF NOT EXISTS reports (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    reporter_id BIGINT NOT NULL,                    -- matzip_user.users.id 참조 (애플리케이션 레벨)
    target_type VARCHAR(20) NOT NULL,               -- Java Enum: ReportTargetType (REVIEW, USER)
    target_id BIGINT NOT NULL,
    reason VARCHAR(20) NOT NULL,                    -- Java Enum: ReportReason (SPAM, INAPPROPRIATE, FALSE_INFO, OTHER)
    description TEXT,
    status VARCHAR(20) DEFAULT 'PENDING',           -- Java Enum: ReportStatus (PENDING, RESOLVED, DISMISSED)
    admin_note TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    resolved_at TIMESTAMP,

    INDEX idx_status (status),
    INDEX idx_target (target_type, target_id),
    INDEX idx_reporter (reporter_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
