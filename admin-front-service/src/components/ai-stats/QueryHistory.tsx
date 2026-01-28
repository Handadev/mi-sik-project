'use client'

import { History, CheckCircle2, XCircle, Trash2 } from 'lucide-react'
import { Button } from '@/components/ui/button'
import type { AiStatsHistoryItem } from '@/types/ai-stats'

export interface QueryHistoryProps {
  items: AiStatsHistoryItem[]
  onSelect: (query: string) => void
  onDelete: (queryId: string) => void
  isLoading?: boolean
}

function HistorySkeleton() {
  return (
    <div data-testid="history-skeleton" className="space-y-2">
      <div className="h-5 w-20 bg-muted animate-pulse rounded" />
      {[1, 2, 3].map((i) => (
        <div key={i} className="h-12 bg-muted animate-pulse rounded" />
      ))}
    </div>
  )
}

function StatusIcon({ status }: { status: AiStatsHistoryItem['status'] }) {
  if (status === 'completed') {
    return (
      <CheckCircle2
        className="h-4 w-4 text-green-500 shrink-0"
        aria-hidden="true"
        data-testid="status-completed"
      />
    )
  }
  if (status === 'failed') {
    return (
      <XCircle
        className="h-4 w-4 text-destructive shrink-0"
        aria-hidden="true"
        data-testid="status-failed"
      />
    )
  }
  return null
}

export function QueryHistory({ items, onSelect, onDelete, isLoading }: QueryHistoryProps) {
  if (isLoading) {
    return <HistorySkeleton />
  }

  return (
    <section className="space-y-3">
      <h3 className="flex items-center gap-2 text-sm font-medium text-muted-foreground">
        <History className="h-4 w-4" aria-hidden="true" />
        최근 질의
      </h3>
      {items.length === 0 ? (
        <p className="text-sm text-muted-foreground py-4 text-center">
          최근 질의가 없습니다
        </p>
      ) : (
        <ul role="list" className="space-y-1">
          {items.map((item) => (
            <li key={item.queryId} role="listitem">
              <div
                role="button"
                tabIndex={0}
                className="flex items-center justify-between gap-2 p-2 rounded-md hover:bg-muted cursor-pointer transition-colors"
                onClick={() => onSelect(item.query)}
                onKeyDown={(e) => {
                  if (e.key === 'Enter' || e.key === ' ') {
                    e.preventDefault()
                    onSelect(item.query)
                  }
                }}
              >
                <div className="flex items-center gap-2 min-w-0">
                  <StatusIcon status={item.status} />
                  <span className="text-sm truncate">{item.query}</span>
                </div>
                <Button
                  variant="ghost"
                  size="icon"
                  className="h-8 w-8 shrink-0"
                  onClick={(e) => {
                    e.stopPropagation()
                    onDelete(item.queryId)
                  }}
                  aria-label="삭제"
                >
                  <Trash2 className="h-4 w-4" aria-hidden="true" />
                </Button>
              </div>
            </li>
          ))}
        </ul>
      )}
    </section>
  )
}
