'use client'

import { MessageSquareText, Clock } from 'lucide-react'

export interface AnswerDisplayProps {
  answer: string
  processingTimeMs?: number
}

export function AnswerDisplay({ answer, processingTimeMs }: AnswerDisplayProps) {
  return (
    <div className="rounded-lg border bg-muted/30 p-4">
      <div className="flex items-start gap-3">
        <MessageSquareText
          className="h-5 w-5 text-primary shrink-0 mt-0.5"
          aria-hidden="true"
          data-testid="answer-icon"
        />
        <div className="flex-1 space-y-2">
          <p className="text-sm text-foreground whitespace-pre-wrap">{answer}</p>
          {processingTimeMs != null && (
            <div className="flex items-center gap-1 text-xs text-muted-foreground">
              <Clock className="h-3 w-3" aria-hidden="true" />
              <span>{(processingTimeMs / 1000).toFixed(1)}초</span>
            </div>
          )}
        </div>
      </div>
    </div>
  )
}
