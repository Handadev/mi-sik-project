# crawling-service 작업 일지 - 2026-02-09

## 작업 내역

### [x] Phase 1-A: DTO + Repository 신규 생성

#### [x] 1.1 RestaurantDetailInfo DTO
- [x] 1. RestaurantDetailInfo 테스트 작성 (toMap/fromMap 변환)
- [x] 2. RestaurantDetailInfo 구현

#### [x] 1.2 RestaurantDetailRepository
- [x] 1. RestaurantDetailRepository 인터페이스 정의
- [x] 2. RestaurantDetailRepositoryImpl 테스트 작성
- [x] 3. RestaurantDetailRepositoryImpl 구현 (HSET, HGETALL, pipeline findByIds)

#### [x] 1.3 H3IndexRepository
- [x] 1. H3IndexRepository 인터페이스 정의
- [x] 2. H3IndexRepositoryImpl 테스트 작성
- [x] 3. H3IndexRepositoryImpl 구현 (SADD :new, RENAME, 고아 키 정리)

### [x] Phase 1-B: DataSetService 전환

#### [x] 1.4 DataSetServiceImpl 수정
- [x] 1. registerCacheData() 테스트 작성 (detail Hash + H3 SET 적재)
- [x] 2. registerCacheData() 구현
- [x] 3. finalizeSyncCache() 테스트 작성 (RENAME 패턴)
- [x] 4. finalizeSyncCache() 구현
- [x] 5. DuplicateDetector marker→detail 의존성 변경

#### [x] 1.5 기존 Marker 코드 정리
- [x] 1. RestaurantMarkerRepository → RestaurantDetailRepository 교체
- [x] 2. RestaurantMarkerInfo → RestaurantDetailInfo 교체 (통합 테스트 포함)
- [x] 3. 기존 테스트 업데이트
- [x] 4. RestaurantMarkerRepository/Impl/Test 삭제
- [x] 5. 전체 테스트 통과 확인

## 메모
- 기존 restaurant:marker:{id}를 restaurant:detail:{id}로 통합
- H3 SET 키: restaurant:h3:{resolution}:{h3Index}
- 전체 교체 패턴: :new 접미사 → RENAME으로 원자 교체
- CpIdIndexRepository는 기존 로직 그대로 유지
- RestaurantMarkerInfo는 CpIdIndexRepository에서 아직 사용 중이므로 삭제하지 않음
- RestaurantDetailInfo.toMarkerInfo()로 호환성 유지
