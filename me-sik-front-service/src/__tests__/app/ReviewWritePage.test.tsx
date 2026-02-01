import { render, screen } from '@testing-library/react'
import { notFound, redirect } from 'next/navigation'
import ReviewWritePage from '@/app/(main)/restaurants/[id]/review/page'

// Mock next/navigation
jest.mock('next/navigation', () => ({
  notFound: jest.fn(),
  redirect: jest.fn(),
  useRouter: jest.fn(() => ({
    push: jest.fn(),
    back: jest.fn(),
  })),
}))

// Mock next-auth
const mockSession = {
  user: {
    id: 'user-1',
    name: 'Test User',
    email: 'test@example.com',
  },
  expires: '2099-12-31T23:59:59.999Z',
}

jest.mock('@/auth', () => ({
  auth: jest.fn(),
}))

// Mock restaurant data via API
const mockRestaurant = {
  id: 'mock-1',
  name: '스시 오마카세 미도리',
  address: '서울특별시 강남구 테헤란로 123',
  coordinates: { longitude: 127.0, latitude: 37.5 },
  phone: '02-1234-5678',
  foodTypes: ['일식', '스시', '오마카세'],
  mainCategory: 'JAPANESE',
  mainCategoryLabel: '일식',
  parkingYn: 'AVAILABLE',
  valetYn: 'NOT_AVAILABLE',
  province: 'SEOUL',
  score: {
    blueRibbon: { ribbonCount: 'RIBBON_THREE', description: '최고 수준' },
    sikSin: { sikSinCount: 100, userScore: 4.8 },
    michelin: { michelinType: 'TWO_STAR', description: '훌륭함', isGreenStar: false },
  },
  operatingHour: {
    open: '12:00',
    close: '22:00',
    openWeekend: '12:00',
    closeWeekend: '21:00',
    dayOff: '매주 월요일',
  },
  menu: {
    blueRibbonMenu: '오마카세 코스',
    sikSinMenu: [
      { menuName: '런치 오마카세', price: 80000 },
      { menuName: '디너 오마카세', price: 150000 },
    ],
  },
  distance: 850,
  avgRating: 4.8,
  reviewCount: 25,
  createdAt: '2024-01-01',
}

jest.mock('@/lib/api/restaurant', () => ({
  getRestaurantById: jest.fn(),
}))

// Mock ReviewWriteClient component
jest.mock(
  '@/app/(main)/restaurants/[id]/review/ReviewWriteClient',
  () => ({
    ReviewWriteClient: function MockReviewWriteClient({
      restaurant,
    }: {
      restaurant: { id: string; name: string; foodTypes: string[] }
    }) {
      return (
        <div data-testid="review-write-client">
          {/* 상단 헤더 */}
          <div>
            <button type="button" aria-label="뒤로 가기">
              Back
            </button>
            <h1>리뷰 작성</h1>
          </div>

          {/* 레스토랑 정보 */}
          <div>
            <span data-testid="restaurant-name">{restaurant.name}</span>
            <div>
              {restaurant.foodTypes.map((type: string) => (
                <span key={type}>{type}</span>
              ))}
            </div>
          </div>

          {/* ReviewForm Mock */}
          <div data-testid="review-form">
            <span data-testid="restaurant-id">{restaurant.id}</span>
            <button type="button">리뷰 등록</button>
            <button type="button">취소</button>
          </div>
        </div>
      )
    },
  })
)

// Mock next/link
jest.mock('next/link', () => {
  return function MockLink({
    children,
    href,
  }: {
    children: React.ReactNode
    href: string
  }) {
    return <a href={href}>{children}</a>
  }
})

describe('ReviewWritePage', () => {
  const { auth } = require('@/auth')
  const { getRestaurantById } = require('@/lib/api/restaurant')

  beforeEach(() => {
    jest.clearAllMocks()
    auth.mockResolvedValue(mockSession)
    getRestaurantById.mockResolvedValue(mockRestaurant)
  })

  describe('인증 체크', () => {
    it('로그인하지 않은 경우 로그인 페이지로 리디렉션한다', async () => {
      auth.mockResolvedValue(null)
      const params = Promise.resolve({ id: 'mock-1' })

      try {
        await ReviewWritePage({ params })
      } catch {
        // redirect throws
      }

      expect(redirect).toHaveBeenCalledWith(
        '/login?callbackUrl=/restaurants/mock-1/review'
      )
    })

    it('세션에 user가 없는 경우 로그인 페이지로 리디렉션한다', async () => {
      auth.mockResolvedValue({ expires: '2099-12-31' })
      const params = Promise.resolve({ id: 'mock-1' })

      try {
        await ReviewWritePage({ params })
      } catch {
        // redirect throws
      }

      expect(redirect).toHaveBeenCalledWith(
        '/login?callbackUrl=/restaurants/mock-1/review'
      )
    })
  })

  describe('레스토랑 조회', () => {
    it('존재하지 않는 레스토랑 ID로 접근 시 notFound를 호출한다', async () => {
      getRestaurantById.mockRejectedValue(new Error('Not found'))
      const params = Promise.resolve({ id: 'non-existent-id' })

      try {
        await ReviewWritePage({ params })
      } catch {
        // notFound throws
      }

      expect(notFound).toHaveBeenCalled()
    })
  })

  describe('페이지 렌더링', () => {
    it('레스토랑 이름을 헤더에 표시한다', async () => {
      const params = Promise.resolve({ id: 'mock-1' })
      render(await ReviewWritePage({ params }))

      expect(screen.getByText('스시 오마카세 미도리')).toBeInTheDocument()
    })

    it('페이지 타이틀을 표시한다', async () => {
      const params = Promise.resolve({ id: 'mock-1' })
      render(await ReviewWritePage({ params }))

      expect(screen.getByText('리뷰 작성')).toBeInTheDocument()
    })

    it('카테고리 태그를 표시한다', async () => {
      const params = Promise.resolve({ id: 'mock-1' })
      render(await ReviewWritePage({ params }))

      expect(screen.getByText('일식')).toBeInTheDocument()
    })

    it('뒤로가기 버튼이 렌더링된다', async () => {
      const params = Promise.resolve({ id: 'mock-1' })
      render(await ReviewWritePage({ params }))

      expect(
        screen.getByRole('button', { name: '뒤로 가기' })
      ).toBeInTheDocument()
    })
  })

  describe('ReviewForm 통합', () => {
    it('ReviewForm 컴포넌트가 렌더링된다', async () => {
      const params = Promise.resolve({ id: 'mock-1' })
      render(await ReviewWritePage({ params }))

      expect(screen.getByTestId('review-form')).toBeInTheDocument()
    })

    it('ReviewForm에 레스토랑 ID가 전달된다', async () => {
      const params = Promise.resolve({ id: 'mock-1' })
      render(await ReviewWritePage({ params }))

      expect(screen.getByTestId('restaurant-id')).toHaveTextContent('mock-1')
    })

    it('ReviewForm에 레스토랑 이름이 전달된다', async () => {
      const params = Promise.resolve({ id: 'mock-1' })
      render(await ReviewWritePage({ params }))

      expect(screen.getByTestId('restaurant-name')).toHaveTextContent(
        '스시 오마카세 미도리'
      )
    })

    it('취소 버튼이 존재한다', async () => {
      const params = Promise.resolve({ id: 'mock-1' })
      render(await ReviewWritePage({ params }))

      expect(screen.getByRole('button', { name: '취소' })).toBeInTheDocument()
    })
  })
})
