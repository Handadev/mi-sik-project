# crawling-service 작업 일지 - 2026-02-04

## 작업 내역

### [x] Phase 1: 미슐랭 중복 감지 로직 수정

#### 1.1 설정 확장 (TDD)
- [x] 1. DuplicateDetectionProperties 테스트 작성
- [x] 2. MichelinProperties 내부 record 추가
- [x] 3. application.yml michelin 설정 추가

#### 1.2 중복 감지 로직 수정 (TDD)
- [x] 4. DuplicateDetectorMichelinTest 테스트 작성
  - 미슐랭 데이터 식별 테스트
  - 미슐랭 데이터 주소 검사 스킵 테스트
  - 미슐랭 데이터 높은 이름 임계값 테스트
  - 일반 데이터 기존 로직 유지 테스트
- [x] 5. DuplicateDetector 미슐랭 로직 구현
  - isMichelinData() 헬퍼 메서드
  - shouldSkipAddressCheck() 헬퍼 메서드
  - calculateSimilarity() 조건부 로직

#### 1.3 검증
- [x] 6. 기존 DuplicateDetectorTest 회귀 확인
- [x] 7. 중복 감지 관련 테스트 전체 통과 확인

---

## 수정 대상 파일

| 파일 | 변경 |
|------|------|
| `DuplicateDetectionProperties.java` | MichelinProperties 추가 |
| `application.yml` | michelin 설정 섹션 추가 |
| `DuplicateDetector.java` | 조건부 주소 검사 로직 |
| `DuplicateDetectorMichelinTest.java` | 신규 테스트 파일 |

---

## 메모
- TDD: 테스트 먼저 작성 → 구현 → 리팩토링
- 미슐랭 데이터 식별: `cpId.michelinId != null`
- 미슐랭 이름 임계값: 0.85 (일반: 0.75)
- 주소 검사 스킵 조건: 미슐랭 데이터 + normalizedAddress 빈 문자열
