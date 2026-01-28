'use client'

import { Lightbulb } from 'lucide-react'
import { Button } from '@/components/ui/button'
import type { AiStatsSuggestion } from '@/types/ai-stats'

export interface SuggestionPanelProps {
  suggestions: AiStatsSuggestion[]
  onSelect: (text: string) => void
  isLoading?: boolean
}

function SuggestionSkeleton() {
  return (
    <div data-testid="suggestion-skeleton" className="space-y-3">
      <div className="h-5 w-24 bg-muted animate-pulse rounded" />
      <div className="flex flex-wrap gap-2">
        {[1, 2, 3].map((i) => (
          <div key={i} className="h-8 w-48 bg-muted animate-pulse rounded-full" />
        ))}
      </div>
    </div>
  )
}

export function SuggestionPanel({ suggestions, onSelect, isLoading }: SuggestionPanelProps) {
  if (isLoading) {
    return <SuggestionSkeleton />
  }

  if (suggestions.length === 0) {
    return null
  }

  return (
    <section className="space-y-3">
      <h3 className="flex items-center gap-2 text-sm font-medium text-muted-foreground">
        <Lightbulb className="h-4 w-4" aria-hidden="true" />
        추천 질문
      </h3>
      <div className="flex flex-wrap gap-2">
        {suggestions.map((suggestion) => (
          <Button
            key={suggestion.id}
            variant="outline"
            size="sm"
            className="rounded-full text-sm"
            onClick={() => onSelect(suggestion.text)}
          >
            <span className="inline-block rounded bg-primary/10 px-1.5 py-0.5 text-xs text-primary mr-2">
              {suggestion.category}
            </span>
            {suggestion.text}
          </Button>
        ))}
      </div>
    </section>
  )
}
