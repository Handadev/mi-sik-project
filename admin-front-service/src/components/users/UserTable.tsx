'use client'

import * as React from 'react'
import type { User, UserStatus } from '@/types/user'
import { cn } from '@/lib/utils'

interface UserTableProps {
  users: User[]
  isLoading?: boolean
  onRowClick?: (user: User) => void
  onStatusChange?: (user: User) => void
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

const providerLabels: Record<string, string> = {
  EMAIL: '이메일',
  GOOGLE: 'Google',
  KAKAO: '카카오',
}

export function UserTable({ users, isLoading, onRowClick, onStatusChange }: UserTableProps) {
  if (isLoading) {
    return <UserTableSkeleton />
  }

  if (users.length === 0) {
    return (
      <div className="text-center py-12 text-muted-foreground">
        사용자가 없습니다.
      </div>
    )
  }

  return (
    <div className="overflow-x-auto">
      <table className="w-full text-sm">
        <thead className="bg-muted/50">
          <tr>
            <th className="px-4 py-3 text-left font-medium">ID</th>
            <th className="px-4 py-3 text-left font-medium">이메일</th>
            <th className="px-4 py-3 text-left font-medium">닉네임</th>
            <th className="px-4 py-3 text-left font-medium">가입 방법</th>
            <th className="px-4 py-3 text-left font-medium">상태</th>
            <th className="px-4 py-3 text-left font-medium">가입일</th>
            <th className="px-4 py-3 text-left font-medium">작업</th>
          </tr>
        </thead>
        <tbody className="divide-y">
          {users.map((user) => (
            <tr
              key={user.id}
              className="hover:bg-muted/30 cursor-pointer"
              onClick={() => onRowClick?.(user)}
            >
              <td className="px-4 py-3">{user.id}</td>
              <td className="px-4 py-3">{user.email}</td>
              <td className="px-4 py-3">{user.nickname}</td>
              <td className="px-4 py-3">{providerLabels[user.provider] || user.provider}</td>
              <td className="px-4 py-3">
                <span
                  className={cn(
                    'inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium',
                    statusColors[user.status]
                  )}
                >
                  {statusLabels[user.status]}
                </span>
              </td>
              <td className="px-4 py-3">
                {new Date(user.createdAt).toLocaleDateString('ko-KR')}
              </td>
              <td className="px-4 py-3">
                <button
                  className="text-blue-600 hover:text-blue-800 text-sm"
                  onClick={(e) => {
                    e.stopPropagation()
                    onStatusChange?.(user)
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

function UserTableSkeleton() {
  return (
    <div className="space-y-3">
      {Array.from({ length: 5 }).map((_, i) => (
        <div key={i} className="h-12 bg-muted/50 rounded animate-pulse" />
      ))}
    </div>
  )
}
