# me-sik-front-service 작업 일지 - 2026-02-01

## 작업 내역

### [x] Mock API를 실제 API로 교체

#### 1. Review API 클라이언트 구현
- [x] `lib/api/review.ts` 생성
  - `getReviewsByRestaurantId()` - 레스토랑별 리뷰 목록 조회
  - `getReviewById()` - 단일 리뷰 조회
  - `createReview()` - 리뷰 생성
  - `getAverageRating()` - 평균 평점 조회
  - `getReviewCount()` - 리뷰 개수 조회
- [x] 백엔드 DTO → 프론트엔드 타입 변환 로직 (`transformReview`)

#### 2. Review 훅 구현
- [x] `lib/hooks/useReviews.ts` 생성
  - `useRestaurantReviews` - 레스토랑별 리뷰 목록 조회
  - `useReviewDetail` - 단일 리뷰 조회
  - `useCreateReview` - 리뷰 생성 (mutation)
  - `useAverageRating` - 평균 평점 조회
  - `useReviewCount` - 리뷰 개수 조회
  - `reviewKeys` - React Query 캐시 키 팩토리

#### 3. ReviewSection 컴포넌트 분리
- [x] `app/(main)/restaurants/[id]/ReviewSection.tsx` 생성
  - 클라이언트 컴포넌트로 분리 (React Query 훅 사용)
  - 평균 평점, 리뷰 개수, 리뷰 작성 버튼, 리뷰 목록 표시
  - 스켈레톤 컴포넌트 포함

#### 4. 레스토랑 상세 페이지 수정
- [x] `app/(main)/restaurants/[id]/page.tsx` 수정
  - mock 데이터 → 실제 API (`getRestaurantById`) 사용
  - `ReviewSection` 컴포넌트 통합

#### 5. 홈 페이지 수정
- [x] `app/(main)/page.tsx` 수정
  - mock 데이터 → 실제 API (`useNearbyRestaurants`) 사용
  - 카테고리 필터 → API 파라미터로 전달

#### 6. 테스트 업데이트
- [x] `__tests__/lib/api/review.test.ts` 생성 (API 테스트)
- [x] `__tests__/lib/hooks/useReviews.test.ts` 생성 (훅 테스트)
- [x] `__tests__/app/RestaurantDetailPage.test.tsx` 수정 (mock API 사용)
- [x] `__tests__/app/HomePage.test.tsx` 수정 (useNearbyRestaurants mock)
- [x] `__tests__/app/FavoritesPage.test.tsx` 수정 (getAllByText 사용)

## 테스트 결과
- 62개 스위트, 742개 테스트 통과
- 3개 skip (의도적 skip)

## 메모
- 레스토랑 상세 페이지가 이제 실제 API를 사용
- 홈 페이지가 위치 기반 실제 API를 사용
- 리뷰 섹션을 별도 클라이언트 컴포넌트로 분리하여 SSR 페이지와 공존
