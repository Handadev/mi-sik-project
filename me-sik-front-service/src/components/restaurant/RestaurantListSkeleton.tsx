import { cn } from '@/lib/utils'
import { RestaurantCardSkeleton } from './RestaurantCardSkeleton'

interface RestaurantListSkeletonProps {
  count?: number
  className?: string
}

export function RestaurantListSkeleton({ count = 5, className }: RestaurantListSkeletonProps) {
  return (
    <div className={cn('space-y-4', className)} role="list" aria-busy="true">
      {Array.from({ length: count }).map((_, index) => (
        <RestaurantCardSkeleton key={`skeleton-${index}`} />
      ))}
    </div>
  )
}
