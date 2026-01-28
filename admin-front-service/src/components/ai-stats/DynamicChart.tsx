'use client'

import dynamic from 'next/dynamic'
import type { ChartSpec, ChartType } from '@/types/ai-stats'

const BarChartRenderer = dynamic(
  () => import('./charts/BarChartRenderer').then((mod) => mod.BarChartRenderer),
  { ssr: false, loading: () => <ChartSkeleton /> }
)

const LineChartRenderer = dynamic(
  () => import('./charts/LineChartRenderer').then((mod) => mod.LineChartRenderer),
  { ssr: false, loading: () => <ChartSkeleton /> }
)

const PieChartRenderer = dynamic(
  () => import('./charts/PieChartRenderer').then((mod) => mod.PieChartRenderer),
  { ssr: false, loading: () => <ChartSkeleton /> }
)

const DoughnutChartRenderer = dynamic(
  () =>
    import('./charts/DoughnutChartRenderer').then((mod) => mod.DoughnutChartRenderer),
  { ssr: false, loading: () => <ChartSkeleton /> }
)

const RadarChartRenderer = dynamic(
  () => import('./charts/RadarChartRenderer').then((mod) => mod.RadarChartRenderer),
  { ssr: false, loading: () => <ChartSkeleton /> }
)

function ChartSkeleton() {
  return (
    <div
      data-testid="chart-skeleton"
      className="h-[400px] w-full bg-muted animate-pulse rounded-lg"
    />
  )
}

export interface DynamicChartProps {
  spec: ChartSpec
}

const chartRenderers: Record<ChartType, React.ComponentType<{ data: ChartSpec['data'] }>> =
  {
    bar: BarChartRenderer,
    line: LineChartRenderer,
    pie: PieChartRenderer,
    doughnut: DoughnutChartRenderer,
    radar: RadarChartRenderer,
  }

export function DynamicChart({ spec }: DynamicChartProps) {
  const ChartRenderer = chartRenderers[spec.chartType]

  return (
    <figure role="figure" aria-label={`${spec.title} 차트`} className="space-y-4">
      <figcaption className="text-lg font-semibold">{spec.title}</figcaption>
      <div className="w-full">
        <ChartRenderer data={spec.data} />
      </div>
    </figure>
  )
}
