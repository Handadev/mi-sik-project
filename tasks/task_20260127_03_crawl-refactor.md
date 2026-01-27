# 크롤링 서비스 API 방식 리팩토링

## 개요
웹 스크래핑 방식에서 API 직접 호출 방식으로 크롤링 서비스 전환

## 컴포넌트 Task
- [crawling-service](../crawling-service/tasks/task_20260127_02_crawl-refactor.md)

## Phase 진행 상황

| Phase | 설명 | 상태 |
|-------|------|------|
| R-1 | 공통 인프라 변경 | [x] |
| R-2 | BlueRibbon API 전환 | [x] |
| R-3 | SikSin API 전환 | [x] |
| R-4 | Michelin Response Interception 전환 | [x] |
| R-5 | 정리 및 검증 | [x] |

## 변경 사항 요약

### 신규 생성
- `config/WebClientConfig.java`
- `util/PlaywrightHelper.java`
- `crawler/Crawler.java`

### 수정
- `crawler/BlueRibbonCrawler.java` - API 직접 호출 방식
- `crawler/SikSinCrawler.java` - 토큰 추출 + API 호출
- `crawler/MichelinCrawler.java` - Response interception
- `service/CrawlService.java` - Crawler 인터페이스 사용

### 삭제
- `crawler/BaseCrawler.java`
- `crawler/selector/BlueRibbonSelectors.java`
- `crawler/selector/SikSinSelectors.java`
- `crawler/selector/MichelinSelectors.java`

## 테스트 결과
- 64개 테스트 통과
- 통합 테스트 (MongoDB 필요) 비활성화
