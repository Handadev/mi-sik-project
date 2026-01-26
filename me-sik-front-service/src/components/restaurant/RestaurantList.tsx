'use client'

import { useRef, useEffect, useCallback } from 'react'
import { useVirtualizer } from '@tanstack/react-virtual'
import { Search, Loader2 } from 'lucide-react'
import { cn } from '@/lib/utils'
import { RestaurantCard } from './RestaurantCard'
import { RestaurantCardSkeleton } from './RestaurantCardSkeleton'
import type { Restaurant } from '@/types/restaurant'

const VIRTUALIZATION_THRESHOLD = 50
const SKELETON_COUNT = 5

export interface RestaurantListProps {
  restaurants: Restaurant[]
  isLoading?: boolean
  showDistance?: boolean
  emptyMessage?: string
  onFavoriteClick?: (id: string) => void
  className?: string
  // 무한 스크롤 옵션
  infiniteScroll?: boolean
  onLoadMore?: () => void
  hasMore?: boolean
  isFetchingMore?: boolean
}

export function RestaurantList({
  restaurants,
  isLoading = false,
  showDistance = false,
  emptyMessage = '검색 결과가 없습니다.',
  onFavoriteClick,
  className,
  infiniteScroll = false,
  onLoadMore,
  hasMore = false,
  isFetchingMore = false,
}: RestaurantListProps) {
  const parentRef = useRef<HTMLDivElement>(null)
  const loadMoreRef = useRef<HTMLDivElement>(null)
  const shouldVirtualize = restaurants.length >= VIRTUALIZATION_THRESHOLD

  // 무한 스크롤을 위한 Intersection Observer
  const handleLoadMore = useCallback(() => {
    if (hasMore && !isFetchingMore && onLoadMore) {
      onLoadMore()
    }
  }, [hasMore, isFetchingMore, onLoadMore])

  useEffect(() => {
    if (!infiniteScroll || !loadMoreRef.current) return

    const observer = new IntersectionObserver(
      (entries) => {
        if (entries[0].isIntersecting) {
          handleLoadMore()
        }
      },
      { threshold: 0.1 }
    )

    observer.observe(loadMoreRef.current)
    return () => observer.disconnect()
  }, [infiniteScroll, handleLoadMore])

  // 가상화 설정
  const virtualizer = useVirtualizer({
    count: restaurants.length,
    getScrollElement: () => parentRef.current,
    estimateSize: () => 120,
    overscan: 5,
  })

  // 로딩 상태
  if (isLoading) {
    return (
      <div className={cn('space-y-4', className)} role="list" aria-busy="true">
        {Array.from({ length: SKELETON_COUNT }).map((_, index) => (
          <RestaurantCardSkeleton
            key={`skeleton-${index}`}
            data-testid="restaurant-card-skeleton"
          />
        ))}
      </div>
    )
  }

  // Empty 상태
  if (restaurants.length === 0) {
    return (
      <div
        className={cn(
          'flex flex-col items-center justify-center py-12 text-muted-foreground',
          className
        )}
      >
        <Search className="h-12 w-12 mb-4" aria-hidden="true" />
        <p className="text-center">{emptyMessage}</p>
      </div>
    )
  }

  // 가상화 모드 (50개 이상)
  if (shouldVirtualize) {
    return (
      <div
        ref={parentRef}
        className={cn('h-[600px] overflow-auto', className)}
        role="list"
      >
        <div
          style={{
            height: `${virtualizer.getTotalSize()}px`,
            width: '100%',
            position: 'relative',
          }}
        >
          {virtualizer.getVirtualItems().map((virtualItem) => {
            const restaurant = restaurants[virtualItem.index]
            return (
              <div
                key={virtualItem.key}
                data-index={virtualItem.index}
                ref={virtualizer.measureElement}
                style={{
                  position: 'absolute',
                  top: 0,
                  left: 0,
                  width: '100%',
                  transform: `translateY(${virtualItem.start}px)`,
                }}
              >
                <RestaurantCard
                  restaurant={restaurant}
                  showDistance={showDistance}
                  onFavoriteClick={onFavoriteClick}
                  className="mb-4"
                />
              </div>
            )
          })}
        </div>
      </div>
    )
  }

  // 일반 모드 (50개 미만)
  return (
    <div className={cn('space-y-4', className)} role="list">
      {restaurants.map((restaurant) => (
        <RestaurantCard
          key={restaurant.id}
          restaurant={restaurant}
          showDistance={showDistance}
          onFavoriteClick={onFavoriteClick}
        />
      ))}

      {/* 무한 스크롤 로딩 트리거 */}
      {infiniteScroll && (
        <div ref={loadMoreRef} className="flex justify-center py-4">
          {isFetchingMore && (
            <Loader2 className="h-6 w-6 animate-spin text-muted-foreground" aria-label="로딩 중" />
          )}
          {!hasMore && restaurants.length > 0 && (
            <p className="text-sm text-muted-foreground">모든 결과를 불러왔습니다.</p>
          )}
        </div>
      )}
    </div>
  )
}
