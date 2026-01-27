# me-sik-front-service CLAUDE.md

## Quick Reference

| 항목 | 값 |
|------|-----|
| 포트 | 3000 |
| 아키텍처 | Next.js 16+ (App Router, RSC) |
| 역할 | 사용자용 웹 - 맛집 검색, 지도, 리뷰, 마이페이지 |

---

## 구현 상태 (Phase 4)

| 기능 | 상태 | Commit |
|------|------|--------|
| 4.4 리뷰 UI | ✅ 완료 | dcb4894 |
| 4.5-FE 좋아요/신고 UI | ✅ 완료 | c4ed31a |
| 4.6-FE 즐겨찾기 UI | ✅ 완료 | c4ed31a |

### 구현된 컴포넌트
- `ReviewCard`, `ReviewList`, `RatingInput`
- `ReviewForm`, `ImageUpload` + `useImageUpload` 훅
- `LikeButton` (20 테스트), `ReportModal` (18 테스트)
- `FavoriteButton` (16 테스트), 즐겨찾기 목록 페이지 (13 테스트)

---

## 기술 스택

| 기술 | 용도 |
|------|------|
| Next.js 16+ | 풀스택 프레임워크 |
| TypeScript | 타입 안정성 |
| Tailwind CSS | 스타일링 |
| shadcn/ui | UI 컴포넌트 |
| React Query | 서버 상태 관리 |
| Zustand | 클라이언트 상태 |
| Naver Maps API | 지도 렌더링 |

---

## 디렉토리 구조

```
app/
├── (auth)/login, signup
├── (main)/
│   ├── page.tsx              # 홈 (지도)
│   ├── restaurants/[id]/     # 레스토랑 상세
│   │   └── review/           # 리뷰 작성
│   ├── reviews/[id]/         # 리뷰 상세
│   └── mypage/favorites/     # 즐겨찾기

components/
├── review/                   # ReviewCard, ReviewForm, etc.
├── user/                     # LikeButton, ReportModal, FavoriteButton
├── map/                      # MapContainer, MapMarker
└── layout/                   # Header, Sidebar
```

---

## 반응형 디자인 (Desktop First)

| 브레이크포인트 | 범위 | 레이아웃 |
|--------------|------|----------|
| Desktop | 1280px+ | 사이드바 + 메인 + 지도 (3단) |
| Tablet | 768px~1279px | 사이드바 축소 (2단) |
| Mobile | ~767px | 단일 컬럼, 햄버거 메뉴 |

---

## 성능 최적화

### Dynamic Import (지도 등 Heavy 컴포넌트)
```tsx
const MapContainer = dynamic(
  () => import('@/components/map/MapContainer'),
  { ssr: false }
)
```

### 리스트 가상화 (50개 이상)
```tsx
import { useVirtualizer } from '@tanstack/react-virtual'
```

### React.cache() 활용
```tsx
export const getRestaurant = cache(async (id) => { ... })
```

---

## 필수 Skills/MCP

### vercel-react-best-practices
React/Next.js 코드 작성 시 활용
```
/vercel-react-best-practices
```

### web-design-guidelines
UI 접근성/UX 검토 시 활용
```
/web-design-guidelines
```

### Stitch MCP
UI 디자인 생성 필요 시 활용

---

## 보안

| 토큰 | 저장 위치 |
|------|----------|
| Access Token | 메모리 (XSS 방지) |
| Refresh Token | httpOnly Cookie |

---

## 주의사항

1. **SSR**: 지도 컴포넌트는 `ssr: false` 필수
2. **이미지**: Next.js Image 컴포넌트 사용
3. **애니메이션**: `prefers-reduced-motion` 존중
4. **Empty State**: 데이터 없을 때 안내 메시지

---

## 참조 문서

| 문서 | 경로 |
|------|------|
| 프론트엔드 구조 | `docs/prd/06-frontend.md` |
| 성능 최적화 | `docs/prd/06-frontend.md` - 6.4 |
