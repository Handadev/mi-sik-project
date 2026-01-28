'use client'

import { useState, useCallback, FormEvent } from 'react'
import { Search, Loader2 } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { Label } from '@/components/ui/label'

export interface QueryInputProps {
  onSubmit: (query: string) => void
  isLoading?: boolean
  defaultValue?: string
  placeholder?: string
}

export function QueryInput({
  onSubmit,
  isLoading = false,
  defaultValue = '',
  placeholder = '예: 이번달 리뷰가 많은 음식점 10개를 보여줘',
}: QueryInputProps) {
  const [query, setQuery] = useState(defaultValue)

  const handleSubmit = useCallback(
    (e: FormEvent<HTMLFormElement>) => {
      e.preventDefault()
      const trimmedQuery = query.trim()
      if (trimmedQuery && !isLoading) {
        onSubmit(trimmedQuery)
        setQuery('')
      }
    },
    [query, isLoading, onSubmit]
  )

  return (
    <form
      onSubmit={handleSubmit}
      className="flex gap-2 items-end"
      aria-busy={isLoading}
      role="form"
    >
      <div className="flex-1">
        <Label htmlFor="ai-stats-query" className="sr-only">
          통계 질의
        </Label>
        <Input
          id="ai-stats-query"
          type="text"
          value={query}
          onChange={(e) => setQuery(e.target.value)}
          placeholder={placeholder}
          disabled={isLoading}
          className="w-full"
        />
      </div>
      <Button
        type="submit"
        disabled={isLoading || !query.trim()}
        aria-label="분석하기"
      >
        {isLoading ? (
          <>
            <Loader2 className="mr-2 h-4 w-4 animate-spin" aria-hidden="true" />
            분석 중...
          </>
        ) : (
          <>
            <Search className="mr-2 h-4 w-4" aria-hidden="true" />
            분석
          </>
        )}
      </Button>
    </form>
  )
}
