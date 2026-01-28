import { useMutation, useQuery } from '@tanstack/react-query'
import {
  submitAiStatsQuery,
  getAiStatsHistory,
  getAiStatsSuggestions,
} from '@/lib/api/ai-stats'
import type {
  AiStatsQueryResponse,
  AiStatsHistoryResponse,
  AiStatsSuggestionsResponse,
} from '@/types/ai-stats'

export const aiStatsKeys = {
  all: ['ai-stats'] as const,
  history: (token: string) => [...aiStatsKeys.all, 'history', token] as const,
  suggestions: (token: string) => [...aiStatsKeys.all, 'suggestions', token] as const,
}

interface UseAiStatsQueryVariables {
  query: string
  token: string
}

export function useAiStatsQuery() {
  return useMutation<AiStatsQueryResponse, Error, UseAiStatsQueryVariables>({
    mutationFn: ({ query, token }) => submitAiStatsQuery(query, token),
  })
}

export function useAiStatsHistory(token: string, page: number = 0, size: number = 10) {
  return useQuery<AiStatsHistoryResponse>({
    queryKey: aiStatsKeys.history(token),
    queryFn: () => getAiStatsHistory(token, page, size),
    enabled: !!token,
    staleTime: 60 * 1000, // 1분
  })
}

export function useAiStatsSuggestions(token: string) {
  return useQuery<AiStatsSuggestionsResponse>({
    queryKey: aiStatsKeys.suggestions(token),
    queryFn: () => getAiStatsSuggestions(token),
    enabled: !!token,
    staleTime: 5 * 60 * 1000, // 5분
  })
}
