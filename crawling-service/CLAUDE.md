# crawling-service CLAUDE.md

## 1. 서비스 개요

| 항목   | 내용                                           |
|------|----------------------------------------------|
| 서비스명 | crawling-service                             |
| 역할   | 크롤링 + 데이터 처리 - Playwright 크롤링, 중복 감지, 데이터 병합 |
| 아키텍처 | Spring MVC (동기식)                             |
| 포트   | 8086 (기본)                                    |

> **Note**: Playwright의 동기적 API 특성과 배치 작업의 순차적 처리 요구사항으로 Spring MVC 방식을 사용합니다.

## 2. 기술 스택

| 기술                     | 버전    | 용도                                 |
|------------------------|-------|------------------------------------|
| Java                   | 21+   | 메인 언어                              |
| Spring Boot            | 4.0.2 | 애플리케이션 프레임워크                       |
| Spring Web MVC         | -     | 동기식 웹 프레임워크                        |
| Spring Data MongoDB    | -     | MongoDB 연동                         |
| Spring Data Redis      | -     | Redis Geospatial 연동                |
| Spring Batch           | -     | 배치 작업 스케줄링                         |
| Playwright (Java)      | -     | 웹 크롤링                              |
| java-string-similarity | -     | JaroWinkler, NormalizedLevenshtein |
| Uber H3                | -     | 지리공간 Hexagonal 인덱싱                 |

## 3. 디렉토리 구조

```
crawling-service/
├── src/main/java/com/matzip/crawling/
│   ├── CrawlingApplication.java
│   ├── controller/
│   │   ├── CrawlController.java         # 크롤링 API
│   │   ├── DataSetController.java       # 데이터 동기화 API
│   │   └── MergeDataController.java     # 수동 병합 API
│   ├── service/
│   │   ├── crawler/
│   │   │   ├── BlueRibbonCrawler.java
│   │   │   ├── SikSinCrawler.java
│   │   │   └── MichelinCrawler.java
│   │   ├── converter/
│   │   │   ├── BlueRibbonConverter.java
│   │   │   ├── SikSinConverter.java
│   │   │   └── MichelinConverter.java
│   │   ├── DataSetService.java          # CP 컬렉션 동기화
│   │   ├── DuplicateDetectionService.java  # 중복 감지
│   │   ├── MergeDataService.java        # 데이터 병합
│   │   └── GeoService.java              # Redis Geo 관리
│   ├── repository/
│   │   ├── BlueRibbonRepository.java
│   │   ├── SikSinRepository.java
│   │   ├── MichelinRepository.java
│   │   ├── RestaurantRepository.java
│   │   └── RedisGeoRepository.java
│   ├── domain/
│   │   ├── BlueRibbon.java
│   │   ├── SikSin.java
│   │   ├── Michelin.java
│   │   └── Restaurant.java
│   ├── util/
│   │   ├── AddressNormalizer.java       # 주소 정규화
│   │   └── SimilarityCalculator.java    # 유사도 계산
│   ├── batch/
│   │   └── CrawlBatchConfig.java        # 배치 스케줄러
│   └── config/
│       ├── PlaywrightConfig.java
│       └── MongoConfig.java
├── src/main/resources/
│   └── application.yml
└── src/test/java/
```

## 4. 주요 API

### 4.1 크롤링 API

| Method | Endpoint                 | 설명          |
|--------|--------------------------|-------------|
| POST   | /api/v1/crawl/blueribbon | 블루리본 크롤링 시작 |
| POST   | /api/v1/crawl/siksin     | 식신 크롤링 시작   |
| POST   | /api/v1/crawl/michelin   | 미슐랭 크롤링 시작  |
| GET    | /api/v1/crawl/status     | 크롤링 상태 조회   |

### 4.2 데이터 동기화 API

| Method | Endpoint                                   | 설명                    |
|--------|--------------------------------------------|-----------------------|
| POST   | /api/v1/data-set/set-blueribbon            | 블루리본 temp → 본 컬렉션 동기화 |
| POST   | /api/v1/data-set/set-siksin                | 식신 temp → 본 컬렉션 동기화   |
| POST   | /api/v1/data-set/set-michelin              | 미슐랭 temp → 본 컬렉션 동기화  |
| POST   | /api/v1/data-set/blueribbon/set-restaurant | 블루리본 → Restaurant 변환  |
| POST   | /api/v1/data-set/siksin/set-restaurant     | 식신 → Restaurant 변환    |
| POST   | /api/v1/data-set/michelin/set-restaurant   | 미슐랭 → Restaurant 변환   |
| POST   | /api/v1/data-set/set-geo                   | Redis Geospatial 갱신   |

### 4.3 수동 병합 API

| Method | Endpoint                                 | 설명         |
|--------|------------------------------------------|------------|
| POST   | /api/v1/merge-data/merge-restaurant-data | 레스토랑 수동 병합 |

```json
// 수동 병합 요청
{
  "surviveRestaurantId": "uuid-xxx",    // 남길 레스토랑 ID
  "obsoleteRestaurantId": "uuid-yyy"    // 삭제할 레스토랑 ID
}
```

## 5. 크롤링 대상 플랫폼

| 플랫폼     | 특징                   | 컬렉션명                         | 우선순위 |
|---------|----------------------|------------------------------|------|
| 블루리본    | 한국 맛집 전문, 상세 정보 풍부   | blueRibbon_temp → blueRibbon | 높음   |
| 식신      | 국내 맛집 플랫폼, 지역별 맛집 정보 | sikSin_temp → sikSin         | 높음   |
| 미슐랭 가이드 | 글로벌 권위, 평점 신뢰도 높음    | michelin_temp → michelin     | 높음   |

## 6. 데이터 처리 파이프라인

### 6.1 전체 흐름

```
1️⃣ Playwright 크롤링 → MongoDB temp 컬렉션 저장
        ↓
2️⃣ CP 컬렉션 동기화 (POST /api/v1/data-set/set-{cp})
   - temp 컬렉션 데이터 → 본 컬렉션 upsert
   - 삭제된 데이터 제거
        ↓
3️⃣ Restaurant 변환 (POST /api/v1/data-set/{cp}/set-restaurant)
   - CP별 Converter로 표준 형식 변환
   - H3 인덱스 생성
        ↓
4️⃣ 중복 감지 (3단계 필터링)
        ↓
5️⃣ 데이터 병합 (Null-fill 방식)
        ↓
6️⃣ Redis Geospatial 갱신
```

### 6.2 중복 감지 알고리즘 (3단계)

```
Step 1: Redis Geospatial 조회
        반경 100m 이내 기존 레스토랑 검색
        → 없음: 신규 INSERT
        ↓
Step 2: 이름 유사도 검사 (JaroWinkler ≥ 0.75)
        예: "봉래헌" vs "봉래헌 메이필드호텔" → 0.831 ✓
        → 미달: 신규 INSERT
        ↓
Step 3: 주소 정규화 후 유사도 검사
        3-1. 주소 정규화 (도로명 + 건물번호까지 추출)
        3-2. NormalizedLevenshtein ≥ 0.90
        → 미달: 신규 INSERT
        → 모두 만족: 기존 레스토랑 UPDATE (병합)
```

### 6.3 주소 정규화 (AddressNormalizer)

```java
public class AddressNormalizer {
    // 도로명 주소 패턴: ~로/~길 + 건물번호까지 추출
    private static final Pattern ROAD_ADDRESS_PATTERN =
        Pattern.compile("^(.+[로길]\\s*\\d+(?:-\\d+)?)");

    public static String normalize(String address) {
        if (address == null) return "";

        // 공백 정규화
        String normalized = address.trim().replaceAll("\\s+", " ");

        // 도로명 + 건물번호까지만 추출
        Matcher matcher = ROAD_ADDRESS_PATTERN.matcher(normalized);
        if (matcher.find()) {
            return matcher.group(1).trim();
        }

        return normalized;
    }
}
```

**정규화 예시**

| 원본 주소                        | 정규화 결과            |
|------------------------------|-------------------|
| 서울특별시 강서구 방화대로 94 메이필드호텔 봉래헌 | 서울특별시 강서구 방화대로 94 |
| 서울 강남구 도산대로72길 16 지하1층       | 서울 강남구 도산대로72길 16 |

## 7. 데이터 병합 전략 (Null-fill)

| 필드           | 병합 전략                 |
|--------------|-----------------------|
| cpId         | 각 CP ID 개별 저장 (최대 3개) |
| score        | CP별 점수 개별 저장          |
| menu         | CP별 메뉴 정보 개별 저장       |
| site         | CP별 사이트 URL 개별 저장     |
| name/address | 먼저 값이 있는 CP 데이터 사용    |
| phone        | null이면 다른 CP 데이터로 채움  |
| foodTypes    | 모든 CP의 음식 종류 합집합      |
| parkingYn    | null이면 다른 CP 데이터로 채움  |

## 8. Playwright 설정

```java
try (Playwright playwright = Playwright.create()) {
    Browser browser = playwright.chromium().launch(
        new BrowserType.LaunchOptions().setHeadless(true)
    );
    Page page = browser.newPage();

    page.navigate("https://example.com/restaurant/123");
    page.waitForSelector(".restaurant-info");

    String name = page.locator(".restaurant-name").textContent();
    String address = page.locator(".address").textContent();
    // ...
}
```

| 항목    | 설정              |
|-------|-----------------|
| 브라우저  | Chromium (헤드리스) |
| 자동 대기 | 요소 로딩 자동 대기     |
| 타임아웃  | 30초 (페이지 로드)    |

## 9. 배치 스케줄링 (Spring Batch)

| 작업           | 주기    | 설명          |
|--------------|-------|-------------|
| 크롤링          | 주 1회  | 플랫폼별 순차 크롤링 |
| 데이터 동기화      | 크롤링 후 | 자동 트리거      |
| Redis Geo 갱신 | 동기화 후 | 자동 트리거      |

## 10. 테스트 규칙

### 10.1 테스트 항목

- [ ] 주소 정규화 - 다양한 주소 형식 정규화
- [ ] 이름 유사도 - JaroWinkler 0.75 임계값 검증
- [ ] 주소 유사도 - NormalizedLevenshtein 0.90 임계값 검증
- [ ] Redis Geo - 반경 검색 동작 검증
- [ ] 데이터 병합 - Null-fill 전략 검증
- [ ] CP Converter - 각 플랫폼 데이터 변환 검증

### 10.2 테스트 도구

| 도구             | 용도                      |
|----------------|-------------------------|
| JUnit 5        | 단위 테스트                  |
| MockMvc        | 통합 테스트                  |
| Testcontainers | MongoDB, Redis 테스트 컨테이너 |

## 11. 개발 시 주의사항

1. **Spring MVC 사용**: WebFlux가 아닌 동기식 MVC
2. **Playwright 리소스**: 브라우저 인스턴스 종료 필수
3. **크롤링 윤리**: robots.txt 준수, 적절한 딜레이
4. **대용량 처리**: Bulk Write 1000개 단위 배치
5. **Redis Geo 키**: "restaurantsGeo" 키 사용

## 12. 환경 변수

| 변수명                | 설명                |
|--------------------|-------------------|
| `MONGODB_URI`      | MongoDB 연결 URI    |
| `MONGODB_DATABASE` | 데이터베이스명           |
| `REDIS_HOST`       | Redis 호스트         |
| `REDIS_PORT`       | Redis 포트          |
| `CRAWL_DELAY_MS`   | 크롤링 요청 간 딜레이 (ms) |

## 13. 참조 문서

| 문서       | 경로                                    |
|----------|---------------------------------------|
| 시스템 아키텍처 | `docs/prd/03-architecture.md` - 3.3.7 |
| 데이터 모델   | `docs/prd/04-data-model.md` - 4.2     |
| 개발 단계    | `docs/prd/07-phases.md` - Phase 5     |
