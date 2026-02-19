# me-sik-front-service

## 빌드 및 실행

```bash
npm run dev                          # 개발 서버 (포트 3000)
npm run build                        # 프로덕션 빌드
npm test                             # Jest 테스트
npm run lint                         # ESLint
```

| 항목 | 값 |
|------|-----|
| 포트 | 3000 |
| 아키텍처 | Next.js 16+ (App Router, RSC) |

## 주요 의존성

| 의존성 | 용도 |
|--------|------|
| Next.js 16+ | 풀스택 프레임워크 (App Router) |
| TypeScript | 타입 안정성 |
| Tailwind CSS | 스타일링 |
| shadcn/ui | UI 컴포넌트 |
| React Query (TanStack) | 서버 상태 관리 |
| Zustand | 클라이언트 상태 |
| Naver Maps API | 지도 렌더링 |
| NextAuth.js | Google OAuth 인증 |
| Axios | HTTP 클라이언트 |

## 패키지 구조

```
src/
├── app/
│   ├── (auth)/          login, signup, oauth/callback
│   └── (main)/
│       ├── page.tsx                  # 홈 (지도)
│       ├── restaurants/[id]/         # 레스토랑 상세
│       ├── reviews/[id]/             # 리뷰 상세
│       ├── mypage/                   # 마이페이지 (즐겨찾기, 설정)
│       └── search/                   # 검색
├── components/
│   ├── auth/            LoginForm, SignupForm, GoogleLoginButton
│   ├── common/          EmptyState, ErrorState, FilterEmptyState
│   ├── layout/          MainLayout, Header, Sidebar, MobileNav
│   ├── map/             MapContainer, MapMarker, MapCluster ...
│   │                    (세부 사항: components/map/CLAUDE.md 참조)
│   ├── restaurant/      RestaurantCard, RestaurantList, FavoriteButton ...
│   ├── review/          ReviewCard, ReviewForm, LikeButton, ReportModal ...
│   ├── search/          SearchBar, CategoryFilter
│   └── user/            ProfileCard, ProfileEditForm, AccountDeleteButton ...
├── lib/
│   ├── api/             API 클라이언트 (restaurant, review, user, auth)
│   ├── hooks/           커스텀 훅 (useRestaurants, useReviews ...)
│   ├── stores/          Zustand (mapStore, filterStore)
│   └── utils/           공통 유틸리티
│   (세부 사항: lib/CLAUDE.md 참조)
└── types/               TypeScript 타입 정의
```

세부 사항: `src/components/map/CLAUDE.md`, `src/lib/CLAUDE.md` 참조

## 환경 변수

| 변수 | 설명 |
|------|------|
| `NEXT_PUBLIC_API_URL` | 백엔드 API URL (Gateway) |
| `NEXT_PUBLIC_NAVER_MAP_CLIENT_ID` | Naver Maps API 클라이언트 ID |
| `NEXTAUTH_SECRET` | NextAuth 시크릿 |
| `GOOGLE_CLIENT_ID` | Google OAuth 클라이언트 ID |
| `GOOGLE_CLIENT_SECRET` | Google OAuth 클라이언트 시크릿 |

## 코딩 규칙

### 반응형 레이아웃 (Desktop First)

| 브레이크포인트 | 범위 | 레이아웃 |
|--------------|------|----------|
| Desktop | 1280px+ | 사이드바 + 메인 + 지도 (3단) |
| Tablet | 768~1279px | 사이드바 축소 (2단) |
| Mobile | ~767px | 단일 컬럼, 햄버거 메뉴 |

### 성능 최적화 패턴

```tsx
// 지도 등 Heavy 컴포넌트: dynamic import + ssr: false
const MapContainer = dynamic(
  () => import('@/components/map/MapContainer'),
  { ssr: false }
)

// 리스트 가상화 (50개 이상)
import { useVirtualizer } from '@tanstack/react-virtual'
```

### 토큰 관리

| 토큰 | 저장 위치 |
|------|----------|
| Access Token | 메모리 (XSS 방지) |
| Refresh Token | httpOnly Cookie |

### 주의사항

1. **SSR**: 지도/차트 컴포넌트는 `ssr: false` 필수
2. **이미지**: `next/image` 컴포넌트 사용
3. **에러 처리**: `QueryCache/MutationCache` 글로벌 에러 토스트로 처리
4. **Empty State**: 데이터 없을 때 안내 메시지 (`EmptyState` 컴포넌트)

## 참조 문서

| 문서 | 경로 |
|------|------|
| 프론트엔드 구조 | `docs/prd/06-frontend.md` |
| 성능 최적화 | `docs/prd/06-frontend.md` - 6.4 |
