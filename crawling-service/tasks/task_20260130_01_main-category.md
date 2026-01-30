# crawling-service 작업 일지 - 2026-01-30

## 작업 내역

### [x] Phase 2: 대분류 카테고리 시스템

#### 2.1 도메인 추가
- [x] 1. MainCategory Enum 테스트 작성
- [x] 2. MainCategory Enum 구현 (domain/enums/MainCategory.java)
- [x] 3. Restaurant.mainCategory 필드 추가

#### 2.2 매핑 서비스 (TDD)
- [x] 4. CategoryMappingServiceTest 테스트 작성
- [x] 5. CategoryMappingService 구현
- [x] 6. 키워드 매핑 데이터 작성 (CategoryMappingService 내부)

#### 2.3 Converter 수정
- [x] 7. BlueRibbonConverterTest 테스트 수정
- [x] 8. BlueRibbonConverter mainCategory 설정 추가
- [x] 9. SikSinConverterTest 테스트 수정
- [x] 10. SikSinConverter mainCategory 설정 추가
- [x] 11. MichelinConverterTest 테스트 수정
- [x] 12. MichelinConverter mainCategory 설정 추가

#### 2.4 병합 로직 수정
- [x] 13. MergeDataServiceTest 테스트 수정
- [x] 14. MergeDataServiceImpl mainCategory 병합 로직 추가

## 메모
- TDD: 테스트 먼저 작성 → 구현 → 리팩토링
