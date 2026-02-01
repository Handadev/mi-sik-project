import { render, screen, fireEvent, waitFor } from '@testing-library/react'
import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { useRouter } from 'next/navigation'
import { ReviewWriteClient } from '@/app/(main)/restaurants/[id]/review/ReviewWriteClient'
import type { Restaurant } from '@/types/restaurant'

// Mock next/navigation
const mockPush = jest.fn()
const mockBack = jest.fn()

jest.mock('next/navigation', () => ({
  useRouter: jest.fn(() => ({
    push: mockPush,
    back: mockBack,
  })),
}))

const createTestQueryClient = () =>
  new QueryClient({
    defaultOptions: {
      queries: { retry: false },
      mutations: { retry: false },
    },
  })

const wrapper = ({ children }: { children: React.ReactNode }) => (
  <QueryClientProvider client={createTestQueryClient()}>
    {children}
  </QueryClientProvider>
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

// Mock createReview API
const mockMutateAsync = jest.fn()
jest.mock('@/lib/hooks/useReviews', () => ({
  useCreateReview: () => ({
    mutateAsync: mockMutateAsync,
    isPending: false,
  }),
}))

// Mock ReviewForm component
jest.mock('@/components/review/ReviewForm', () => ({
  ReviewForm: function MockReviewForm({
    restaurantId,
    restaurantName,
    onSubmit,
    onCancel,
    isSubmitting,
  }: {
    restaurantId: string
    restaurantName?: string
    onSubmit: (data: unknown) => Promise<void>
    onCancel?: () => void
    isSubmitting?: boolean
  }) {
    return (
      <div data-testid="review-form">
        <span data-testid="restaurant-id">{restaurantId}</span>
        <span data-testid="restaurant-name">{restaurantName}</span>
        <span data-testid="is-submitting">{isSubmitting ? 'true' : 'false'}</span>
        <button
          type="button"
          data-testid="submit-button"
          onClick={() => onSubmit({ rating: 5, content: 'Great food!' })}
          disabled={isSubmitting}
        >
          리뷰 등록
        </button>
        {onCancel && (
          <button type="button" data-testid="cancel-button" onClick={onCancel}>
            취소
          </button>
        )}
      </div>
    )
  },
}))

const mockRestaurant: Restaurant = {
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

describe('ReviewWriteClient', () => {
  beforeEach(() => {
    jest.clearAllMocks()
    mockMutateAsync.mockResolvedValue({ id: 1 })
    jest.spyOn(console, 'error').mockImplementation(() => {})
  })

  afterEach(() => {
    jest.restoreAllMocks()
  })

  describe('렌더링', () => {
    it('페이지 타이틀을 표시한다', () => {
      render(<ReviewWriteClient restaurant={mockRestaurant} />, { wrapper })

      expect(screen.getByText('리뷰 작성')).toBeInTheDocument()
    })

    it('뒤로가기 버튼을 렌더링한다', () => {
      render(<ReviewWriteClient restaurant={mockRestaurant} />, { wrapper })

      expect(screen.getByRole('button', { name: '뒤로 가기' })).toBeInTheDocument()
    })

    it('레스토랑 이름을 표시한다', () => {
      render(<ReviewWriteClient restaurant={mockRestaurant} />, { wrapper })

      // 레스토랑 이름이 Card header와 ReviewForm에 모두 표시됨
      const names = screen.getAllByText('스시 오마카세 미도리')
      expect(names.length).toBeGreaterThan(0)
    })

    it('카테고리 태그를 표시한다', () => {
      render(<ReviewWriteClient restaurant={mockRestaurant} />, { wrapper })

      expect(screen.getByText('일식')).toBeInTheDocument()
      expect(screen.getByText('스시')).toBeInTheDocument()
      expect(screen.getByText('오마카세')).toBeInTheDocument()
    })

    it('ReviewForm 컴포넌트를 렌더링한다', () => {
      render(<ReviewWriteClient restaurant={mockRestaurant} />, { wrapper })

      expect(screen.getByTestId('review-form')).toBeInTheDocument()
    })
  })

  describe('ReviewForm props', () => {
    it('레스토랑 ID를 전달한다', () => {
      render(<ReviewWriteClient restaurant={mockRestaurant} />, { wrapper })

      expect(screen.getByTestId('restaurant-id')).toHaveTextContent('mock-1')
    })

    it('레스토랑 이름을 전달한다', () => {
      render(<ReviewWriteClient restaurant={mockRestaurant} />, { wrapper })

      expect(screen.getByTestId('restaurant-name')).toHaveTextContent(
        '스시 오마카세 미도리'
      )
    })

    it('취소 버튼이 렌더링된다', () => {
      render(<ReviewWriteClient restaurant={mockRestaurant} />, { wrapper })

      expect(screen.getByTestId('cancel-button')).toBeInTheDocument()
    })
  })

  describe('제출 동작', () => {
    it('제출 시 createReview mutation을 호출한다', async () => {
      render(<ReviewWriteClient restaurant={mockRestaurant} />, { wrapper })

      fireEvent.click(screen.getByTestId('submit-button'))

      await waitFor(() => {
        expect(mockMutateAsync).toHaveBeenCalledWith({
          restaurantId: 'mock-1',
          rating: 5,
          content: 'Great food!',
        })
      })
    })

    it('제출 성공 시 레스토랑 상세 페이지로 이동한다', async () => {
      render(<ReviewWriteClient restaurant={mockRestaurant} />, { wrapper })

      fireEvent.click(screen.getByTestId('submit-button'))

      await waitFor(() => {
        expect(mockPush).toHaveBeenCalledWith('/restaurants/mock-1')
      })
    })
  })

  describe('취소 동작', () => {
    it('취소 버튼 클릭 시 이전 페이지로 이동한다', () => {
      render(<ReviewWriteClient restaurant={mockRestaurant} />, { wrapper })

      fireEvent.click(screen.getByTestId('cancel-button'))

      expect(mockBack).toHaveBeenCalled()
    })
  })

  describe('링크', () => {
    it('뒤로가기 버튼이 레스토랑 상세 페이지로 링크된다', () => {
      render(<ReviewWriteClient restaurant={mockRestaurant} />, { wrapper })

      const backLink = screen
        .getByRole('button', { name: '뒤로 가기' })
        .closest('a')
      expect(backLink).toHaveAttribute('href', '/restaurants/mock-1')
    })
  })
})
