import { render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import type { ReactNode } from 'react'
import { AiStatsContent } from '@/components/ai-stats/AiStatsContent'
import * as aiStatsApi from '@/lib/api/ai-stats'
import type { AiStatsQueryResponse, AiStatsSuggestionsResponse } from '@/types/ai-stats'

jest.mock('recharts', () => require('@/__tests__/__mocks__/recharts'))
jest.mock('@/lib/api/ai-stats')

// Mock zustand store with selector support
const mockAuthState = { accessToken: 'test-token' }
jest.mock('@/lib/stores/authStore', () => ({
  useAuthStore: (selector?: (state: typeof mockAuthState) => unknown) => {
    if (selector) {
      return selector(mockAuthState)
    }
    return mockAuthState
  },
}))

const mockAiStatsApi = aiStatsApi as jest.Mocked<typeof aiStatsApi>

function createWrapper() {
  const queryClient = new QueryClient({
    defaultOptions: {
      queries: { retry: false },
      mutations: { retry: false },
    },
  })
  return function Wrapper({ children }: { children: ReactNode }) {
    return <QueryClientProvider client={queryClient}>{children}</QueryClientProvider>
  }
}

describe('AiStatsContent', () => {
  beforeEach(() => {
    jest.clearAllMocks()
    mockAiStatsApi.getAiStatsSuggestions.mockResolvedValue({
      suggestions: [
        { id: '1', text: '이번달 리뷰가 많은 음식점', category: '리뷰' },
      ],
    } as AiStatsSuggestionsResponse)
    mockAiStatsApi.getAiStatsHistory.mockResolvedValue({
      items: [],
      totalCount: 0,
      page: 0,
      size: 10,
    })
  })

  describe('렌더링', () => {
    it('페이지 제목을 표시한다', () => {
      render(<AiStatsContent />, { wrapper: createWrapper() })

      expect(screen.getByRole('heading', { level: 1 })).toHaveTextContent('AI 통계')
    })

    it('질의 입력 폼을 표시한다', () => {
      render(<AiStatsContent />, { wrapper: createWrapper() })

      expect(screen.getByRole('textbox')).toBeInTheDocument()
      expect(screen.getByRole('button', { name: /분석/i })).toBeInTheDocument()
    })

    it('초기 상태에서 빈 상태 메시지를 표시한다', () => {
      render(<AiStatsContent />, { wrapper: createWrapper() })

      expect(
        screen.getByText(/질문을 입력하면 AI가 분석 결과를 차트로 보여드립니다/i)
      ).toBeInTheDocument()
    })
  })

  describe('질의 제출', () => {
    it('질의를 제출하면 로딩 상태가 된다', async () => {
      const user = userEvent.setup()
      mockAiStatsApi.submitAiStatsQuery.mockImplementation(
        () => new Promise(() => {}) // 영원히 pending
      )

      render(<AiStatsContent />, { wrapper: createWrapper() })

      await user.type(screen.getByRole('textbox'), '테스트 질의')
      await user.click(screen.getByRole('button', { name: /분석/i }))

      expect(screen.getByRole('status')).toBeInTheDocument()
    })

    it('질의 성공 시 차트를 표시한다', async () => {
      const user = userEvent.setup()
      const mockResponse: AiStatsQueryResponse = {
        queryId: '123',
        chartSpec: {
          chartType: 'bar',
          title: '테스트 차트',
          data: {
            labels: ['A', 'B'],
            datasets: [{ label: '데이터', data: [10, 20] }],
          },
        },
      }
      mockAiStatsApi.submitAiStatsQuery.mockResolvedValue(mockResponse)

      render(<AiStatsContent />, { wrapper: createWrapper() })

      await user.type(screen.getByRole('textbox'), '테스트 질의')
      await user.click(screen.getByRole('button', { name: /분석/i }))

      await waitFor(() => {
        expect(screen.getByText('테스트 차트')).toBeInTheDocument()
      })
    })

    it('차트 없이 텍스트 답변만 있으면 답변을 표시한다', async () => {
      const user = userEvent.setup()
      const mockResponse: AiStatsQueryResponse = {
        queryId: '123',
        answer: '현재 등록된 음식점은 총 42개입니다.',
        processingTimeMs: 1500,
      }
      mockAiStatsApi.submitAiStatsQuery.mockResolvedValue(mockResponse)

      render(<AiStatsContent />, { wrapper: createWrapper() })

      await user.type(screen.getByRole('textbox'), '음식점 수')
      await user.click(screen.getByRole('button', { name: /분석/i }))

      await waitFor(() => {
        expect(screen.getByText('현재 등록된 음식점은 총 42개입니다.')).toBeInTheDocument()
      })
    })

    it('차트와 텍스트 답변이 모두 있으면 둘 다 표시한다', async () => {
      const user = userEvent.setup()
      const mockResponse: AiStatsQueryResponse = {
        queryId: '123',
        answer: '상위 음식점 분석 결과입니다.',
        chartSpec: {
          chartType: 'bar',
          title: '인기 음식점',
          data: {
            labels: ['A', 'B'],
            datasets: [{ label: '리뷰 수', data: [50, 30] }],
          },
        },
      }
      mockAiStatsApi.submitAiStatsQuery.mockResolvedValue(mockResponse)

      render(<AiStatsContent />, { wrapper: createWrapper() })

      await user.type(screen.getByRole('textbox'), '인기 음식점')
      await user.click(screen.getByRole('button', { name: /분석/i }))

      await waitFor(() => {
        expect(screen.getByText('상위 음식점 분석 결과입니다.')).toBeInTheDocument()
        expect(screen.getByText('인기 음식점')).toBeInTheDocument()
      })
    })

    it('질의 실패 시 에러 메시지를 표시한다', async () => {
      const user = userEvent.setup()
      mockAiStatsApi.submitAiStatsQuery.mockRejectedValue(new Error('요청 처리 중 오류가 발생했습니다'))

      render(<AiStatsContent />, { wrapper: createWrapper() })

      await user.type(screen.getByRole('textbox'), '실패할 질의')
      await user.click(screen.getByRole('button', { name: /분석/i }))

      await waitFor(() => {
        expect(screen.getByRole('alert')).toBeInTheDocument()
      })
    })
  })

  describe('추천 질의', () => {
    it('추천 질의를 클릭하면 질의가 제출된다', async () => {
      const user = userEvent.setup()
      mockAiStatsApi.submitAiStatsQuery.mockImplementation(
        () => new Promise(() => {})
      )

      render(<AiStatsContent />, { wrapper: createWrapper() })

      await waitFor(() => {
        expect(screen.getByText('이번달 리뷰가 많은 음식점')).toBeInTheDocument()
      })

      await user.click(screen.getByText('이번달 리뷰가 많은 음식점'))

      expect(mockAiStatsApi.submitAiStatsQuery).toHaveBeenCalledWith(
        '이번달 리뷰가 많은 음식점',
        'test-token'
      )
    })
  })
})
