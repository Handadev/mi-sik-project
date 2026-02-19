# restaurant-service/cache

Valkey(Redis) 기반 다층 캐시 레이어.

## 파일 목록

| 파일 | 역할 |
|------|------|
| `RestaurantCacheKeys.java` | 캐시 키 상수 정의 |
| `H3SetCacheService.java / Impl` | H3 셀별 음식점 ID 집합 캐시 |
| `PopularCacheService.java / Impl` | 인기 음식점 캐시 |
| `PopularRestaurantCache.java` | 인기 음식점 캐시 데이터 모델 |
| `RegionalCacheService.java / Impl` | 지역별 음식점 캐시 |
| `RegionalRestaurantCache.java` | 지역별 캐시 데이터 모델 |
| `CacheEvictionService.java / Impl` | 캐시 무효화 |

## 캐시 패턴

```java
// 인터페이스 + Impl 구조
// CacheService 인터페이스 → CacheServiceImpl 구현
// 캐시 키는 RestaurantCacheKeys 상수 사용
```

## 캐시 키 구조

```
restaurant:h3:{resolution}:{h3Index}   → H3 셀 음식점 ID 집합 (Set)
restaurant:popular:{category}          → 인기 음식점 목록 (List)
restaurant:regional:{province}         → 지역별 음식점 목록 (List)
```

## 주의사항

- H3SetCache: Viewport 내 마커 렌더링에 사용 (조회 빈도 높음)
- PopularCache: 스케줄러(`PopularCacheRefreshScheduler`)로 갱신
- CacheEviction: 음식점 데이터 변경 시 연관 키 전체 삭제
