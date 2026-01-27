'use client'

import { ReviewCard } from './ReviewCard'
import { Button } from '@/components/ui/button'
import { Skeleton } from '@/components/ui/skeleton'
import { cn } from '@/lib/utils'
import { REVIEW_SORT_OPTIONS } from '@/types/review'
import type { Review } from '@/types/review'

export interface ReviewListProps {
  reviews: Review[]
  onLoadMore?: () => void
  hasMore?: boolean
  isLoading?: boolean
  sortBy?: 'recent' | 'rating' | 'likes'
  onSortChange?: (sort: 'recent' | 'rating' | 'likes') => void
  emptyMessage?: string
  className?: string
}

function ReviewSkeleton() {
  return (
    <div data-testid="review-skeleton" className="space-y-3 rounded-xl border p-4">
      <div className="flex items-center gap-3">
        <Skeleton className="h-8 w-8 rounded-full" />
        <div className="space-y-1">
          <Skeleton className="h-4 w-20" />
          <Skeleton className="h-3 w-16" />
        </div>
      </div>
      <Skeleton className="h-16 w-full" />
      <div className="flex gap-2">
        <Skeleton className="h-20 w-20 rounded-lg" />
        <Skeleton className="h-20 w-20 rounded-lg" />
      </div>
      <div className="flex items-center justify-between">
        <Skeleton className="h-3 w-24" />
        <Skeleton className="h-8 w-16" />
      </div>
    </div>
  )
}

export function ReviewList({
  reviews,
  onLoadMore,
  hasMore = false,
  isLoading = false,
  sortBy = 'recent',
  onSortChange,
  emptyMessage = '아직 리뷰가 없습니다',
  className,
}: ReviewListProps) {
  const showEmpty = reviews.length === 0 && !isLoading

  const handleSortChange = (e: React.ChangeEvent<HTMLSelectElement>) => {
    onSortChange?.(e.target.value as 'recent' | 'rating' | 'likes')
  }

  const currentSortLabel = REVIEW_SORT_OPTIONS.find((opt) => opt.value === sortBy)?.label || '최신순'

  return (
    <section
      role="region"
      aria-label="리뷰 목록"
      className={cn('space-y-4', className)}
    >
      {/* 정렬 옵션 - 리뷰가 있을 때만 표시 */}
      {reviews.length > 0 && (
        <div className="flex items-center justify-end">
          <select
            value={sortBy}
            onChange={handleSortChange}
            className="rounded-md border border-input bg-background px-3 py-1.5 text-sm"
            aria-label="정렬 기준"
            role="combobox"
          >
            {REVIEW_SORT_OPTIONS.map((option) => (
              <option key={option.value} value={option.value} role="option">
                {option.label}
              </option>
            ))}
          </select>
        </div>
      )}

      {/* Empty State */}
      {showEmpty && (
        <div className="py-12 text-center text-muted-foreground">
          {emptyMessage}
        </div>
      )}

      {/* 리뷰 목록 */}
      {reviews.length > 0 && (
        <div className="space-y-4">
          {reviews.map((review) => (
            <ReviewCard key={review.id} review={review} />
          ))}
        </div>
      )}

      {/* Loading Skeleton */}
      {isLoading && (
        <div className="space-y-4">
          <ReviewSkeleton />
          <ReviewSkeleton />
          <ReviewSkeleton />
        </div>
      )}

      {/* 더보기 버튼 */}
      {hasMore && !isLoading && (
        <div className="flex justify-center pt-4">
          <Button variant="outline" onClick={onLoadMore}>
            더 보기
          </Button>
        </div>
      )}
    </section>
  )
}
