import { render, screen, fireEvent, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { RestaurantDetailPanel } from '@/components/restaurant/RestaurantDetailPanel'
import { mockRestaurants } from '@/lib/mocks/restaurant'

describe('RestaurantDetailPanel', () => {
  const restaurant = mockRestaurants[0] // 스시 오마카세 미도리
  const onClose = jest.fn()

  beforeEach(() => {
    onClose.mockClear()
  })

  describe('렌더링', () => {
    it('isOpen=false면 렌더링되지 않아야 한다', () => {
      render(
        <RestaurantDetailPanel restaurant={restaurant} isOpen={false} onClose={onClose} />
      )
      expect(screen.queryByRole('complementary')).not.toBeInTheDocument()
    })

    it('isOpen=true면 패널이 표시되어야 한다', () => {
      render(
        <RestaurantDetailPanel restaurant={restaurant} isOpen={true} onClose={onClose} />
      )
      expect(screen.getByRole('complementary')).toBeInTheDocument()
    })

    it('restaurant가 null이면 렌더링되지 않아야 한다', () => {
      render(
        <RestaurantDetailPanel restaurant={null} isOpen={true} onClose={onClose} />
      )
      expect(screen.queryByRole('complementary')).not.toBeInTheDocument()
    })

    it('restaurant 정보가 올바르게 표시되어야 한다', () => {
      render(
        <RestaurantDetailPanel restaurant={restaurant} isOpen={true} onClose={onClose} />
      )

      // 레스토랑 이름
      expect(screen.getByText('스시 오마카세 미도리')).toBeInTheDocument()
      // 평점
      expect(screen.getByText('4.8')).toBeInTheDocument()
      // 카테고리 (mainCategoryLabel이 표시되며, foodTypes에도 있어 2개 존재할 수 있음)
      expect(screen.getAllByText('일식').length).toBeGreaterThanOrEqual(1)
      // 주소
      expect(screen.getByText('서울특별시 강남구 테헤란로 123')).toBeInTheDocument()
      // 전화번호
      expect(screen.getByText('02-1234-5678')).toBeInTheDocument()
    })

    it('미쉐린/블루리본 뱃지가 있으면 표시되어야 한다', () => {
      render(
        <RestaurantDetailPanel restaurant={restaurant} isOpen={true} onClose={onClose} />
      )

      expect(screen.getByText('2스타')).toBeInTheDocument()
      expect(screen.getByText('3리본')).toBeInTheDocument()
    })

    it('메뉴가 최대 3개까지 표시되어야 한다', () => {
      render(
        <RestaurantDetailPanel restaurant={restaurant} isOpen={true} onClose={onClose} />
      )

      // 메뉴 섹션 확인 (sikSinMenu에서 3개)
      expect(screen.getByText('런치 오마카세')).toBeInTheDocument()
      expect(screen.getByText('디너 오마카세')).toBeInTheDocument()
      expect(screen.getByText('스페셜 오마카세')).toBeInTheDocument()
    })

    it('영업시간이 표시되어야 한다', () => {
      render(
        <RestaurantDetailPanel restaurant={restaurant} isOpen={true} onClose={onClose} />
      )

      expect(screen.getByText(/12:00/)).toBeInTheDocument()
      expect(screen.getByText(/22:00/)).toBeInTheDocument()
    })
  })

  describe('인터랙션', () => {
    it('X 버튼 클릭 시 onClose가 호출되어야 한다', async () => {
      render(
        <RestaurantDetailPanel restaurant={restaurant} isOpen={true} onClose={onClose} />
      )

      const closeButton = screen.getByRole('button', { name: /닫기/ })
      await userEvent.click(closeButton)

      expect(onClose).toHaveBeenCalled()
    })

    it('ESC 키 입력 시 onClose가 호출되어야 한다', () => {
      render(
        <RestaurantDetailPanel restaurant={restaurant} isOpen={true} onClose={onClose} />
      )

      fireEvent.keyDown(document, { key: 'Escape' })

      expect(onClose).toHaveBeenCalled()
    })

    it('CTA 버튼이 상세 페이지 링크를 가져야 한다', () => {
      render(
        <RestaurantDetailPanel restaurant={restaurant} isOpen={true} onClose={onClose} />
      )

      const ctaLink = screen.getByRole('link', { name: /상세 페이지로 이동/ })
      expect(ctaLink).toHaveAttribute('href', `/restaurants/${restaurant.id}`)
    })
  })

  describe('애니메이션', () => {
    it('열릴 때 slide-in 클래스가 적용되어야 한다', () => {
      render(
        <RestaurantDetailPanel restaurant={restaurant} isOpen={true} onClose={onClose} />
      )

      const panel = screen.getByRole('complementary')
      expect(panel).toHaveClass('translate-x-0')
    })
  })

  describe('접근성', () => {
    it('패널에 적절한 aria-label이 있어야 한다', () => {
      render(
        <RestaurantDetailPanel restaurant={restaurant} isOpen={true} onClose={onClose} />
      )

      const panel = screen.getByRole('complementary')
      expect(panel).toHaveAttribute('aria-label', '레스토랑 상세 정보')
    })

    it('닫기 버튼에 적절한 aria-label이 있어야 한다', () => {
      render(
        <RestaurantDetailPanel restaurant={restaurant} isOpen={true} onClose={onClose} />
      )

      expect(screen.getByRole('button', { name: /닫기/ })).toBeInTheDocument()
    })
  })

  describe('뱃지 없는 레스토랑', () => {
    const noAwardRestaurant = mockRestaurants[2] // 홍대 치킨 공방 (뱃지 없음)

    it('미쉐린/블루리본 뱃지가 없으면 표시되지 않아야 한다', () => {
      render(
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
})
