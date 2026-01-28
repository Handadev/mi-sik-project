'use client'

import * as React from 'react'
import type { ReviewDetail, ReviewStatus } from '@/types/review'
import { cn } from '@/lib/utils'

interface ReviewDetailModalProps {
  review: ReviewDetail | null
  isOpen: boolean
  onClose: () => void
  onStatusChange?: (review: ReviewDetail) => void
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

export function ReviewDetailModal({
  review,
  isOpen,
  onClose,
  onStatusChange,
}: ReviewDetailModalProps) {
  if (!isOpen || !review) return null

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

        <h2 className="text-xl font-semibold mb-4">리뷰 상세 정보</h2>

        <div className="space-y-4">
          {review.imageUrls.length > 0 && (
            <div className="flex gap-2 overflow-x-auto pb-2">
              {review.imageUrls.map((url, idx) => (
                <img
                  key={idx}
                  src={url}
                  alt={`리뷰 이미지 ${idx + 1}`}
                  className="w-24 h-24 rounded-lg object-cover flex-shrink-0"
                />
              ))}
            </div>
          )}

          <div className="grid grid-cols-2 gap-4 py-4 border-t">
            <div>
              <p className="text-sm text-muted-foreground">작성자</p>
              <p className="font-medium">{review.userNickname}</p>
            </div>
            <div>
              <p className="text-sm text-muted-foreground">레스토랑</p>
              <p className="font-medium">{review.restaurantName}</p>
            </div>
            <div>
              <p className="text-sm text-muted-foreground">평점</p>
              <p className="font-medium flex items-center gap-1">
                <span className="text-yellow-500">★</span>
                {review.rating.toFixed(1)}
              </p>
            </div>
            <div>
              <p className="text-sm text-muted-foreground">상태</p>
              <span
                className={cn(
                  'inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium mt-1',
                  statusColors[review.status]
                )}
              >
                {statusLabels[review.status]}
              </span>
            </div>
          </div>

          <div className="py-4 border-t">
            <p className="text-sm text-muted-foreground mb-2">리뷰 내용</p>
            <p className="whitespace-pre-wrap">{review.content}</p>
          </div>

          <div className="grid grid-cols-2 gap-4 py-4 border-t">
            <div>
              <p className="text-sm text-muted-foreground">좋아요</p>
              <p className="font-medium">{review.likeCount}개</p>
            </div>
            <div>
              <p className="text-sm text-muted-foreground">신고</p>
              <p className={cn('font-medium', review.reportCount > 0 && 'text-red-600')}>
                {review.reportCount}건
              </p>
            </div>
            <div>
              <p className="text-sm text-muted-foreground">작성일</p>
              <p className="font-medium">
                {new Date(review.createdAt).toLocaleDateString('ko-KR')}
              </p>
            </div>
            <div>
              <p className="text-sm text-muted-foreground">수정일</p>
              <p className="font-medium">
                {new Date(review.updatedAt).toLocaleDateString('ko-KR')}
              </p>
            </div>
          </div>

          <div className="flex gap-2 pt-4 border-t">
            <button
              className="flex-1 py-2 px-4 bg-primary text-primary-foreground rounded-md hover:bg-primary/90"
              onClick={() => onStatusChange?.(review)}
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
