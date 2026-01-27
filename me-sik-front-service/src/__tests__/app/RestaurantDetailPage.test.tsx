import { render, screen, fireEvent } from '@testing-library/react'
import { notFound } from 'next/navigation'
import RestaurantDetailPage from '@/app/(main)/restaurants/[id]/page'

// Mock next/navigation
jest.mock('next/navigation', () => ({
  notFound: jest.fn(),
}))

// Mock next/link
jest.mock('next/link', () => {
  return function MockLink({ children, href }: { children: React.ReactNode; href: string }) {
    return <a href={href}>{children}</a>
  }
})

// Mock next-auth
jest.mock('next-auth', () => ({
  __esModule: true,
}))

jest.mock('next-auth/react', () => ({
  useSession: jest.fn(() => ({
    data: null,
    status: 'unauthenticated',
  })),
  SessionProvider: ({ children }: { children: React.ReactNode }) => children,
}))

// Mock reviews
jest.mock('@/lib/mocks/reviews', () => ({
  getReviewsByRestaurantId: jest.fn((restaurantId: string) => {
    if (restaurantId === 'mock-1') {
      return [
        {
          id: 1,
          userId: 1,
          restaurantId: 'mock-1',
          rating: 5,
          content: '정말 맛있었어요!',
          visitDate: '2026-01-20',
          likeCount: 42,
          isLiked: false,
          images: [],
          user: { id: 1, nickname: '맛집탐험가', profileImage: null },
          createdAt: '2026-01-21T10:30:00Z',
          updatedAt: '2026-01-21T10:30:00Z',
        },
        {
          id: 2,
          userId: 2,
          restaurantId: 'mock-1',
          rating: 4,
          content: '음식은 정말 맛있었는데 가격이 조금 부담스러웠어요.',
          visitDate: '2026-01-18',
          likeCount: 15,
          isLiked: true,
          images: [],
          user: { id: 2, nickname: '미식가김씨', profileImage: null },
          createdAt: '2026-01-19T15:20:00Z',
          updatedAt: '2026-01-19T15:20:00Z',
        },
        {
          id: 3,
          userId: 3,
          restaurantId: 'mock-1',
          rating: 5,
          content: '최고의 스시 경험이었습니다.',
          visitDate: '2026-01-15',
          likeCount: 28,
          isLiked: false,
          images: [],
          user: { id: 3, nickname: '푸드러버', profileImage: null },
          createdAt: '2026-01-16T09:00:00Z',
          updatedAt: '2026-01-16T09:00:00Z',
        },
      ]
    }
    return []
  }),
}))

// Mock restaurant data (used by jest.mock below)
const _mockRestaurant = {
  id: 'mock-1',
  name: '스시 오마카세 미도리',
  address: '서울특별시 강남구 테헤란로 123',
  coordinates: { longitude: 127.0, latitude: 37.5 },
  phone: '02-1234-5678',
  foodTypes: ['일식', '스시', '오마카세'],
  parkingYn: 'AVAILABLE' as const,
  valetYn: 'NOT_AVAILABLE' as const,
  province: 'SEOUL' as const,
  score: {
    blueRibbon: { ribbonCount: 'RIBBON_THREE' as const, description: '최고 수준' },
    sikSin: { sikSinCount: 100, userScore: 4.8 },
    michelin: { michelinType: 'TWO_STAR' as const, description: '훌륭함', isGreenStar: false },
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
  createdAt: '2024-01-01',
}

jest.mock('@/lib/mocks/restaurant', () => ({
  mockRestaurants: [
    {
      id: 'mock-1',
      name: '스시 오마카세 미도리',
      address: '서울특별시 강남구 테헤란로 123',
      coordinates: { longitude: 127.0, latitude: 37.5 },
      phone: '02-1234-5678',
      foodTypes: ['일식', '스시', '오마카세'],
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
      createdAt: '2024-01-01',
    },
  ],
}))

describe('RestaurantDetailPage', () => {
  beforeEach(() => {
    jest.clearAllMocks()
  })

  describe('페이지 렌더링', () => {
    it('레스토랑 이름을 렌더링한다', async () => {
      const params = Promise.resolve({ id: 'mock-1' })
      render(await RestaurantDetailPage({ params }))
      expect(screen.getByText('스시 오마카세 미도리')).toBeInTheDocument()
    })

    it('카테고리 태그를 표시한다', async () => {
      const params = Promise.resolve({ id: 'mock-1' })
      render(await RestaurantDetailPage({ params }))
      expect(screen.getByText('일식')).toBeInTheDocument()
      expect(screen.getByText('스시')).toBeInTheDocument()
      expect(screen.getByText('오마카세')).toBeInTheDocument()
    })

    it('평점을 표시한다', async () => {
      const params = Promise.resolve({ id: 'mock-1' })
      render(await RestaurantDetailPage({ params }))
      expect(screen.getByText('4.8')).toBeInTheDocument()
    })

    it('블루리본 뱃지를 표시한다', async () => {
      const params = Promise.resolve({ id: 'mock-1' })
      render(await RestaurantDetailPage({ params }))
      expect(screen.getByText(/3리본/)).toBeInTheDocument()
    })

    it('미슐랭 뱃지를 표시한다', async () => {
      const params = Promise.resolve({ id: 'mock-1' })
      render(await RestaurantDetailPage({ params }))
      expect(screen.getByText(/2스타/)).toBeInTheDocument()
    })

    it('주소를 표시한다', async () => {
      const params = Promise.resolve({ id: 'mock-1' })
      render(await RestaurantDetailPage({ params }))
      expect(screen.getByText('서울특별시 강남구 테헤란로 123')).toBeInTheDocument()
    })

    it('전화번호를 표시한다', async () => {
      const params = Promise.resolve({ id: 'mock-1' })
      render(await RestaurantDetailPage({ params }))
      expect(screen.getByText('02-1234-5678')).toBeInTheDocument()
    })

    it('탭 네비게이션을 표시한다', async () => {
      const params = Promise.resolve({ id: 'mock-1' })
      render(await RestaurantDetailPage({ params }))
      expect(screen.getByRole('tab', { name: '메뉴' })).toBeInTheDocument()
      expect(screen.getByRole('tab', { name: '리뷰' })).toBeInTheDocument()
      expect(screen.getByRole('tab', { name: '정보' })).toBeInTheDocument()
    })
  })

  describe('404 처리', () => {
    it('존재하지 않는 ID로 접근 시 notFound를 호출한다', async () => {
      const params = Promise.resolve({ id: 'non-existent-id' })

      try {
        await RestaurantDetailPage({ params })
      } catch {
        // notFound()는 예외를 throw함
      }

      expect(notFound).toHaveBeenCalled()
    })
  })

  describe('네비게이션', () => {
    it('뒤로가기 버튼이 렌더링된다', async () => {
      const params = Promise.resolve({ id: 'mock-1' })
      render(await RestaurantDetailPage({ params }))
      expect(screen.getByRole('button', { name: '뒤로 가기' })).toBeInTheDocument()
    })

    it('즐겨찾기 버튼이 렌더링된다', async () => {
      const params = Promise.resolve({ id: 'mock-1' })
      render(await RestaurantDetailPage({ params }))
      expect(screen.getByRole('button', { name: /즐겨찾기/ })).toBeInTheDocument()
    })

    it('공유 버튼이 렌더링된다', async () => {
      const params = Promise.resolve({ id: 'mock-1' })
      render(await RestaurantDetailPage({ params }))
      expect(screen.getByRole('button', { name: '공유하기' })).toBeInTheDocument()
    })
  })

  describe('탭 시스템', () => {
    it('정보 탭이 존재한다', async () => {
      const params = Promise.resolve({ id: 'mock-1' })
      render(await RestaurantDetailPage({ params }))
      expect(screen.getByRole('tab', { name: '정보' })).toBeInTheDocument()
    })

    it('메뉴 탭이 기본 선택되어 있다', async () => {
      const params = Promise.resolve({ id: 'mock-1' })
      render(await RestaurantDetailPage({ params }))

      const menuTab = screen.getByRole('tab', { name: '메뉴' })
      expect(menuTab).toHaveAttribute('data-state', 'active')
    })
  })

  describe('이미지 플레이스홀더', () => {
    it('이미지 플레이스홀더 영역이 렌더링된다', async () => {
      const params = Promise.resolve({ id: 'mock-1' })
      render(await RestaurantDetailPage({ params }))
      expect(screen.getByText('레스토랑 이미지')).toBeInTheDocument()
    })
  })

  describe('리뷰 탭', () => {
    it('리뷰 탭이 존재한다', async () => {
      const params = Promise.resolve({ id: 'mock-1' })
      render(await RestaurantDetailPage({ params }))
      expect(screen.getByRole('tab', { name: '리뷰' })).toBeInTheDocument()
    })

    it('리뷰 탭에서 평균 평점을 표시한다', async () => {
      const params = Promise.resolve({ id: 'mock-1' })
      render(await RestaurantDetailPage({ params }))

      // forceMount로 렌더링되므로 data-testid로 찾기
      // 평균 평점 (5 + 4 + 5) / 3 = 4.67 -> 4.7
      expect(screen.getByTestId('average-rating')).toHaveTextContent('4.7')
    })

    it('리뷰 탭에서 리뷰 개수를 표시한다', async () => {
      const params = Promise.resolve({ id: 'mock-1' })
      render(await RestaurantDetailPage({ params }))

      expect(screen.getByTestId('review-count')).toHaveTextContent('3개 리뷰')
    })

    it('리뷰 작성하기 버튼이 존재한다', async () => {
      const params = Promise.resolve({ id: 'mock-1' })
      render(await RestaurantDetailPage({ params }))

      // forceMount로 인해 hidden이더라도 DOM에 존재
      const writeButtons = screen.getAllByRole('link', { name: /리뷰 작성하기/ })
      expect(writeButtons.length).toBeGreaterThan(0)
    })

    it('리뷰 작성하기 버튼이 올바른 URL로 연결된다', async () => {
      const params = Promise.resolve({ id: 'mock-1' })
      render(await RestaurantDetailPage({ params }))

      const writeButtons = screen.getAllByRole('link', { name: /리뷰 작성하기/ })
      expect(writeButtons[0]).toHaveAttribute('href', '/restaurants/mock-1/review')
    })

    it('리뷰 목록을 렌더링한다', async () => {
      const params = Promise.resolve({ id: 'mock-1' })
      render(await RestaurantDetailPage({ params }))

      // forceMount로 인해 리뷰 컨텐츠가 DOM에 존재
      expect(screen.getByText('정말 맛있었어요!')).toBeInTheDocument()
      expect(screen.getByText('음식은 정말 맛있었는데 가격이 조금 부담스러웠어요.')).toBeInTheDocument()
      expect(screen.getByText('최고의 스시 경험이었습니다.')).toBeInTheDocument()
    })

    it('리뷰 탭은 클릭 가능하다', async () => {
      const params = Promise.resolve({ id: 'mock-1' })
      render(await RestaurantDetailPage({ params }))

      const reviewTab = screen.getByRole('tab', { name: '리뷰' })
      // 탭이 비활성화되지 않았는지 확인
      expect(reviewTab).not.toBeDisabled()
      // 클릭 이벤트가 에러 없이 발생하는지 확인
      expect(() => fireEvent.click(reviewTab)).not.toThrow()
    })
  })
})
