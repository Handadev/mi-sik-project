'use client'

import * as React from 'react'
import type { UserDetail, UserStatus } from '@/types/user'
import { cn } from '@/lib/utils'

interface UserDetailModalProps {
  user: UserDetail | null
  isOpen: boolean
  onClose: () => void
  onStatusChange?: (user: UserDetail) => void
}

const statusLabels: Record<UserStatus, string> = {
  ACTIVE: '활성',
  INACTIVE: '비활성',
  SUSPENDED: '정지',
}

const statusColors: Record<UserStatus, string> = {
  ACTIVE: 'bg-green-100 text-green-800',
  INACTIVE: 'bg-gray-100 text-gray-800',
  SUSPENDED: 'bg-red-100 text-red-800',
}

export function UserDetailModal({ user, isOpen, onClose, onStatusChange }: UserDetailModalProps) {
  if (!isOpen || !user) return null

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center">
      <div className="fixed inset-0 bg-black/50" onClick={onClose} />
      <div className="relative bg-background rounded-lg shadow-lg w-full max-w-md p-6">
        <button
          className="absolute top-4 right-4 text-muted-foreground hover:text-foreground"
          onClick={onClose}
          aria-label="닫기"
        >
          <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
          </svg>
        </button>

        <h2 className="text-xl font-semibold mb-4">사용자 상세 정보</h2>

        <div className="space-y-4">
          <div className="flex items-center gap-4">
            {user.profileImageUrl ? (
              <img
                src={user.profileImageUrl}
                alt={user.nickname}
                className="w-16 h-16 rounded-full object-cover"
              />
            ) : (
              <div className="w-16 h-16 rounded-full bg-muted flex items-center justify-center">
                <span className="text-2xl text-muted-foreground">
                  {user.nickname.charAt(0)}
                </span>
              </div>
            )}
            <div>
              <h3 className="text-lg font-medium">{user.nickname}</h3>
              <p className="text-sm text-muted-foreground">{user.email}</p>
            </div>
          </div>

          <div className="grid grid-cols-2 gap-4 py-4 border-t">
            <div>
              <p className="text-sm text-muted-foreground">상태</p>
              <span
                className={cn(
                  'inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium mt-1',
                  statusColors[user.status]
                )}
              >
                {statusLabels[user.status]}
              </span>
            </div>
            <div>
              <p className="text-sm text-muted-foreground">가입 방법</p>
              <p className="font-medium">{user.provider}</p>
            </div>
            <div>
              <p className="text-sm text-muted-foreground">리뷰 수</p>
              <p className="font-medium">{user.reviewCount ?? 0}개</p>
            </div>
            <div>
              <p className="text-sm text-muted-foreground">가입일</p>
              <p className="font-medium">
                {new Date(user.createdAt).toLocaleDateString('ko-KR')}
              </p>
            </div>
          </div>

          <div className="flex gap-2 pt-4 border-t">
            <button
              className="flex-1 py-2 px-4 bg-primary text-primary-foreground rounded-md hover:bg-primary/90"
              onClick={() => onStatusChange?.(user)}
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
