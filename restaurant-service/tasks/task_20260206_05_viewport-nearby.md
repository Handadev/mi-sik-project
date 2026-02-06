# restaurant-service 작업 일지 - 2026-02-06

## 작업 내역

### [x] Phase 1: 뷰포트 기반 조회 API 구현

- [x] 1. ViewportSearchRequest DTO 구현
- [x] 2. H3Util.viewportToCells() 구현
- [x] 3. H3ViewportCache DTO 구현
- [x] 4. RestaurantCacheKeys에 뷰포트 캐시 키 추가
- [x] 5. RedisConfig에 viewportCacheRedisTemplate Bean 추가
- [x] 6. ViewportCacheService 인터페이스 + 구현체
- [x] 7. ViewportService 구현
- [x] 8. RestaurantController /viewport 엔드포인트 구현
- [x] 9. CacheEvictionServiceImpl에 ViewportCacheService 무효화 추가

### [x] Phase 2: 기존 /nearby API 제거

- [x] 10. /nearby 엔드포인트 제거 (RestaurantController)
- [x] 11. NearbySearchRequest DTO 제거
- [x] 12. RestaurantService.findNearby() 제거
- [x] 13. RestaurantCustomRepository nearby 관련 메서드 정리
- [x] 14. 기존 nearby 관련 테스트 제거/수정
- [x] 15. 통합 테스트 및 리팩토링

## 참조 패턴
- MarkerCacheServiceImpl (cache/MarkerCacheServiceImpl.java) - 캐시 패턴 참조
- MarkerService (service/MarkerService.java) - H3 기반 조회 패턴 참조
- H3Util (util/H3Util.java) - viewportToCells() 추가 대상
- RestaurantCacheKeys (cache/RestaurantCacheKeys.java) - 캐시 키 추가 대상

## 메모
- API 스펙: GET /api/v1/restaurants/viewport?swLat&swLng&neLat&neLng&zoom&mainCategory&minRating&sort&page&size
- 응답: 기존 RestaurantListResponse 동일
