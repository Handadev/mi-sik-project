import { renderHook, waitFor } from '@testing-library/react'
import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import type { ReactNode } from 'react'
import {
  useAiStatsQuery,
  useAiStatsHistory,
  useAiStatsSuggestions,
} from '@/lib/hooks/useAiStats'
import * as aiStatsApi from '@/lib/api/ai-stats'
import type { AiStatsQueryResponse, AiStatsHistoryResponse, AiStatsSuggestionsResponse } from '@/types/ai-stats'

jest.mock('@/lib/api/ai-stats')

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

describe('useAiStats hooks', () => {
  beforeEach(() => {
    jest.clearAllMocks()
  })

  describe('useAiStatsQuery', () => {
    const mockResponse: AiStatsQueryResponse = {
      queryId: '123',
      query: '테스트 질의',
      answer: '분석 결과입니다.',
      status: 'completed',
      chartSpec: {
        chartType: 'bar',
        title: '테스트 차트',
        data: {
          labels: ['A', 'B'],
          datasets: [{ label: '데이터', data: [10, 20] }],
        },
      },
      toolUsed: 'getRestaurantRanking',
      processingTimeMs: 2500,
      createdAt: '2026-01-28T10:00:00Z',
    }

    it('질의를 제출하고 결과를 반환한다', async () => {
      mockAiStatsApi.submitAiStatsQuery.mockResolvedValue(mockResponse)

      const { result } = renderHook(() => useAiStatsQuery(), {
        wrapper: createWrapper(),
      })

      result.current.mutate({ query: '테스트 질의', token: 'test-token' })

      await waitFor(() => {
        expect(result.current.isSuccess).toBe(true)
      })

      expect(result.current.data).toEqual(mockResponse)
      expect(mockAiStatsApi.submitAiStatsQuery).toHaveBeenCalledWith(
        '테스트 질의',
        'test-token'
      )
    })

    it('에러 발생 시 에러 상태를 반환한다', async () => {
      const error = new Error('API Error')
      mockAiStatsApi.submitAiStatsQuery.mockRejectedValue(error)

      const { result } = renderHook(() => useAiStatsQuery(), {
        wrapper: createWrapper(),
      })

      result.current.mutate({ query: '테스트 질의', token: 'test-token' })

      await waitFor(() => {
        expect(result.current.isError).toBe(true)
      })
    })
  })

  describe('useAiStatsHistory', () => {
    const mockResponse: AiStatsHistoryResponse = {
      items: [
        {
          queryId: '1',
          query: '테스트 질의',
          status: 'completed',
          createdAt: '2026-01-28T10:00:00Z',
        },
      ],
      totalCount: 1,
      page: 0,
      size: 10,
    }

    it('히스토리를 조회한다', async () => {
      mockAiStatsApi.getAiStatsHistory.mockResolvedValue(mockResponse)

      const { result } = renderHook(() => useAiStatsHistory('test-token'), {
        wrapper: createWrapper(),
      })

      await waitFor(() => {
        expect(result.current.isSuccess).toBe(true)
      })

      expect(result.current.data).toEqual(mockResponse)
      expect(mockAiStatsApi.getAiStatsHistory).toHaveBeenCalledWith(
        'test-token',
        0,
        10
      )
    })

    it('토큰이 없으면 쿼리를 실행하지 않는다', () => {
      const { result } = renderHook(() => useAiStatsHistory(''), {
        wrapper: createWrapper(),
      })

      expect(result.current.isFetching).toBe(false)
      expect(mockAiStatsApi.getAiStatsHistory).not.toHaveBeenCalled()
    })
  })

  describe('useAiStatsSuggestions', () => {
    const mockResponse: AiStatsSuggestionsResponse = {
      suggestions: [
        { id: '1', text: '추천 질의 1', category: '리뷰' },
        { id: '2', text: '추천 질의 2', category: '사용자' },
      ],
    }

    it('추천 질의를 조회한다', async () => {
      mockAiStatsApi.getAiStatsSuggestions.mockResolvedValue(mockResponse)

      const { result } = renderHook(() => useAiStatsSuggestions('test-token'), {
        wrapper: createWrapper(),
      })

      await waitFor(() => {
        expect(result.current.isSuccess).toBe(true)
      })

      expect(result.current.data).toEqual(mockResponse)
      expect(mockAiStatsApi.getAiStatsSuggestions).toHaveBeenCalledWith('test-token')
    })

    it('토큰이 없으면 쿼리를 실행하지 않는다', () => {
      const { result } = renderHook(() => useAiStatsSuggestions(''), {
        wrapper: createWrapper(),
      })

      expect(result.current.isFetching).toBe(false)
      expect(mockAiStatsApi.getAiStatsSuggestions).not.toHaveBeenCalled()
    })
  })
})
