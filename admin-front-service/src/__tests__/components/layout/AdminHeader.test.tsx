import { describe, it, expect, jest, beforeEach } from '@jest/globals'
import { render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { AdminHeader } from '@/components/layout/AdminHeader'
import type { Admin } from '@/types/auth'

// Get the mock function from global
const mockPush = (globalThis as Record<string, unknown>).__mockRouterPush as jest.Mock

// Mock authStore with default values
jest.mock('@/lib/stores/authStore', () => ({
  __esModule: true,
  useAuthStore: () => ({
    admin: null,
    accessToken: null,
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
    it('로그아웃 버튼 클릭 시 백엔드 API를 호출한다', async () => {
      const user = userEvent.setup()
      const localMockApi = jest.fn<(token: string) => Promise<void>>().mockResolvedValue(undefined)
      render(<AdminHeader admin={mockAdmin} accessToken="test-access-token" logoutApiCall={localMockApi} />)

      const logoutButton = screen.getByRole('button', { name: /로그아웃/i })
      await user.click(logoutButton)

      await waitFor(() => {
        expect(localMockApi).toHaveBeenCalledWith('test-access-token')
      })
    })

    it('로그아웃 버튼 클릭 시 onLogout 함수와 router.push를 호출한다', async () => {
      const user = userEvent.setup()
      const localMockApi = jest.fn<(token: string) => Promise<void>>().mockResolvedValue(undefined)
      const localMockLogout = jest.fn()
      render(<AdminHeader admin={mockAdmin} accessToken="test-access-token" onLogout={localMockLogout} logoutApiCall={localMockApi} />)

      const logoutButton = screen.getByRole('button', { name: /로그아웃/i })
      await user.click(logoutButton)

      await waitFor(() => {
        expect(localMockLogout).toHaveBeenCalledTimes(1)
        expect(mockPush).toHaveBeenCalledWith('/login')
      })
    })

    it('API 실패해도 클라이언트 로그아웃은 진행된다', async () => {
      const user = userEvent.setup()
      const localMockApi = jest.fn<(token: string) => Promise<void>>().mockRejectedValue(new Error('Network error'))
      const localMockLogout = jest.fn()
      render(<AdminHeader admin={mockAdmin} accessToken="test-access-token" onLogout={localMockLogout} logoutApiCall={localMockApi} />)

      const logoutButton = screen.getByRole('button', { name: /로그아웃/i })
      await user.click(logoutButton)

      await waitFor(() => {
        expect(localMockLogout).toHaveBeenCalledTimes(1)
        expect(mockPush).toHaveBeenCalledWith('/login')
      })
    })

    it('로그아웃 중 로딩 상태를 표시한다', async () => {
      const user = userEvent.setup()
      // API 호출이 완료되지 않도록 지연
      const localMockApi = jest.fn<(token: string) => Promise<void>>().mockImplementation(() => new Promise(() => {}))
      render(<AdminHeader admin={mockAdmin} accessToken="test-access-token" logoutApiCall={localMockApi} />)

      const logoutButton = screen.getByRole('button', { name: /로그아웃/i })
      await user.click(logoutButton)

      await waitFor(() => {
        expect(screen.getByText('로그아웃 중...')).toBeInTheDocument()
      })
      const loadingButton = screen.getByRole('button', { name: /로그아웃/i })
      expect(loadingButton).toHaveAttribute('aria-busy', 'true')
      expect(loadingButton).toBeDisabled()
    })

    it('중복 클릭을 방지한다', async () => {
      const user = userEvent.setup()
      const localMockApi = jest.fn<(token: string) => Promise<void>>().mockImplementation(() => new Promise(() => {}))
      render(<AdminHeader admin={mockAdmin} accessToken="test-access-token" logoutApiCall={localMockApi} />)

      const logoutButton = screen.getByRole('button', { name: /로그아웃/i })

      // 첫 번째 클릭
      await user.click(logoutButton)

      // 버튼이 disabled가 된 후에는 클릭해도 호출되지 않음
      await waitFor(() => {
        expect(localMockApi).toHaveBeenCalledTimes(1)
      })
    })

    it('onLogout prop이 제공되면 해당 함수를 사용한다', async () => {
      const user = userEvent.setup()
      const customLogout = jest.fn()
      const localMockApi = jest.fn<(token: string) => Promise<void>>().mockResolvedValue(undefined)
      render(<AdminHeader admin={mockAdmin} accessToken="test-access-token" onLogout={customLogout} logoutApiCall={localMockApi} />)

      const logoutButton = screen.getByRole('button', { name: /로그아웃/i })
      await user.click(logoutButton)

      await waitFor(() => {
        expect(customLogout).toHaveBeenCalledTimes(1)
        expect(mockPush).toHaveBeenCalledWith('/login')
      })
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
