'use client'

import { useState, useTransition } from 'react'
import { Heart } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { cn } from '@/lib/utils'

export interface LikeButtonProps {
  reviewId: number
  initialLiked: boolean
  initialCount: number
  onToggle?: (reviewId: number, isLiked: boolean) => void
  size?: 'sm' | 'md' | 'lg'
  showCount?: boolean
  className?: string
}

const sizeClasses = {
  sm: 'h-8 px-2 text-xs',
  md: 'h-9 px-3 text-sm',
  lg: 'h-10 px-4 text-base',
}

const iconSizes = {
  sm: 'h-3.5 w-3.5',
  md: 'h-4 w-4',
  lg: 'h-5 w-5',
}

export function LikeButton({
  reviewId,
  initialLiked,
  initialCount,
  onToggle,
  size = 'md',
  showCount = true,
  className,
}: LikeButtonProps) {
  const [isLiked, setIsLiked] = useState(initialLiked)
  const [count, setCount] = useState(initialCount)
  const [isPending, startTransition] = useTransition()

  const handleClick = () => {
    startTransition(() => {
      const newIsLiked = !isLiked

      // Optimistic update with functional setState
      setIsLiked(newIsLiked)
      setCount((prev) => (newIsLiked ? prev + 1 : prev - 1))

      // Notify parent
      onToggle?.(reviewId, newIsLiked)
    })
  }

  return (
    <Button
      variant="ghost"
      className={cn(
        'gap-1.5 focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-2',
        sizeClasses[size],
        isLiked && 'text-red-500 hover:text-red-600',
        className
      )}
      onClick={handleClick}
      disabled={isPending}
      aria-label={isLiked ? '좋아요 취소' : '좋아요'}
      aria-pressed={isLiked}
    >
      <Heart
        className={cn(iconSizes[size], isLiked && 'fill-current')}
        aria-hidden="true"
      />
      {showCount && <span>{count}</span>}
    </Button>
  )
}
