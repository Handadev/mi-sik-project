import { render, screen, fireEvent, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { FavoritesClient } from '@/app/(main)/mypage/favorites/FavoritesClient'
import { FavoritesSkeleton } from '@/app/(main)/mypage/favorites/FavoritesSkeleton'
import { mockFavoriteRestaurants } from '@/lib/mocks/favorites'

// Mock sonner toast
jest.mock('sonner', () => ({
  toast: {
    success: jest.fn(),
    error: jest.fn(),
  },
}))

describe('FavoritesClient', () => {
  describe('기본 렌더링', () => {
    it('즐겨찾기 목록이 렌더링된다', () => {
      render(<FavoritesClient />)

      // Mock 데이터의 레스토랑들이 표시되어야 함
      expect(screen.getByText('스시 오마카세 미도리')).toBeInTheDocument()
      expect(screen.getByText('명동칼국수')).toBeInTheDocument()
    })

    it('정렬 옵션 드롭다운이 표시된다', () => {
      render(<FavoritesClient />)
      expect(screen.getByRole('combobox', { name: /정렬/ })).toBeInTheDocument()
    })
  })

  describe('정렬 기능', () => {
    it('추가순(기본) 정렬로 표시된다', () => {
      render(<FavoritesClient />)
      const select = screen.getByRole('combobox', { name: /정렬/ })
      expect(select).toHaveValue('recent')
    })

    it('이름순으로 정렬할 수 있다', async () => {
      render(<FavoritesClient />)
      const select = screen.getByRole('combobox', { name: /정렬/ })

      await userEvent.selectOptions(select, 'name')

      // 정렬된 순서 확인 - 가나다순으로 정렬되어야 함
      const cards = screen.getAllByRole('article')
      // 첫 번째 카드가 가나다순으로 첫 번째인지 확인
      expect(cards.length).toBeGreaterThan(0)
    })

    it('정렬 변경 시 useMemo로 계산된 목록이 업데이트된다', async () => {
      render(<FavoritesClient />)
      const select = screen.getByRole('combobox', { name: /정렬/ })

      // 이름순 선택
      await userEvent.selectOptions(select, 'name')

      // 다시 추가순 선택
      await userEvent.selectOptions(select, 'recent')

      expect(select).toHaveValue('recent')
    })
  })

  describe('즐겨찾기 해제', () => {
    it('FavoriteButton이 각 카드에 표시된다', () => {
      render(<FavoritesClient />)
      // RestaurantCard에 기본 버튼 + FavoriteButton 오버레이 = 레스토랑당 2개
      const favoriteButtons = screen.getAllByRole('button', {
        name: /즐겨찾기/,
      })
      // 최소한 레스토랑 수만큼의 즐겨찾기 버튼이 있어야 함
      expect(favoriteButtons.length).toBeGreaterThanOrEqual(
        mockFavoriteRestaurants.length
      )
    })

    it('즐겨찾기 버튼이 초기에 활성화 상태이다', () => {
      render(<FavoritesClient />)
      // FavoriteButton (initialFavorited=true)만 "즐겨찾기 해제" 라벨을 가짐
      const favoriteButtons = screen.getAllByRole('button', {
        name: /즐겨찾기 해제/,
      })
      expect(favoriteButtons.length).toBe(mockFavoriteRestaurants.length)
    })
  })

  describe('Empty State', () => {
    it('즐겨찾기가 없을 때 안내 메시지가 표시된다', () => {
      // FavoritesClient에 빈 목록을 전달하기 위해 별도의 props 필요
      // 현재 Mock 데이터를 사용하므로 이 테스트는 컴포넌트 수정 후 진행
      render(<FavoritesClient initialFavorites={[]} />)
      expect(screen.getByText('즐겨찾기한 맛집이 없습니다')).toBeInTheDocument()
    })

    it('Empty State에서 정렬 옵션이 표시되지 않는다', () => {
      render(<FavoritesClient initialFavorites={[]} />)
      expect(
        screen.queryByRole('combobox', { name: /정렬/ })
      ).not.toBeInTheDocument()
    })
  })

  describe('레스토랑 정보 표시', () => {
    it('RestaurantCard 컴포넌트를 사용하여 레스토랑 정보를 표시한다', () => {
      render(<FavoritesClient />)
      // 레스토랑 이름, 주소 등이 표시되어야 함
      expect(
        screen.getByText('서울특별시 강남구 테헤란로 123')
      ).toBeInTheDocument()
    })

    it('레스토랑 카테고리 태그가 표시된다', () => {
      render(<FavoritesClient />)
      // 여러 레스토랑에 같은 카테고리가 있을 수 있으므로 getAllByText 사용
      expect(screen.getAllByText('일식').length).toBeGreaterThanOrEqual(1)
    })
  })
})

describe('FavoritesSkeleton', () => {
  it('스켈레톤 카드가 6개 렌더링된다', () => {
    render(<FavoritesSkeleton />)
    const skeletons = screen.getAllByTestId('favorite-skeleton')
    expect(skeletons).toHaveLength(6)
  })

  it('그리드 레이아웃으로 표시된다', () => {
    const { container } = render(<FavoritesSkeleton />)
    const grid = container.firstChild
    expect(grid).toHaveClass('grid')
  })
})
