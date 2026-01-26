'use client'

import { useRef } from 'react'
import { ChevronLeft, ChevronRight } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { RestaurantCard } from './RestaurantCard'
import { cn } from '@/lib/utils'
import type { Restaurant } from '@/types/restaurant'

export interface RestaurantCardSliderProps {
  restaurants: Restaurant[]
  title?: string
  showDistance?: boolean
  onFavoriteClick?: (id: string) => void
  className?: string
}

export function RestaurantCardSlider({
  restaurants,
  title,
  showDistance = false,
  onFavoriteClick,
  className,
}: RestaurantCardSliderProps) {
  const sliderRef = useRef<HTMLDivElement>(null)

  const scroll = (direction: 'left' | 'right') => {
    if (!sliderRef.current) return

    const scrollAmount = 300 // 스크롤할 픽셀 양
    sliderRef.current.scrollBy({
      left: direction === 'right' ? scrollAmount : -scrollAmount,
      behavior: 'smooth',
    })
  }

  if (restaurants.length === 0) {
    return (
      <div className={cn('flex items-center justify-center py-8 text-muted-foreground', className)}>
        <p>레스토랑이 없습니다.</p>
      </div>
    )
  }

  return (
    <section
      className={cn('relative', className)}
      role="region"
      aria-label="레스토랑 슬라이더"
    >
      {title && (
        <h2 className="mb-4 text-lg font-semibold">{title}</h2>
      )}

      <div className="relative">
        {/* 이전 버튼 */}
        <Button
          variant="outline"
          size="icon"
          className="absolute -left-4 top-1/2 z-10 hidden -translate-y-1/2 rounded-full shadow-md md:flex"
          onClick={() => scroll('left')}
          aria-label="이전 레스토랑 보기"
        >
          <ChevronLeft className="h-4 w-4" aria-hidden="true" />
        </Button>

        {/* 슬라이더 컨테이너 */}
        <div
          ref={sliderRef}
          data-testid="slider-container"
          className="flex snap-x snap-mandatory gap-4 overflow-x-auto scroll-smooth pb-4 scrollbar-hide"
          style={{ scrollbarWidth: 'none', msOverflowStyle: 'none' }}
        >
          {restaurants.map((restaurant) => (
            <div
              key={restaurant.id}
              className="w-[280px] flex-shrink-0 snap-start"
            >
              <RestaurantCard
                restaurant={restaurant}
                showDistance={showDistance}
                onFavoriteClick={onFavoriteClick}
              />
            </div>
          ))}
        </div>

        {/* 다음 버튼 */}
        <Button
          variant="outline"
          size="icon"
          className="absolute -right-4 top-1/2 z-10 hidden -translate-y-1/2 rounded-full shadow-md md:flex"
          onClick={() => scroll('right')}
          aria-label="다음 레스토랑 보기"
        >
          <ChevronRight className="h-4 w-4" aria-hidden="true" />
        </Button>
      </div>
    </section>
  )
}
