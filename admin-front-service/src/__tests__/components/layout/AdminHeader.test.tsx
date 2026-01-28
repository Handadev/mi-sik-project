import { describe, it, expect, jest, beforeEach } from '@jest/globals'
import { render, screen, fireEvent } from '@testing-library/react'
import { AdminHeader } from '@/components/layout/AdminHeader'
import type { Admin } from '@/types/auth'

// Get the mock function from global
const mockPush = (globalThis as Record<string, unknown>).__mockRouterPush as jest.Mock

// Mock authStore with default values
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

describe('AdminHeader', () => {
  beforeEach(() => {
    mockPush?.mockClear()
  })

  describe('렌더링', () => {
    it('header 요소를 렌더링한다', () => {
      render(<AdminHeader />)
      expect(screen.getByRole('banner')).toBeInTheDocument()
    })

    it('로고를 표시한다', () => {
      render(<AdminHeader />)
      expect(screen.getByText('Admin Dashboard')).toBeInTheDocument()
    })

    it('로그인된 사용자 정보를 표시한다', () => {
      render(<AdminHeader admin={mockAdmin} />)
      expect(screen.getByText('관리자')).toBeInTheDocument()
    })

    it('비로그인 상태에서는 사용자 정보를 표시하지 않는다', () => {
      render(<AdminHeader admin={null} />)
      expect(screen.queryByText('관리자')).not.toBeInTheDocument()
    })
  })

  describe('접근성', () => {
    it('header에 role="banner"가 있다', () => {
      render(<AdminHeader />)
      expect(screen.getByRole('banner')).toBeInTheDocument()
    })

    it('로그아웃 버튼에 접근 가능한 레이블이 있다', () => {
      render(<AdminHeader admin={mockAdmin} />)
      expect(screen.getByRole('button', { name: /로그아웃/i })).toBeInTheDocument()
    })
  })

  describe('로그아웃', () => {
    it('로그아웃 버튼 클릭 시 logout 함수와 router.push를 호출한다', () => {
      const mockLogout = jest.fn()
      render(<AdminHeader admin={mockAdmin} onLogout={mockLogout} />)

      const logoutButton = screen.getByRole('button', { name: /로그아웃/i })
      fireEvent.click(logoutButton)

      expect(mockLogout).toHaveBeenCalledTimes(1)
      expect(mockPush).toHaveBeenCalledWith('/login')
    })
  })

  describe('스타일링', () => {
    it('className prop을 적용한다', () => {
      render(<AdminHeader className="custom-class" />)
      const header = screen.getByRole('banner')
      expect(header).toHaveClass('custom-class')
    })
  })
})
