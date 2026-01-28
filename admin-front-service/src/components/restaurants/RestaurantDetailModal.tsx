'use client'

import * as React from 'react'
import type { RestaurantDetail, RestaurantStatus } from '@/types/restaurant'
import { cn } from '@/lib/utils'

interface RestaurantDetailModalProps {
  restaurant: RestaurantDetail | null
  isOpen: boolean
  onClose: () => void
  onStatusChange?: (restaurant: RestaurantDetail) => void
}

const statusLabels: Record<RestaurantStatus, string> = {
  ACTIVE: '활성',
  INACTIVE: '비활성',
  PENDING: '대기',
  REJECTED: '거부',
}

const statusColors: Record<RestaurantStatus, string> = {
  ACTIVE: 'bg-green-100 text-green-800',
  INACTIVE: 'bg-gray-100 text-gray-800',
  PENDING: 'bg-yellow-100 text-yellow-800',
  REJECTED: 'bg-red-100 text-red-800',
}

export function RestaurantDetailModal({
  restaurant,
  isOpen,
  onClose,
  onStatusChange,
}: RestaurantDetailModalProps) {
  if (!isOpen || !restaurant) return null

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center">
      <div className="fixed inset-0 bg-black/50" onClick={onClose} />
      <div className="relative bg-background rounded-lg shadow-lg w-full max-w-lg p-6 max-h-[90vh] overflow-y-auto">
        <button
          className="absolute top-4 right-4 text-muted-foreground hover:text-foreground"
          onClick={onClose}
          aria-label="닫기"
        >
          <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
          </svg>
        </button>

        <h2 className="text-xl font-semibold mb-4">레스토랑 상세 정보</h2>

        <div className="space-y-4">
          {restaurant.imageUrls.length > 0 && (
            <div className="flex gap-2 overflow-x-auto pb-2">
              {restaurant.imageUrls.slice(0, 3).map((url, idx) => (
                <img
                  key={idx}
                  src={url}
                  alt={`${restaurant.name} 이미지 ${idx + 1}`}
                  className="w-24 h-24 rounded-lg object-cover flex-shrink-0"
                />
              ))}
            </div>
          )}

          <div>
            <h3 className="text-lg font-medium">{restaurant.name}</h3>
            <p className="text-sm text-muted-foreground">{restaurant.category}</p>
          </div>

          <div className="grid grid-cols-2 gap-4 py-4 border-t">
            <div>
              <p className="text-sm text-muted-foreground">상태</p>
              <span
                className={cn(
                  'inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium mt-1',
                  statusColors[restaurant.status]
                )}
              >
                {statusLabels[restaurant.status]}
              </span>
            </div>
            <div>
              <p className="text-sm text-muted-foreground">평균 평점</p>
              <p className="font-medium flex items-center gap-1">
                <span className="text-yellow-500">★</span>
                {restaurant.averageRating.toFixed(1)} ({restaurant.reviewCount}개 리뷰)
              </p>
            </div>
            <div className="col-span-2">
              <p className="text-sm text-muted-foreground">주소</p>
              <p className="font-medium">{restaurant.address}</p>
            </div>
            {restaurant.phone && (
              <div>
                <p className="text-sm text-muted-foreground">전화번호</p>
                <p className="font-medium">{restaurant.phone}</p>
              </div>
            )}
            {restaurant.businessHours && (
              <div>
                <p className="text-sm text-muted-foreground">영업시간</p>
                <p className="font-medium">{restaurant.businessHours}</p>
              </div>
            )}
            {restaurant.description && (
              <div className="col-span-2">
                <p className="text-sm text-muted-foreground">설명</p>
                <p className="font-medium">{restaurant.description}</p>
              </div>
            )}
            <div>
              <p className="text-sm text-muted-foreground">등록일</p>
              <p className="font-medium">
                {new Date(restaurant.createdAt).toLocaleDateString('ko-KR')}
              </p>
            </div>
            <div>
              <p className="text-sm text-muted-foreground">수정일</p>
              <p className="font-medium">
                {new Date(restaurant.updatedAt).toLocaleDateString('ko-KR')}
              </p>
            </div>
          </div>

          <div className="flex gap-2 pt-4 border-t">
            <button
              className="flex-1 py-2 px-4 bg-primary text-primary-foreground rounded-md hover:bg-primary/90"
              onClick={() => onStatusChange?.(restaurant)}
            >
              상태 변경
            </button>
            <button
              className="py-2 px-4 border rounded-md hover:bg-muted"
              onClick={onClose}
            >
              닫기
            </button>
          </div>
        </div>
      </div>
    </div>
  )
}
