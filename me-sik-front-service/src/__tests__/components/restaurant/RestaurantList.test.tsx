import { render, screen } from '@testing-library/react'
import { RestaurantList } from '@/components/restaurant/RestaurantList'
import { mockRestaurants, generateMockRestaurants } from '@/lib/mocks/restaurant'

// Mock @tanstack/react-virtual for testing
jest.mock('@tanstack/react-virtual', () => ({
  useVirtualizer: jest.fn().mockImplementation(({ count, getScrollElement }) => ({
    getVirtualItems: () =>
      Array.from({ length: Math.min(count, 10) }, (_, i) => ({
        index: i,
        key: i,
        size: 120,
        start: i * 120,
      })),
    getTotalSize: () => count * 120,
    measureElement: jest.fn(),
  })),
}))

describe('RestaurantList', () => {
  describe('목록 렌더링', () => {
    it('레스토랑 목록을 렌더링한다', () => {
      render(<RestaurantList restaurants={mockRestaurants} />)
      expect(screen.getByText('스시 오마카세 미도리')).toBeInTheDocument()
      expect(screen.getByText('명동칼국수')).toBeInTheDocument()
    })

    it('모든 레스토랑 카드를 렌더링한다', () => {
      render(<RestaurantList restaurants={mockRestaurants} />)
      const cards = screen.getAllByRole('article')
      expect(cards.length).toBe(mockRestaurants.length)
    })

    it('showDistance prop을 카드에 전달한다', () => {
      render(<RestaurantList restaurants={mockRestaurants} showDistance />)
      // 첫 번째 레스토랑의 거리가 표시되어야 함
      const distanceElements = screen.getAllByTestId('distance')
      expect(distanceElements.length).toBeGreaterThan(0)
    })
  })

  describe('Empty State', () => {
    it('레스토랑이 없으면 기본 안내 메시지를 표시한다', () => {
      render(<RestaurantList restaurants={[]} />)
      expect(screen.getByText('검색 결과가 없습니다.')).toBeInTheDocument()
    })

    it('커스텀 empty 메시지를 표시할 수 있다', () => {
      render(<RestaurantList restaurants={[]} emptyMessage="주변에 맛집이 없습니다." />)
      expect(screen.getByText('주변에 맛집이 없습니다.')).toBeInTheDocument()
    })
  })

  describe('로딩 상태', () => {
    it('isLoading이 true일 때 스켈레톤을 표시한다', () => {
      render(<RestaurantList restaurants={[]} isLoading />)
      const skeletons = screen.getAllByTestId('restaurant-card-skeleton')
      expect(skeletons.length).toBeGreaterThan(0)
    })

    it('isLoading이 false일 때 스켈레톤을 표시하지 않는다', () => {
      render(<RestaurantList restaurants={mockRestaurants} isLoading={false} />)
      expect(screen.queryByTestId('restaurant-card-skeleton')).not.toBeInTheDocument()
    })
  })

  describe('가상화 (50개 이상)', () => {
    it('50개 이상의 레스토랑에서 가상화를 적용한다', () => {
      const manyRestaurants = generateMockRestaurants(60)
      render(<RestaurantList restaurants={manyRestaurants} />)
      // 가상화로 인해 모든 카드가 렌더링되지 않음 (뷰포트 내 카드만)
      const cards = screen.getAllByRole('article')
      expect(cards.length).toBeLessThan(60)
    })
  })

  describe('접근성', () => {
    it('목록이 navigation landmark를 갖는다', () => {
      render(<RestaurantList restaurants={mockRestaurants} />)
      expect(screen.getByRole('list')).toBeInTheDocument()
    })
  })

  describe('커스텀 className', () => {
    it('추가 className을 적용할 수 있다', () => {
      const { container } = render(
        <RestaurantList restaurants={mockRestaurants} className="custom-class" />
      )
      expect(container.firstChild).toHaveClass('custom-class')
    })
  })
})
