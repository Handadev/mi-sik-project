import { describe, it, expect, jest } from '@jest/globals'
import { render, screen } from '@testing-library/react'
import { MainLayout } from '@/components/layout/MainLayout'

// Mocks
jest.mock('next/navigation', () => ({
  useRouter: () => ({ push: jest.fn() }),
  usePathname: () => '/',
  useSearchParams: () => new URLSearchParams(),
}))

jest.mock('next-auth/react', () => ({
  useSession: () => ({
    data: null,
    status: 'unauthenticated',
  }),
  signOut: jest.fn(),
}))

describe('MainLayout', () => {
  describe('렌더링', () => {
    it('Header를 렌더링한다', () => {
      render(<MainLayout>콘텐츠</MainLayout>)
      expect(screen.getByRole('banner')).toBeInTheDocument()
    })

    it('Sidebar를 렌더링한다', () => {
      render(<MainLayout>콘텐츠</MainLayout>)
      // Desktop sidebar (hidden lg:block) - 실제 DOM에는 존재하지만 display:none
      const sidebars = screen.getAllByRole('complementary')
      expect(sidebars.length).toBeGreaterThan(0)
    })

    it('children을 렌더링한다', () => {
      render(<MainLayout><div>테스트 콘텐츠</div></MainLayout>)
      expect(screen.getByText('테스트 콘텐츠')).toBeInTheDocument()
    })

    it('main 영역이 있다', () => {
      render(<MainLayout>콘텐츠</MainLayout>)
      expect(screen.getByRole('main')).toBeInTheDocument()
    })
  })

  describe('레이아웃 구조', () => {
    it('데스크톱에서 flex 레이아웃 구조를 가진다', () => {
      const { container } = render(<MainLayout>콘텐츠</MainLayout>)

      // flex 레이아웃 확인
      const layoutWrapper = container.querySelector('.flex')
      expect(layoutWrapper).toBeInTheDocument()
    })

    it('헤더가 상단에 고정된다', () => {
      render(<MainLayout>콘텐츠</MainLayout>)
      const header = screen.getByRole('banner')
      expect(header).toHaveClass('sticky')
      expect(header).toHaveClass('top-0')
    })
  })

  describe('사이드바 제어', () => {
    it('showSidebar prop이 false면 사이드바를 숨긴다', () => {
      render(<MainLayout showSidebar={false}>콘텐츠</MainLayout>)
      expect(screen.queryByRole('complementary')).not.toBeInTheDocument()
    })

    it('showSidebar prop이 true면 사이드바를 표시한다', () => {
      render(<MainLayout showSidebar={true}>콘텐츠</MainLayout>)
      const sidebars = screen.getAllByRole('complementary')
      expect(sidebars.length).toBeGreaterThan(0)
    })
  })

  describe('접근성', () => {
    it('skip link가 있어 메인 콘텐츠로 바로 이동할 수 있다', () => {
      render(<MainLayout>콘텐츠</MainLayout>)
      const skipLink = screen.getByText(/메인 콘텐츠로 건너뛰기/i)
      expect(skipLink).toBeInTheDocument()
      expect(skipLink).toHaveAttribute('href', '#main-content')
    })

    it('main 영역에 id가 있다', () => {
      render(<MainLayout>콘텐츠</MainLayout>)
      expect(screen.getByRole('main')).toHaveAttribute('id', 'main-content')
    })
  })
})
