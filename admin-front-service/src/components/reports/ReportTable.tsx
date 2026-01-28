'use client'

import * as React from 'react'
import type { Report, ReportTargetType, ReportReason, ReportStatus } from '@/types/report'
import { cn } from '@/lib/utils'

interface ReportTableProps {
  reports: Report[]
  isLoading?: boolean
  onRowClick?: (report: Report) => void
  onProcess?: (report: Report) => void
}

const targetTypeLabels: Record<ReportTargetType, string> = {
  REVIEW: '리뷰',
  RESTAURANT: '레스토랑',
  USER: '사용자',
}

const reasonLabels: Record<ReportReason, string> = {
  SPAM: '스팸',
  INAPPROPRIATE: '부적절한 내용',
  FALSE_INFO: '허위 정보',
  OTHER: '기타',
}

const statusLabels: Record<ReportStatus, string> = {
  PENDING: '대기',
  RESOLVED: '처리됨',
  REJECTED: '기각',
}

const statusColors: Record<ReportStatus, string> = {
  PENDING: 'bg-yellow-100 text-yellow-800',
  RESOLVED: 'bg-green-100 text-green-800',
  REJECTED: 'bg-gray-100 text-gray-800',
}

export function ReportTable({
  reports,
  isLoading,
  onRowClick,
  onProcess,
}: ReportTableProps) {
  if (isLoading) {
    return <ReportTableSkeleton />
  }

  if (reports.length === 0) {
    return (
      <div className="text-center py-12 text-muted-foreground">
        신고가 없습니다.
      </div>
    )
  }

  return (
    <div className="overflow-x-auto">
      <table className="w-full text-sm">
        <thead className="bg-muted/50">
          <tr>
            <th className="px-4 py-3 text-left font-medium">ID</th>
            <th className="px-4 py-3 text-left font-medium">신고자</th>
            <th className="px-4 py-3 text-left font-medium">대상</th>
            <th className="px-4 py-3 text-left font-medium">사유</th>
            <th className="px-4 py-3 text-left font-medium">상태</th>
            <th className="px-4 py-3 text-left font-medium">신고일</th>
            <th className="px-4 py-3 text-left font-medium">작업</th>
          </tr>
        </thead>
        <tbody className="divide-y">
          {reports.map((report) => (
            <tr
              key={report.id}
              className="hover:bg-muted/30 cursor-pointer"
              onClick={() => onRowClick?.(report)}
            >
              <td className="px-4 py-3">{report.id}</td>
              <td className="px-4 py-3">{report.reporterNickname || `사용자 #${report.reporterId}`}</td>
              <td className="px-4 py-3">
                <span className="flex flex-col">
                  <span className="text-xs text-muted-foreground">
                    {targetTypeLabels[report.targetType]}
                  </span>
                  <span className="truncate max-w-[150px]">
                    {report.targetTitle || report.targetId}
                  </span>
                </span>
              </td>
              <td className="px-4 py-3">{reasonLabels[report.reason]}</td>
              <td className="px-4 py-3">
                <span
                  className={cn(
                    'inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium',
                    statusColors[report.status]
                  )}
                >
                  {statusLabels[report.status]}
                </span>
              </td>
              <td className="px-4 py-3">
                {new Date(report.createdAt).toLocaleDateString('ko-KR')}
              </td>
              <td className="px-4 py-3">
                {report.status === 'PENDING' && (
                  <button
                    className="text-blue-600 hover:text-blue-800 text-sm"
                    onClick={(e) => {
                      e.stopPropagation()
                      onProcess?.(report)
                    }}
                  >
                    처리하기
                  </button>
                )}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}

function ReportTableSkeleton() {
  return (
    <div className="space-y-3">
      {Array.from({ length: 5 }).map((_, i) => (
        <div key={i} className="h-12 bg-muted/50 rounded animate-pulse" />
      ))}
    </div>
  )
}
