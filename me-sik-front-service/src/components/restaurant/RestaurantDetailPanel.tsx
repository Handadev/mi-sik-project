'use client'

import { useEffect, useCallback } from 'react'
import Link from 'next/link'
import Image from 'next/image'
import { X, Star, MapPin, Phone, Clock, Leaf, Share2, Heart } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { Badge } from '@/components/ui/badge'
import { Skeleton } from '@/components/ui/skeleton'
import { useRestaurantDetail } from '@/lib/hooks/useRestaurants'
import { cn } from '@/lib/utils'
import { formatPrice, formatRating, formatDistance, formatBusinessHours } from '@/lib/utils/format'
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

export interface RestaurantDetailPanelProps {
  restaurant: Restaurant | null
  isOpen: boolean
  onClose: () => void
  className?: string
}

export function RestaurantDetailPanel({
  restaurant,
  isOpen,
  onClose,
  className,
}: RestaurantDetailPanelProps) {
  // MongoDB에서 상세 정보 조회
  const { data: detailedRestaurant, isLoading: isDetailLoading } = useRestaurantDetail(
    isOpen && restaurant ? restaurant.id : ''
  )

  // 상세 조회 데이터 우선, 없으면 전달받은 데이터 사용
  const displayData = detailedRestaurant ?? restaurant

  // ESC 키로 닫기
  const handleKeyDown = useCallback(
    (e: KeyboardEvent) => {
      if (e.key === 'Escape') {
        onClose()
      }
    },
    [onClose]
  )

  useEffect(() => {
    if (isOpen) {
      document.addEventListener('keydown', handleKeyDown)
      return () => document.removeEventListener('keydown', handleKeyDown)
    }
  }, [isOpen, handleKeyDown])

  // 렌더링 조건 확인
  if (!isOpen || !displayData) {
    return null
  }

  const {
    id,
    name,
    address,
    phone,
    foodTypes,
    mainCategoryLabel,
    score,
    operatingHour,
    menu,
    distance,
    imageUrl,
  } = displayData

  const userScore = score?.sikSin?.userScore
  const blueRibbon = score?.blueRibbon
  const michelin = score?.michelin
  const menus = menu?.sikSinMenu?.slice(0, 3) ?? []

  return (
    <aside
      role="complementary"
      aria-label="레스토랑 상세 정보"
      className={cn(
        'h-full w-[350px] bg-white border-r flex-shrink-0',
        'flex flex-col overflow-hidden',
        className
      )}
    >
      {/* 헤더 */}
      <header className="flex items-center justify-between px-4 h-12 border-b flex-shrink-0">
        <Button
          variant="ghost"
          size="icon"
          onClick={onClose}
          aria-label="닫기"
          className="h-8 w-8"
        >
          <X className="h-4 w-4" />
        </Button>
        <div className="flex gap-2">
          <Button variant="ghost" size="icon" className="h-8 w-8" aria-label="공유">
            <Share2 className="h-4 w-4" />
          </Button>
          <Button variant="ghost" size="icon" className="h-8 w-8" aria-label="즐겨찾기">
            <Heart className="h-4 w-4" />
          </Button>
        </div>
      </header>

      {/* 스크롤 영역 */}
      <div className="flex-1 overflow-y-auto">
        {/* 대표 이미지 */}
        <div className="relative aspect-video w-full bg-muted">
          {imageUrl ? (
            <Image
              src={imageUrl}
              alt={`${name} 대표 이미지`}
              fill
              sizes="340px"
              className="object-cover"
              placeholder="blur"
              blurDataURL={BLUR_DATA_URL}
            />
          ) : (
            <div className="flex h-full w-full items-center justify-center text-muted-foreground">
              이미지 없음
            </div>
          )}
        </div>

        {/* 기본 정보 */}
        <div className="p-4 border-b">
          <h2 className="text-lg font-bold">{name}</h2>

          {/* 평점, 카테고리, 거리 */}
          <div className="flex items-center gap-2 mt-1 text-sm text-muted-foreground">
            {userScore != null && (
              <div className="flex items-center gap-1">
                <Star className="h-4 w-4 fill-yellow-400 text-yellow-400" />
                <span className="font-medium text-foreground">{formatRating(userScore)}</span>
              </div>
            )}
            {mainCategoryLabel && (
              <>
                <span>·</span>
                <span>{mainCategoryLabel}</span>
              </>
            )}
            {distance != null && (
              <>
                <span>·</span>
                <span>{formatDistance(distance)}</span>
              </>
            )}
          </div>

          {/* 뱃지 */}
          {(michelin || blueRibbon) && (
            <div className="flex flex-wrap gap-2 mt-3">
              {michelin && (
                <Badge variant="outline" className="border-red-500 text-red-600">
                  {michelinDisplay[michelin.michelinType]}
                  {michelin.isGreenStar && (
                    <Leaf
                      className="ml-1 h-3 w-3 text-green-600"
                      aria-label="그린스타"
                    />
                  )}
                </Badge>
              )}
              {blueRibbon && (
                <Badge variant="outline" className="border-blue-500 text-blue-600">
                  {ribbonDisplay[blueRibbon.ribbonCount]}
                </Badge>
              )}
            </div>
          )}
        </div>

        {/* 연락처 및 위치 정보 */}
        <div className="p-4 border-b space-y-3">
          <div className="flex items-start gap-3 text-sm">
            <MapPin className="h-4 w-4 mt-0.5 text-muted-foreground flex-shrink-0" />
            <span>{address}</span>
          </div>
          {isDetailLoading && !phone ? (
            <div className="flex items-center gap-3 text-sm">
              <Phone className="h-4 w-4 text-muted-foreground flex-shrink-0" />
              <Skeleton className="h-4 w-28" />
            </div>
          ) : phone ? (
            <div className="flex items-center gap-3 text-sm">
              <Phone className="h-4 w-4 text-muted-foreground flex-shrink-0" />
              <a href={`tel:${phone}`} className="hover:underline">
                {phone}
              </a>
            </div>
          ) : null}
          {isDetailLoading && !operatingHour ? (
            <div className="flex items-center gap-3 text-sm">
              <Clock className="h-4 w-4 text-muted-foreground flex-shrink-0" />
              <Skeleton className="h-4 w-32" />
            </div>
          ) : operatingHour ? (
            <div className="flex items-center gap-3 text-sm">
              <Clock className="h-4 w-4 text-muted-foreground flex-shrink-0" />
              <span>{formatBusinessHours(operatingHour.open, operatingHour.close)}</span>
            </div>
          ) : null}
        </div>

        {/* 메뉴 */}
        {isDetailLoading && menus.length === 0 ? (
          <div className="p-4 border-b">
            <h3 className="font-semibold mb-3">메뉴</h3>
            <div className="space-y-2">
              <Skeleton className="h-4 w-full" />
              <Skeleton className="h-4 w-3/4" />
              <Skeleton className="h-4 w-2/3" />
            </div>
          </div>
        ) : menus.length > 0 ? (
          <div className="p-4 border-b">
            <h3 className="font-semibold mb-3">메뉴</h3>
            <ul className="space-y-2">
              {menus.map((item) => (
                <li key={item.menuName} className="flex justify-between text-sm">
                  <span>{item.menuName}</span>
                  <span className="text-muted-foreground">{formatPrice(item.price)}</span>
                </li>
              ))}
            </ul>
          </div>
        ) : null}

        {/* 음식 태그 */}
        {foodTypes.length > 0 && (
          <div className="p-4">
            <div className="flex flex-wrap gap-2">
              {foodTypes.map((type) => (
                <Badge key={type} variant="secondary" className="text-xs">
                  {type}
                </Badge>
              ))}
            </div>
          </div>
        )}
      </div>

      {/* CTA 버튼 */}
      <div className="p-4 border-t flex-shrink-0">
        <Button asChild className="w-full">
          <Link href={`/restaurants/${id}`}>상세 페이지로 이동</Link>
        </Button>
      </div>
    </aside>
  )
}
