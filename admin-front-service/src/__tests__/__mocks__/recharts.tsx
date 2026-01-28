import * as React from 'react'

export const ResponsiveContainer = ({ children }: { children: React.ReactNode }) => (
  <div data-testid="responsive-container">{children}</div>
)

export const BarChart = ({ children }: { children?: React.ReactNode }) => (
  <div data-testid="bar-chart">{children}</div>
)

export const LineChart = ({ children }: { children?: React.ReactNode }) => (
  <div data-testid="line-chart">{children}</div>
)

export const PieChart = ({ children }: { children?: React.ReactNode }) => (
  <div data-testid="pie-chart">{children}</div>
)

export const RadarChart = ({ children }: { children?: React.ReactNode }) => (
  <div data-testid="radar-chart">{children}</div>
)

export const Bar = () => <div data-testid="bar" />
export const Line = () => <div data-testid="line" />
export const Pie = () => <div data-testid="pie" />
export const Radar = () => <div data-testid="radar" />
export const XAxis = () => <div data-testid="x-axis" />
export const YAxis = () => <div data-testid="y-axis" />
export const CartesianGrid = () => <div data-testid="cartesian-grid" />
export const Tooltip = () => <div data-testid="tooltip" />
export const Legend = () => <div data-testid="legend" />
export const Cell = () => <div data-testid="cell" />
export const PolarGrid = () => <div data-testid="polar-grid" />
export const PolarAngleAxis = () => <div data-testid="polar-angle-axis" />
export const PolarRadiusAxis = () => <div data-testid="polar-radius-axis" />
