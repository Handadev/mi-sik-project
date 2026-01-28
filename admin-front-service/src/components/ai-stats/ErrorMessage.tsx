'use client'

import { AlertCircle, RefreshCw } from 'lucide-react'
import { Button } from '@/components/ui/button'

export interface ErrorMessageProps {
  code: string
  message: string
  suggestion?: string
  onRetry?: () => void
}

export function ErrorMessage({ code, message, suggestion, onRetry }: ErrorMessageProps) {
  return (
    <div
      role="alert"
      className="rounded-lg border border-destructive/50 bg-destructive/10 p-4"
    >
      <div className="flex items-start gap-3">
        <AlertCircle
          className="h-5 w-5 text-destructive shrink-0 mt-0.5"
          aria-hidden="true"
          data-testid="error-icon"
        />
        <div className="flex-1 space-y-2">
          <div>
            <span className="inline-block rounded bg-destructive/20 px-2 py-0.5 text-xs font-mono text-destructive">
              {code}
            </span>
          </div>
          <p className="text-sm text-foreground">{message}</p>
          {suggestion && (
            <p role="note" className="text-sm text-muted-foreground">
              💡 {suggestion}
            </p>
          )}
          {onRetry && (
            <Button
              variant="outline"
              size="sm"
              onClick={onRetry}
              className="mt-2"
            >
              <RefreshCw className="mr-2 h-4 w-4" aria-hidden="true" />
              다시 시도
            </Button>
          )}
        </div>
      </div>
    </div>
  )
}
