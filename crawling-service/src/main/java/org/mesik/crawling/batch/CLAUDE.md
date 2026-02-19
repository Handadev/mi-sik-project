# crawling-service/batch

Spring Batch 기반 크롤링 배치 작업 구성.

## 파일 목록

| 파일 | 역할 |
|------|------|
| `config/BatchConfig.java` | Spring Batch 기본 설정 (JobRepository, TransactionManager) |
| `config/CrawlJobConfig.java` | 크롤링 Job 정의 (Step 구성) |
| `tasklet/CrawlTasklet.java` | 크롤링 실행 Tasklet (모든 Crawler 순차 실행) |
| `tasklet/DataSyncTasklet.java` | 데이터 동기화 Tasklet (temp → 본 컬렉션) |
| `listener/JobCompletionListener.java` | Job 완료 후 Redis Geo 갱신 트리거 |
| `scheduler/CrawlScheduler.java` | 주 1회 크롤링 Job 실행 (`@Scheduled`) |

## Job 구성

```
CrawlJob
  Step 1: CrawlTasklet     (크롤링 → temp 컬렉션 저장)
  Step 2: DataSyncTasklet  (temp → restaurants 컬렉션 변환/저장)
  → JobCompletionListener  (Redis Geo 갱신)
```

## 주의사항

- Spring Batch Job: H2 인메모리 DB 사용 (메타데이터 저장)
- `CrawlTasklet`: 각 Crawler를 순차 실행 (병렬 크롤링 금지 - 봇 감지 방지)
- 배치 중 에러 발생 시 해당 CP만 스킵, 나머지 계속 실행
- Bulk Write 1000개 단위 (`BulkWriteService`)
