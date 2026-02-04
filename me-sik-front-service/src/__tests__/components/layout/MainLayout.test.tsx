import { describe, it, expect, jest } from '@jest/globals'
import { render, screen } from '@testing-library/react'
import '@testing-library/jest-dom'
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
    it('헤더가 상단에 고정된다', () => {
      render(<MainLayout>콘텐츠</MainLayout>)
      const header = screen.getByRole('banner')
      expect(header).toHaveClass('sticky')
      expect(header).toHaveClass('top-0')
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
