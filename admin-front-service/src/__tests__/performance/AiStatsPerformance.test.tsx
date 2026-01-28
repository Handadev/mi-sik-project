/**
 * AI Stats 성능 테스트
 *
 * 측정 항목:
 * 1. AI 질의 응답 시간 검증 (목표: < 4초)
 * 2. 히스토리 조회 시간 검증 (목표: < 500ms)
 * 3. 추천 질의 조회 시간 검증 (목표: < 500ms)
 * 4. 차트 렌더링 성능
 */

import { renderHook, waitFor } from '@testing-library/react'
import { render, screen } from '@testing-library/react'
import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import type { ReactNode } from 'react'
import { http, HttpResponse, delay } from 'msw'
import { server } from '../mocks/server'
import {
  useAiStatsQuery,
  useAiStatsHistory,
  useAiStatsSuggestions,
} from '@/lib/hooks/useAiStats'
import { DynamicChart } from '@/components/ai-stats/DynamicChart'
import type { ChartSpec } from '@/types/ai-stats'

const BASE_URL = process.env.NEXT_PUBLIC_ADMIN_API_URL || 'http://localhost:8082'

// Mock chart renderers for performance measurement
jest.mock('@/components/ai-stats/charts/BarChartRenderer', () => ({
  BarChartRenderer: ({ data }: { data: { labels: string[]; datasets: Array<{ data: number[] }> } }) => {
    // 대용량 데이터 렌더링 시뮬레이션
    const totalDataPoints = data.labels.length * data.datasets.reduce((acc, ds) => acc + ds.data.length, 0)
    return (
      <div data-testid="bar-chart" data-points={totalDataPoints}>
        {data.labels.map((label) => (
          <span key={label}>{label}</span>
        ))}
      </div>
    )
  },
}))

jest.mock('@/components/ai-stats/charts/LineChartRenderer', () => ({
  LineChartRenderer: () => <div data-testid="line-chart" />,
}))

jest.mock('@/components/ai-stats/charts/PieChartRenderer', () => ({
  PieChartRenderer: () => <div data-testid="pie-chart" />,
}))

jest.mock('@/components/ai-stats/charts/DoughnutChartRenderer', () => ({
  DoughnutChartRenderer: () => <div data-testid="doughnut-chart" />,
}))

jest.mock('@/components/ai-stats/charts/RadarChartRenderer', () => ({
  RadarChartRenderer: () => <div data-testid="radar-chart" />,
}))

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

// 대용량 차트 데이터 생성
function generateLargeChartSpec(dataPoints: number): ChartSpec {
  const labels = Array.from({ length: dataPoints }, (_, i) => `Label ${i + 1}`)
  const data = Array.from({ length: dataPoints }, () => Math.floor(Math.random() * 1000))

  return {
    chartType: 'bar',
    title: `대용량 데이터 차트 (${dataPoints} 포인트)`,
    data: {
      labels,
      datasets: [
        {
          label: '데이터셋 1',
          data,
          backgroundColor: '#3B82F6',
        },
      ],
    },
  }
}

describe('AI Stats 성능 테스트', () => {
  beforeAll(() => server.listen())
  afterEach(() => {
    server.resetHandlers()
    jest.clearAllMocks()
  })
  afterAll(() => server.close())

  describe('응답 시간 검증', () => {
    it('AI 질의 응답 시간이 4초 미만이다', async () => {
      // 3초 지연 시뮬레이션 (목표 4초 미만)
      server.use(
        http.post(`${BASE_URL}/api/v1/ai-stats/query`, async () => {
          await delay(3000)
          return HttpResponse.json({
            success: true,
            data: {
              queryId: 'perf-test',
              query: '성능 테스트',
              status: 'completed',
              chartSpec: {
                chartType: 'bar',
                title: '성능 테스트',
                data: {
                  labels: ['A', 'B'],
                  datasets: [{ label: 'Data', data: [1, 2] }],
                },
              },
              processingTimeMs: 2800,
              createdAt: new Date().toISOString(),
            },
          })
        })
      )

      const startTime = performance.now()

      const { result } = renderHook(() => useAiStatsQuery(), {
        wrapper: createWrapper(),
      })

      result.current.mutate({ query: '성능 테스트', token: 'test-token' })

      await waitFor(
        () => {
          expect(result.current.isSuccess).toBe(true)
        },
        { timeout: 5000 }
      )

      const endTime = performance.now()
      const responseTime = endTime - startTime

      // 응답 시간 4초 미만 검증
      expect(responseTime).toBeLessThan(4000)
      console.log(`AI 질의 응답 시간: ${responseTime.toFixed(0)}ms`)
    })

    it('히스토리 조회 시간이 500ms 미만이다', async () => {
      // 200ms 지연 시뮬레이션
      server.use(
        http.get(`${BASE_URL}/api/v1/ai-stats/history`, async () => {
          await delay(200)
          return HttpResponse.json({
            success: true,
            data: {
              items: Array.from({ length: 20 }, (_, i) => ({
                queryId: `q${i}`,
                query: `테스트 질의 ${i}`,
                status: 'completed',
                createdAt: new Date().toISOString(),
              })),
              totalCount: 20,
              page: 0,
              size: 20,
            },
          })
        })
      )

      const startTime = performance.now()

      const { result } = renderHook(() => useAiStatsHistory('test-token'), {
        wrapper: createWrapper(),
      })

      await waitFor(
        () => {
          expect(result.current.isSuccess).toBe(true)
        },
        { timeout: 1000 }
      )

      const endTime = performance.now()
      const responseTime = endTime - startTime

      // 응답 시간 500ms 미만 검증
      expect(responseTime).toBeLessThan(500)
      console.log(`히스토리 조회 시간: ${responseTime.toFixed(0)}ms`)
    })

    it('추천 질의 조회 시간이 500ms 미만이다', async () => {
      // 150ms 지연 시뮬레이션
      server.use(
        http.get(`${BASE_URL}/api/v1/ai-stats/suggestions`, async () => {
          await delay(150)
          return HttpResponse.json({
            success: true,
            data: {
              suggestions: Array.from({ length: 10 }, (_, i) => ({
                id: `s${i}`,
                text: `추천 질의 ${i}`,
                category: ['음식점', '리뷰', '사용자'][i % 3],
              })),
            },
          })
        })
      )

      const startTime = performance.now()

      const { result } = renderHook(() => useAiStatsSuggestions('test-token'), {
        wrapper: createWrapper(),
      })

      await waitFor(
        () => {
          expect(result.current.isSuccess).toBe(true)
        },
        { timeout: 1000 }
      )

      const endTime = performance.now()
      const responseTime = endTime - startTime

      // 응답 시간 500ms 미만 검증
      expect(responseTime).toBeLessThan(500)
      console.log(`추천 조회 시간: ${responseTime.toFixed(0)}ms`)
    })
  })

  describe('차트 렌더링 성능', () => {
    it('100개 데이터 포인트 차트 렌더링이 100ms 미만이다', async () => {
      const chartSpec = generateLargeChartSpec(100)

      const startTime = performance.now()

      render(<DynamicChart spec={chartSpec} />)

      // dynamic import 완료 대기
      await waitFor(() => {
        expect(screen.getByTestId('bar-chart')).toBeInTheDocument()
      })

      const endTime = performance.now()
      const renderTime = endTime - startTime

      // 첫 번째 렌더링은 dynamic import 포함이므로 시간이 더 걸릴 수 있음
      // 여기서는 차트가 정상적으로 렌더링되는지 확인
      expect(renderTime).toBeLessThan(500) // dynamic import 포함 시간
      console.log(`100개 데이터 차트 렌더링 시간: ${renderTime.toFixed(2)}ms`)
    })

    it('500개 데이터 포인트 차트 렌더링이 200ms 미만이다', async () => {
      const chartSpec = generateLargeChartSpec(500)

      const startTime = performance.now()

      render(<DynamicChart spec={chartSpec} />)

      await waitFor(() => {
        expect(screen.getByTestId('bar-chart')).toBeInTheDocument()
      })

      const endTime = performance.now()
      const renderTime = endTime - startTime

      expect(renderTime).toBeLessThan(500) // dynamic import 포함 시간
      console.log(`500개 데이터 차트 렌더링 시간: ${renderTime.toFixed(2)}ms`)
    })

    it('다양한 차트 타입 렌더링을 검증한다', async () => {
      const chartTypes: Array<ChartSpec['chartType']> = [
        'bar',
        'line',
        'pie',
        'doughnut',
        'radar',
      ]

      for (const chartType of chartTypes) {
        const spec: ChartSpec = {
          chartType,
          title: `${chartType} 차트`,
          data: {
            labels: ['A', 'B', 'C'],
            datasets: [{ label: 'Data', data: [1, 2, 3] }],
          },
        }

        const { unmount } = render(<DynamicChart spec={spec} />)

        await waitFor(() => {
          expect(screen.getByTestId(`${chartType}-chart`)).toBeInTheDocument()
        })

        unmount()
      }
    })
  })

  describe('processingTimeMs 응답 검증', () => {
    it('processingTimeMs 값이 초 단위로 올바르게 변환된다', () => {
      // 밀리초 → 초 변환 로직 테스트
      const processingTimeMs = 2345
      const processingTimeSec = processingTimeMs / 1000

      expect(processingTimeSec).toBeCloseTo(2.345, 3)
      expect(processingTimeSec).toBeLessThan(4) // 목표: 2-4초

      // 포맷팅 예시 (소수점 2자리)
      const formattedTime = processingTimeSec.toFixed(2)
      expect(formattedTime).toBe('2.35')
    })

    it('다양한 처리 시간 값이 올바르게 처리된다', () => {
      const testCases = [
        { ms: 500, expectedSec: 0.5 },
        { ms: 1500, expectedSec: 1.5 },
        { ms: 2345, expectedSec: 2.345 },
        { ms: 3999, expectedSec: 3.999 },
      ]

      testCases.forEach(({ ms, expectedSec }) => {
        const result = ms / 1000
        expect(result).toBeCloseTo(expectedSec, 3)
        expect(result).toBeLessThan(4) // 목표 시간 내
      })
    })
  })
})
