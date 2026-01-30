# restaurant-service 작업 일지 - 2026-01-30

## 작업 내역

### [x] Phase 3: 대분류 카테고리 API

#### 3.1 도메인 수정
- [x] 1. MainCategory Enum 생성 (domain/enums/MainCategory.java)
- [x] 2. Restaurant.mainCategory 필드 추가

#### 3.2 DTO 수정
- [x] 3. MainCategoryResponse DTO 생성
- [x] 4. RestaurantResponse mainCategory 필드 추가
- [x] 5. SearchRequest mainCategory 파라미터 추가

#### 3.3 Repository 수정
- [x] 6. findAllMainCategories() 메서드 구현
- [x] 7. searchWithFilters mainCategory 필터 추가

#### 3.4 Controller 수정
- [x] 8. GET /main-categories API 추가
- [x] 9. 기존 검색 API mainCategory 파라미터 처리

## 메모
- 기존 /categories API는 유지 (deprecated 마킹)
