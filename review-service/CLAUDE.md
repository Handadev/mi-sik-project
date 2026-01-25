# review-service CLAUDE.md

## 1. 서비스 개요

| 항목   | 내용                               |
|------|----------------------------------|
| 서비스명 | review-service                   |
| 역할   | 리뷰 시스템 - 리뷰 CRUD, 평점 집계, 이미지 업로드 |
| 아키텍처 | Spring WebFlux (Reactive)        |
| 포트   | 8083 (기본)                        |

## 2. 기술 스택

| 기술                | 버전    | 용도                  |
|-------------------|-------|---------------------|
| Java              | 21+   | 메인 언어               |
| Spring Boot       | 4.0.2 | 애플리케이션 프레임워크        |
| Spring WebFlux    | -     | Reactive 웹 프레임워크    |
| Spring Data R2DBC | -     | MariaDB Reactive 연동 |
| gRPC              | -     | 서비스 간 통신 (서버 역할)    |
| Project Reactor   | -     | Mono/Flux           |

## 3. 디렉토리 구조

```
review-service/
├── src/main/java/com/matzip/review/
│   ├── ReviewApplication.java
│   ├── controller/
│   │   └── ReviewController.java
│   ├── service/
│   │   ├── ReviewService.java
│   │   ├── LikeService.java
│   │   ├── ReportService.java
│   │   └── ImageUploadService.java
│   ├── repository/
│   │   ├── ReviewRepository.java
│   │   ├── ReviewImageRepository.java
│   │   ├── ReviewLikeRepository.java
│   │   └── ReportRepository.java
│   ├── domain/
│   │   ├── Review.java
│   │   ├── ReviewImage.java
│   │   ├── ReviewLike.java
│   │   └── Report.java
│   ├── dto/
│   │   ├── request/
│   │   └── response/
│   ├── grpc/
│   │   └── ReviewGrpcService.java      # gRPC 서버
│   └── config/
│       └── StorageConfig.java
├── src/main/resources/
│   └── application.yml
└── src/test/java/
```

## 4. 주요 API

| Method | Endpoint                                   | 설명         |
|--------|--------------------------------------------|------------|
| GET    | /api/v1/reviews                            | 리뷰 목록      |
| POST   | /api/v1/reviews                            | 리뷰 작성      |
| GET    | /api/v1/reviews/{id}                       | 리뷰 상세      |
| PUT    | /api/v1/reviews/{id}                       | 리뷰 수정      |
| DELETE | /api/v1/reviews/{id}                       | 리뷰 삭제      |
| POST   | /api/v1/reviews/{id}/like                  | 좋아요        |
| DELETE | /api/v1/reviews/{id}/like                  | 좋아요 취소     |
| POST   | /api/v1/reviews/{id}/report                | 신고         |
| GET    | /api/v1/restaurants/{restaurantId}/reviews | 레스토랑 리뷰 목록 |

## 5. 데이터베이스 스키마 (MariaDB)

### 5.1 reviews 테이블

```sql
CREATE TABLE reviews (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    restaurant_id VARCHAR(50) NOT NULL,  -- MongoDB ObjectId 참조
    rating TINYINT NOT NULL CHECK (rating BETWEEN 1 AND 5),
    content TEXT,
    visit_date DATE,
    like_count INT DEFAULT 0,
    status VARCHAR(20) DEFAULT 'ACTIVE',            -- Java Enum: ReviewStatus
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    FOREIGN KEY (user_id) REFERENCES users(id),
    INDEX idx_restaurant (restaurant_id),
    INDEX idx_user (user_id),
    INDEX idx_created (created_at DESC)
);
```

### 5.2 review_images 테이블

```sql
CREATE TABLE review_images (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    review_id BIGINT NOT NULL,
    image_url VARCHAR(500) NOT NULL,
    image_order TINYINT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (review_id) REFERENCES reviews(id) ON DELETE CASCADE
);
```

### 5.3 review_likes 테이블

```sql
CREATE TABLE review_likes (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    review_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (review_id) REFERENCES reviews(id) ON DELETE CASCADE,
    UNIQUE KEY uk_user_review (user_id, review_id)
);
```

### 5.4 reports 테이블

```sql
CREATE TABLE reports (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    reporter_id BIGINT NOT NULL,
    target_type VARCHAR(20) NOT NULL,               -- Java Enum: ReportTargetType
    target_id BIGINT NOT NULL,
    reason VARCHAR(20) NOT NULL,                    -- Java Enum: ReportReason
    description TEXT,
    status VARCHAR(20) DEFAULT 'PENDING',           -- Java Enum: ReportStatus
    admin_note TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    resolved_at TIMESTAMP,

    FOREIGN KEY (reporter_id) REFERENCES users(id),
    INDEX idx_status (status),
    INDEX idx_target (target_type, target_id)
);
```

### 5.5 Java Enum 정의

```java
// 리뷰 상태
public enum ReviewStatus {
    ACTIVE,          // 공개
    HIDDEN,          // 숨김 (관리자 처리)
    DELETED          // 삭제
}

// 신고 대상 타입
public enum ReportTargetType {
    REVIEW,          // 리뷰 신고
    USER             // 사용자 신고
}

// 신고 사유
public enum ReportReason {
    SPAM,            // 스팸/광고
    INAPPROPRIATE,   // 부적절한 내용
    FALSE_INFO,      // 허위 정보
    OTHER            // 기타
}

// 신고 처리 상태
public enum ReportStatus {
    PENDING,         // 대기 중
    RESOLVED,        // 처리 완료
    DISMISSED        // 기각
}
```

> **참고**: DB에는 VARCHAR로 저장되며, R2DBC Converter를 통해 Java Enum으로 자동 변환됩니다.

## 6. 평점 집계 로직

### 6.1 레스토랑별 평균 평점

```java
// 리뷰 작성/수정/삭제 시 평균 평점 재계산
public Mono<Double> calculateAverageRating(String restaurantId) {
    return reviewRepository.findByRestaurantIdAndStatus(restaurantId, "ACTIVE")
        .map(Review::getRating)
        .collectList()
        .map(ratings -> ratings.stream()
            .mapToInt(Integer::intValue)
            .average()
            .orElse(0.0));
}
```

### 6.2 집계 캐싱

- 평균 평점은 Valkey에 캐시 (TTL: 10분)
- 리뷰 변경 시 캐시 무효화

## 7. 이미지 업로드

### 7.1 지원 형식

| 항목         | 값                    |
|------------|----------------------|
| 허용 확장자     | jpg, jpeg, png, webp |
| 최대 파일 크기   | 5MB                  |
| 리뷰당 최대 이미지 | 5개                   |

### 7.2 저장 위치

| 환경 | 저장소                          |
|----|------------------------------|
| 개발 | 로컬 파일 시스템                    |
| 운영 | AWS S3 또는 NCP Object Storage |

## 8. 서비스 간 통신 (gRPC 서버)

```protobuf
service ReviewService {
  rpc GetReviewCountByRestaurant(ReviewCountRequest) returns (ReviewCountResponse);
  rpc GetReviewsByRestaurant(ReviewListRequest) returns (stream Review);
  rpc GetTopReviewedRestaurants(TopRestaurantsRequest) returns (TopRestaurantsResponse);
  rpc GetReviewStats(ReviewStatsRequest) returns (ReviewStatsResponse);
}
```

**gRPC 클라이언트 (연동 서비스)**

- admin-statistics-agent-service

## 9. 테스트 규칙

### 9.1 테스트 항목

- [ ] 리뷰 작성 - 유효한 데이터로 작성 성공
- [ ] 리뷰 작성 - 1-5점 외 평점으로 400 Bad Request
- [ ] 리뷰 수정 - 본인 리뷰만 수정 가능
- [ ] 리뷰 삭제 - 본인 리뷰만 삭제 가능
- [ ] 좋아요 - 중복 좋아요 방지
- [ ] 신고 - 신고 접수 및 상태 관리
- [ ] 이미지 업로드 - 허용 형식만 업로드 성공
- [ ] 이미지 업로드 - 5MB 초과 시 400 Bad Request

### 9.2 테스트 도구

| 도구             | 용도               |
|----------------|------------------|
| JUnit 5        | 단위 테스트           |
| WebTestClient  | 통합 테스트           |
| StepVerifier   | Reactive 스트림 테스트 |
| Testcontainers | MariaDB 테스트 컨테이너 |

## 10. 개발 시 주의사항

1. **WebFlux 기반**: 블로킹 코드 사용 금지
2. **권한 검증**: 리뷰 수정/삭제 시 작성자 본인 확인 필수
3. **이미지 처리**: 비동기 업로드, 용량 초과 검증
4. **좋아요 카운트**: 동시성 문제 고려 (낙관적 락 또는 DB 레벨 처리)
5. **soft delete**: 리뷰 삭제 시 status를 DELETED로 변경

## 11. 환경 변수

| 변수명                | 설명                |
|--------------------|-------------------|
| `MARIADB_URL`      | MariaDB R2DBC URL |
| `MARIADB_USERNAME` | DB 사용자명           |
| `MARIADB_PASSWORD` | DB 비밀번호           |
| `STORAGE_TYPE`     | local 또는 s3       |
| `S3_BUCKET`        | S3 버킷명 (운영 환경)    |
| `S3_REGION`        | S3 리전             |

## 12. 참조 문서

| 문서       | 경로                                    |
|----------|---------------------------------------|
| API 설계   | `docs/prd/05-api.md` - 5.4            |
| 데이터 모델   | `docs/prd/04-data-model.md` - 4.1     |
| 시스템 아키텍처 | `docs/prd/03-architecture.md` - 3.3.4 |
