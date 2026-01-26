# me-sik-front-service CLAUDE.md

## 1. 서비스 개요

| 항목 | 내용 |
|------|------|
| 서비스명 | me-sik-front-service |
| 역할 | 사용자용 웹 - 맛집 검색, 지도, 리뷰 작성, 마이페이지 |
| 아키텍처 | Next.js 16+ (App Router, RSC) |
| 포트 | 3000 (기본) |

## 2. 기술 스택

| 기술 | 용도 |
|------|------|
| Next.js 16+ | React 기반 풀스택 프레임워크 |
| TypeScript | 타입 안정성 |
| Tailwind CSS | 스타일링 |
| shadcn/ui | UI 컴포넌트 라이브러리 |
| React Query (TanStack Query) | 서버 상태 관리 |
| Zustand | 클라이언트 상태 관리 |
| @tanstack/react-virtual | 리스트 가상화 (50개 이상 목록) |
| Naver Maps API | 지도 렌더링 |
| next-auth | 인증 관리 |

## 2.1 디자인 철학: 데스크톱 우선 반응형

이 프로젝트는 **데스크톱 화면을 기준으로 설계**하고, 모바일은 축소/재배치하는 방식으로 대응합니다.

### 반응형 브레이크포인트

| 브레이크포인트 | 범위 | 레이아웃 |
|---------------|------|----------|
| **Desktop (기본)** | 1280px+ | 사이드바 + 메인 콘텐츠 + 지도 (3단) |
| **Tablet** | 768px ~ 1279px | 사이드바 축소 + 메인 콘텐츠 (2단) |
| **Mobile** | ~ 767px | 단일 컬럼, 햄버거 메뉴 |

### Tailwind 클래스 사용 패턴 (Desktop First)

```tsx
// 데스크톱 기본 → 모바일에서 변경
<div className="flex-row md:flex-col">  // 데스크톱: 가로, 태블릿 이하: 세로
<aside className="w-64 md:w-16 sm:hidden">  // 데스크톱: 256px, 태블릿: 64px, 모바일: 숨김
```

### 레이아웃 구조

```
┌──────────────────────────────────────────────────────────────────────────┐
│  Header (상단 고정)                                                       │
│  ┌─────────────────────────────────────────────────────────────────────┐ │
│  │ Logo │ 검색창 │ 카테고리 필터 │        │ 즐겨찾기 │ 마이페이지 │ 로그인 │
│  └─────────────────────────────────────────────────────────────────────┘ │
├──────────┬───────────────────────────────────────────────────────────────┤
│ Sidebar  │  Main Content                                                 │
│ (왼쪽)   │                                                               │
│ 카테고리  │                                                               │
│ 필터     │                                                               │
│ 정렬     │                                                               │
└──────────┴───────────────────────────────────────────────────────────────┘
```

## 3. 디렉토리 구조

```
me-sik-front-service/
├── app/
│   ├── (auth)/
│   │   ├── login/page.tsx           # 로그인
│   │   ├── signup/page.tsx          # 회원가입
│   │   └── oauth/callback/page.tsx  # OAuth 콜백
│   ├── (main)/
│   │   ├── page.tsx                 # 홈 (지도 + 검색)
│   │   ├── search/page.tsx          # 검색 결과
│   │   ├── restaurants/
│   │   │   └── [id]/page.tsx        # 레스토랑 상세
│   │   ├── reviews/
│   │   │   ├── write/page.tsx       # 리뷰 작성
│   │   │   └── [id]/page.tsx        # 리뷰 상세
│   │   └── mypage/
│   │       ├── page.tsx             # 마이페이지
│   │       ├── favorites/page.tsx   # 즐겨찾기
│   │       ├── reviews/page.tsx     # 내 리뷰
│   │       └── settings/page.tsx    # 설정
│   ├── layout.tsx
│   └── globals.css
├── components/
│   ├── common/
│   │   ├── Button/
│   │   ├── Input/
│   │   ├── Modal/
│   │   ├── Card/
│   │   ├── Loading/
│   │   └── Pagination/
│   ├── layout/
│   │   ├── Header.tsx              # 상단 헤더 (로고, 검색, 사용자 메뉴)
│   │   ├── Sidebar.tsx             # 왼쪽 사이드바 (카테고리, 필터, 정렬)
│   │   ├── MainLayout.tsx          # 헤더 + 사이드바 + 메인 콘텐츠 조합
│   │   ├── MobileNav.tsx           # 모바일 전용 하단 네비게이션
│   │   └── index.ts                # 배럴 export
│   ├── map/
│   │   ├── MapContainer/            # 지도 컨테이너
│   │   ├── MapMarker/               # 마커
│   │   ├── MapCluster/              # 클러스터
│   │   ├── MapOverlay/              # 오버레이
│   │   └── CurrentLocation/         # 현재 위치 버튼
│   ├── restaurant/
│   │   ├── RestaurantCard/
│   │   ├── RestaurantList/
│   │   ├── RestaurantDetail/
│   │   ├── MenuList/
│   │   └── BusinessHours/
│   ├── review/
│   │   ├── ReviewCard/
│   │   ├── ReviewList/
│   │   ├── ReviewForm/
│   │   ├── RatingInput/
│   │   └── ImageUpload/
│   ├── search/
│   │   ├── SearchBar/
│   │   ├── SearchFilter/
│   │   ├── CategoryFilter/
│   │   └── SearchHistory/
│   └── user/
│       ├── ProfileCard/
│       ├── FavoriteButton/
│       └── LoginForm/
└── lib/
    ├── api/
    ├── hooks/
    └── utils/
```

## 4. 주요 페이지

### 4.1 홈 (지도 뷰)

- Naver Maps 통합 (위치 기반 맛집 표시)
- 카테고리 필터 (한식, 중식, 일식 등)
- 맛집 카드 슬라이더
- 현재 위치 버튼

### 4.2 검색 결과

- 키워드/필터 기반 검색
- 정렬 옵션 (평점순, 거리순, 리뷰순)
- 무한 스크롤 또는 페이지네이션

### 4.3 레스토랑 상세

- 이미지 슬라이더
- 기본 정보 (주소, 전화, 영업시간)
- 메뉴 목록
- 리뷰 목록
- 즐겨찾기 버튼

### 4.4 리뷰 작성

- 별점 입력 (1-5점)
- 텍스트 입력
- 이미지 업로드 (최대 5개)
- 방문일 선택

### 4.5 마이페이지

- 프로필 정보
- 즐겨찾기 목록
- 내 리뷰 목록
- 설정 (알림, 계정 관리)

## 5. 성능 최적화

### 5.1 Bundle Size 최적화

```javascript
// next.config.js
module.exports = {
  experimental: {
    optimizePackageImports: [
      'lucide-react',
      '@radix-ui/react-icons'
    ]
  }
}
```

### 5.2 Dynamic Imports (Heavy Components)

```typescript
// 지도 컴포넌트 - lazy loading
const MapContainer = dynamic(
  () => import('@/components/map/MapContainer'),
  { ssr: false, loading: () => <MapSkeleton /> }
)
```

### 5.3 Suspense Boundaries

```tsx
export default function RestaurantDetailPage({ params }: Props) {
  return (
    <div>
      <BackButton />
      <Suspense fallback={<ImageSliderSkeleton />}>
        <RestaurantImages restaurantId={params.id} />
      </Suspense>
      <Suspense fallback={<DetailInfoSkeleton />}>
        <RestaurantDetail restaurantId={params.id} />
      </Suspense>
      <Suspense fallback={<ReviewListSkeleton />}>
        <ReviewList restaurantId={params.id} />
      </Suspense>
    </div>
  )
}
```

### 5.4 React.cache() 활용

```typescript
import { cache } from 'react'

export const getRestaurant = cache(async (id: string) => {
  const response = await fetch(`/api/restaurants/${id}`)
  return response.json()
})
```

### 5.5 리스트 가상화 (50개 이상)

```tsx
import { useVirtualizer } from '@tanstack/react-virtual'

function RestaurantList({ restaurants }: Props) {
  const virtualizer = useVirtualizer({
    count: restaurants.length,
    getScrollElement: () => parentRef.current,
    estimateSize: () => 120,
  })
  // ...
}
```

## 6. 접근성 (Accessibility)

### 6.1 aria-label 필수

```tsx
// Good
<button onClick={toggleFavorite} aria-label="즐겨찾기 추가">
  <HeartIcon aria-hidden="true" />
</button>
```

### 6.2 시맨틱 HTML

```tsx
// Good: Link 컴포넌트 사용
<Link href="/restaurants">맛집 보기</Link>

// Bad: span에 onClick
<span onClick={() => router.push('/restaurants')}>맛집 보기</span>
```

### 6.3 포커스 스타일

```css
*:focus-visible {
  @apply outline-none ring-2 ring-primary ring-offset-2;
}
```

## 7. URL 상태 반영

검색 필터, 페이지네이션은 URL에 반영:

```tsx
const updateFilter = (key: string, value: string) => {
  const params = new URLSearchParams(searchParams.toString())
  if (value) {
    params.set(key, value)
  } else {
    params.delete(key)
  }
  router.push(`${pathname}?${params.toString()}`)
}
```

**혜택**: 뒤로가기/앞으로가기 지원, URL 공유 가능

## 8. 국제화 (날짜/숫자 포맷)

```typescript
// lib/format.ts
export function formatDate(date: Date | string): string {
  return new Intl.DateTimeFormat('ko-KR', {
    year: 'numeric',
    month: 'long',
    day: 'numeric',
  }).format(new Date(date))
}

export function formatPrice(price: number): string {
  return new Intl.NumberFormat('ko-KR', {
    style: 'currency',
    currency: 'KRW',
  }).format(price)
}
```

## 9. 보안

### 9.1 토큰 저장

| 토큰 | 저장 위치 |
|------|----------|
| Access Token | 메모리 (XSS 방지) |
| Refresh Token | httpOnly Cookie |

### 9.2 CSP (Content Security Policy)

```javascript
// next.config.js
const ContentSecurityPolicy = `
  default-src 'self';
  script-src 'self' 'unsafe-eval' 'unsafe-inline' https://openapi.map.naver.com;
  connect-src 'self' https://api.matzip.com https://openapi.map.naver.com;
  frame-ancestors 'none';
`;
```

## 10. 테스트 규칙

### 10.1 테스트 도구

| 도구 | 용도 |
|------|------|
| Jest | 단위 테스트 |
| React Testing Library | 컴포넌트 테스트 |
| Playwright | E2E 테스트 |

### 10.2 테스트 항목

- [ ] 지도 컴포넌트 렌더링
- [ ] 검색 필터 동작
- [ ] 리뷰 작성 폼 검증
- [ ] 로그인/로그아웃 플로우
- [ ] 이미지 업로드
- [ ] 반응형 레이아웃

## 11. 개발 시 주의사항

1. **SSR vs CSR**: 지도 컴포넌트는 `ssr: false` 필수
2. **이미지 최적화**: Next.js Image 컴포넌트 사용
3. **레이아웃 시프트 방지**: 이미지 크기 명시
4. **애니메이션**: `prefers-reduced-motion` 존중
5. **Empty State**: 데이터 없을 때 안내 메시지

## 12. 환경 변수

| 변수명 | 설명 |
|--------|------|
| `NEXT_PUBLIC_API_URL` | 백엔드 API URL |
| `NEXT_PUBLIC_NAVER_MAP_CLIENT_ID` | Naver Maps 클라이언트 ID |
| `NEXTAUTH_URL` | NextAuth URL |
| `NEXTAUTH_SECRET` | NextAuth 시크릿 |
| `GOOGLE_CLIENT_ID` | Google OAuth 클라이언트 ID |
| `GOOGLE_CLIENT_SECRET` | Google OAuth 시크릿 |

## 13. Skills 및 MCP 활용 (필수)

프론트엔드 개발 시 다음 도구들을 **적극적으로 활용**하세요.

### 13.1 vercel-react-best-practices Skill

React/Next.js 코드 작성, 리뷰, 리팩토링 시 반드시 활용합니다.

**적용 시점:**
- React 컴포넌트 작성/수정
- Next.js 페이지 및 라우팅 구현
- 데이터 페칭 로직 구현
- 번들 최적화 및 성능 개선

**사용 방법:**
```
/vercel-react-best-practices
```

**주요 가이드라인:**
- `.claude/skills/vercel-react-best-practices/rules/` 디렉토리 참조
- Server Components vs Client Components 선택 기준
- React.cache(), Suspense, Dynamic Imports 활용

### 13.2 web-design-guidelines Skill

UI 코드가 웹 인터페이스 가이드라인을 준수하는지 검토합니다.

**적용 시점:**
- UI 컴포넌트 구현 완료 후
- 접근성(A11y) 검토 필요 시
- UX 패턴 검토 필요 시

**사용 방법:**
```
/web-design-guidelines
```

**검토 항목:**
- 접근성 (aria-label, 키보드 내비게이션, 포커스 관리)
- 반응형 디자인
- 시맨틱 HTML
- 사용자 경험 패턴

### 13.3 Stitch MCP (UI 디자인 생성)

새로운 페이지나 컴포넌트 디자인이 필요할 때 AI 기반 UI 생성 도구를 활용합니다.

**적용 시점:**
- 새 페이지 디자인 시작
- UI 프로토타입 필요
- 디자인 아이디어 탐색

**주요 도구:**
| 도구 | 설명 |
|------|------|
| `mcp__stitch__create_project` | 새 UI 프로젝트 생성 |
| `mcp__stitch__list_projects` | 프로젝트 목록 조회 |
| `mcp__stitch__generate_screen_from_text` | 텍스트 프롬프트로 디자인 생성 |

**예시 프롬프트:**
```
"맛집 상세 페이지 - 이미지 슬라이더, 기본 정보, 메뉴 목록, 리뷰 섹션 포함. 데스크톱 우선 반응형 디자인"
```

> **⚠️ 토큰 만료 시:** `./scripts/refresh-stitch-token.sh` 실행 후 Claude Code 재시작

---

## 14. 참조 문서

| 문서 | 경로 |
|------|------|
| 프론트엔드 구조 | `docs/prd/06-frontend.md` - 6.1.1 |
| 성능 최적화 | `docs/prd/06-frontend.md` - 6.4 |
| UX 가이드라인 | `docs/prd/06-frontend.md` - 6.5 |
| 보안 요구사항 | `docs/prd/08-requirements.md` - 8.2.3 |
