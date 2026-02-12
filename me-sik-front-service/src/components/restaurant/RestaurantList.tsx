'use client'

import {
  useRef,
  useEffect,
  useCallback,
  useState,
  forwardRef,
  useImperativeHandle,
  type KeyboardEvent,
} from 'react'
import { useVirtualizer } from '@tanstack/react-virtual'
import { Search, Loader2 } from 'lucide-react'
import { cn } from '@/lib/utils'
import { RestaurantCard } from './RestaurantCard'
import { RestaurantCardSkeleton } from './RestaurantCardSkeleton'
import type { Restaurant } from '@/types/restaurant'

const VIRTUALIZATION_THRESHOLD = 50
const SKELETON_COUNT = 5

export interface RestaurantListRef {
  scrollToItem: (restaurantId: string) => void
}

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
  // 선택/호버 상태
  selectedId?: string | null
  hoveredId?: string | null
  onCardClick?: (restaurant: Restaurant) => void
  onCardHover?: (id: string | null) => void
}

export const RestaurantList = forwardRef<RestaurantListRef, RestaurantListProps>(
  function RestaurantList(
    {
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
      selectedId,
      hoveredId,
      onCardClick,
      onCardHover,
    },
    ref
  ) {
    const parentRef = useRef<HTMLDivElement>(null)
    const loadMoreRef = useRef<HTMLDivElement>(null)
    const shouldVirtualize = restaurants.length >= VIRTUALIZATION_THRESHOLD
    const [focusedIndex, setFocusedIndex] = useState(-1)

    // 가상화 설정
    const virtualizer = useVirtualizer({
      count: restaurants.length,
      getScrollElement: () => parentRef.current,
      estimateSize: () => 120,
      overscan: 5,
    })

    // scrollToItem 메서드 노출
    useImperativeHandle(ref, () => ({
      scrollToItem: (restaurantId: string) => {
        const index = restaurants.findIndex((r) => r.id === restaurantId)
        if (index === -1) return

        if (shouldVirtualize) {
          virtualizer.scrollToIndex(index, { align: 'center', behavior: 'smooth' })
        } else {
          const element = document.getElementById(`restaurant-card-${restaurantId}`)
          element?.scrollIntoView({ behavior: 'smooth', block: 'center' })
        }
      },
    }))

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

    // 키보드 네비게이션 핸들러
    const handleKeyDown = useCallback(
      (e: KeyboardEvent<HTMLDivElement>) => {
        if (restaurants.length === 0) return

        switch (e.key) {
          case 'ArrowDown':
            e.preventDefault()
            setFocusedIndex((prev) => Math.min(prev + 1, restaurants.length - 1))
            break
          case 'ArrowUp':
            e.preventDefault()
            setFocusedIndex((prev) => Math.max(prev - 1, 0))
            break
          case 'Enter':
            e.preventDefault()
            if (focusedIndex >= 0 && focusedIndex < restaurants.length) {
              onCardClick?.(restaurants[focusedIndex])
            }
            break
        }
      },
      [restaurants, focusedIndex, onCardClick]
    )

    // 포커스된 항목의 ID
    const focusedId = focusedIndex >= 0 ? restaurants[focusedIndex]?.id : undefined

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
          className={cn('h-full overflow-auto p-4', className)}
          role="listbox"
          tabIndex={0}
          onKeyDown={handleKeyDown}
          aria-activedescendant={focusedId ? `restaurant-card-${focusedId}` : undefined}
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
                  id={`restaurant-card-${restaurant.id}`}
                  data-index={virtualItem.index}
                  ref={virtualizer.measureElement}
                  role="option"
                  aria-selected={selectedId === restaurant.id}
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
                    isSelected={selectedId === restaurant.id}
                    isHovered={hoveredId === restaurant.id}
                    onClick={onCardClick}
                    onHover={onCardHover}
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
      <div
        className={cn('space-y-4 overflow-auto p-4', className)}
        role="listbox"
        tabIndex={0}
        onKeyDown={handleKeyDown}
        aria-activedescendant={focusedId ? `restaurant-card-${focusedId}` : undefined}
      >
        {restaurants.map((restaurant) => (
          <div
            key={restaurant.id}
            id={`restaurant-card-${restaurant.id}`}
            role="option"
            aria-selected={selectedId === restaurant.id}
          >
            <RestaurantCard
              restaurant={restaurant}
              showDistance={showDistance}
              onFavoriteClick={onFavoriteClick}
              isSelected={selectedId === restaurant.id}
              isHovered={hoveredId === restaurant.id}
              onClick={onCardClick}
              onHover={onCardHover}
            />
          </div>
        ))}

        {/* 무한 스크롤 로딩 트리거 */}
        {infiniteScroll && (
          <div ref={loadMoreRef} className="flex justify-center py-4">
            {isFetchingMore && (
              <Loader2
                className="h-6 w-6 animate-spin text-muted-foreground"
                aria-label="로딩 중"
              />
            )}
            {!hasMore && restaurants.length > 0 && (
              <p className="text-sm text-muted-foreground">모든 결과를 불러왔습니다.</p>
            )}
          </div>
        )}
      </div>
    )
  }
)
