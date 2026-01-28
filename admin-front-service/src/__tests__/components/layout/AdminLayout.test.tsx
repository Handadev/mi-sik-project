import { describe, it, expect, jest } from '@jest/globals'
import { render, screen } from '@testing-library/react'
import { AdminLayout } from '@/components/layout/AdminLayout'
import type { Admin } from '@/types/auth'

// Mock authStore
jest.mock('@/lib/stores/authStore', () => ({
  useAuthStore: () => ({
    admin: null,
    logout: jest.fn(),
  }),
}))

const mockAdmin: Admin = {
  id: '1',
  email: 'admin@example.com',
  name: '관리자',
  role: 'ADMIN',
  createdAt: '2026-01-01',
}

describe('AdminLayout', () => {
  describe('렌더링', () => {
    it('Header를 렌더링한다', () => {
      render(<AdminLayout>콘텐츠</AdminLayout>)
      expect(screen.getByRole('banner')).toBeInTheDocument()
    })

    it('Sidebar를 렌더링한다', () => {
      render(<AdminLayout>콘텐츠</AdminLayout>)
      expect(screen.getByRole('complementary')).toBeInTheDocument()
    })

    it('children을 렌더링한다', () => {
      render(
        <AdminLayout>
          <div>테스트 콘텐츠</div>
        </AdminLayout>
      )
      expect(screen.getByText('테스트 콘텐츠')).toBeInTheDocument()
    })

    it('main 영역이 있다', () => {
      render(<AdminLayout>콘텐츠</AdminLayout>)
      expect(screen.getByRole('main')).toBeInTheDocument()
    })
  })

  describe('접근성', () => {
    it('skip link가 있어 메인 콘텐츠로 바로 이동할 수 있다', () => {
      render(<AdminLayout>콘텐츠</AdminLayout>)
      const skipLink = screen.getByText(/메인 콘텐츠로 건너뛰기/i)
      expect(skipLink).toBeInTheDocument()
      expect(skipLink).toHaveAttribute('href', '#main-content')
    })

    it('main 영역에 id가 있다', () => {
      render(<AdminLayout>콘텐츠</AdminLayout>)
      expect(screen.getByRole('main')).toHaveAttribute('id', 'main-content')
    })
  })

  describe('props 전달', () => {
    it('admin prop을 Header에 전달한다', () => {
      render(<AdminLayout admin={mockAdmin}>콘텐츠</AdminLayout>)
      expect(screen.getByText('관리자')).toBeInTheDocument()
    })
  })

  describe('스타일링', () => {
    it('className prop을 적용한다', () => {
      const { container } = render(
        <AdminLayout className="custom-class">콘텐츠</AdminLayout>
      )
      expect(container.firstChild).toHaveClass('custom-class')
    })
  })
})
