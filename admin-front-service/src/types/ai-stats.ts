/**
 * AI 통계 관련 타입 정의
 */

export type ChartType = 'bar' | 'line' | 'pie' | 'doughnut' | 'radar'

export interface ChartDataset {
  label: string
  data: number[]
  backgroundColor?: string | string[]
  borderColor?: string | string[]
}

export interface ChartData {
  labels: string[]
  datasets: ChartDataset[]
}

export interface ChartSpec {
  chartType: ChartType
  title: string
  data: ChartData
  options?: Record<string, unknown>
}

export interface AiStatsError {
  code: string
  message: string
  suggestion?: string
}

export type AiStatsQueryStatus = 'completed' | 'failed' | 'processing'

export interface AiStatsQueryResponse {
  queryId: string
  query?: string
  answer?: string
  status: AiStatsQueryStatus
  chartSpec?: ChartSpec
  rawData?: unknown
  toolUsed?: string
  processingTimeMs?: number
  error?: AiStatsError
  createdAt: string
}

export interface AiStatsHistoryItem {
  queryId: string
  query: string
  status: AiStatsQueryStatus
  createdAt: string
}

export interface AiStatsHistoryResponse {
  items: AiStatsHistoryItem[]
  totalCount: number
  page: number
  size: number
}

export interface AiStatsSuggestion {
  id: string
  text: string
  category: string
}

export interface AiStatsSuggestionsResponse {
  suggestions: AiStatsSuggestion[]
}
