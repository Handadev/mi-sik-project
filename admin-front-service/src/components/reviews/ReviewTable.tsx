'use client'

import * as React from 'react'
import type { Review, ReviewStatus } from '@/types/review'
import { cn } from '@/lib/utils'

interface ReviewTableProps {
  reviews: Review[]
  isLoading?: boolean
  onRowClick?: (review: Review) => void
  onStatusChange?: (review: Review) => void
}

const statusLabels: Record<ReviewStatus, string> = {
  VISIBLE: '표시',
  HIDDEN: '숨김',
  DELETED: '삭제됨',
}

const statusColors: Record<ReviewStatus, string> = {
  VISIBLE: 'bg-green-100 text-green-800',
  HIDDEN: 'bg-yellow-100 text-yellow-800',
  DELETED: 'bg-red-100 text-red-800',
}

export function ReviewTable({
  reviews,
  isLoading,
  onRowClick,
  onStatusChange,
}: ReviewTableProps) {
  if (isLoading) {
    return <ReviewTableSkeleton />
  }

  if (reviews.length === 0) {
    return (
      <div className="text-center py-12 text-muted-foreground">
        리뷰가 없습니다.
      </div>
    )
  }

  return (
    <div className="overflow-x-auto">
      <table className="w-full text-sm">
        <thead className="bg-muted/50">
          <tr>
            <th className="px-4 py-3 text-left font-medium">ID</th>
            <th className="px-4 py-3 text-left font-medium">작성자</th>
            <th className="px-4 py-3 text-left font-medium">레스토랑</th>
            <th className="px-4 py-3 text-left font-medium">평점</th>
            <th className="px-4 py-3 text-left font-medium">내용</th>
            <th className="px-4 py-3 text-left font-medium">상태</th>
            <th className="px-4 py-3 text-left font-medium">작성일</th>
            <th className="px-4 py-3 text-left font-medium">작업</th>
          </tr>
        </thead>
        <tbody className="divide-y">
          {reviews.map((review) => (
            <tr
              key={review.id}
              className="hover:bg-muted/30 cursor-pointer"
              onClick={() => onRowClick?.(review)}
            >
              <td className="px-4 py-3 font-mono text-xs">{review.id.slice(0, 8)}...</td>
              <td className="px-4 py-3">{review.userNickname}</td>
              <td className="px-4 py-3">{review.restaurantName}</td>
              <td className="px-4 py-3">
                <span className="flex items-center gap-1">
                  <span className="text-yellow-500">★</span>
                  {review.rating.toFixed(1)}
                </span>
              </td>
              <td className="px-4 py-3 max-w-[200px] truncate">{review.content}</td>
              <td className="px-4 py-3">
                <span
                  className={cn(
                    'inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium',
                    statusColors[review.status]
                  )}
                >
                  {statusLabels[review.status]}
                </span>
              </td>
              <td className="px-4 py-3">
                {new Date(review.createdAt).toLocaleDateString('ko-KR')}
              </td>
              <td className="px-4 py-3">
                <button
                  className="text-blue-600 hover:text-blue-800 text-sm"
                  onClick={(e) => {
                    e.stopPropagation()
                    onStatusChange?.(review)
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

function ReviewTableSkeleton() {
  return (
    <div className="space-y-3">
      {Array.from({ length: 5 }).map((_, i) => (
        <div key={i} className="h-12 bg-muted/50 rounded animate-pulse" />
      ))}
    </div>
  )
}
