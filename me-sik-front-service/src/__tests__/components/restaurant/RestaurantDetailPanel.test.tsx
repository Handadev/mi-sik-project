import { render, screen, fireEvent } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { RestaurantDetailPanel } from '@/components/restaurant/RestaurantDetailPanel'
import { mockRestaurants, mockRestaurantNoMenu } from '@/lib/mocks/restaurant'
import type { Restaurant } from '@/types/restaurant'

// useRestaurantDetail mock
const mockUseRestaurantDetail = jest.fn()
jest.mock('@/lib/hooks/useRestaurants', () => ({
  ...jest.requireActual('@/lib/hooks/useRestaurants'),
  useRestaurantDetail: (...args: unknown[]) => mockUseRestaurantDetail(...args),
}))

function createQueryClient() {
  return new QueryClient({
    defaultOptions: { queries: { retry: false } },
  })
}

function renderWithQuery(ui: React.ReactElement) {
  const queryClient = createQueryClient()
  return render(
    <QueryClientProvider client={queryClient}>{ui}</QueryClientProvider>
  )
}

describe('RestaurantDetailPanel', () => {
  const restaurant = mockRestaurants[0] // 스시 오마카세 미도리
  const onClose = jest.fn()

  beforeEach(() => {
    onClose.mockClear()
    // 기본: 상세 조회 완료 상태 (기존 테스트 호환)
    mockUseRestaurantDetail.mockReturnValue({
      data: restaurant,
      isLoading: false,
    })
  })

  describe('렌더링', () => {
    it('isOpen=false면 렌더링되지 않아야 한다', () => {
      mockUseRestaurantDetail.mockReturnValue({ data: undefined, isLoading: false })
      renderWithQuery(
        <RestaurantDetailPanel restaurant={restaurant} isOpen={false} onClose={onClose} />
      )
      expect(screen.queryByRole('complementary')).not.toBeInTheDocument()
    })

    it('isOpen=true면 패널이 표시되어야 한다', () => {
      renderWithQuery(
        <RestaurantDetailPanel restaurant={restaurant} isOpen={true} onClose={onClose} />
      )
      expect(screen.getByRole('complementary')).toBeInTheDocument()
    })

    it('restaurant가 null이면 렌더링되지 않아야 한다', () => {
      mockUseRestaurantDetail.mockReturnValue({ data: undefined, isLoading: false })
      renderWithQuery(
        <RestaurantDetailPanel restaurant={null} isOpen={true} onClose={onClose} />
      )
      expect(screen.queryByRole('complementary')).not.toBeInTheDocument()
    })

    it('restaurant 정보가 올바르게 표시되어야 한다', () => {
      renderWithQuery(
        <RestaurantDetailPanel restaurant={restaurant} isOpen={true} onClose={onClose} />
      )

      expect(screen.getByText('스시 오마카세 미도리')).toBeInTheDocument()
      expect(screen.getByText('4.8')).toBeInTheDocument()
      expect(screen.getAllByText('일식').length).toBeGreaterThanOrEqual(1)
      expect(screen.getByText('서울특별시 강남구 테헤란로 123')).toBeInTheDocument()
      expect(screen.getByText('02-1234-5678')).toBeInTheDocument()
    })

    it('미쉐린/블루리본 뱃지가 있으면 표시되어야 한다', () => {
      renderWithQuery(
        <RestaurantDetailPanel restaurant={restaurant} isOpen={true} onClose={onClose} />
      )

      expect(screen.getByText('2스타')).toBeInTheDocument()
      expect(screen.getByText('3리본')).toBeInTheDocument()
    })

    it('메뉴가 최대 3개까지 표시되어야 한다', () => {
      renderWithQuery(
        <RestaurantDetailPanel restaurant={restaurant} isOpen={true} onClose={onClose} />
      )

      expect(screen.getByText('런치 오마카세')).toBeInTheDocument()
      expect(screen.getByText('디너 오마카세')).toBeInTheDocument()
      expect(screen.getByText('스페셜 오마카세')).toBeInTheDocument()
    })

    it('영업시간이 표시되어야 한다', () => {
      renderWithQuery(
        <RestaurantDetailPanel restaurant={restaurant} isOpen={true} onClose={onClose} />
      )

      expect(screen.getByText(/12:00/)).toBeInTheDocument()
      expect(screen.getByText(/22:00/)).toBeInTheDocument()
    })
  })

  describe('인터랙션', () => {
    it('X 버튼 클릭 시 onClose가 호출되어야 한다', async () => {
      renderWithQuery(
        <RestaurantDetailPanel restaurant={restaurant} isOpen={true} onClose={onClose} />
      )

      const closeButton = screen.getByRole('button', { name: /닫기/ })
      await userEvent.click(closeButton)

      expect(onClose).toHaveBeenCalled()
    })

    it('ESC 키 입력 시 onClose가 호출되어야 한다', () => {
      renderWithQuery(
        <RestaurantDetailPanel restaurant={restaurant} isOpen={true} onClose={onClose} />
      )

      fireEvent.keyDown(document, { key: 'Escape' })

      expect(onClose).toHaveBeenCalled()
    })

    it('CTA 버튼이 상세 페이지 링크를 가져야 한다', () => {
      renderWithQuery(
        <RestaurantDetailPanel restaurant={restaurant} isOpen={true} onClose={onClose} />
      )

      const ctaLink = screen.getByRole('link', { name: /상세 페이지로 이동/ })
      expect(ctaLink).toHaveAttribute('href', `/restaurants/${restaurant.id}`)
    })
  })

  describe('접근성', () => {
    it('패널에 적절한 aria-label이 있어야 한다', () => {
      renderWithQuery(
        <RestaurantDetailPanel restaurant={restaurant} isOpen={true} onClose={onClose} />
      )

      const panel = screen.getByRole('complementary')
      expect(panel).toHaveAttribute('aria-label', '레스토랑 상세 정보')
    })

    it('닫기 버튼에 적절한 aria-label이 있어야 한다', () => {
      renderWithQuery(
        <RestaurantDetailPanel restaurant={restaurant} isOpen={true} onClose={onClose} />
      )

      expect(screen.getByRole('button', { name: /닫기/ })).toBeInTheDocument()
    })
  })

  describe('뱃지 없는 레스토랑', () => {
    const noAwardRestaurant = mockRestaurants[2] // 홍대 치킨 공방 (뱃지 없음)

    it('미쉐린/블루리본 뱃지가 없으면 표시되지 않아야 한다', () => {
      mockUseRestaurantDetail.mockReturnValue({
        data: noAwardRestaurant,
        isLoading: false,
      })
      renderWithQuery(
        <RestaurantDetailPanel
          restaurant={noAwardRestaurant}
          isOpen={true}
          onClose={onClose}
        />
      )

      expect(screen.queryByText(/스타/)).not.toBeInTheDocument()
      expect(screen.queryByText(/리본/)).not.toBeInTheDocument()
    })
  })

  describe('상세 데이터 로딩 (useRestaurantDetail)', () => {
    // viewport 캐시에서 phone/operatingHour/menu가 없는 최소 데이터
    const minimalRestaurant: Restaurant = {
      id: 'mock-1',
      name: '스시 오마카세 미도리',
      address: '서울특별시 강남구 테헤란로 123',
      coordinates: { longitude: 127.0276, latitude: 37.4979 },
      phone: null,
      foodTypes: ['일식'],
      mainCategory: 'JAPANESE',
      mainCategoryLabel: '일식',
      parkingYn: null,
      valetYn: null,
      province: 'SEOUL',
      score: null,
      operatingHour: null,
      menu: null,
      distance: 850,
      avgRating: null,
      reviewCount: null,
      createdAt: '2024-01-15T10:00:00',
    }

    it('상세 로딩 중 phone 스켈레톤이 표시되어야 한다', () => {
      mockUseRestaurantDetail.mockReturnValue({
        data: undefined,
        isLoading: true,
      })

      renderWithQuery(
        <RestaurantDetailPanel restaurant={minimalRestaurant} isOpen={true} onClose={onClose} />
      )

      // 이름은 즉시 표시
      expect(screen.getByText('스시 오마카세 미도리')).toBeInTheDocument()
      // phone 스켈레톤 표시 (skeleton 요소 확인)
      const skeletons = document.querySelectorAll('[data-slot="skeleton"]')
      expect(skeletons.length).toBeGreaterThanOrEqual(1)
    })

    it('상세 로딩 중 메뉴 스켈레톤이 표시되어야 한다', () => {
      mockUseRestaurantDetail.mockReturnValue({
        data: undefined,
        isLoading: true,
      })

      renderWithQuery(
        <RestaurantDetailPanel restaurant={minimalRestaurant} isOpen={true} onClose={onClose} />
      )

      // 메뉴 섹션 헤더 + 스켈레톤
      expect(screen.getByText('메뉴')).toBeInTheDocument()
      const skeletons = document.querySelectorAll('[data-slot="skeleton"]')
      // phone(1) + operatingHour(1) + menu(3) = 최소 5개
      expect(skeletons.length).toBeGreaterThanOrEqual(5)
    })

    it('상세 데이터 로드 완료 후 phone/menu/operatingHour가 표시되어야 한다', () => {
      mockUseRestaurantDetail.mockReturnValue({
        data: restaurant,
        isLoading: false,
      })

      renderWithQuery(
        <RestaurantDetailPanel restaurant={minimalRestaurant} isOpen={true} onClose={onClose} />
      )

      // 상세 데이터(detailedRestaurant)가 우선 사용됨
      expect(screen.getByText('02-1234-5678')).toBeInTheDocument()
      expect(screen.getByText(/12:00/)).toBeInTheDocument()
      expect(screen.getByText('런치 오마카세')).toBeInTheDocument()
    })

    it('viewport 데이터에 phone이 있으면 로딩 중에도 phone이 표시되어야 한다', () => {
      const restaurantWithPhone: Restaurant = {
        ...minimalRestaurant,
        phone: '02-1234-5678',
      }
      mockUseRestaurantDetail.mockReturnValue({
        data: undefined,
        isLoading: true,
      })

      renderWithQuery(
        <RestaurantDetailPanel restaurant={restaurantWithPhone} isOpen={true} onClose={onClose} />
      )

      // phone이 이미 있으므로 스켈레톤 대신 실제 전화번호 표시
      expect(screen.getByText('02-1234-5678')).toBeInTheDocument()
    })

    it('useRestaurantDetail에 올바른 id가 전달되어야 한다', () => {
      mockUseRestaurantDetail.mockReturnValue({
        data: restaurant,
        isLoading: false,
      })

      renderWithQuery(
        <RestaurantDetailPanel restaurant={restaurant} isOpen={true} onClose={onClose} />
      )

      expect(mockUseRestaurantDetail).toHaveBeenCalledWith('mock-1')
    })

    it('isOpen=false일 때 useRestaurantDetail에 빈 문자열이 전달되어야 한다', () => {
      mockUseRestaurantDetail.mockReturnValue({
        data: undefined,
        isLoading: false,
      })

      renderWithQuery(
        <RestaurantDetailPanel restaurant={restaurant} isOpen={false} onClose={onClose} />
      )

      expect(mockUseRestaurantDetail).toHaveBeenCalledWith('')
    })
  })
})
