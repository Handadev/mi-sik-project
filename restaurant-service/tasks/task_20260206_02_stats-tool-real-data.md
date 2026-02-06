# restaurant-service 작업 일지 - 2026-02-06

## 작업 내역

### [x] Phase 1: Proto 정의
- [x] restaurant.proto에 3개 RPC 추가
  - GetTopRestaurants: 인기 레스토랑 조회
  - GetRestaurantStatsByGroup: 그룹별 통계 (카테고리/지역)
  - GetRestaurantCountByDateRange: 기간별 등록 수
- [x] 메시지 타입 추가: TopRestaurantsRequest/Response, RankedRestaurant, StatsGroupRequest/Response, GroupStats

### [x] Phase 2: gRPC 서버 구현
- [x] RestaurantServiceGrpcServer에 ReactiveMongoTemplate 주입
- [x] getTopRestaurants() 구현 - MongoDB Query + Sort + Limit, category/province 필터
- [x] getRestaurantStatsByGroup() 구현 - MongoDB Aggregation ($group by mainCategory/province)
- [x] getRestaurantCountByDateRange() 구현 - MongoDB Aggregation ($dateToString + interval)
- [x] Proto 컴파일 확인
- [x] 서비스 빌드 확인

## 메모
- ReactiveMongoTemplate의 aggregate() 활용
- Restaurant 엔티티 필드: reviewCount, avgRating, mainCategory, province, createdAt
- $dateToString format: DAY="%Y-%m-%d", WEEK="%Y-W%V", MONTH="%Y-%m"
