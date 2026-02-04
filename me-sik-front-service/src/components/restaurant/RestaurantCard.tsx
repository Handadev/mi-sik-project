'use client'

import { useCallback } from 'react'
import Image from 'next/image'
import { Heart, MapPin, Star, Leaf } from 'lucide-react'
import { Card, CardContent } from '@/components/ui/card'
import { Badge } from '@/components/ui/badge'
import { Button } from '@/components/ui/button'
import { cn } from '@/lib/utils'
import { formatDistance, formatRating } from '@/lib/utils/format'
import { usePrefetchRestaurantDetail } from '@/lib/hooks/useRestaurants'
import type { Restaurant } from '@/types/restaurant'

const BLUR_DATA_URL =
  'data:image/jpeg;base64,/9j/4AAQSkZJRgABAQAAAQABAAD/2wBDAAYEBQYFBAYGBQYHBwYIChAKCgkJChQODwwQFxQYGBcUFhYaHSUfGhsjHBYWICwgIyYnKSopGR8tMC0oMCUoKSj/2wBDAQcHBwoIChMKChMoGhYaKCgoKCgoKCgoKCgoKCgoKCgoKCgoKCgoKCgoKCgoKCgoKCgoKCgoKCgoKCgoKCgoKCj/wAARCAAKAAoDASIAAhEBAxEB/8QAFgABAQEAAAAAAAAAAAAAAAAABgUH/8QAIhAAAgIBBAIDAQAAAAAAAAAAAQIDEQQABRIhBjEHQVFh/8QAFQEBAQAAAAAAAAAAAAAAAAAAAAL/xAAXEQEBAQEAAAAAAAAAAAAAAAABAAIR/9oADAMBAAIRAxEAPwCH4/5TlYmRh4ePNNFC0gEsRcsGI4gkf9B0dDjMr5SsLL3aTPiimjlWWJw6HowPHn/EEfQ8jY1FJLNG04Z0R5GCZLE8QT69D8oM//Z'

const ribbonDisplay: Record<string, string> = {
  RIBBON_ONE: '1리본',
  RIBBON_TWO: '2리본',
  RIBBON_THREE: '3리본',
}

const michelinDisplay: Record<string, string> = {
  ONE_STAR: '1스타',
  TWO_STAR: '2스타',
  THREE_STAR: '3스타',
  BIB_GOURMAND: '빕 구르망',
}

export interface RestaurantCardProps {
  restaurant: Restaurant
  showDistance?: boolean
  onFavoriteClick?: (id: string) => void
  className?: string
  isSelected?: boolean
  isHovered?: boolean
  onClick?: (restaurant: Restaurant) => void
  onHover?: (id: string | null) => void
}

export function RestaurantCard({
  restaurant,
  showDistance = false,
  onFavoriteClick,
  className,
  isSelected = false,
  isHovered = false,
  onClick,
  onHover,
}: RestaurantCardProps) {
  const {
    id,
    name,
    address,
    foodTypes,
    mainCategory,
    mainCategoryLabel,
    score,
    distance,
    imageUrl,
  } = restaurant

  const userScore = score?.sikSin?.userScore
  const blueRibbon = score?.blueRibbon
  const michelin = score?.michelin

  const prefetch = usePrefetchRestaurantDetail()

  const handleFavoriteClick = (e: React.MouseEvent) => {
    e.preventDefault()
    e.stopPropagation()
    onFavoriteClick?.(id)
  }

  const handleMouseEnter = useCallback(() => {
    prefetch(id)
    onHover?.(id)
  }, [prefetch, id, onHover])

  const handleMouseLeave = useCallback(() => {
    onHover?.(null)
  }, [onHover])

  const handleCardClick = useCallback(() => {
    onClick?.(restaurant)
  }, [onClick, restaurant])

  return (
    <Card
      role="article"
      className={cn(
        'group cursor-pointer transition-all duration-150',
        'hover:shadow-md hover:bg-gray-50',
        isSelected && 'border-l-4 border-l-blue-500 bg-blue-50 shadow-md',
        isHovered && !isSelected && 'bg-gray-100 ring-2 ring-blue-200',
        className
      )}
      onClick={handleCardClick}
      onMouseEnter={handleMouseEnter}
      onMouseLeave={handleMouseLeave}
    >
        <CardContent className="flex gap-4 p-4">
        {/* 썸네일 이미지 */}
        <div className="relative aspect-square h-24 w-24 flex-shrink-0 overflow-hidden rounded-lg bg-muted">
          {imageUrl ? (
            <Image
              src={imageUrl}
              alt={`${name} 대표 이미지`}
              fill
              sizes="96px"
              className="object-cover"
              placeholder="blur"
              blurDataURL={BLUR_DATA_URL}
            />
          ) : (
            <div className="flex h-full w-full items-center justify-center text-xs text-muted-foreground">
              이미지
            </div>
          )}
        </div>

        {/* 정보 영역 */}
        <div className="flex min-w-0 flex-1 flex-col">
          {/* 상단: 이름 + 즐겨찾기 */}
          <div className="flex items-start justify-between gap-2">
            <div className="flex items-center gap-2">
              {/* 대분류 카테고리 배지 */}
              {mainCategory && mainCategoryLabel && (
                <Badge
                  data-testid="main-category-badge"
                  variant="default"
                  className="bg-primary/90 text-xs"
                >
                  {mainCategoryLabel}
                </Badge>
              )}
              <h3 className="truncate text-base font-semibold">{name}</h3>
            </div>
            <Button
              variant="ghost"
              size="icon"
              className="h-8 w-8 flex-shrink-0"
              onClick={handleFavoriteClick}
              aria-label="즐겨찾기 추가"
            >
              <Heart className="h-4 w-4" aria-hidden="true" />
            </Button>
          </div>

          {/* 세부 카테고리 태그 (foodTypes) */}
          <div className="mt-2 flex flex-wrap gap-1">
            {foodTypes.slice(0, 3).map((type) => (
              <Badge
                key={type}
                data-testid="food-type-tag"
                variant="secondary"
                className="text-xs"
              >
                {type}
              </Badge>
            ))}
          </div>

          {/* 평점 + 뱃지 */}
          <div className="mt-2 flex flex-wrap items-center gap-2">
            {userScore != null && (
              <div className="flex items-center gap-1">
                <Star className="h-4 w-4 fill-yellow-400 text-yellow-400" aria-hidden="true" />
                <span className="text-sm font-medium">{formatRating(userScore)}</span>
              </div>
            )}

            {blueRibbon && (
              <Badge variant="outline" className="border-blue-500 text-blue-600 text-xs">
                {ribbonDisplay[blueRibbon.ribbonCount]}
              </Badge>
            )}

            {michelin && (
              <Badge variant="outline" className="border-red-500 text-red-600 text-xs">
                {michelinDisplay[michelin.michelinType]}
                {michelin.isGreenStar && (
                  <Leaf
                    className="ml-1 h-3 w-3 text-green-600"
                    aria-label="그린스타"
                  />
                )}
              </Badge>
            )}
          </div>

          {/* 주소 + 거리 */}
          <div className="mt-2 flex items-center gap-2 text-xs text-muted-foreground">
            <MapPin className="h-3 w-3" aria-hidden="true" />
            <span className="truncate">{address}</span>
            {showDistance && distance != null && (
              <span data-testid="distance" className="flex-shrink-0">
                · {formatDistance(distance)}
              </span>
            )}
          </div>
        </div>
      </CardContent>
    </Card>
  )
}
