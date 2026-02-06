'use client'

import { useCallback } from 'react'
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card'
import { QueryInput } from './QueryInput'
import { DynamicChart } from './DynamicChart'
import { SuggestionPanel } from './SuggestionPanel'
import { QueryHistory } from './QueryHistory'
import { LoadingSpinner } from './LoadingSpinner'
import { ErrorMessage } from './ErrorMessage'
import { EmptyState } from './EmptyState'
import { AnswerDisplay } from './AnswerDisplay'
import {
  useAiStatsQuery,
  useAiStatsHistory,
  useAiStatsSuggestions,
} from '@/lib/hooks/useAiStats'
import { useAuthStore } from '@/lib/stores/authStore'

export function AiStatsContent() {
  const accessToken = useAuthStore((state) => state.accessToken)
  const token = accessToken || ''

  const queryMutation = useAiStatsQuery()
  const { data: historyData, isLoading: isHistoryLoading } = useAiStatsHistory(token)
  const { data: suggestionsData, isLoading: isSuggestionsLoading } =
    useAiStatsSuggestions(token)

  const handleSubmit = useCallback(
    (query: string) => {
      if (!token) return
      queryMutation.mutate({ query, token })
    },
    [token, queryMutation]
  )

  const handleSuggestionSelect = useCallback(
    (text: string) => {
      handleSubmit(text)
    },
    [handleSubmit]
  )

  const handleHistorySelect = useCallback(
    (query: string) => {
      handleSubmit(query)
    },
    [handleSubmit]
  )

  const handleHistoryDelete = useCallback((queryId: string) => {
    // TODO: 히스토리 삭제 API 호출
    console.log('Delete history:', queryId)
  }, [])

  const handleRetry = useCallback(() => {
    if (queryMutation.variables) {
      queryMutation.mutate(queryMutation.variables)
    }
  }, [queryMutation])

  const renderResult = () => {
    if (queryMutation.isPending) {
      return <LoadingSpinner message="AI가 데이터를 분석 중입니다..." />
    }

    if (queryMutation.isError) {
      return (
        <ErrorMessage
          code="REQUEST_FAILED"
          message="요청 처리 중 오류가 발생했습니다"
          suggestion="잠시 후 다시 시도해주세요"
          onRetry={handleRetry}
        />
      )
    }

    if (queryMutation.data) {
      const { answer, chartSpec, processingTimeMs } = queryMutation.data

      if (answer && chartSpec) {
        return (
          <div className="space-y-4">
            <AnswerDisplay answer={answer} processingTimeMs={processingTimeMs} />
            <DynamicChart spec={chartSpec} />
          </div>
        )
      }

      if (chartSpec) {
        return <DynamicChart spec={chartSpec} />
      }

      if (answer) {
        return <AnswerDisplay answer={answer} processingTimeMs={processingTimeMs} />
      }
    }

    return <EmptyState />
  }

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold tracking-tight">AI 통계</h1>
        <p className="text-muted-foreground">
          자연어로 질문하면 AI가 데이터를 분석하여 차트로 보여드립니다
        </p>
      </div>

      <Card>
        <CardHeader>
          <CardTitle>질의 입력</CardTitle>
        </CardHeader>
        <CardContent className="space-y-4">
          <QueryInput
            onSubmit={handleSubmit}
            isLoading={queryMutation.isPending}
          />
          <SuggestionPanel
            suggestions={suggestionsData?.suggestions || []}
            onSelect={handleSuggestionSelect}
            isLoading={isSuggestionsLoading}
          />
        </CardContent>
      </Card>

      <div className="grid gap-6 lg:grid-cols-4">
        <Card className="lg:col-span-3">
          <CardHeader>
            <CardTitle>분석 결과</CardTitle>
          </CardHeader>
          <CardContent>{renderResult()}</CardContent>
        </Card>

        <Card>
          <CardContent className="pt-6">
            <QueryHistory
              items={historyData?.items || []}
              onSelect={handleHistorySelect}
              onDelete={handleHistoryDelete}
              isLoading={isHistoryLoading}
            />
          </CardContent>
        </Card>
      </div>
    </div>
  )
}
