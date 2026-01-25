-- MariaDB 스키마 생성
-- Phase 1: 프로젝트 기반 구축

-- 사용자 서비스 스키마
CREATE DATABASE IF NOT EXISTS matzip_user
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

-- 리뷰 서비스 스키마
CREATE DATABASE IF NOT EXISTS matzip_review
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

-- 관리자 서비스 스키마
CREATE DATABASE IF NOT EXISTS matzip_admin
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

-- 권한 부여
GRANT ALL PRIVILEGES ON matzip_user.* TO 'root'@'%';
GRANT ALL PRIVILEGES ON matzip_review.* TO 'root'@'%';
GRANT ALL PRIVILEGES ON matzip_admin.* TO 'root'@'%';

FLUSH PRIVILEGES;
