import { render, screen, fireEvent } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { createRef } from 'react'
import { RestaurantList, RestaurantListRef } from '@/components/restaurant/RestaurantList'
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
    it('목록이 listbox role을 갖는다', () => {
      render(<RestaurantList restaurants={mockRestaurants} />)
      expect(screen.getByRole('listbox')).toBeInTheDocument()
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

  describe('선택 상태 전달', () => {
    it('selectedId와 일치하는 카드에 isSelected=true가 전달되어야 한다', () => {
      render(<RestaurantList restaurants={mockRestaurants} selectedId="mock-1" />)
      const cards = screen.getAllByRole('article')
      // 첫 번째 카드가 선택 스타일을 가져야 함
      expect(cards[0]).toHaveClass('border-l-4')
      expect(cards[0]).toHaveClass('bg-blue-50')
    })

    it('hoveredId와 일치하는 카드에 isHovered=true가 전달되어야 한다', () => {
      render(<RestaurantList restaurants={mockRestaurants} hoveredId="mock-2" />)
      const cards = screen.getAllByRole('article')
      // 두 번째 카드(mock-2)가 호버 스타일을 가져야 함
      expect(cards[1]).toHaveClass('ring-2')
      expect(cards[1]).toHaveClass('ring-blue-200')
    })

    it('selectedId와 hoveredId가 같으면 선택 스타일이 우선되어야 한다', () => {
      render(<RestaurantList restaurants={mockRestaurants} selectedId="mock-1" hoveredId="mock-1" />)
      const cards = screen.getAllByRole('article')
      expect(cards[0]).toHaveClass('bg-blue-50')
      expect(cards[0]).not.toHaveClass('ring-2')
    })
  })

  describe('카드 이벤트 전달', () => {
    it('카드 클릭 시 onCardClick이 호출되어야 한다', async () => {
      const handleClick = jest.fn()
      render(<RestaurantList restaurants={mockRestaurants} onCardClick={handleClick} />)

      const cards = screen.getAllByRole('article')
      await userEvent.click(cards[0])

      expect(handleClick).toHaveBeenCalledWith(mockRestaurants[0])
    })

    it('카드 호버 시 onCardHover가 호출되어야 한다', async () => {
      const handleHover = jest.fn()
      render(<RestaurantList restaurants={mockRestaurants} onCardHover={handleHover} />)

      const cards = screen.getAllByRole('article')
      await userEvent.hover(cards[0])

      expect(handleHover).toHaveBeenCalledWith('mock-1')
    })
  })

  describe('scrollToItem', () => {
    it('존재하는 ID로 호출 시 해당 카드로 스크롤되어야 한다', () => {
      const ref = createRef<RestaurantListRef>()
      render(<RestaurantList ref={ref} restaurants={mockRestaurants} />)

      const mockScrollIntoView = jest.fn()
      const card = document.getElementById('restaurant-card-mock-2')
      if (card) {
        card.scrollIntoView = mockScrollIntoView
      }

      ref.current?.scrollToItem('mock-2')
      expect(mockScrollIntoView).toHaveBeenCalledWith({ behavior: 'smooth', block: 'center' })
    })

    it('존재하지 않는 ID로 호출 시 아무 동작 없어야 한다', () => {
      const ref = createRef<RestaurantListRef>()
      render(<RestaurantList ref={ref} restaurants={mockRestaurants} />)

      expect(() => {
        ref.current?.scrollToItem('non-existent-id')
      }).not.toThrow()
    })
  })

  describe('키보드 네비게이션', () => {
    it('↓ 키로 다음 항목으로 포커스 이동', () => {
      render(<RestaurantList restaurants={mockRestaurants} />)
      const list = screen.getByRole('listbox')

      fireEvent.keyDown(list, { key: 'ArrowDown' })

      // aria-activedescendant가 첫 번째 항목을 가리켜야 함
      expect(list).toHaveAttribute('aria-activedescendant', 'restaurant-card-mock-1')
    })

    it('↑ 키로 이전 항목으로 포커스 이동', () => {
      render(<RestaurantList restaurants={mockRestaurants} />)
      const list = screen.getByRole('listbox')

      // 먼저 두 번째 항목으로 이동
      fireEvent.keyDown(list, { key: 'ArrowDown' })
      fireEvent.keyDown(list, { key: 'ArrowDown' })

      // 다시 위로
      fireEvent.keyDown(list, { key: 'ArrowUp' })

      expect(list).toHaveAttribute('aria-activedescendant', 'restaurant-card-mock-1')
    })

    it('Enter 키로 선택 (onCardClick 호출)', async () => {
      const handleClick = jest.fn()
      render(<RestaurantList restaurants={mockRestaurants} onCardClick={handleClick} />)
      const list = screen.getByRole('listbox')

      // 첫 번째 항목으로 이동
      fireEvent.keyDown(list, { key: 'ArrowDown' })
      // Enter로 선택
      fireEvent.keyDown(list, { key: 'Enter' })

      expect(handleClick).toHaveBeenCalledWith(mockRestaurants[0])
    })

    it('목록 끝에서 ↓ 키를 누르면 마지막 항목에 머물러야 한다', () => {
      render(<RestaurantList restaurants={mockRestaurants} />)
      const list = screen.getByRole('listbox')

      // 끝까지 이동
      for (let i = 0; i < mockRestaurants.length + 2; i++) {
        fireEvent.keyDown(list, { key: 'ArrowDown' })
      }

      const lastId = mockRestaurants[mockRestaurants.length - 1].id
      expect(list).toHaveAttribute('aria-activedescendant', `restaurant-card-${lastId}`)
    })
  })
})
