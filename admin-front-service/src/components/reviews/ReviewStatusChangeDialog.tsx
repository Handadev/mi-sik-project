'use client'

import * as React from 'react'
import type { Review, ReviewStatus } from '@/types/review'

interface ReviewStatusChangeDialogProps {
  review: Review | null
  isOpen: boolean
  onClose: () => void
  onConfirm: (reviewId: string, status: ReviewStatus, reason?: string) => Promise<void>
}

const statusOptions: { value: ReviewStatus; label: string; description: string }[] = [
  { value: 'VISIBLE', label: '표시', description: '리뷰를 공개합니다' },
  { value: 'HIDDEN', label: '숨김', description: '리뷰를 숨깁니다 (복구 가능)' },
  { value: 'DELETED', label: '삭제', description: '리뷰를 삭제합니다' },
]

export function ReviewStatusChangeDialog({
  review,
  isOpen,
  onClose,
  onConfirm,
}: ReviewStatusChangeDialogProps) {
  const [status, setStatus] = React.useState<ReviewStatus>('VISIBLE')
  const [reason, setReason] = React.useState('')
  const [isSubmitting, setIsSubmitting] = React.useState(false)

  React.useEffect(() => {
    if (review) {
      setStatus(review.status)
      setReason('')
    }
  }, [review])

  if (!isOpen || !review) return null

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault()
    setIsSubmitting(true)
    try {
      await onConfirm(review.id, status, reason || undefined)
      onClose()
    } finally {
      setIsSubmitting(false)
    }
  }

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center">
      <div className="fixed inset-0 bg-black/50" onClick={onClose} />
      <div className="relative bg-background rounded-lg shadow-lg w-full max-w-md p-6">
        <h2 className="text-xl font-semibold mb-4">리뷰 상태 변경</h2>

        <form onSubmit={handleSubmit} className="space-y-4">
          <div>
            <p className="text-sm text-muted-foreground mb-1">
              <strong>{review.userNickname}</strong>님의 리뷰
            </p>
            <p className="text-sm text-muted-foreground">
              {review.restaurantName} · ★ {review.rating.toFixed(1)}
            </p>
          </div>

          <div>
            <label className="block text-sm font-medium mb-2">새 상태</label>
            <div className="space-y-2">
              {statusOptions.map((option) => (
                <label
                  key={option.value}
                  className={`flex items-start gap-3 p-3 border rounded-lg cursor-pointer transition-colors ${
                    status === option.value ? 'border-primary bg-primary/5' : 'hover:bg-muted/50'
                  }`}
                >
                  <input
                    type="radio"
                    name="status"
                    value={option.value}
                    checked={status === option.value}
                    onChange={(e) => setStatus(e.target.value as ReviewStatus)}
                    className="mt-1"
                  />
                  <div>
                    <p className="font-medium">{option.label}</p>
                    <p className="text-sm text-muted-foreground">{option.description}</p>
                  </div>
                </label>
              ))}
            </div>
          </div>

          <div>
            <label className="block text-sm font-medium mb-2">
              사유 {status !== 'VISIBLE' && <span className="text-red-500">*</span>}
            </label>
            <textarea
              value={reason}
              onChange={(e) => setReason(e.target.value)}
              placeholder="상태 변경 사유를 입력하세요"
              className="w-full px-3 py-2 border rounded-md bg-background resize-none"
              rows={3}
              required={status !== 'VISIBLE'}
            />
          </div>

          <div className="flex gap-2 pt-4">
            <button
              type="submit"
              disabled={isSubmitting || (status !== 'VISIBLE' && !reason.trim())}
              className="flex-1 py-2 px-4 bg-primary text-primary-foreground rounded-md hover:bg-primary/90 disabled:opacity-50"
            >
              {isSubmitting ? '처리 중...' : '변경'}
            </button>
            <button
              type="button"
              onClick={onClose}
              className="py-2 px-4 border rounded-md hover:bg-muted"
            >
              취소
            </button>
          </div>
        </form>
      </div>
    </div>
  )
}
