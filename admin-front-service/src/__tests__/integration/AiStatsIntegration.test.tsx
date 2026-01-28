import { renderHook, waitFor } from '@testing-library/react'
import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import type { ReactNode } from 'react'
import {
  useAiStatsQuery,
  useAiStatsHistory,
  useAiStatsSuggestions,
} from '@/lib/hooks/useAiStats'
import * as aiStatsApi from '@/lib/api/ai-stats'
import type { AiStatsQueryResponse } from '@/types/ai-stats'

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

describe('AI Stats 통합 테스트', () => {
  beforeEach(() => {
    jest.clearAllMocks()
  })

  describe('백엔드 AiStatsResponse 타입 동기화', () => {
    it('백엔드 응답의 모든 필드를 정상적으로 처리한다', async () => {
      const fullBackendResponse: AiStatsQueryResponse = {
        queryId: 'test-query-123',
        query: '이번달 리뷰가 많은 음식점 10개',
        answer: '분석 결과를 차트로 표시합니다.',
        status: 'completed',
        chartSpec: {
          chartType: 'bar',
          title: '리뷰 많은 음식점 TOP 10',
          data: {
            labels: ['A', 'B', 'C'],
            datasets: [{
              label: '리뷰 수',
              data: [100, 80, 60],
              backgroundColor: ['#3B82F6'],
            }],
          },
        },
        rawData: { restaurants: [{ name: 'A', count: 100 }] },
        toolUsed: 'getRestaurantRanking',
        processingTimeMs: 2345,
        createdAt: '2026-01-28T10:00:00Z',
      }

      mockAiStatsApi.submitAiStatsQuery.mockResolvedValue(fullBackendResponse)

      const { result } = renderHook(() => useAiStatsQuery(), {
        wrapper: createWrapper(),
      })

      result.current.mutate({ query: '테스트 질의', token: 'test-token' })

      await waitFor(() => {
        expect(result.current.isSuccess).toBe(true)
      })

      const data = result.current.data
      expect(data?.queryId).toBe('test-query-123')
      expect(data?.query).toBe('이번달 리뷰가 많은 음식점 10개')
      expect(data?.answer).toBe('분석 결과를 차트로 표시합니다.')
      expect(data?.toolUsed).toBe('getRestaurantRanking')
      expect(data?.processingTimeMs).toBe(2345)
      expect(data?.chartSpec).toBeDefined()
      expect(data?.rawData).toBeDefined()
    })

    it('선택적 필드가 없는 응답도 정상 처리한다', async () => {
      const minimalResponse: AiStatsQueryResponse = {
        queryId: 'test-query-456',
        status: 'completed',
        chartSpec: {
          chartType: 'pie',
          title: '분포',
          data: {
            labels: ['X', 'Y'],
            datasets: [{ label: 'Data', data: [50, 50] }],
          },
        },
        createdAt: '2026-01-28T11:00:00Z',
      }

      mockAiStatsApi.submitAiStatsQuery.mockResolvedValue(minimalResponse)

      const { result } = renderHook(() => useAiStatsQuery(), {
        wrapper: createWrapper(),
      })

      result.current.mutate({ query: '테스트', token: 'test-token' })

      await waitFor(() => {
        expect(result.current.isSuccess).toBe(true)
      })

      const data = result.current.data
      expect(data?.queryId).toBe('test-query-456')
      expect(data?.query).toBeUndefined()
      expect(data?.answer).toBeUndefined()
      expect(data?.processingTimeMs).toBeUndefined()
    })

    it('failed 상태의 응답을 정상 처리한다', async () => {
      const failedResponse: AiStatsQueryResponse = {
        queryId: 'test-query-789',
        query: '잘못된 질의',
        status: 'failed',
        error: {
          code: 'INVALID_QUERY',
          message: '질의를 이해할 수 없습니다.',
          suggestion: '더 구체적으로 질문해주세요.',
        },
        processingTimeMs: 500,
        createdAt: '2026-01-28T12:00:00Z',
      }

      mockAiStatsApi.submitAiStatsQuery.mockResolvedValue(failedResponse)

      const { result } = renderHook(() => useAiStatsQuery(), {
        wrapper: createWrapper(),
      })

      result.current.mutate({ query: '잘못된 질의', token: 'test-token' })

      await waitFor(() => {
        expect(result.current.isSuccess).toBe(true)
      })

      const data = result.current.data
      expect(data?.status).toBe('failed')
      expect(data?.error?.code).toBe('INVALID_QUERY')
      expect(data?.error?.suggestion).toBe('더 구체적으로 질문해주세요.')
      expect(data?.chartSpec).toBeUndefined()
    })
  })

  describe('히스토리 API 통합', () => {
    it('히스토리 목록을 정상 조회한다', async () => {
      mockAiStatsApi.getAiStatsHistory.mockResolvedValue({
        items: [
          {
            queryId: 'q1',
            query: '질의 1',
            status: 'completed',
            createdAt: '2026-01-28T10:00:00Z',
          },
          {
            queryId: 'q2',
            query: '질의 2',
            status: 'failed',
            createdAt: '2026-01-28T09:00:00Z',
          },
        ],
        totalCount: 2,
        page: 0,
        size: 10,
      })

      const { result } = renderHook(() => useAiStatsHistory('test-token'), {
        wrapper: createWrapper(),
      })

      await waitFor(() => {
        expect(result.current.isSuccess).toBe(true)
      })

      expect(result.current.data?.items).toHaveLength(2)
      expect(result.current.data?.items[0].query).toBe('질의 1')
    })
  })

  describe('추천 질의 API 통합', () => {
    it('추천 질의 목록을 정상 조회한다', async () => {
      mockAiStatsApi.getAiStatsSuggestions.mockResolvedValue({
        suggestions: [
          { id: 's1', text: '추천 질의 1', category: '음식점' },
          { id: 's2', text: '추천 질의 2', category: '리뷰' },
        ],
      })

      const { result } = renderHook(() => useAiStatsSuggestions('test-token'), {
        wrapper: createWrapper(),
      })

      await waitFor(() => {
        expect(result.current.isSuccess).toBe(true)
      })

      expect(result.current.data?.suggestions).toHaveLength(2)
      expect(result.current.data?.suggestions[0].category).toBe('음식점')
    })
  })

  describe('processingTimeMs 표시 테스트', () => {
    it('처리 시간을 초 단위로 변환할 수 있다', async () => {
      mockAiStatsApi.submitAiStatsQuery.mockResolvedValue({
        queryId: 'time-test',
        query: '시간 테스트',
        status: 'completed',
        chartSpec: {
          chartType: 'bar',
          title: 'Test',
          data: { labels: ['A'], datasets: [{ label: 'D', data: [1] }] },
        },
        processingTimeMs: 2500,
        createdAt: '2026-01-28T10:00:00Z',
      })

      const { result } = renderHook(() => useAiStatsQuery(), {
        wrapper: createWrapper(),
      })

      result.current.mutate({ query: '테스트', token: 'test-token' })

      await waitFor(() => {
        expect(result.current.isSuccess).toBe(true)
      })

      const processingTimeMs = result.current.data?.processingTimeMs
      expect(processingTimeMs).toBe(2500)

      // 초 단위 변환 검증
      const processingTimeSec = (processingTimeMs || 0) / 1000
      expect(processingTimeSec).toBe(2.5)
    })
  })
})
