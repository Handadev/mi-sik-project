'use client'

import { PieChartRenderer, type PieChartRendererProps } from './PieChartRenderer'

export type DoughnutChartRendererProps = Omit<PieChartRendererProps, 'innerRadius'>

export function DoughnutChartRenderer({ data }: DoughnutChartRendererProps) {
  return <PieChartRenderer data={data} innerRadius={80} />
}
