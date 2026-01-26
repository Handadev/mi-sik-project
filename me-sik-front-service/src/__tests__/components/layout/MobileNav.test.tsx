import { render, screen } from '@testing-library/react'
import { usePathname } from 'next/navigation'
import { MobileNav } from '@/components/layout/MobileNav'

// Mock next/navigation
jest.mock('next/navigation', () => ({
  usePathname: jest.fn(),
}))

const mockUsePathname = usePathname as jest.Mock

describe('MobileNav', () => {
  beforeEach(() => {
    mockUsePathname.mockReturnValue('/')
  })

  describe('렌더링', () => {
    it('4개의 네비게이션 아이템을 렌더링한다', () => {
      render(<MobileNav />)
      expect(screen.getByRole('link', { name: /홈/ })).toBeInTheDocument()
      expect(screen.getByRole('link', { name: /검색/ })).toBeInTheDocument()
      expect(screen.getByRole('link', { name: /찜/ })).toBeInTheDocument()
      expect(screen.getByRole('link', { name: /MY/ })).toBeInTheDocument()
    })

    it('nav 요소로 래핑되어 있다', () => {
      render(<MobileNav />)
      expect(screen.getByRole('navigation')).toBeInTheDocument()
    })
  })

  describe('활성화 상태', () => {
    it('현재 경로에 해당하는 아이템이 활성화된다 (홈)', () => {
      mockUsePathname.mockReturnValue('/')
      render(<MobileNav />)
      const homeLink = screen.getByRole('link', { name: /홈/ })
      expect(homeLink).toHaveAttribute('aria-current', 'page')
    })

    it('현재 경로에 해당하는 아이템이 활성화된다 (검색)', () => {
      mockUsePathname.mockReturnValue('/search')
      render(<MobileNav />)
      const searchLink = screen.getByRole('link', { name: /검색/ })
      expect(searchLink).toHaveAttribute('aria-current', 'page')
    })

    it('현재 경로에 해당하는 아이템이 활성화된다 (찜)', () => {
      mockUsePathname.mockReturnValue('/mypage/favorites')
      render(<MobileNav />)
      const favoritesLink = screen.getByRole('link', { name: /찜/ })
      expect(favoritesLink).toHaveAttribute('aria-current', 'page')
    })

    it('현재 경로에 해당하는 아이템이 활성화된다 (MY)', () => {
      mockUsePathname.mockReturnValue('/mypage')
      render(<MobileNav />)
      const myLink = screen.getByRole('link', { name: /MY/ })
      expect(myLink).toHaveAttribute('aria-current', 'page')
    })
  })

  describe('접근성', () => {
    it('navigation에 적절한 aria-label이 있다', () => {
      render(<MobileNav />)
      expect(screen.getByRole('navigation')).toHaveAttribute('aria-label', '하단 네비게이션')
    })
  })
})
