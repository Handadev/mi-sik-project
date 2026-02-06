/**
 * AI 통계 API 클라이언트
 */

import { apiClient } from './client'
import type {
  AiStatsQueryResponse,
  AiStatsHistoryResponse,
  AiStatsSuggestionsResponse,
} from '@/types/ai-stats'
import type { ApiResponse } from '@/types/api'

/**
 * AI 통계 질의 제출
 */
export async function submitAiStatsQuery(
  query: string,
  token: string
): Promise<AiStatsQueryResponse> {
  const response = await apiClient<ApiResponse<AiStatsQueryResponse>>(
    '/api/v1/ai-stats/query',
    {
      method: 'POST',
      body: { query },
    },
    token
  )
  return response.data!
}

/**
 * AI 통계 질의 히스토리 조회
 */
export async function getAiStatsHistory(
  token: string,
  page: number = 0,
  size: number = 10
): Promise<AiStatsHistoryResponse> {
  const response = await apiClient<ApiResponse<AiStatsHistoryResponse>>(
    `/api/v1/ai-stats/history?page=${page}&size=${size}`,
    { method: 'GET' },
    token
  )
  return response.data!
}

/**
 * AI 통계 추천 질의 목록 조회
 */
export async function getAiStatsSuggestions(
  token: string
): Promise<AiStatsSuggestionsResponse> {
  const response = await apiClient<ApiResponse<AiStatsSuggestionsResponse>>(
    '/api/v1/ai-stats/suggestions',
    { method: 'GET' },
    token
  )
  return response.data!
}
