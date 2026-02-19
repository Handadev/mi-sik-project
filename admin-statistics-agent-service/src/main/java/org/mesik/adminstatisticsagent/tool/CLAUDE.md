# admin-statistics-agent-service/tool

Claude Tool Use 패턴 구현. 각 Tool이 Claude API에 등록되어 AI가 호출한다.

## 파일 목록

| 파일 | 역할 |
|------|------|
| `StatisticsTool.java` | Tool 인터페이스 (getName, getDescription, getInputSchema, execute) |
| `ToolRegistry.java` | 모든 Tool 등록/관리, Claude API 스키마 변환 |
| `RestaurantRankingTool.java` | 음식점 순위 조회 Tool |
| `ReviewStatsTool.java` | 리뷰 통계 조회 Tool |
| `TimeSeriesDataTool.java` | 시계열 데이터 조회 Tool |
| `CategoryDistributionTool.java` | 카테고리 분포 조회 Tool |

## Tool 인터페이스

```java
public interface StatisticsTool {
    String getName();                           // Claude에 등록될 tool 이름
    String getDescription();                    // Claude용 설명
    Map<String, Object> getInputSchema();       // JSON Schema 형식
    Map<String, Object> execute(Map<String, Object> input); // 실행 결과
}
```

## 실행 흐름

```
Claude API (tool_use 응답)
    → ToolExecutor.execute(toolName, input)
    → ToolRegistry.getTool(toolName).execute(input)
    → gRPC로 데이터 조회 (RestaurantGrpcClient 등)
    → Map<String, Object> 반환
    → ChartSpecConverter 변환 → ChartSpec
```

## Tool 추가 방법

1. `StatisticsTool` 구현
2. `ToolRegistry`에 `@Component`로 자동 등록 (List<StatisticsTool> 주입)
3. `dto/tool/` 에 결과 DTO 추가
4. `ChartSpecConverter`에 변환 로직 추가
