# crawling-service: API 방식 크롤링 리팩토링

## 상위 Task
- [task_20260127_03_crawl-refactor.md](../../tasks/task_20260127_03_crawl-refactor.md)

---

## Phase R-1: 공통 인프라 변경

### R-1.1 WebClientConfig 신규 생성
- [x] `config/WebClientConfig.java` 생성
- [x] WebClient Bean 설정 (max buffer size 10MB)
- [x] 테스트 작성

### R-1.2 PlaywrightHelper 유틸리티 생성
- [x] `util/PlaywrightHelper.java` 생성
- [x] BaseCrawler의 유틸리티 메서드 이동
- [x] 테스트 작성

### R-1.3 Selector 파일 삭제
- [x] `crawler/selector/BlueRibbonSelectors.java` 삭제
- [x] `crawler/selector/SikSinSelectors.java` 삭제
- [x] `crawler/selector/MichelinSelectors.java` 삭제
- [x] `crawler/BaseCrawler.java` 삭제
- [x] Selector 테스트 파일 삭제

---

## Phase R-2: BlueRibbon API 전환

### R-2.1 BlueRibbonCrawler API 직접 호출로 재작성
- [x] BaseCrawler 상속 제거
- [x] WebClient 주입
- [x] API 직접 호출 구현:
  - Count: `https://www.bluer.co.kr/api/v1/search-single-tab`
  - List: `https://www.bluer.co.kr/api/v1/restaurants?page={n}&size=30`
- [x] 테스트 재작성 (WireMock 사용)

### R-2.2 BlueRibbonRawData (기존 구조 유지)
- [x] API 응답을 기존 DTO 구조로 매핑
- [x] Converter 수정 불필요 (동일 구조 유지)

---

## Phase R-3: SikSin API 전환

### R-3.1 SikSinCrawler 토큰 추출 + API 호출로 재작성
- [x] BaseCrawler 상속 제거
- [x] Playwright로 토큰 추출 (`window.__INITIAL_STATE__`)
- [x] WebClient로 API 호출:
  - Area: `https://api.siksinhot.com/v1/hp/area`
  - List: `https://api.siksinhot.com/v1/hp?idx={offset}&limit=30`
- [x] 국외 지역 필터링
- [x] 테스트 재작성 (WireMock + Mockito)

### R-3.2 SikSinRawData (기존 구조 유지)
- [x] API 응답을 기존 DTO 구조로 매핑
- [x] Converter 수정 불필요 (동일 구조 유지)

---

## Phase R-4: Michelin Response Interception 전환

### R-4.1 MichelinCrawler Response interception으로 재작성
- [x] Response interception 구현
- [x] `page.onResponse()` 로 Algolia API 응답 캡처
- [x] URL 조건: "algolia", "net", "queries" 포함
- [x] `results[0].hits` 배열 추출
- [x] 한국 데이터 필터링 (`country.code == "KR"`)
- [x] 테스트 재작성 (Mockito)

### R-4.2 MichelinRawData (기존 구조 유지)
- [x] API 응답을 기존 DTO 구조로 매핑
- [x] Converter 수정 불필요 (동일 구조 유지)

---

## Phase R-5: 정리 및 검증

### R-5.1 CrawlService 업데이트
- [x] BaseCrawler → Crawler 인터페이스로 변경
- [x] 테스트 업데이트

### R-5.2 전체 테스트 검증
- [x] `./gradlew :crawling-service:test` 실행
- [x] 모든 테스트 통과 확인 (64개 테스트)

### R-5.3 기타 수정
- [x] PlaywrightProperties @Component 중복 제거
- [x] 통합 테스트 비활성화 (MongoDB 연결 필요)

---

## 완료된 변경 사항

### 신규 생성
| 파일 | 용도 |
|------|------|
| `config/WebClientConfig.java` | WebClient Bean 설정 |
| `util/PlaywrightHelper.java` | Playwright 유틸리티 (static helper) |
| `crawler/Crawler.java` | 크롤러 인터페이스 |

### 수정
| 파일 | 작업 |
|------|------|
| `crawler/BlueRibbonCrawler.java` | API 직접 호출 방식으로 전면 재작성 |
| `crawler/SikSinCrawler.java` | 토큰 추출 + API 호출 방식으로 전면 재작성 |
| `crawler/MichelinCrawler.java` | Response interception 방식으로 전면 재작성 |
| `service/CrawlService.java` | Crawler 인터페이스 사용으로 변경 |
| `config/PlaywrightProperties.java` | @Component 어노테이션 제거 |

### 삭제
| 파일 | 사유 |
|------|------|
| `crawler/BaseCrawler.java` | Crawler 인터페이스로 대체 |
| `crawler/selector/BlueRibbonSelectors.java` | API 방식 전환으로 불필요 |
| `crawler/selector/SikSinSelectors.java` | API 방식 전환으로 불필요 |
| `crawler/selector/MichelinSelectors.java` | API 방식 전환으로 불필요 |

### 테스트 수정
| 파일 | 작업 |
|------|------|
| `*CrawlerTest.java` | WireMock/Mockito 기반 API 모킹으로 재작성 |
| `CrawlServiceTest.java` | Crawler 인터페이스 사용으로 변경 |
| `PlaywrightConfigTest.java` | @SpringBootTest 제거 |
| `CrawlingServiceApplicationTests.java` | @Disabled 추가 (MongoDB 필요) |
| `SelectorsTest.java` | 삭제 |

---

## 의존성 추가 (build.gradle)

```groovy
// WebClient (API 호출)
implementation 'org.springframework.boot:spring-boot-starter-webflux'

// Jackson (JSON 처리)
implementation 'com.fasterxml.jackson.core:jackson-databind'

// Test - WireMock
testImplementation 'org.wiremock:wiremock-standalone:3.10.0'
```
