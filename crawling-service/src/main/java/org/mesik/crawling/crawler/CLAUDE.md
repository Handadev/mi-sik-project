# crawling-service/crawler

Playwright 기반 웹 크롤러 구현체.

## 파일 목록

| 파일 | 역할 |
|------|------|
| `Crawler.java` | 크롤러 인터페이스 (`crawl(): List<CrawlResult>`) |
| `CrawlResult.java` | 크롤링 결과 래퍼 (rawData + cpType) |
| `BlueRibbonCrawler.java` | 블루리본 크롤러 구현체 |
| `SikSinCrawler.java` | 식신 크롤러 구현체 |
| `MichelinCrawler.java` | 미슐랭 가이드 크롤러 구현체 |

## 크롤러 인터페이스

```java
public interface Crawler {
    List<CrawlResult> crawl();  // Playwright Page 사용
    CpType getCpType();          // 크롤러 식별자
}
```

## 코딩 패턴

```java
// Playwright Page 사용 (BrowserManager에서 주입)
// 크롤링 후 converter/로 변환
Page page = browserManager.getPage();
// ... DOM 조작
CrawlRawData raw = toRawData(page);
return List.of(new CrawlResult(raw, CpType.BLUE_RIBBON));
```

## 주의사항

- `BrowserManager`: Page 인스턴스 관리, 사용 후 반드시 `close()` 호출
- `PlaywrightHelper`: 공통 대기/클릭 유틸리티
- robots.txt 준수: 각 크롤러에 딜레이 적용 (`Thread.sleep()`)
- 크롤링 결과는 `CrawlRawData`로 저장 후 converter에서 표준 형식으로 변환
