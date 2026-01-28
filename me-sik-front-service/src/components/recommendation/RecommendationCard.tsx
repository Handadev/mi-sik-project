'use client'

import Link from 'next/link'
import Image from 'next/image'
import { MapPin, Star } from 'lucide-react'
import { Card, CardContent } from '@/components/ui/card'
import { Badge } from '@/components/ui/badge'
import { Skeleton } from '@/components/ui/skeleton'
import { cn } from '@/lib/utils'
import { formatDistance, formatRating } from '@/lib/utils/format'
import type { RecommendedRestaurant } from '@/types/recommendation'

export interface RecommendationCardProps {
  restaurant: RecommendedRestaurant
  showDistance?: boolean
  className?: string
}

export function RecommendationCard({
  restaurant,
  showDistance = false,
  className,
}: RecommendationCardProps) {
  const {
    id,
    name,
    foodTypes,
    score,
    distance,
    imageUrl,
    recommendationReason,
  } = restaurant

  const userScore = score?.sikSin?.userScore

  return (
    <Link href={`/restaurants/${id}`} className="block">
      <Card
        role="article"
        aria-label={`${name} 추천 카드`}
        className={cn(
          'group w-64 flex-shrink-0 cursor-pointer overflow-hidden transition-shadow hover:shadow-md motion-reduce:transition-none',
          className
        )}
      >
        <div className="relative h-36 w-full overflow-hidden bg-muted">
          {imageUrl ? (
            <Image
              src={imageUrl}
              alt={`${name} 대표 이미지`}
              fill
              sizes="256px"
              className="object-cover transition-transform group-hover:scale-105 motion-reduce:transition-none"
            />
          ) : (
            <div className="flex h-full w-full items-center justify-center text-sm text-muted-foreground">
              이미지
            </div>
          )}
        </div>
        <CardContent className="p-4">
          <div className="flex items-start justify-between gap-2">
            <h3 className="truncate text-base font-semibold">{name}</h3>
            {userScore != null && (
              <div className="flex flex-shrink-0 items-center gap-1">
                <Star
                  className="h-4 w-4 fill-yellow-400 text-yellow-400"
                  aria-hidden="true"
                />
                <span className="text-sm font-medium">{formatRating(userScore)}</span>
              </div>
            )}
          </div>

          <div className="mt-2 flex flex-wrap gap-1">
            {foodTypes.slice(0, 2).map((type) => (
              <Badge key={type} variant="secondary" className="text-xs">
                {type}
              </Badge>
            ))}
          </div>

          {recommendationReason?.text && (
            <p className="mt-3 line-clamp-2 text-sm text-muted-foreground">
              {recommendationReason.text}
            </p>
          )}

          {showDistance && distance != null && (
            <div className="mt-2 flex items-center gap-1 text-xs text-muted-foreground">
              <MapPin className="h-3 w-3" aria-hidden="true" />
              <span data-testid="distance">{formatDistance(distance)}</span>
            </div>
          )}
        </CardContent>
      </Card>
    </Link>
  )
}

export function RecommendationCardSkeleton() {
  return (
    <div
      role="status"
      aria-label="추천 카드 로딩 중"
      className="w-64 flex-shrink-0 overflow-hidden rounded-lg border bg-card"
    >
      <Skeleton data-testid="image-skeleton" className="h-36 w-full rounded-none" />
      <div className="p-4">
        <Skeleton data-testid="title-skeleton" className="h-5 w-32" />
        <div className="mt-2 flex gap-1">
          <Skeleton className="h-5 w-12" />
          <Skeleton className="h-5 w-12" />
        </div>
        <Skeleton data-testid="reason-skeleton" className="mt-3 h-10 w-full" />
      </div>
    </div>
  )
}
