# restaurant-service CLAUDE.md

## 1. 서비스 개요

| 항목   | 내용                              |
|------|---------------------------------|
| 서비스명 | restaurant-service              |
| 역할   | 맛집 조회/검색 - 위치 기반 검색, 필터링, 상세 조회 |
| 아키텍처 | Spring WebFlux (Reactive)       |
| 포트   | 8082 (기본)                       |

## 2. 기술 스택

| 기술                           | 버전    | 용도                  |
|------------------------------|-------|---------------------|
| Java                         | 21+   | 메인 언어               |
| Spring Boot                  | 4.0.2 | 애플리케이션 프레임워크        |
| Spring WebFlux               | -     | Reactive 웹 프레임워크    |
| Spring Data MongoDB Reactive | -     | MongoDB Reactive 연동 |
| Uber H3                      | -     | 지리공간 인덱싱            |
| gRPC                         | -     | 서비스 간 통신 (서버 역할)    |
| Project Reactor              | -     | Mono/Flux           |

## 3. 디렉토리 구조

```
restaurant-service/
├── src/main/java/com/matzip/restaurant/
│   ├── RestaurantApplication.java
│   ├── controller/
│   │   └── RestaurantController.java
│   ├── service/
│   │   ├── RestaurantService.java
│   │   └── SearchService.java
│   ├── repository/
│   │   └── RestaurantRepository.java
│   ├── domain/
│   │   ├── Restaurant.java
│   │   ├── CpId.java
│   │   ├── Score.java
│   │   ├── H3Index.java
│   │   └── Menu.java
│   ├── dto/
│   │   ├── request/
│   │   └── response/
│   ├── grpc/
│   │   └── RestaurantGrpcService.java  # gRPC 서버
│   └── config/
│       └── MongoConfig.java
├── src/main/resources/
│   └── application.yml
└── src/test/java/
```

## 4. 주요 API

| Method | Endpoint                       | 설명              |
|--------|--------------------------------|-----------------|
| GET    | /api/v1/restaurants            | 레스토랑 목록 (필터/정렬) |
| GET    | /api/v1/restaurants/{id}       | 레스토랑 상세         |
| GET    | /api/v1/restaurants/nearby     | 주변 레스토랑 (위치 기반) |
| GET    | /api/v1/restaurants/search     | 키워드 검색          |
| GET    | /api/v1/restaurants/{id}/menus | 메뉴 목록           |
| GET    | /api/v1/restaurants/categories | 카테고리 목록         |
| GET    | /api/v1/restaurants/popular    | 인기 레스토랑         |

### 4.1 위치 기반 검색 쿼리 파라미터

```
GET /api/v1/restaurants/nearby?
    lat=37.5665&
    lng=126.9780&
    radius=1000&
    category=한식&
    minRating=4.0&
    priceRange=10000-30000&
    sort=rating&
    page=0&
    size=20
```

## 5. 데이터베이스 스키마 (MongoDB)

### 5.1 restaurant 컬렉션

```javascript
{
  _id: String,                     // UUID
  cpId: {
    blueRibbonId: Long,            // 블루리본 원본 ID
    sikSinId: Long,                // 식신 원본 ID
    michelinId: Long               // 미슐랭 원본 ID
  },
  name: String,                    // 레스토랑명
  address: String,                 // 주소
  coordinates: {
    type: "Point",
    coordinates: [Number, Number]  // [longitude, latitude]
  },
  phone: String,                   // 전화번호
  site: {
    restaurantSite: String,        // 자체 웹사이트
    blueRibbonSite: String,        // 블루리본 페이지 URL
    sikSinSite: String,            // 식신 페이지 URL
    michelinSite: String           // 미슐랭 가이드 URL
  },
  foodTypes: [String],             // ["일식", "가이세키", "오마카세"]
  parkingYn: String,               // AVAILABLE, NOT_AVAILABLE
  valetYn: String,                 // AVAILABLE, NOT_AVAILABLE
  province: String,                // SEOUL, BUSAN, INCHEON, ...
  score: {
    blueRibbonScore: {
      ribbonCount: String          // RIBBON_ONE, RIBBON_TWO, RIBBON_THREE
    },
    sikSinScore: {
      sikSinCount: Number,         // 1~3 (식신 점수)
      userScore: Number            // 사용자 평점 (1.0~5.0)
    },
    michelinScore: {
      michelinType: String,        // ONE_STAR, TWO_STAR, THREE_STAR
      isGreenStar: Boolean         // 그린 스타 여부
    }
  },
  operatingHour: {
    open: String,                  // "11:00"
    close: String,                 // "22:00"
    openWeekend: String,
    closeWeekend: String,
    dayOff: String                 // 휴무일
  },
  h3Index: {
    resFive: String,               // ~5km 셀 (줌 아웃)
    resSix: String,                // ~1km 셀
    resSeven: String,              // ~200m 셀
    resEight: String               // ~40m 셀 (줌 인)
  },
  menu: {
    blueRibbonMenu: String,        // 블루리본 메뉴 정보 (텍스트)
    sikSinMenu: [{                 // 식신 메뉴 리스트
      menuNm: String,
      price: Number
    }]
  },
  createdAt: Date,
  updatedAt: Date
}
```

### 5.2 인덱스

```javascript
db.restaurant.createIndex({ "coordinates": "2dsphere" })
db.restaurant.createIndex({ "name": "text" })
db.restaurant.createIndex({ "cpId.blueRibbonId": 1 })
db.restaurant.createIndex({ "cpId.sikSinId": 1 })
db.restaurant.createIndex({ "cpId.michelinId": 1 })
db.restaurant.createIndex({ "h3Index.resSix": 1 })
db.restaurant.createIndex({ "province": 1 })
db.restaurant.createIndex({ "foodTypes": 1 })
```

## 6. H3 인덱싱

| 해상도 | 셀 크기  | 용도           |
|-----|-------|--------------|
| 5   | ~5km  | 줌 아웃 (도시 전체) |
| 6   | ~1km  | 중간 줌 레벨      |
| 7   | ~200m | 줌 인 (동네)     |
| 8   | ~40m  | 최대 줌 (상세)    |

### 6.1 H3 인덱스 활용

```java
// 현재 위치의 H3 셀과 주변 셀 조회
String h3Index = H3.geoToH3(lat, lng, resolution);
List<String> neighbors = H3.kRing(h3Index, 1);  // 주변 1링 포함

// MongoDB 쿼리
Query query = new Query(Criteria.where("h3Index.resSix").in(neighbors));
```

## 7. 서비스 간 통신 (gRPC 서버)

```protobuf
service RestaurantService {
  rpc GetRestaurantById(RestaurantIdRequest) returns (RestaurantResponse);
  rpc GetRestaurantsByIds(RestaurantIdsRequest) returns (RestaurantsResponse);
  rpc GetRestaurantsByH3Index(H3IndexRequest) returns (RestaurantsResponse);
  rpc GetTopRestaurantsByCategory(CategoryRequest) returns (RestaurantsResponse);
}
```

**gRPC 클라이언트 (연동 서비스)**

- admin-statistics-agent-service

## 8. 테스트 규칙

### 8.1 테스트 항목

- [ ] 레스토랑 상세 조회 - 존재하는 ID로 조회 성공
- [ ] 레스토랑 상세 조회 - 존재하지 않는 ID로 404 반환
- [ ] 위치 기반 검색 - 반경 내 레스토랑 반환
- [ ] 카테고리 필터링 - 지정된 카테고리만 반환
- [ ] 키워드 검색 - 이름에 키워드 포함된 레스토랑 반환
- [ ] 페이지네이션 동작 검증

### 8.2 테스트 도구

| 도구             | 용도               |
|----------------|------------------|
| JUnit 5        | 단위 테스트           |
| WebTestClient  | 통합 테스트           |
| StepVerifier   | Reactive 스트림 테스트 |
| Testcontainers | MongoDB 테스트 컨테이너 |

## 9. 개발 시 주의사항

1. **WebFlux 기반**: 블로킹 코드 사용 금지
2. **GeoSpatial 쿼리**: 2dsphere 인덱스 필수
3. **H3 해상도**: 줌 레벨에 따라 적절한 해상도 선택
4. **캐싱**: 자주 조회되는 데이터는 Valkey 캐시 활용
5. **페이지네이션**: 대용량 데이터 조회 시 반드시 페이징 적용

## 10. 환경 변수

| 변수명                | 설명                |
|--------------------|-------------------|
| `MONGODB_URI`      | MongoDB 연결 URI    |
| `MONGODB_DATABASE` | 데이터베이스명           |
| `VALKEY_HOST`      | Valkey(Redis) 호스트 |
| `VALKEY_PORT`      | Valkey 포트         |

## 11. 참조 문서

| 문서       | 경로                                    |
|----------|---------------------------------------|
| API 설계   | `docs/prd/05-api.md` - 5.3            |
| 데이터 모델   | `docs/prd/04-data-model.md` - 4.2     |
| 시스템 아키텍처 | `docs/prd/03-architecture.md` - 3.3.3 |
