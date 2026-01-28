'use client'

import * as React from 'react'
import type { ReportDetail, ReportTargetType, ReportReason, ReportStatus } from '@/types/report'
import { cn } from '@/lib/utils'

interface ReportDetailModalProps {
  report: ReportDetail | null
  isOpen: boolean
  onClose: () => void
  onProcess?: (report: ReportDetail) => void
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

export function ReportDetailModal({
  report,
  isOpen,
  onClose,
  onProcess,
}: ReportDetailModalProps) {
  if (!isOpen || !report) return null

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

        <h2 className="text-xl font-semibold mb-4">신고 상세 정보</h2>

        <div className="space-y-4">
          <div className="grid grid-cols-2 gap-4 py-4 border-b">
            <div>
              <p className="text-sm text-muted-foreground">신고 ID</p>
              <p className="font-medium">{report.id}</p>
            </div>
            <div>
              <p className="text-sm text-muted-foreground">상태</p>
              <span
                className={cn(
                  'inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium mt-1',
                  statusColors[report.status]
                )}
              >
                {statusLabels[report.status]}
              </span>
            </div>
            <div>
              <p className="text-sm text-muted-foreground">신고자</p>
              <p className="font-medium">{report.reporterNickname || `사용자 #${report.reporterId}`}</p>
            </div>
            <div>
              <p className="text-sm text-muted-foreground">신고일</p>
              <p className="font-medium">
                {new Date(report.createdAt).toLocaleDateString('ko-KR')}
              </p>
            </div>
          </div>

          <div className="py-4 border-b">
            <p className="text-sm text-muted-foreground mb-2">신고 대상</p>
            <div className="bg-muted/30 rounded-lg p-3">
              <p className="text-xs text-muted-foreground mb-1">
                {targetTypeLabels[report.targetType]}
              </p>
              <p className="font-medium">{report.targetTitle || report.targetId}</p>
            </div>
          </div>

          <div className="py-4 border-b">
            <p className="text-sm text-muted-foreground mb-2">신고 사유</p>
            <p className="font-medium">{reasonLabels[report.reason]}</p>
            {report.description && (
              <p className="mt-2 text-sm whitespace-pre-wrap">{report.description}</p>
            )}
          </div>

          {report.status !== 'PENDING' && (
            <div className="py-4 border-b">
              <p className="text-sm text-muted-foreground mb-2">처리 정보</p>
              <div className="space-y-2">
                <div className="flex justify-between">
                  <span className="text-sm text-muted-foreground">처리자</span>
                  <span className="font-medium">{report.processedByName || `관리자 #${report.processedBy}`}</span>
                </div>
                <div className="flex justify-between">
                  <span className="text-sm text-muted-foreground">처리일</span>
                  <span className="font-medium">
                    {report.processedAt ? new Date(report.processedAt).toLocaleDateString('ko-KR') : '-'}
                  </span>
                </div>
                {report.resolutionNote && (
                  <div>
                    <p className="text-sm text-muted-foreground mb-1">처리 메모</p>
                    <p className="text-sm whitespace-pre-wrap">{report.resolutionNote}</p>
                  </div>
                )}
              </div>
            </div>
          )}

          <div className="flex gap-2 pt-4">
            {report.status === 'PENDING' && (
              <button
                className="flex-1 py-2 px-4 bg-primary text-primary-foreground rounded-md hover:bg-primary/90"
                onClick={() => onProcess?.(report)}
              >
                처리하기
              </button>
            )}
            <button
              className={cn(
                'py-2 px-4 border rounded-md hover:bg-muted',
                report.status === 'PENDING' ? '' : 'flex-1'
              )}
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
