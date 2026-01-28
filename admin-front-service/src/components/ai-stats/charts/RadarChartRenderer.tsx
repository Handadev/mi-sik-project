'use client'

import {
  ResponsiveContainer,
  RadarChart,
  PolarGrid,
  PolarAngleAxis,
  PolarRadiusAxis,
  Radar,
  Tooltip,
  Legend,
} from 'recharts'
import type { ChartData } from '@/types/ai-stats'

export interface RadarChartRendererProps {
  data: ChartData
}

const COLORS = [
  'hsl(var(--chart-1))',
  'hsl(var(--chart-2))',
  'hsl(var(--chart-3))',
  'hsl(var(--chart-4))',
  'hsl(var(--chart-5))',
]

export function RadarChartRenderer({ data }: RadarChartRendererProps) {
  const chartData = data.labels.map((label, index) => {
    const point: Record<string, string | number> = { subject: label }
    data.datasets.forEach((dataset) => {
      point[dataset.label] = dataset.data[index]
    })
    return point
  })

  return (
    <ResponsiveContainer width="100%" height={400}>
      <RadarChart cx="50%" cy="50%" outerRadius="80%" data={chartData}>
        <PolarGrid className="stroke-muted" />
        <PolarAngleAxis dataKey="subject" className="text-xs" />
        <PolarRadiusAxis className="text-xs" />
        <Tooltip
          contentStyle={{
            backgroundColor: 'hsl(var(--popover))',
            border: '1px solid hsl(var(--border))',
            borderRadius: '6px',
          }}
        />
        <Legend />
        {data.datasets.map((dataset, index) => (
          <Radar
            key={dataset.label}
            name={dataset.label}
            dataKey={dataset.label}
            stroke={
              typeof dataset.borderColor === 'string'
                ? dataset.borderColor
                : COLORS[index % COLORS.length]
            }
            fill={
              typeof dataset.backgroundColor === 'string'
                ? dataset.backgroundColor
                : COLORS[index % COLORS.length]
            }
            fillOpacity={0.3}
          />
        ))}
      </RadarChart>
    </ResponsiveContainer>
  )
}
