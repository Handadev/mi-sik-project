# 6. 프론트엔드 구조

## 6.1 페이지 구조

### 6.1.1 me-sik-front-service (사용자 웹)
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
└── lib/
```

### 6.1.2 admin-front-service (관리자 웹)
```
admin-front-service/
├── app/
│   ├── (auth)/
│   │   └── login/page.tsx           # 관리자 로그인
│   ├── (dashboard)/
│   │   ├── page.tsx                 # 대시보드 (서비스 현황)
│   │   ├── ai-stats/
│   │   │   └── page.tsx             # AI 통계 질의 (핵심 기능)
│   │   ├── users/
│   │   │   ├── page.tsx             # 사용자 목록
│   │   │   └── [id]/page.tsx        # 사용자 상세
│   │   ├── restaurants/
│   │   │   ├── page.tsx             # 레스토랑 목록
│   │   │   └── [id]/page.tsx        # 레스토랑 상세/수정
│   │   ├── reviews/
│   │   │   ├── page.tsx             # 리뷰 목록
│   │   │   └── [id]/page.tsx        # 리뷰 상세
│   │   ├── reports/
│   │   │   ├── page.tsx             # 신고 목록
│   │   │   └── [id]/page.tsx        # 신고 처리
│   │   ├── crawling/
│   │   │   └── page.tsx             # 크롤링 상태 모니터링
│   │   └── settings/
│   │       └── page.tsx             # 시스템 설정
│   ├── layout.tsx
│   └── globals.css
├── components/
│   ├── ai-stats/
│   │   ├── QueryInput.tsx           # 자연어 입력 컴포넌트
│   │   ├── DynamicChart.tsx         # 동적 차트 렌더러
│   │   ├── QueryHistory.tsx         # 질의 히스토리
│   │   └── SuggestedQueries.tsx     # 추천 질문
│   ├── dashboard/
│   │   ├── StatsCard.tsx            # 통계 카드
│   │   ├── RecentActivity.tsx       # 최근 활동
│   │   └── QuickActions.tsx         # 빠른 작업
│   ├── common/
│   │   ├── DataTable.tsx            # 데이터 테이블
│   │   ├── Pagination.tsx           # 페이지네이션
│   │   ├── SearchInput.tsx          # 검색 입력
│   │   └── StatusBadge.tsx          # 상태 뱃지
│   └── layout/
│       ├── AdminHeader.tsx          # 헤더
│       ├── AdminSidebar.tsx         # 사이드바
│       └── AdminLayout.tsx          # 레이아웃
└── lib/
    ├── api/
    │   ├── admin.ts                 # 관리 API
    │   └── ai-stats.ts              # AI 통계 API
    └── hooks/
        └── useAIStats.ts            # AI 통계 훅
```

## 6.2 컴포넌트 구조

```
components/
├── common/
│   ├── Button/
│   ├── Input/
│   ├── Modal/
│   ├── Card/
│   ├── Loading/
│   └── Pagination/
├── layout/
│   ├── Header/
│   ├── Footer/
│   ├── Sidebar/
│   └── Navigation/
├── map/
│   ├── MapContainer/            # 지도 컨테이너
│   ├── MapMarker/               # 마커
│   ├── MapCluster/              # 클러스터
│   ├── MapOverlay/              # 오버레이
│   └── CurrentLocation/         # 현재 위치 버튼
├── restaurant/
│   ├── RestaurantCard/          # 레스토랑 카드
│   ├── RestaurantList/          # 레스토랑 목록
│   ├── RestaurantDetail/        # 상세 정보
│   ├── MenuList/                # 메뉴 목록
│   └── BusinessHours/           # 영업시간
├── review/
│   ├── ReviewCard/              # 리뷰 카드
│   ├── ReviewList/              # 리뷰 목록
│   ├── ReviewForm/              # 리뷰 작성 폼
│   ├── RatingInput/             # 별점 입력
│   └── ImageUpload/             # 이미지 업로드
├── search/
│   ├── SearchBar/               # 검색창
│   ├── SearchFilter/            # 필터
│   ├── CategoryFilter/          # 카테고리 필터
│   └── SearchHistory/           # 검색 기록
└── user/
    ├── ProfileCard/
    ├── FavoriteButton/
    └── LoginForm/
```

## 6.3 주요 화면 와이어프레임

### 메인 화면 (지도 뷰)
```
┌────────────────────────────────────────────────────┐
│  ┌──────────────────────────────────────────────┐  │
│  │ 🔍 맛집 검색...                    📍 현위치  │  │
│  └──────────────────────────────────────────────┘  │
│  ┌─────────────────┐                               │
│  │ 한식 │ 중식 │ 일식 │ 카페 │ ...               │  │
│  └─────────────────┘                               │
│                                                    │
│  ┌──────────────────────────────────────────────┐  │
│  │                                              │  │
│  │                   지도                        │  │
│  │                                              │  │
│  │           📍      📍                         │  │
│  │                📍     📍                     │  │
│  │              ◎ (현위치)                      │  │
│  │         📍              📍                   │  │
│  │                                              │  │
│  └──────────────────────────────────────────────┘  │
│                                                    │
│  ┌──────────────────────────────────────────────┐  │
│  │ [맛집 카드 슬라이더]                          │  │
│  │ ┌────────┐ ┌────────┐ ┌────────┐            │  │
│  │ │ 🍜     │ │ 🍕     │ │ 🍣     │            │  │
│  │ │맛집1   │ │맛집2   │ │맛집3   │            │  │
│  │ │⭐ 4.5 │ │⭐ 4.2 │ │⭐ 4.8 │            │  │
│  │ └────────┘ └────────┘ └────────┘            │  │
│  └──────────────────────────────────────────────┘  │
│                                                    │
│  ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━  │
│  🏠 홈    🔍 검색    ❤️ 즐겨찾기    👤 마이페이지   │
└────────────────────────────────────────────────────┘
```

### 레스토랑 상세
```
┌────────────────────────────────────────────────────┐
│  ← 뒤로                                    ❤️ 📤   │
│                                                    │
│  ┌──────────────────────────────────────────────┐  │
│  │           [레스토랑 이미지 슬라이더]          │  │
│  └──────────────────────────────────────────────┘  │
│                                                    │
│  맛집 이름                              ⭐ 4.5     │
│  한식 > 국밥                           리뷰 128    │
│                                                    │
│  📍 서울시 강남구 테헤란로 123                     │
│  📞 02-1234-5678                                  │
│  🕐 영업중 · 22:00에 영업 종료                    │
│                                                    │
│  ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━  │
│  메뉴 │ 리뷰 │ 정보                              │
│  ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━  │
│                                                    │
│  🌟 시그니처 메뉴                                  │
│  ┌──────────────────────────────────────────────┐  │
│  │ 돼지국밥                           8,000원   │  │
│  │ 순대국밥                           9,000원   │  │
│  └──────────────────────────────────────────────┘  │
│                                                    │
│  ┌──────────────────────────────────────────────┐  │
│  │              ✏️ 리뷰 작성하기                 │  │
│  └──────────────────────────────────────────────┘  │
└────────────────────────────────────────────────────┘
```

## 6.4 프론트엔드 성능 최적화 가이드라인

### 6.4.1 Bundle Size 최적화 (CRITICAL)

**next.config.js 설정**
```javascript
// next.config.js
module.exports = {
  experimental: {
    optimizePackageImports: [
      'lucide-react',
      '@radix-ui/react-icons',
      'recharts',
      'echarts',
      '@nivo/core'
    ]
  }
}
```

**Dynamic Imports for Heavy Components**
```typescript
// 지도 컴포넌트 - lazy loading
const MapContainer = dynamic(
  () => import('@/components/map/MapContainer'),
  { ssr: false, loading: () => <MapSkeleton /> }
)

// 차트 컴포넌트 - lazy loading
const DynamicChart = dynamic(
  () => import('@/components/ai-stats/DynamicChart'),
  { ssr: false, loading: () => <ChartSkeleton /> }
)

// Monaco Editor (admin) - lazy loading
const MonacoEditor = dynamic(
  () => import('@monaco-editor/react'),
  { ssr: false }
)
```

### 6.4.2 Suspense Boundaries 전략 (CRITICAL)

**페이지 구조 예시**
```tsx
// app/(main)/restaurants/[id]/page.tsx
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

### 6.4.3 병렬 데이터 Fetching (HIGH)

**Server Component Composition**
```tsx
// Parallel fetching via component composition
async function RestaurantHeader({ id }: { id: string }) {
  const restaurant = await getRestaurant(id)
  return <Header data={restaurant} />
}

async function RestaurantReviews({ id }: { id: string }) {
  const reviews = await getReviews(id)
  return <ReviewList reviews={reviews} />
}

// 두 컴포넌트가 병렬로 데이터 fetch
export default function Page({ params }: Props) {
  return (
    <>
      <RestaurantHeader id={params.id} />
      <RestaurantReviews id={params.id} />
    </>
  )
}
```

**API Route에서 Promise.all()**
```typescript
// app/api/dashboard/route.ts
export async function GET() {
  const [users, restaurants, reviews] = await Promise.all([
    getUserStats(),
    getRestaurantStats(),
    getReviewStats()
  ])
  return Response.json({ users, restaurants, reviews })
}
```

### 6.4.4 Server Actions 인증 패턴 (HIGH)

```typescript
'use server'

import { verifySession } from '@/lib/auth'
import { z } from 'zod'

const reviewSchema = z.object({
  restaurantId: z.string(),
  rating: z.number().min(1).max(5),
  content: z.string().min(10).max(1000)
})

export async function createReview(data: unknown) {
  // 1. Input validation
  const validated = reviewSchema.parse(data)

  // 2. Authentication (MUST inside action)
  const session = await verifySession()
  if (!session) {
    throw new Error('Unauthorized')
  }

  // 3. Perform mutation
  return await db.review.create({
    data: {
      ...validated,
      userId: session.user.id
    }
  })
}
```

### 6.4.5 React.cache()로 데이터 Deduplication (MEDIUM)

```typescript
// lib/data.ts
import { cache } from 'react'

export const getRestaurant = cache(async (id: string) => {
  const response = await fetch(`/api/restaurants/${id}`)
  return response.json()
})

export const getCurrentUser = cache(async () => {
  const session = await auth()
  if (!session?.user?.id) return null
  return await db.user.findUnique({
    where: { id: session.user.id }
  })
})
```

### 6.4.6 클라이언트 상태 관리 패턴 (MEDIUM)

**localStorage 버전 관리**
```typescript
const STORAGE_VERSION = 'v1'

export function saveUserPreferences(prefs: UserPreferences) {
  try {
    localStorage.setItem(
      `user-prefs:${STORAGE_VERSION}`,
      JSON.stringify(prefs)
    )
  } catch {
    // incognito mode or quota exceeded
  }
}
```

**Passive Event Listeners (지도/스크롤 성능)**
```typescript
useEffect(() => {
  const handleScroll = (e: Event) => trackScrollPosition(e)

  document.addEventListener('scroll', handleScroll, { passive: true })
  document.addEventListener('touchmove', handleScroll, { passive: true })

  return () => {
    document.removeEventListener('scroll', handleScroll)
    document.removeEventListener('touchmove', handleScroll)
  }
}, [])
```

### 6.4.7 Re-render 최적화 (MEDIUM)

**Derived State 계산**
```tsx
// Bad: useEffect로 상태 동기화
const [searchTerm, setSearchTerm] = useState('')
const [filteredItems, setFilteredItems] = useState([])
useEffect(() => {
  setFilteredItems(items.filter(item => item.name.includes(searchTerm)))
}, [items, searchTerm])

// Good: 렌더링 중 계산
const [searchTerm, setSearchTerm] = useState('')
const filteredItems = useMemo(
  () => items.filter(item => item.name.includes(searchTerm)),
  [items, searchTerm]
)
```

**Effect Dependencies 최소화**
```tsx
// Bad: 전체 객체 의존
useEffect(() => {
  fetchRestaurantDetails(restaurant.id)
}, [restaurant])

// Good: 필요한 값만 의존
useEffect(() => {
  fetchRestaurantDetails(restaurant.id)
}, [restaurant.id])
```

## 6.5 웹 인터페이스 UX 가이드라인

### 6.5.1 접근성 (Accessibility)

**아이콘 버튼에 aria-label 필수**
```tsx
// Bad
<button onClick={toggleFavorite}>
  <HeartIcon />
</button>

// Good
<button onClick={toggleFavorite} aria-label="즐겨찾기 추가">
  <HeartIcon aria-hidden="true" />
</button>
```

**시맨틱 HTML 우선 사용**
```tsx
// Bad: div를 버튼처럼 사용
<div onClick={handleClick} className="cursor-pointer">Click me</div>

// Good: 시맨틱 버튼 사용
<button onClick={handleClick}>Click me</button>

// Bad: span을 링크처럼 사용
<span onClick={() => router.push('/restaurants')}>맛집 보기</span>

// Good: Link 컴포넌트 사용
<Link href="/restaurants">맛집 보기</Link>
```

**폼 레이블 연결**
```tsx
// Good: label과 input 연결
<label htmlFor="search-input">검색</label>
<input id="search-input" type="search" name="query" />

// 또는 label로 감싸기
<label>
  검색
  <input type="search" name="query" />
</label>
```

### 6.5.2 포커스 & 인터랙션

**:focus-visible 포커스 링 필수**
```css
/* globals.css */
*:focus-visible {
  @apply outline-none ring-2 ring-primary ring-offset-2;
}

/* 포커스 제거 금지 - 대체 스타일 필수 */
button:focus {
  outline: none; /* Bad: 대체 없이 제거 */
}

button:focus-visible {
  @apply ring-2 ring-blue-500; /* Good: 대체 스타일 제공 */
}
```

**폼 자동완성 및 입력 타입**
```tsx
<input
  type="email"
  name="email"
  autoComplete="email"
  inputMode="email"
/>

<input
  type="tel"
  name="phone"
  autoComplete="tel"
  inputMode="tel"
/>
```

### 6.5.3 애니메이션 & 모션

**prefers-reduced-motion 존중**
```css
/* 기본 애니메이션 */
.card-slider {
  transition: transform 0.3s ease;
}

/* 모션 감소 선호 시 비활성화 */
@media (prefers-reduced-motion: reduce) {
  .card-slider {
    transition: none;
  }
}
```

**transform/opacity만 애니메이션 (성능)**
```css
/* Bad: 레이아웃 속성 애니메이션 */
.modal {
  transition: all 0.3s; /* width, height 등 포함 */
}

/* Good: GPU 가속 속성만 */
.modal {
  transition: transform 0.3s, opacity 0.3s;
}
```

### 6.5.4 콘텐츠 & 레이아웃

**이미지 크기 명시 (Layout Shift 방지)**
```tsx
// Bad: 크기 없음 - CLS 발생
<img src={restaurant.imageUrl} alt={restaurant.name} />

// Good: Next.js Image 사용
import Image from 'next/image'

<Image
  src={restaurant.imageUrl}
  alt={restaurant.name}
  width={400}
  height={300}
  className="object-cover"
/>

// 또는 aspect-ratio 사용
<div className="aspect-video relative">
  <Image src={url} alt={name} fill className="object-cover" />
</div>
```

**텍스트 오버플로우 처리**
```tsx
// 한 줄 말줄임
<p className="truncate">{restaurant.name}</p>

// 여러 줄 말줄임
<p className="line-clamp-2">{restaurant.description}</p>

// 긴 단어 줄바꿈
<p className="break-words">{review.content}</p>
```

**Empty State 처리**
```tsx
function ReviewList({ reviews }: { reviews: Review[] }) {
  if (reviews.length === 0) {
    return (
      <div className="text-center py-8 text-gray-500">
        <p>아직 리뷰가 없습니다.</p>
        <p>첫 번째 리뷰를 작성해보세요!</p>
      </div>
    )
  }
  return <ul>{reviews.map(r => <ReviewCard key={r.id} review={r} />)}</ul>
}
```

### 6.5.5 리스트 가상화 (50개 이상)

```tsx
import { useVirtualizer } from '@tanstack/react-virtual'

function RestaurantList({ restaurants }: { restaurants: Restaurant[] }) {
  const parentRef = useRef<HTMLDivElement>(null)

  const virtualizer = useVirtualizer({
    count: restaurants.length,
    getScrollElement: () => parentRef.current,
    estimateSize: () => 120, // 예상 아이템 높이
  })

  return (
    <div ref={parentRef} className="h-[600px] overflow-auto">
      <div
        style={{
          height: `${virtualizer.getTotalSize()}px`,
          position: 'relative',
        }}
      >
        {virtualizer.getVirtualItems().map((virtualItem) => (
          <div
            key={virtualItem.key}
            style={{
              position: 'absolute',
              top: 0,
              transform: `translateY(${virtualItem.start}px)`,
              width: '100%',
            }}
          >
            <RestaurantCard restaurant={restaurants[virtualItem.index]} />
          </div>
        ))}
      </div>
    </div>
  )
}
```

### 6.5.6 URL 상태 반영

**검색 필터/페이지네이션을 URL에 반영**
```tsx
// app/(main)/search/page.tsx
import { useSearchParams, useRouter, usePathname } from 'next/navigation'

function SearchFilters() {
  const searchParams = useSearchParams()
  const router = useRouter()
  const pathname = usePathname()

  const updateFilter = (key: string, value: string) => {
    const params = new URLSearchParams(searchParams.toString())
    if (value) {
      params.set(key, value)
    } else {
      params.delete(key)
    }
    router.push(`${pathname}?${params.toString()}`)
  }

  return (
    <select
      value={searchParams.get('category') || ''}
      onChange={(e) => updateFilter('category', e.target.value)}
    >
      <option value="">전체</option>
      <option value="korean">한식</option>
      <option value="chinese">중식</option>
    </select>
  )
}
```

**혜택**: 브라우저 뒤로가기/앞으로가기 지원, URL 공유 가능, 새로고침 시 상태 유지

### 6.5.7 국제화 (날짜/숫자 포맷)

```typescript
// lib/format.ts

// 날짜 포맷 (리뷰 작성일, 영업시간 등)
export function formatDate(date: Date | string): string {
  return new Intl.DateTimeFormat('ko-KR', {
    year: 'numeric',
    month: 'long',
    day: 'numeric',
  }).format(new Date(date))
}

// 상대 시간 (3일 전, 1시간 전 등)
export function formatRelativeTime(date: Date | string): string {
  const rtf = new Intl.RelativeTimeFormat('ko-KR', { numeric: 'auto' })
  const diff = Date.now() - new Date(date).getTime()
  const days = Math.floor(diff / (1000 * 60 * 60 * 24))

  if (days === 0) return '오늘'
  if (days < 7) return rtf.format(-days, 'day')
  if (days < 30) return rtf.format(-Math.floor(days / 7), 'week')
  return formatDate(date)
}

// 숫자 포맷 (가격, 리뷰 수 등)
export function formatNumber(num: number): string {
  return new Intl.NumberFormat('ko-KR').format(num)
}

// 가격 포맷
export function formatPrice(price: number): string {
  return new Intl.NumberFormat('ko-KR', {
    style: 'currency',
    currency: 'KRW',
  }).format(price)
}
```

**사용 예시**
```tsx
<span>{formatPrice(menu.price)}</span>        // ₩8,000
<span>{formatRelativeTime(review.createdAt)}</span>  // 3일 전
<span>리뷰 {formatNumber(128)}개</span>       // 리뷰 128개
```

### 6.5.8 피해야 할 안티패턴

| 안티패턴 | 문제점 | 대안 |
|----------|--------|------|
| `transition: all` | 불필요한 속성까지 애니메이션 | 명시적 속성만 지정 |
| `outline: none` (대체 없음) | 키보드 접근성 파괴 | `:focus-visible` 스타일 제공 |
| div에 onClick | 키보드/스크린리더 미지원 | `<button>` 사용 |
| 크기 없는 이미지 | Layout Shift | width/height 명시 |
| 줌 비활성화 | 모바일 접근성 파괴 | 절대 비활성화 금지 |
| 가상화 없는 긴 리스트 | 성능 저하 | @tanstack/react-virtual |
