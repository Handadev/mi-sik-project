'use client'

import * as React from 'react'
import type { Restaurant, RestaurantStatus } from '@/types/restaurant'

interface RestaurantStatusChangeDialogProps {
  restaurant: Restaurant | null
  isOpen: boolean
  onClose: () => void
  onConfirm: (restaurantId: string, status: RestaurantStatus, reason?: string) => Promise<void>
}

const statusOptions: { value: RestaurantStatus; label: string }[] = [
  { value: 'ACTIVE', label: '활성' },
  { value: 'INACTIVE', label: '비활성' },
  { value: 'PENDING', label: '대기' },
  { value: 'REJECTED', label: '거부' },
]

export function RestaurantStatusChangeDialog({
  restaurant,
  isOpen,
  onClose,
  onConfirm,
}: RestaurantStatusChangeDialogProps) {
  const [status, setStatus] = React.useState<RestaurantStatus>('ACTIVE')
  const [reason, setReason] = React.useState('')
  const [isSubmitting, setIsSubmitting] = React.useState(false)

  React.useEffect(() => {
    if (restaurant) {
      setStatus(restaurant.status)
      setReason('')
    }
  }, [restaurant])

  if (!isOpen || !restaurant) return null

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault()
    setIsSubmitting(true)
    try {
      await onConfirm(restaurant.id, status, reason || undefined)
      onClose()
    } finally {
      setIsSubmitting(false)
    }
  }

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center">
      <div className="fixed inset-0 bg-black/50" onClick={onClose} />
      <div className="relative bg-background rounded-lg shadow-lg w-full max-w-md p-6">
        <h2 className="text-xl font-semibold mb-4">레스토랑 상태 변경</h2>

        <form onSubmit={handleSubmit} className="space-y-4">
          <div>
            <p className="text-sm text-muted-foreground mb-2">
              <strong>{restaurant.name}</strong> ({restaurant.category})
            </p>
          </div>

          <div>
            <label className="block text-sm font-medium mb-2">새 상태</label>
            <select
              value={status}
              onChange={(e) => setStatus(e.target.value as RestaurantStatus)}
              className="w-full px-3 py-2 border rounded-md bg-background"
            >
              {statusOptions.map((option) => (
                <option key={option.value} value={option.value}>
                  {option.label}
                </option>
              ))}
            </select>
          </div>

          <div>
            <label className="block text-sm font-medium mb-2">사유 (선택)</label>
            <textarea
              value={reason}
              onChange={(e) => setReason(e.target.value)}
              placeholder="상태 변경 사유를 입력하세요"
              className="w-full px-3 py-2 border rounded-md bg-background resize-none"
              rows={3}
            />
          </div>

          <div className="flex gap-2 pt-4">
            <button
              type="submit"
              disabled={isSubmitting}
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
