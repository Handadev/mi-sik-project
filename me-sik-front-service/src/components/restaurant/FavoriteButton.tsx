'use client'

import { useState, useTransition } from 'react'
import { Heart } from 'lucide-react'
import { toast } from 'sonner'
import { Button } from '@/components/ui/button'
import { cn } from '@/lib/utils'

export interface FavoriteButtonProps {
  restaurantId: string
  initialFavorited?: boolean
  onToggle?: (id: string, isFavorited: boolean) => Promise<void> | void
  className?: string
}

export function FavoriteButton({
  restaurantId,
  initialFavorited = false,
  onToggle,
  className,
}: FavoriteButtonProps) {
  const [isFavorited, setIsFavorited] = useState(initialFavorited)
  const [isPending, startTransition] = useTransition()

  const handleClick = async (e: React.MouseEvent) => {
    e.preventDefault()
    e.stopPropagation()

    if (isPending) return

    // TODO: 로그인 체크 로직 (실제 연동 시 추가)
    // if (!session) {
    //   router.push('/login')
    //   return
    // }

    // Optimistic update
    const previousState = isFavorited
    const newState = !isFavorited

    startTransition(() => {
      setIsFavorited((prev) => !prev)
    })

    try {
      await onToggle?.(restaurantId, newState)

      // 성공 토스트 메시지
      if (newState) {
        toast.success('즐겨찾기에 추가했습니다')
      } else {
        toast.success('즐겨찾기에서 제거했습니다')
      }
    } catch {
      // 에러 발생 시 롤백
      startTransition(() => {
        setIsFavorited(previousState)
      })
      toast.error('오류가 발생했습니다')
    }
  }

  return (
    <Button
      variant="ghost"
      size="icon"
      className={cn('h-10 w-10 focus-visible:ring-2', className)}
      onClick={handleClick}
      disabled={isPending}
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
