# restaurant-service CLAUDE.md

## Quick Reference

| 항목 | 값 |
|------|-----|
| 포트 | 8082 (HTTP), 9092 (gRPC) |
| 아키텍처 | Spring WebFlux (Reactive) |
| DB | MongoDB (Reactive) |
| 역할 | 맛집 조회, 위치 기반 검색, H3 인덱싱 |

---

## 구현 상태 (Phase 4)

| 기능 | 상태 | 비고 |
|------|------|------|
| 4.3.3 평점 필드 추가 | ⏳ 대기 | avgRating, reviewCount 필드 |

### 다음 작업
- Restaurant 도메인에 `avgRating`, `reviewCount` 필드 추가
- gRPC 서버에서 평점 업데이트 수신 엔드포인트 구현
- review-service와 연동 테스트

---

## 기술 스택

| 기술 | 용도 |
|------|------|
| Spring Boot 4.0.2 | 프레임워크 |
| Spring Data MongoDB Reactive | MongoDB 연동 |
| Uber H3 | 지리공간 인덱싱 |
| gRPC | 서비스 간 통신 |

---

## 디렉토리 구조

```
src/main/java/org/mesik/restaurant/
├── controller/RestaurantController.java
├── service/
│   ├── RestaurantService.java
│   └── SearchService.java
├── repository/RestaurantRepository.java
├── domain/
│   ├── Restaurant.java
│   ├── CpId.java
│   ├── Score.java
│   └── H3Index.java
└── grpc/RestaurantGrpcService.java
```

---

## 주요 API

| Method | Endpoint | 설명 |
|--------|----------|------|
| GET | /api/v1/restaurants | 목록 (필터/정렬) |
| GET | /api/v1/restaurants/{id} | 상세 |
| GET | /api/v1/restaurants/nearby | 위치 기반 검색 |
| GET | /api/v1/restaurants/search | 키워드 검색 |
| GET | /api/v1/restaurants/categories | 카테고리 목록 |

### 위치 기반 검색 파라미터

```
GET /api/v1/restaurants/nearby?
    lat=37.5665&lng=126.9780&radius=1000
    &category=한식&minRating=4.0
    &sort=rating&page=0&size=20
```

---

## H3 인덱싱

| 해상도 | 셀 크기 | 용도 |
|--------|---------|------|
| 5 | ~5km | 줌 아웃 |
| 6 | ~1km | 중간 |
| 7 | ~200m | 줌 인 |
| 8 | ~40m | 상세 |

---

## MongoDB 스키마

```javascript
{
  _id: String,
  cpId: { blueRibbonId, sikSinId, michelinId },
  name: String,
  address: String,
  coordinates: { type: "Point", coordinates: [lng, lat] },
  foodTypes: [String],
  h3Index: { resFive, resSix, resSeven, resEight },
  avgRating: Number,      // Phase 4.3.3 추가 예정
  reviewCount: Number,    // Phase 4.3.3 추가 예정
  // ...
}
```

---

## 주의사항

1. **WebFlux**: `block()` 호출 금지
2. **GeoSpatial**: 2dsphere 인덱스 필수
3. **H3 해상도**: 줌 레벨에 맞는 해상도 선택
4. **캐싱**: 자주 조회되는 데이터 Valkey 캐시

---

## 참조 문서

| 문서 | 경로 |
|------|------|
| API 설계 | `docs/prd/05-api.md` - 5.3 |
| 데이터 모델 | `docs/prd/04-data-model.md` - 4.2 |
