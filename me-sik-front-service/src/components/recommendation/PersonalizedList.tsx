'use client'

import { ChevronRight } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { cn } from '@/lib/utils'
import { RecommendationCard, RecommendationCardSkeleton } from './RecommendationCard'
import type { RecommendedRestaurant } from '@/types/recommendation'

export interface PersonalizedListProps {
  recommendations: RecommendedRestaurant[]
  isLoading?: boolean
  error?: string
  showDistance?: boolean
  showMoreButton?: boolean
  onMoreClick?: () => void
  layout?: 'scroll' | 'grid'
  emptyMessage?: string
  className?: string
}

export function PersonalizedList({
  recommendations,
  isLoading = false,
  error,
  showDistance = false,
  showMoreButton = false,
  onMoreClick,
  layout = 'scroll',
  emptyMessage = '추천할 맛집이 없습니다',
  className,
}: PersonalizedListProps) {
  if (isLoading) {
    return (
      <div
        role="status"
        aria-label="추천 목록 로딩 중"
        className="flex gap-4 overflow-hidden"
      >
        {Array.from({ length: 3 }).map((_, index) => (
          <RecommendationCardSkeleton key={index} />
        ))}
      </div>
    )
  }

  if (error) {
    return (
      <div className="rounded-lg border border-destructive/50 bg-destructive/10 p-4 text-center text-sm text-destructive">
        {error}
      </div>
    )
  }

  if (recommendations.length === 0) {
    return (
      <div className="rounded-lg border bg-muted/50 p-8 text-center text-sm text-muted-foreground">
        {emptyMessage}
      </div>
    )
  }

  const isScrollLayout = layout === 'scroll'

  return (
    <div className={className}>
      <ul
        role="list"
        aria-label="추천 맛집 목록"
        data-testid="recommendation-list"
        className={cn(
          'flex gap-4',
          isScrollLayout && 'snap-x snap-mandatory overflow-x-auto pb-4 scrollbar-hide',
          layout === 'grid' && 'grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3'
        )}
      >
        {recommendations.map((restaurant) => (
          <li
            key={restaurant.id}
            className={cn(isScrollLayout && 'snap-start')}
          >
            <RecommendationCard
              restaurant={restaurant}
              showDistance={showDistance}
            />
          </li>
        ))}
      </ul>
      {showMoreButton && onMoreClick && (
        <div className="mt-4 flex justify-end">
          <Button
            variant="ghost"
            size="sm"
            onClick={onMoreClick}
            className="text-muted-foreground hover:text-foreground"
          >
            더 많은 추천 보기
            <ChevronRight className="ml-1 h-4 w-4" aria-hidden="true" />
          </Button>
        </div>
      )}
    </div>
  )
}
