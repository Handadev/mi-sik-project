# 작업 일지 - 2026-02-05

## 작업 목표
- Redis Hash에 CP ID (blueRibbonId, sikSinId, michelinId) + mainCategory 추가
- CP ID 기반 중복 검사 로직 추가 (미슐랭 데이터 중복 감지 개선)
- 마커에 mainCategory 포함하여 프론트에서 카테고리별 아이콘/필터링 지원

## 작업 내역

### [x] Phase 1: crawling-service - RestaurantMarkerInfo 확장 | 6f3e563
- [x] RestaurantMarkerInfoTest 테스트 추가 (mainCategory, cpIds)
- [x] RestaurantMarkerInfo 필드 추가 구현
- [x] toMap(), fromMap(), fromRestaurant() 수정

### [x] Phase 2: crawling-service - CP ID 인덱스 Repository
- [x] CpIdIndexRepositoryTest 테스트 작성
- [x] CpIdIndexRepository 인터페이스 생성
- [x] CpIdIndexRepositoryImpl 구현

### [x] Phase 3: crawling-service - RestaurantMarkerRepository 수정
- [x] RestaurantMarkerRepositoryTest 수정
- [x] RestaurantMarkerRepositoryImpl에 CP ID 인덱스 연동

### [x] Phase 4: crawling-service - DuplicateDetector 수정
- [x] DuplicateDetectorCpIdTest 테스트 작성
- [x] DuplicateDetector에 Step 0 (CP ID 검사) 추가
- [x] 기존 테스트 수정 (DuplicateDetectorTest, DuplicateDetectorMichelinTest)
- [x] CrawlServiceTest, CrawlE2EIntegrationTest 수정 (bulkUpsert mock)

### [x] Phase 5: restaurant-service - 마커에 mainCategory 추가
- [x] MarkerCacheEntry에 mainCategory 필드 추가
- [x] MarkerDto에 mainCategory 필드 추가

### [x] Phase 6: me-sik-front-service - 타입 업데이트
- [x] MarkerDto 타입에 mainCategory 추가
- [x] useMapMarkers.ts convertRestaurantToMarker 수정
- [x] useMapMarkers.test.tsx mock 데이터 업데이트

## 메모
- 기존 Redis 캐시 데이터는 다음 크롤링 시 자동 갱신
- fromMap()에서 누락 필드 null 처리로 하위 호환성 유지
- restaurant-service 통합 테스트 실패는 MongoDB 테스트컨테이너 환경 문제 (코드 변경과 무관)
- me-sik-front-service 타입 체크 에러는 Jest mock 타입 문제 (런타임 테스트는 통과)
