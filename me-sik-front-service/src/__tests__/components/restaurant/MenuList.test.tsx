import { render, screen } from '@testing-library/react'
import { MenuList } from '@/components/restaurant/MenuList'
import { mockRestaurants, mockRestaurantNoMenu } from '@/lib/mocks/restaurant'

describe('MenuList', () => {
  const menuInfo = mockRestaurants[0].menu // 스시 오마카세 미도리

  describe('블루리본 메뉴', () => {
    it('블루리본 시그니처 메뉴를 표시한다', () => {
      render(<MenuList menu={menuInfo} />)
      expect(screen.getByText('런치 오마카세, 디너 오마카세, 스페셜 오마카세')).toBeInTheDocument()
    })

    it('블루리본 메뉴 섹션 제목을 표시한다', () => {
      render(<MenuList menu={menuInfo} />)
      expect(screen.getByText('시그니처 메뉴')).toBeInTheDocument()
    })

    it('블루리본 메뉴가 없으면 시그니처 섹션을 표시하지 않는다', () => {
      const noBlueRibbonMenu = mockRestaurants[2].menu // 홍대 치킨 공방
      render(<MenuList menu={noBlueRibbonMenu} />)
      expect(screen.queryByText('시그니처 메뉴')).not.toBeInTheDocument()
    })
  })

  describe('식신 메뉴 목록', () => {
    it('메뉴 이름을 렌더링한다', () => {
      render(<MenuList menu={menuInfo} />)
      expect(screen.getByText('런치 오마카세')).toBeInTheDocument()
      expect(screen.getByText('디너 오마카세')).toBeInTheDocument()
      expect(screen.getByText('스페셜 오마카세')).toBeInTheDocument()
    })

    it('메뉴 가격을 포맷하여 표시한다', () => {
      render(<MenuList menu={menuInfo} />)
      expect(screen.getByText('₩120,000')).toBeInTheDocument()
      expect(screen.getByText('₩250,000')).toBeInTheDocument()
    })

    it('가격이 없는 메뉴는 "가격 미정"을 표시한다', () => {
      const menuWithNullPrice = mockRestaurants[2].menu // 치킨무 가격이 null
      render(<MenuList menu={menuWithNullPrice} />)
      expect(screen.getByText('가격 미정')).toBeInTheDocument()
    })

    it('메뉴 목록 섹션 제목을 표시한다', () => {
      render(<MenuList menu={menuInfo} />)
      expect(screen.getByText('메뉴')).toBeInTheDocument()
    })
  })

  describe('Empty State', () => {
    it('메뉴 정보가 null이면 안내 메시지를 표시한다', () => {
      render(<MenuList menu={null} />)
      expect(screen.getByText('메뉴 정보가 없습니다.')).toBeInTheDocument()
    })

    it('메뉴 목록이 비어있으면 안내 메시지를 표시한다', () => {
      const emptyMenu = { blueRibbonMenu: null, sikSinMenu: [] }
      render(<MenuList menu={emptyMenu} />)
      expect(screen.getByText('메뉴 정보가 없습니다.')).toBeInTheDocument()
    })
  })

  describe('접근성', () => {
    it('메뉴 목록이 list 역할을 갖는다', () => {
      render(<MenuList menu={menuInfo} />)
      expect(screen.getByRole('list')).toBeInTheDocument()
    })

    it('메뉴 항목이 listitem 역할을 갖는다', () => {
      render(<MenuList menu={menuInfo} />)
      const items = screen.getAllByRole('listitem')
      expect(items.length).toBeGreaterThan(0)
    })
  })

  describe('커스텀 className', () => {
    it('추가 className을 적용할 수 있다', () => {
      const { container } = render(<MenuList menu={menuInfo} className="custom-class" />)
      expect(container.firstChild).toHaveClass('custom-class')
    })
  })
})
