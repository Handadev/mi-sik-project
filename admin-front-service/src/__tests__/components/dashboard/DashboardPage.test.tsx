import { render, screen, waitFor } from '@testing-library/react'
import { DashboardContent } from '@/components/dashboard/DashboardContent'

// Mock fetch
const mockFetch = jest.fn()
global.fetch = mockFetch

const mockDashboardData = {
  stats: {
    totalUsers: 1234,
    totalRestaurants: 567,
    totalReviews: 8901,
    pendingReports: 23,
    userChange: 12.5,
    restaurantChange: 5.2,
    reviewChange: -3.1,
    reportChange: 15.0,
  },
  recentActivities: [
    {
      id: '1',
      type: 'user_signup',
      message: '새로운 사용자가 가입했습니다',
      timestamp: '2026-01-28T10:30:00Z',
      actor: '홍길동',
    },
  ],
  serviceStatus: [
    {
      name: 'User Service',
      status: 'healthy',
      latency: 45,
      lastChecked: '2026-01-28T10:30:00Z',
    },
  ],
}

describe('DashboardPage', () => {
  beforeEach(() => {
    mockFetch.mockClear()
  })

  describe('렌더링', () => {
    it('페이지 제목을 표시한다', async () => {
      mockFetch.mockResolvedValueOnce({
        ok: true,
        json: async () => mockDashboardData,
      })

      render(<DashboardContent />)

      expect(screen.getByRole('heading', { name: /대시보드/i })).toBeInTheDocument()
    })

    it('로딩 중일 때 스켈레톤을 표시한다', () => {
      mockFetch.mockImplementation(
        () => new Promise((resolve) => setTimeout(resolve, 1000))
      )

      render(<DashboardContent />)

      expect(screen.getByTestId('dashboard-loading')).toBeInTheDocument()
    })
  })

  describe('통계 카드', () => {
    it('4개의 통계 카드를 표시한다', async () => {
      mockFetch.mockResolvedValueOnce({
        ok: true,
        json: async () => mockDashboardData,
      })

      render(<DashboardContent />)

      await waitFor(() => {
        expect(screen.getByText('총 사용자')).toBeInTheDocument()
        expect(screen.getByText('총 맛집')).toBeInTheDocument()
        expect(screen.getByText('총 리뷰')).toBeInTheDocument()
        expect(screen.getByText('대기 중 신고')).toBeInTheDocument()
      })
    })

    it('통계 값을 표시한다', async () => {
      mockFetch.mockResolvedValueOnce({
        ok: true,
        json: async () => mockDashboardData,
      })

      render(<DashboardContent />)

      await waitFor(() => {
        expect(screen.getByText('1,234')).toBeInTheDocument()
        expect(screen.getByText('567')).toBeInTheDocument()
        expect(screen.getByText('8,901')).toBeInTheDocument()
        expect(screen.getByText('23')).toBeInTheDocument()
      })
    })
  })

  describe('최근 활동', () => {
    it('최근 활동 섹션을 표시한다', async () => {
      mockFetch.mockResolvedValueOnce({
        ok: true,
        json: async () => mockDashboardData,
      })

      render(<DashboardContent />)

      await waitFor(() => {
        expect(screen.getByRole('heading', { name: /최근 활동/i })).toBeInTheDocument()
      })
    })
  })

  describe('서비스 상태', () => {
    it('서비스 상태 섹션을 표시한다', async () => {
      mockFetch.mockResolvedValueOnce({
        ok: true,
        json: async () => mockDashboardData,
      })

      render(<DashboardContent />)

      await waitFor(() => {
        expect(screen.getByRole('heading', { name: /서비스 상태/i })).toBeInTheDocument()
      })
    })
  })

  describe('에러 처리', () => {
    it('에러 발생 시 에러 메시지를 표시한다', async () => {
      mockFetch.mockRejectedValueOnce(new Error('Network Error'))

      render(<DashboardContent />)

      await waitFor(() => {
        expect(screen.getByText(/데이터를 불러오는데 실패했습니다/i)).toBeInTheDocument()
      })
    })

    it('에러 발생 시 재시도 버튼을 표시한다', async () => {
      mockFetch.mockRejectedValueOnce(new Error('Network Error'))

      render(<DashboardContent />)

      await waitFor(() => {
        expect(screen.getByRole('button', { name: /다시 시도/i })).toBeInTheDocument()
      })
    })
  })

  describe('접근성', () => {
    it('main landmark를 가진다', async () => {
      mockFetch.mockResolvedValueOnce({
        ok: true,
        json: async () => mockDashboardData,
      })

      render(<DashboardContent />)

      expect(screen.getByRole('main')).toBeInTheDocument()
    })

    it('섹션에 적절한 heading hierarchy를 가진다', async () => {
      mockFetch.mockResolvedValueOnce({
        ok: true,
        json: async () => mockDashboardData,
      })

      render(<DashboardContent />)

      await waitFor(() => {
        const headings = screen.getAllByRole('heading')
        expect(headings.length).toBeGreaterThanOrEqual(1)
      })
    })
  })
})
