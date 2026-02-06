# review-service 작업 일지 - 2026-02-06

## 작업 내역

### [x] Phase 1: Proto 정의
- [x] review.proto에 2개 RPC 추가
  - GetOverallReviewStats: 전체 리뷰 통계 (별점 분포)
  - GetReviewCountByDateRange: 기간별 리뷰 수

### [x] Phase 2: gRPC 서버 구현
- [x] ReviewRepository에 3개 쿼리 메서드 추가
  - calculateOverallAverageRating(ReviewStatus)
  - getOverallRatingDistribution(ReviewStatus) → RatingCount record
  - countByDateRange(startDate, endDate, format) → DateLabelCount record
- [x] ReviewServiceGrpcServer에 getOverallReviewStats() 구현
- [x] ReviewServiceGrpcServer에 getReviewCountByDateRange() 구현
- [x] Proto 컴파일 확인
- [x] 서비스 빌드 확인

## 메모
- MariaDB DATE_FORMAT 사용: DAY="%Y-%m-%d", WEEK="%Y-W%v", MONTH="%Y-%m"
- ReviewStatus.ACTIVE 필터링
- R2DBC @Query 사용
