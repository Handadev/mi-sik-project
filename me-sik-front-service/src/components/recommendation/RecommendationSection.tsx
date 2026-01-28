'use client'

import { useId } from 'react'
import { cn } from '@/lib/utils'
import { Skeleton } from '@/components/ui/skeleton'

export interface RecommendationSectionProps {
  title: string
  description?: string
  userName?: string
  className?: string
  children: React.ReactNode
}

export function RecommendationSection({
  title,
  description,
  userName,
  className,
  children,
}: RecommendationSectionProps) {
  const headingId = useId()
  const displayTitle = userName ? `${userName}${title}` : title

  return (
    <section
      role="region"
      aria-labelledby={headingId}
      className={cn('py-6', className)}
    >
      <div className="mb-4">
        <h2
          id={headingId}
          className="text-xl font-bold text-foreground"
        >
          {displayTitle}
        </h2>
        {description && (
          <p className="mt-1 text-sm text-muted-foreground">{description}</p>
        )}
      </div>
      {children}
    </section>
  )
}

export interface RecommendationSectionSkeletonProps {
  count?: number
}

export function RecommendationSectionSkeleton({
  count = 3,
}: RecommendationSectionSkeletonProps) {
  return (
    <div
      role="status"
      aria-label="추천 섹션 로딩 중"
      className="py-6"
    >
      <div className="mb-4">
        <Skeleton data-testid="title-skeleton" className="h-7 w-48" />
      </div>
      <div className="flex gap-4 overflow-hidden">
        {Array.from({ length: count }).map((_, index) => (
          <Skeleton
            key={index}
            data-testid="card-skeleton"
            className="h-64 w-64 flex-shrink-0 rounded-lg"
          />
        ))}
      </div>
    </div>
  )
}
