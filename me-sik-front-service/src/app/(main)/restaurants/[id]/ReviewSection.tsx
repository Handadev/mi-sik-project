'use client'

import Link from 'next/link'
import { PenLine, Star } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { Skeleton } from '@/components/ui/skeleton'
import { ReviewList } from '@/components/review/ReviewList'
import { useRestaurantReviews, useAverageRating, useReviewCount } from '@/lib/hooks/useReviews'

interface ReviewSectionProps {
  restaurantId: string
}

export function ReviewSection({ restaurantId }: ReviewSectionProps) {
  const {
    data: reviewData,
    isLoading: isReviewsLoading,
  } = useRestaurantReviews(restaurantId, { size: 10 })

  const { data: averageRating, isLoading: isRatingLoading } = useAverageRating(restaurantId)
  const { data: reviewCount, isLoading: isCountLoading } = useReviewCount(restaurantId)

  const reviews = reviewData?.reviews ?? []
  const rating = averageRating ?? 0
  const count = reviewCount ?? 0

  const isLoading = isReviewsLoading || isRatingLoading || isCountLoading

  if (isLoading) {
    return <ReviewSectionSkeleton />
  }

  return (
    <div className="space-y-4">
      {/* 평균 평점 */}
      <div className="flex items-center gap-2">
        <Star className="h-5 w-5 fill-yellow-400 text-yellow-400" aria-hidden="true" />
        <span className="text-lg font-semibold" data-testid="average-rating">
          {rating.toFixed(1)}
        </span>
        <span className="text-muted-foreground" data-testid="review-count">
          ({count}개 리뷰)
        </span>
      </div>

      {/* 리뷰 작성 버튼 */}
      <Link href={`/restaurants/${restaurantId}/review`}>
        <Button className="w-full sm:w-auto gap-2">
          <PenLine className="h-4 w-4" aria-hidden="true" />
          리뷰 작성하기
        </Button>
      </Link>

      {/* 리뷰 목록 */}
      {reviews.length > 0 ? (
        <ReviewList reviews={reviews} />
      ) : (
        <div className="text-center py-8 text-muted-foreground">
          아직 리뷰가 없습니다. 첫 번째 리뷰를 작성해보세요!
        </div>
      )}
    </div>
  )
}

function ReviewSectionSkeleton() {
  return (
    <div className="space-y-4">
      {/* 평균 평점 스켈레톤 */}
      <div className="flex items-center gap-2">
        <Skeleton className="h-5 w-5" />
        <Skeleton className="h-6 w-10" />
        <Skeleton className="h-4 w-20" />
      </div>

      {/* 리뷰 작성 버튼 스켈레톤 */}
      <Skeleton className="h-10 w-32" />

      {/* 리뷰 목록 스켈레톤 */}
      <div className="space-y-4">
        {Array.from({ length: 3 }).map((_, i) => (
          <div key={i} className="space-y-3 rounded-xl border p-4">
            <div className="flex items-center gap-3">
              <Skeleton className="h-8 w-8 rounded-full" />
              <div className="space-y-1">
                <Skeleton className="h-4 w-20" />
                <Skeleton className="h-3 w-16" />
              </div>
            </div>
            <Skeleton className="h-16 w-full" />
            <div className="flex items-center justify-between">
              <Skeleton className="h-3 w-24" />
              <Skeleton className="h-8 w-16" />
            </div>
          </div>
        ))}
      </div>
    </div>
  )
}

export { ReviewSectionSkeleton }
