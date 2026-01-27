import { describe, it, expect, jest, beforeEach } from '@jest/globals'
import { render, screen } from '@testing-library/react'
import { Header } from '@/components/layout/Header'

// Mocks
jest.mock('next/navigation', () => ({
  useRouter: () => ({ push: jest.fn() }),
  usePathname: () => '/',
}))

jest.mock('next-auth/react', () => ({
  useSession: () => ({
    data: null,
    status: 'unauthenticated',
  }),
  signOut: jest.fn(),
}))

describe('Header', () => {
  beforeEach(() => {
    jest.clearAllMocks()
  })

  describe('렌더링', () => {
    it('로고를 렌더링한다', () => {
      render(<Header />)
      expect(screen.getByRole('link', { name: /미식/i })).toBeInTheDocument()
    })

    it('검색창을 렌더링한다', () => {
      render(<Header />)
      expect(screen.getByPlaceholderText(/맛집 검색/i)).toBeInTheDocument()
    })

    it('로고 클릭 시 홈으로 이동한다', () => {
      render(<Header />)
      const logo = screen.getByRole('link', { name: /미식/i })
      expect(logo).toHaveAttribute('href', '/')
    })
  })

  describe('비로그인 상태', () => {
    it('로그인 버튼을 표시한다', () => {
      render(<Header />)
      expect(screen.getByRole('link', { name: /로그인/i })).toBeInTheDocument()
    })

    it('로그인 버튼 클릭 시 로그인 페이지로 이동한다', () => {
      render(<Header />)
      const loginLink = screen.getByRole('link', { name: /로그인/i })
      expect(loginLink).toHaveAttribute('href', '/login')
    })
  })

  describe('접근성', () => {
    it('검색창에 semantic label이 연결되어 있다', () => {
      render(<Header />)
      const input = screen.getByRole('searchbox')
      expect(input).toHaveAttribute('id', 'header-search')

      const label = document.querySelector('label[for="header-search"]')
      expect(label).toBeInTheDocument()
      expect(label).toHaveTextContent('맛집 검색')
    })

    it('헤더에 banner 역할이 있다', () => {
      render(<Header />)
      expect(screen.getByRole('banner')).toBeInTheDocument()
    })

    it('네비게이션 영역이 있다', () => {
      render(<Header />)
      expect(screen.getByRole('navigation')).toBeInTheDocument()
    })
  })
})

// Note: 로그인 상태 테스트 및 검색 상호작용은 E2E 테스트(Playwright)에서 검증
// Jest의 mock hoisting 특성상 동적 mock 상태 변경이 어려움
