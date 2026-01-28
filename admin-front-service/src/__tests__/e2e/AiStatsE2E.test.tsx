/**
 * AI Stats E2E 테스트
 *
 * 전체 사용자 플로우를 테스트합니다:
 * 1. 질의 입력 → 결과 표시 → 차트 렌더링
 * 2. 추천 질의 클릭 → 자동 실행 → 결과 검증
 * 3. 히스토리 클릭 → 재실행 → 결과 검증
 * 4. 에러 시나리오 → 에러 메시지 → 재시도
 */

import { render, screen, waitFor, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import type { ReactNode } from 'react'
import { AiStatsContent } from '@/components/ai-stats'
import * as aiStatsApi from '@/lib/api/ai-stats'
import type {
  AiStatsQueryResponse,
  AiStatsHistoryResponse,
  AiStatsSuggestionsResponse,
} from '@/types/ai-stats'

// Mock API
jest.mock('@/lib/api/ai-stats')

const mockAiStatsApi = aiStatsApi as jest.Mocked<typeof aiStatsApi>

// Mock useAuthStore - selector 패턴을 지원하도록 구현
jest.mock('@/lib/stores/authStore', () => ({
  useAuthStore: jest.fn((selector: (state: { accessToken: string | null }) => string | null) =>
    selector({ accessToken: 'test-access-token' })
  ),
}))

// Mock chart renderers (SSR: false 컴포넌트)
jest.mock('@/components/ai-stats/charts/BarChartRenderer', () => ({
  BarChartRenderer: ({ data }: { data: { labels: string[] } }) => (
    <div data-testid="bar-chart" role="img" aria-label="Bar chart">
      {data.labels.map((label) => (
        <span key={label} data-testid="chart-label">
          {label}
        </span>
      ))}
    </div>
  ),
}))

jest.mock('@/components/ai-stats/charts/LineChartRenderer', () => ({
  LineChartRenderer: ({ data }: { data: { labels: string[] } }) => (
    <div data-testid="line-chart" role="img" aria-label="Line chart">
      {data.labels.map((label) => (
        <span key={label} data-testid="chart-label">
          {label}
        </span>
      ))}
    </div>
  ),
}))

jest.mock('@/components/ai-stats/charts/PieChartRenderer', () => ({
  PieChartRenderer: ({ data }: { data: { labels: string[] } }) => (
    <div data-testid="pie-chart" role="img" aria-label="Pie chart">
      {data.labels.map((label) => (
        <span key={label} data-testid="chart-label">
          {label}
        </span>
      ))}
    </div>
  ),
}))

jest.mock('@/components/ai-stats/charts/DoughnutChartRenderer', () => ({
  DoughnutChartRenderer: ({ data }: { data: { labels: string[] } }) => (
    <div data-testid="doughnut-chart" role="img" aria-label="Doughnut chart">
      {data.labels.map((label) => (
        <span key={label} data-testid="chart-label">
          {label}
        </span>
      ))}
    </div>
  ),
}))

jest.mock('@/components/ai-stats/charts/RadarChartRenderer', () => ({
  RadarChartRenderer: ({ data }: { data: { labels: string[] } }) => (
    <div data-testid="radar-chart" role="img" aria-label="Radar chart">
      {data.labels.map((label) => (
        <span key={label} data-testid="chart-label">
          {label}
        </span>
      ))}
    </div>
  ),
}))

// Mock 데이터
const mockQueryResponse: AiStatsQueryResponse = {
  queryId: 'test-query-123',
  query: '이번달 리뷰가 많은 음식점 10개',
  answer: '분석 결과입니다.',
  status: 'completed',
  chartSpec: {
    chartType: 'bar',
    title: '이번달 리뷰 많은 음식점 TOP 10',
    data: {
      labels: ['맛집1', '맛집2', '맛집3', '맛집4', '맛집5'],
      datasets: [{
        label: '리뷰 수',
        data: [150, 120, 100, 85, 72],
        backgroundColor: ['#3B82F6'],
      }],
    },
  },
  toolUsed: 'getRestaurantRanking',
  processingTimeMs: 2345,
  createdAt: '2026-01-28T10:00:00Z',
}

const mockHistoryResponse: AiStatsHistoryResponse = {
  items: [
    {
      queryId: 'q1',
      query: '이번달 리뷰가 많은 음식점 10개',
      status: 'completed',
      createdAt: '2026-01-28T10:00:00Z',
    },
    {
      queryId: 'q2',
      query: '카테고리별 평균 평점',
      status: 'completed',
      createdAt: '2026-01-28T09:30:00Z',
    },
  ],
  totalCount: 2,
  page: 0,
  size: 10,
}

const mockSuggestionsResponse: AiStatsSuggestionsResponse = {
  suggestions: [
    { id: 's1', text: '이번달 리뷰가 많은 음식점 10개', category: '음식점' },
    { id: 's2', text: '카테고리별 평균 평점', category: '리뷰' },
    { id: 's3', text: '최근 6개월 신규 가입자 추이', category: '사용자' },
  ],
}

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

describe('AI Stats E2E 테스트', () => {
  beforeEach(() => {
    jest.clearAllMocks()
    // 기본 mock 응답 설정
    mockAiStatsApi.getAiStatsHistory.mockResolvedValue(mockHistoryResponse)
    mockAiStatsApi.getAiStatsSuggestions.mockResolvedValue(mockSuggestionsResponse)
    mockAiStatsApi.submitAiStatsQuery.mockResolvedValue(mockQueryResponse)
  })

  describe('전체 질의 플로우', () => {
    it('질의 입력 → 분석 → 차트 렌더링까지 전체 플로우가 동작한다', async () => {
      const user = userEvent.setup()

      render(<AiStatsContent />, { wrapper: createWrapper() })

      // 1. 페이지 제목 확인
      expect(screen.getByText('AI 통계')).toBeInTheDocument()

      // 2. 추천과 히스토리 로드 대기
      await waitFor(() => {
        expect(screen.getByText('추천 질문')).toBeInTheDocument()
      })

      // 3. 질의 입력
      const input = screen.getByRole('textbox')
      await user.type(input, '이번달 리뷰가 많은 음식점 10개')

      // 4. 분석 버튼 클릭
      const submitButton = screen.getByRole('button', { name: /분석/i })
      expect(submitButton).not.toBeDisabled()
      await user.click(submitButton)

      // 5. 차트 렌더링 확인
      await waitFor(() => {
        expect(screen.getByTestId('bar-chart')).toBeInTheDocument()
      })

      // 6. 차트 라벨 확인
      const chartLabels = screen.getAllByTestId('chart-label')
      expect(chartLabels.length).toBeGreaterThan(0)

      // 7. API 호출 확인
      expect(mockAiStatsApi.submitAiStatsQuery).toHaveBeenCalledWith(
        '이번달 리뷰가 많은 음식점 10개',
        'test-access-token'
      )
    })

    it('빈 질의는 제출되지 않는다', async () => {
      const user = userEvent.setup()

      render(<AiStatsContent />, { wrapper: createWrapper() })

      const submitButton = screen.getByRole('button', { name: /분석/i })
      expect(submitButton).toBeDisabled()

      // 공백만 입력
      const input = screen.getByRole('textbox')
      await user.type(input, '   ')

      expect(submitButton).toBeDisabled()
    })
  })

  describe('추천 질의 실행', () => {
    it('추천 질의 클릭 → 자동 실행 → 결과 표시', async () => {
      const user = userEvent.setup()

      render(<AiStatsContent />, { wrapper: createWrapper() })

      // 추천 질의 로드 대기
      await waitFor(() => {
        expect(screen.getByText('추천 질문')).toBeInTheDocument()
      })

      // 추천 질의 섹션 내 버튼 찾기 (카테고리 뱃지를 포함한 버튼)
      const suggestionSection = screen.getByText('추천 질문').closest('section')!
      const suggestionButton = within(suggestionSection).getByRole('button', {
        name: /이번달 리뷰가 많은 음식점 10개/i,
      })
      expect(suggestionButton).toBeInTheDocument()

      // 추천 질의 클릭
      await user.click(suggestionButton)

      // 차트 표시 확인
      await waitFor(() => {
        expect(screen.getByTestId('bar-chart')).toBeInTheDocument()
      })

      // API 호출 확인
      expect(mockAiStatsApi.submitAiStatsQuery).toHaveBeenCalledWith(
        '이번달 리뷰가 많은 음식점 10개',
        'test-access-token'
      )
    })

    it('추천 질의에 카테고리가 표시된다', async () => {
      render(<AiStatsContent />, { wrapper: createWrapper() })

      await waitFor(() => {
        expect(screen.getByText('음식점')).toBeInTheDocument()
        expect(screen.getByText('리뷰')).toBeInTheDocument()
        expect(screen.getByText('사용자')).toBeInTheDocument()
      })
    })
  })

  describe('히스토리 활용', () => {
    it('히스토리 항목이 표시된다', async () => {
      render(<AiStatsContent />, { wrapper: createWrapper() })

      // 히스토리 로드 대기
      await waitFor(() => {
        expect(screen.getByText('최근 질의')).toBeInTheDocument()
      })

      // 히스토리 항목 확인
      const historyList = screen.getByRole('list')
      const historyItems = within(historyList).getAllByRole('listitem')
      expect(historyItems.length).toBe(2)
    })

    it('히스토리 상태 아이콘이 올바르게 표시된다', async () => {
      render(<AiStatsContent />, { wrapper: createWrapper() })

      await waitFor(() => {
        // completed 상태 아이콘
        expect(screen.getAllByTestId('status-completed').length).toBe(2)
      })
    })

    it('히스토리 항목 클릭 시 질의가 재실행된다', async () => {
      const user = userEvent.setup()

      render(<AiStatsContent />, { wrapper: createWrapper() })

      // 히스토리 로드 대기
      await waitFor(() => {
        expect(screen.getByText('최근 질의')).toBeInTheDocument()
      })

      // 히스토리 섹션 내 항목 클릭 (삭제 버튼이 아닌 아이템 자체)
      const historySection = screen.getByText('최근 질의').closest('section')!
      const historyList = within(historySection).getByRole('list')
      const firstItem = within(historyList).getAllByRole('listitem')[0]
      // 삭제 버튼이 아닌 전체 div[role="button"] 클릭
      const clickableDiv = within(firstItem).getAllByRole('button')[0]
      await user.click(clickableDiv)

      // API 호출 확인
      await waitFor(() => {
        expect(mockAiStatsApi.submitAiStatsQuery).toHaveBeenCalled()
      })
    })
  })

  describe('에러 시나리오', () => {
    it('네트워크 오류 시 에러 메시지와 재시도 버튼이 표시된다', async () => {
      const user = userEvent.setup()

      // 네트워크 오류 설정
      mockAiStatsApi.submitAiStatsQuery.mockRejectedValue(new Error('Network error'))

      render(<AiStatsContent />, { wrapper: createWrapper() })

      // 추천 로드 대기
      await waitFor(() => {
        expect(screen.getByText('추천 질문')).toBeInTheDocument()
      })

      // 질의 입력 및 제출
      const input = screen.getByRole('textbox')
      await user.type(input, '테스트 질의')

      const submitButton = screen.getByRole('button', { name: /분석/i })
      await user.click(submitButton)

      // 에러 메시지 확인
      await waitFor(() => {
        expect(screen.getByRole('alert')).toBeInTheDocument()
        expect(screen.getByText('요청 처리 중 오류가 발생했습니다')).toBeInTheDocument()
      })

      // 재시도 버튼 확인
      expect(screen.getByRole('button', { name: /다시 시도/i })).toBeInTheDocument()
    })

    it('API 에러 응답 시 에러 코드와 제안이 표시된다', async () => {
      const user = userEvent.setup()

      // 에러 응답 설정
      mockAiStatsApi.submitAiStatsQuery.mockResolvedValue({
        queryId: 'error-query',
        query: '잘못된 질의',
        status: 'failed',
        error: {
          code: 'INVALID_QUERY',
          message: '질의를 이해할 수 없습니다',
          suggestion: '더 구체적으로 질문해주세요',
        },
        createdAt: new Date().toISOString(),
      })

      render(<AiStatsContent />, { wrapper: createWrapper() })

      // 추천 로드 대기
      await waitFor(() => {
        expect(screen.getByText('추천 질문')).toBeInTheDocument()
      })

      const input = screen.getByRole('textbox')
      await user.type(input, '잘못된 질의')

      const submitButton = screen.getByRole('button', { name: /분석/i })
      await user.click(submitButton)

      await waitFor(() => {
        expect(screen.getByRole('alert')).toBeInTheDocument()
        expect(screen.getByText('INVALID_QUERY')).toBeInTheDocument()
        expect(screen.getByText('질의를 이해할 수 없습니다')).toBeInTheDocument()
        expect(screen.getByText(/더 구체적으로 질문해주세요/)).toBeInTheDocument()
      })
    })

    it('재시도 버튼 클릭 시 동일한 질의가 재실행된다', async () => {
      const user = userEvent.setup()
      let callCount = 0

      // 첫 요청은 실패, 두 번째는 성공
      mockAiStatsApi.submitAiStatsQuery.mockImplementation(() => {
        callCount++
        if (callCount === 1) {
          return Promise.reject(new Error('Network error'))
        }
        return Promise.resolve(mockQueryResponse)
      })

      render(<AiStatsContent />, { wrapper: createWrapper() })

      // 추천 로드 대기
      await waitFor(() => {
        expect(screen.getByText('추천 질문')).toBeInTheDocument()
      })

      // 첫 질의 실행
      const input = screen.getByRole('textbox')
      await user.type(input, '재시도 질의')

      const submitButton = screen.getByRole('button', { name: /분석/i })
      await user.click(submitButton)

      // 에러 대기
      await waitFor(() => {
        expect(screen.getByRole('alert')).toBeInTheDocument()
      })

      // 재시도
      const retryButton = screen.getByRole('button', { name: /다시 시도/i })
      await user.click(retryButton)

      // 성공 후 차트 표시
      await waitFor(() => {
        expect(screen.getByTestId('bar-chart')).toBeInTheDocument()
      })

      // API 2회 호출 확인
      expect(mockAiStatsApi.submitAiStatsQuery).toHaveBeenCalledTimes(2)
    })
  })
})
