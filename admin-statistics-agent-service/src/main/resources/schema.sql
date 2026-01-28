-- AI 통계 질의 히스토리 테이블
CREATE TABLE IF NOT EXISTS query_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    query_id VARCHAR(36) NOT NULL UNIQUE,
    admin_id BIGINT,
    query VARCHAR(500) NOT NULL,
    answer TEXT,
    tool_used VARCHAR(100),
    chart_spec TEXT,
    processing_time_ms BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    INDEX idx_query_id (query_id),
    INDEX idx_admin_id (admin_id),
    INDEX idx_created_at (created_at)
);
