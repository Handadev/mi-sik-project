# crawling-service

## 빌드 및 실행

```bash
./gradlew bootRun                    # 개발 실행
./gradlew test                       # 테스트
./gradlew build                      # 빌드
```

| 항목 | 값 |
|------|-----|
| 포트 | 8086 |
| 아키텍처 | Spring MVC (동기식 - Playwright 호환) |
| DB | MongoDB |
| 캐시 | Redis (Geo 인덱스) |

> Spring MVC 사용 이유: Playwright Java API가 동기식이고, 배치 작업 특성상 동기 처리가 적합

## 주요 의존성

| 의존성 | 용도 |
|--------|------|
| Spring Boot 4.0.2 | 프레임워크 |
| Spring MVC | 동기 HTTP |
| Playwright (Java) | 웹 크롤링 |
| Spring Batch | 배치 스케줄링 |
| java-string-similarity | JaroWinkler, Levenshtein 유사도 |
| Uber H3 | 지리공간 인덱싱 |

## 패키지 구조

```
org.mesik.crawling/
├── controller/     CrawlController, DataSetController, MergeDataController
├── crawler/        Crawler(인터페이스), BlueRibbonCrawler, SikSinCrawler,
│                   MichelinCrawler, CrawlResult
│                   (세부 사항: crawler/CLAUDE.md 참조)
├── batch/          config/, tasklet/, listener/, scheduler/
│                   (세부 사항: batch/CLAUDE.md 참조)
├── converter/      BlueRibbonConverter, SikSinConverter, MichelinConverter,
│                   RestaurantConverter (CP 원본 → 표준 형식)
├── service/        CrawlService, DuplicateDetector, MergeDataService(Impl),
│                   BulkWriteService(Impl), DataSetService(Impl),
│                   CategoryMappingService
├── repository/     RestaurantRepository, CrawlRawDataRepository,
│                   H3IndexRepository(Impl), RestaurantGeoRepository(Impl),
│                   CpIdIndexRepository(Impl), DynamicCollectionRepository,
│                   RestaurantDetailRepository(Impl)
├── domain/         entity/ (Restaurant, CrawlRawData)
│                   dto/cp/ (BlueRibbonRawData, SikSinRawData, MichelinRawData)
├── util/           AddressNormalizer, H3IndexGenerator,
│                   PlaywrightHelper, StringSimilarityUtil
└── config/         PlaywrightConfig, BrowserManager, RedisConfig ...
```

세부 사항: `crawler/CLAUDE.md`, `batch/CLAUDE.md` 참조

## 크롤링 대상

| 플랫폼 | 컬렉션 | CP 타입 |
|--------|--------|---------|
| 블루리본 | blueRibbon | `CpType.BLUE_RIBBON` |
| 식신 | sikSin | `CpType.SIK_SIN` |
| 미슐랭 가이드 | michelin | `CpType.MICHELIN` |

## 코딩 규칙

### 데이터 처리 파이프라인

```
Playwright 크롤링 → CrawlRawData (temp 컬렉션)
    → RestaurantConverter (표준 형식 변환)
    → DuplicateDetector (3단계 중복 감지)
    → BulkWriteService (1000개 단위 MongoDB 저장)
    → Redis Geo 갱신
```

### 중복 감지 알고리즘

```
Step 1: Redis Geo 반경 100m 검색 → 없으면 신규 INSERT
Step 2: JaroWinkler 이름 유사도 ≥ 0.75 → 미달이면 신규 INSERT
Step 3: Levenshtein 주소 유사도 ≥ 0.90 → 미달이면 신규, 충족이면 UPDATE(병합)
```

### 주의사항

1. **Spring MVC**: WebFlux 사용 불가 (Playwright 동기 API 충돌)
2. **BrowserManager**: Playwright 브라우저 인스턴스 사용 후 반드시 `close()` 호출
3. **크롤링 윤리**: robots.txt 준수, 크롤러별 딜레이 적용
4. **Bulk Write**: 1000개 단위 처리 (`BulkWriteService`)
5. **주소 정규화**: 도로명 + 건물번호까지만 추출 (`AddressNormalizer`)

## 참조 문서

| 문서 | 경로 |
|------|------|
| 아키텍처 | `docs/prd/03-architecture.md` - 3.3.7 |
| 데이터 모델 | `docs/prd/04-data-model.md` - 4.2 |
