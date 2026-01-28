'use client'

import * as React from 'react'
import type { Restaurant, RestaurantStatus } from '@/types/restaurant'
import { cn } from '@/lib/utils'

interface RestaurantTableProps {
  restaurants: Restaurant[]
  isLoading?: boolean
  onRowClick?: (restaurant: Restaurant) => void
  onStatusChange?: (restaurant: Restaurant) => void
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

export function RestaurantTable({
  restaurants,
  isLoading,
  onRowClick,
  onStatusChange,
}: RestaurantTableProps) {
  if (isLoading) {
    return <RestaurantTableSkeleton />
  }

  if (restaurants.length === 0) {
    return (
      <div className="text-center py-12 text-muted-foreground">
        레스토랑이 없습니다.
      </div>
    )
  }

  return (
    <div className="overflow-x-auto">
      <table className="w-full text-sm">
        <thead className="bg-muted/50">
          <tr>
            <th className="px-4 py-3 text-left font-medium">ID</th>
            <th className="px-4 py-3 text-left font-medium">이름</th>
            <th className="px-4 py-3 text-left font-medium">카테고리</th>
            <th className="px-4 py-3 text-left font-medium">주소</th>
            <th className="px-4 py-3 text-left font-medium">평점</th>
            <th className="px-4 py-3 text-left font-medium">리뷰</th>
            <th className="px-4 py-3 text-left font-medium">상태</th>
            <th className="px-4 py-3 text-left font-medium">작업</th>
          </tr>
        </thead>
        <tbody className="divide-y">
          {restaurants.map((restaurant) => (
            <tr
              key={restaurant.id}
              className="hover:bg-muted/30 cursor-pointer"
              onClick={() => onRowClick?.(restaurant)}
            >
              <td className="px-4 py-3 font-mono text-xs">{restaurant.id.slice(0, 8)}...</td>
              <td className="px-4 py-3 font-medium">{restaurant.name}</td>
              <td className="px-4 py-3">{restaurant.category}</td>
              <td className="px-4 py-3 max-w-[200px] truncate">{restaurant.address}</td>
              <td className="px-4 py-3">
                <span className="flex items-center gap-1">
                  <span className="text-yellow-500">★</span>
                  {restaurant.averageRating.toFixed(1)}
                </span>
              </td>
              <td className="px-4 py-3">{restaurant.reviewCount}개</td>
              <td className="px-4 py-3">
                <span
                  className={cn(
                    'inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium',
                    statusColors[restaurant.status]
                  )}
                >
                  {statusLabels[restaurant.status]}
                </span>
              </td>
              <td className="px-4 py-3">
                <button
                  className="text-blue-600 hover:text-blue-800 text-sm"
                  onClick={(e) => {
                    e.stopPropagation()
                    onStatusChange?.(restaurant)
                  }}
                >
                  상태 변경
                </button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}

function RestaurantTableSkeleton() {
  return (
    <div className="space-y-3">
      {Array.from({ length: 5 }).map((_, i) => (
        <div key={i} className="h-12 bg-muted/50 rounded animate-pulse" />
      ))}
    </div>
  )
}
