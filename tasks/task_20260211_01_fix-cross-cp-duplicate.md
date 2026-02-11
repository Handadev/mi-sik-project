# Task: Cross-CP-Type 중복 감지 실패 수정

## 상태: [x] 완료

## 문제

BlueRibbon과 SikSin에서 동일한 레스토랑이 별도 문서로 저장됨.
`registerCacheData()`에서 Detail Hash를 `:new` 접미사 키에만 저장하지만,
`DuplicateDetector`는 live 키(접미사 없음)에서 조회하여 cross-CP-type 중복 감지 실패.

## 근본 원인

`registerCacheData()` 캐시 저장과 `DuplicateDetector` 캐시 조회 간의 키 불일치

| 캐시 | 저장 키 | 조회 키 | 결과 |
|------|---------|---------|------|
| Redis Geo | `restaurant:geo` | `restaurant:geo` | 일치 |
| Detail Hash | `restaurant:detail:{id}:new` | `restaurant:detail:{id}` | 불일치 |
| CP ID Index | 미저장 | `restaurant:cpindex` | 불일치 |

## 수정 범위

| 파일 | 변경 |
|------|------|
| `crawling-service/.../DataSetServiceImpl.java` | `registerCacheData()`에 1줄 추가 |
| `crawling-service/.../DataSetServiceTest.java` | 기존 테스트 수정 + live 키 검증 |
| `crawling-service/.../DuplicateMergeIntegrationTest.java` | Cross-CP 시나리오 추가 |

## 컴포넌트 태스크

- [x] `crawling-service/tasks/task_20260211_01_fix-cross-cp-duplicate.md`
