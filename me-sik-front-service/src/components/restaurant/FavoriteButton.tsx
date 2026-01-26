'use client'

import { useState } from 'react'
import { Heart } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { cn } from '@/lib/utils'

export interface FavoriteButtonProps {
  restaurantId: string
  initialFavorited?: boolean
  onToggle?: (id: string, isFavorited: boolean) => void
  className?: string
}

export function FavoriteButton({
  restaurantId,
  initialFavorited = false,
  onToggle,
  className,
}: FavoriteButtonProps) {
  const [isFavorited, setIsFavorited] = useState(initialFavorited)
  const [isLoading, setIsLoading] = useState(false)

  const handleClick = async (e: React.MouseEvent) => {
    e.preventDefault()
    e.stopPropagation()

    if (isLoading) return

    setIsLoading(true)
    const newState = !isFavorited
    setIsFavorited(newState)

    try {
      onToggle?.(restaurantId, newState)
    } finally {
      setIsLoading(false)
    }
  }

  return (
    <Button
      variant="ghost"
      size="icon"
      className={cn('h-10 w-10', className)}
      onClick={handleClick}
      disabled={isLoading}
      aria-label={isFavorited ? '즐겨찾기 해제' : '즐겨찾기 추가'}
      aria-pressed={isFavorited}
    >
      <Heart
        className={cn(
          'h-5 w-5 transition-colors',
          isFavorited ? 'fill-red-500 text-red-500' : 'text-muted-foreground'
        )}
        aria-hidden="true"
      />
    </Button>
  )
}
