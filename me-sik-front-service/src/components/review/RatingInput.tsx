'use client'

import { useState, useCallback, KeyboardEvent } from 'react'
import { Star } from 'lucide-react'
import { cn } from '@/lib/utils'
import { RATING_LABELS } from '@/types/review'

interface RatingInputProps {
  value?: number
  onChange: (rating: number) => void
  disabled?: boolean
  showLabel?: boolean
}

export function RatingInput({
  value = 0,
  onChange,
  disabled = false,
  showLabel = true,
}: RatingInputProps) {
  const [hoverValue, setHoverValue] = useState<number | null>(null)

  const displayValue = hoverValue !== null ? hoverValue : value
  const displayLabel = displayValue > 0 ? RATING_LABELS[displayValue] : null

  const handleStarClick = useCallback(
    (rating: number) => {
      if (!disabled) {
        onChange(rating)
      }
    },
    [disabled, onChange]
  )

  const handleMouseEnter = useCallback(
    (rating: number) => {
      if (!disabled) {
        setHoverValue(rating)
      }
    },
    [disabled]
  )

  const handleMouseLeave = useCallback(() => {
    setHoverValue(null)
  }, [])

  const handleKeyDown = useCallback(
    (event: KeyboardEvent<HTMLDivElement>) => {
      if (disabled) return

      const currentValue = value || 0

      switch (event.key) {
        case 'ArrowRight':
        case 'ArrowUp':
          if (currentValue < 5) {
            event.preventDefault()
            onChange(currentValue + 1)
          }
          break
        case 'ArrowLeft':
        case 'ArrowDown':
          if (currentValue > 1) {
            event.preventDefault()
            onChange(currentValue - 1)
          }
          break
        case 'Enter':
        case ' ':
          if (hoverValue !== null) {
            event.preventDefault()
            onChange(hoverValue)
          }
          break
      }
    },
    [disabled, value, hoverValue, onChange]
  )

  return (
    <div className="flex flex-col gap-2">
      <div
        role="radiogroup"
        aria-label="별점 선택"
        aria-disabled={disabled}
        tabIndex={disabled ? -1 : 0}
        className={cn(
          'inline-flex gap-1 focus:outline-none focus-visible:ring-2 focus-visible:ring-primary focus-visible:ring-offset-2 rounded',
          disabled && 'opacity-50 cursor-not-allowed'
        )}
        onKeyDown={handleKeyDown}
        onMouseLeave={handleMouseLeave}
      >
        {[1, 2, 3, 4, 5].map((rating) => {
          const isSelected = rating <= (value || 0)
          const isHighlighted = rating <= displayValue

          return (
            <button
              key={rating}
              type="button"
              role="radio"
              aria-checked={isSelected}
              aria-label={`${rating}점`}
              tabIndex={-1}
              disabled={disabled}
              onClick={() => handleStarClick(rating)}
              onMouseEnter={() => handleMouseEnter(rating)}
              className={cn(
                'p-1 transition-colors focus:outline-none',
                !disabled && 'cursor-pointer hover:scale-110',
                disabled && 'cursor-not-allowed'
              )}
            >
              <Star
                className={cn(
                  'h-6 w-6 transition-colors',
                  isHighlighted
                    ? 'fill-yellow-400 text-yellow-400'
                    : 'fill-transparent text-gray-300'
                )}
                aria-hidden="true"
              />
            </button>
          )
        })}
      </div>

      {showLabel && displayLabel && (
        <span className="text-sm text-muted-foreground">{displayLabel}</span>
      )}
    </div>
  )
}
