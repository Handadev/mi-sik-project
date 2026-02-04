'use client'

import { useRef, useCallback } from 'react'
import { cn } from '@/lib/utils'

const CATEGORIES = ['전체', '한식', '일식', '중식', '양식', '고기', '카페', '분식']

export interface FloatingCategoryFilterProps {
  selectedCategory?: string
  onCategoryChange?: (category: string) => void
  className?: string
}

export function FloatingCategoryFilter({
  selectedCategory = '전체',
  onCategoryChange,
  className,
}: FloatingCategoryFilterProps) {
  const tabRefs = useRef<(HTMLButtonElement | null)[]>([])

  const handleKeyDown = useCallback(
    (event: React.KeyboardEvent, index: number) => {
      let nextIndex: number | null = null

      if (event.key === 'ArrowRight') {
        event.preventDefault()
        nextIndex = (index + 1) % CATEGORIES.length
      } else if (event.key === 'ArrowLeft') {
        event.preventDefault()
        nextIndex = (index - 1 + CATEGORIES.length) % CATEGORIES.length
      } else if (event.key === 'Enter' || event.key === ' ') {
        event.preventDefault()
        onCategoryChange?.(CATEGORIES[index])
        return
      }

      if (nextIndex !== null) {
        tabRefs.current[nextIndex]?.focus()
      }
    },
    [onCategoryChange]
  )

  return (
    <div
      role="tablist"
      aria-label="카테고리 필터"
      className={cn(
        'flex gap-2 overflow-x-auto rounded-lg bg-white/95 p-2 shadow-md backdrop-blur-sm',
        className
      )}
    >
      {CATEGORIES.map((category, index) => {
        const isSelected = category === selectedCategory

        return (
          <button
            key={category}
            ref={(el) => {
              tabRefs.current[index] = el
            }}
            role="tab"
            aria-selected={isSelected}
            data-selected={isSelected}
            tabIndex={isSelected ? 0 : -1}
            onClick={() => onCategoryChange?.(category)}
            onKeyDown={(e) => handleKeyDown(e, index)}
            className={cn(
              'whitespace-nowrap rounded-md px-3 py-1.5 text-sm font-medium transition-colors',
              'focus:outline-none focus:ring-2 focus:ring-primary focus:ring-offset-1',
              isSelected
                ? 'bg-primary text-primary-foreground'
                : 'bg-secondary text-secondary-foreground hover:bg-secondary/80'
            )}
          >
            {category}
          </button>
        )
      })}
    </div>
  )
}
