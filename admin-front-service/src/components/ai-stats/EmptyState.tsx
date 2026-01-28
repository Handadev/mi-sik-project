'use client'

import { BarChart3 } from 'lucide-react'

export interface EmptyStateProps {
  message?: string
}

export function EmptyState({
  message = '질문을 입력하면 AI가 분석 결과를 차트로 보여드립니다',
}: EmptyStateProps) {
  return (
    <div className="flex flex-col items-center justify-center py-16 gap-4 text-center">
      <div className="rounded-full bg-muted p-4">
        <BarChart3 className="h-8 w-8 text-muted-foreground" aria-hidden="true" />
      </div>
      <p className="text-sm text-muted-foreground max-w-sm">{message}</p>
    </div>
  )
}
