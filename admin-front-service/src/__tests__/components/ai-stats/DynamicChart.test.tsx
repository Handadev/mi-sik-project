import { render, screen } from '@testing-library/react'
import type { ChartSpec } from '@/types/ai-stats'

// Mock the chart renderers directly since next/dynamic doesn't work well in Jest
jest.mock('@/components/ai-stats/charts/BarChartRenderer', () => ({
  BarChartRenderer: () => <div data-testid="bar-chart">Bar Chart</div>,
}))

jest.mock('@/components/ai-stats/charts/LineChartRenderer', () => ({
  LineChartRenderer: () => <div data-testid="line-chart">Line Chart</div>,
}))

jest.mock('@/components/ai-stats/charts/PieChartRenderer', () => ({
  PieChartRenderer: () => <div data-testid="pie-chart">Pie Chart</div>,
}))

jest.mock('@/components/ai-stats/charts/DoughnutChartRenderer', () => ({
  DoughnutChartRenderer: () => <div data-testid="pie-chart">Doughnut Chart</div>,
}))

jest.mock('@/components/ai-stats/charts/RadarChartRenderer', () => ({
  RadarChartRenderer: () => <div data-testid="radar-chart">Radar Chart</div>,
}))

// Mock next/dynamic to return the component directly
jest.mock('next/dynamic', () => {
  return function mockDynamic(
    loader: () => Promise<{ default?: unknown } | unknown>,
    // eslint-disable-next-line @typescript-eslint/no-explicit-any
    options?: { loading?: () => any }
  ) {
    // Return loading component if available, otherwise empty
    if (options?.loading) {
      return options.loading
    }
    // Try to resolve the loader synchronously for testing
    const LazyComponent = () => {
      // For testing, we return the mocked components based on the loader
      return null
    }
    return LazyComponent
  }
})

// Import after mocks are set up
import { DynamicChart } from '@/components/ai-stats/DynamicChart'

describe('DynamicChart', () => {
  const baseChartData = {
    labels: ['1월', '2월', '3월'],
    datasets: [{ label: '데이터', data: [10, 20, 30] }],
  }

  describe('렌더링', () => {
    it('차트 제목을 표시한다', () => {
      const spec: ChartSpec = {
        chartType: 'bar',
        title: '월별 리뷰 수',
        data: baseChartData,
      }

      render(<DynamicChart spec={spec} />)

      expect(screen.getByText('월별 리뷰 수')).toBeInTheDocument()
    })

    it('로딩 중일 때 스켈레톤을 표시한다', () => {
      const spec: ChartSpec = {
        chartType: 'bar',
        title: '바 차트',
        data: baseChartData,
      }

      render(<DynamicChart spec={spec} />)

      // Dynamic imports show skeleton while loading
      expect(screen.getByTestId('chart-skeleton')).toBeInTheDocument()
    })
  })

  describe('접근성', () => {
    it('figure role을 가진다', () => {
      const spec: ChartSpec = {
        chartType: 'bar',
        title: '접근성 테스트',
        data: baseChartData,
      }

      render(<DynamicChart spec={spec} />)

      expect(screen.getByRole('figure')).toBeInTheDocument()
    })

    it('차트에 aria-label이 있다', () => {
      const spec: ChartSpec = {
        chartType: 'bar',
        title: '월별 리뷰 수',
        data: baseChartData,
      }

      render(<DynamicChart spec={spec} />)

      expect(screen.getByRole('figure')).toHaveAttribute(
        'aria-label',
        '월별 리뷰 수 차트'
      )
    })
  })
})
