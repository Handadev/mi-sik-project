# restaurant-service 작업 일지 - 2026-02-09

## 작업 내역

### [x] Phase 2-A: H3 SET 캐시 서비스 구현

#### [x] 2.1 H3SetCacheService
- [x] 1. H3SetCacheService 인터페이스 정의
- [x] 2. H3SetCacheServiceImpl 테스트 작성 (SUNION + Pipeline HGETALL)
- [x] 3. H3SetCacheServiceImpl 구현
- [x] 4. Map → RestaurantResponse 변환 테스트
- [x] 5. Map → RestaurantResponse 변환 구현 (RestaurantResponse.fromDetailMap)

### [x] Phase 2-B: ViewportService 전환

#### [x] 2.2 ViewportService 수정
- [x] 1. ViewportService 테스트 수정 (H3SetCacheService 사용)
- [x] 2. ViewportService 구현 수정
- [x] 3. 필터/정렬/페이징 기존 로직 유지 확인

### [x] Phase 2-C: 기존 Viewport 캐시 정리

#### [x] 2.3 삭제 및 정리
- [x] 1. H3ViewportCache 삭제
- [x] 2. ViewportCacheService / ViewportCacheServiceImpl 삭제
- [x] 3. CacheEvictionServiceImpl — viewport eviction 제거
- [x] 4. RedisConfig — viewportCacheRedisTemplate 제거
- [x] 5. 기존 테스트 정리/업데이트

## 메모
- ReactiveRedisTemplate<String, String> 사용 (SET, Hash 모두 String)
- SUNION으로 여러 H3 셀 ID를 한 번에 합집합
- Pipeline HGETALL로 레스토랑 상세 일괄 조회
- 기존 zoomToResolution(), viewportToCells() 재사용
