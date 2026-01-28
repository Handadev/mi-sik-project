'use client'

import * as React from 'react'
import type { Report, ReportTargetType, ReportReason } from '@/types/report'

interface ReportProcessDialogProps {
  report: Report | null
  isOpen: boolean
  onClose: () => void
  onConfirm: (reportId: number, status: 'RESOLVED' | 'REJECTED', resolutionNote?: string) => Promise<void>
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

export function ReportProcessDialog({
  report,
  isOpen,
  onClose,
  onConfirm,
}: ReportProcessDialogProps) {
  const [action, setAction] = React.useState<'RESOLVED' | 'REJECTED'>('RESOLVED')
  const [resolutionNote, setResolutionNote] = React.useState('')
  const [isSubmitting, setIsSubmitting] = React.useState(false)

  React.useEffect(() => {
    if (report) {
      setAction('RESOLVED')
      setResolutionNote('')
    }
  }, [report])

  if (!isOpen || !report) return null

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault()
    setIsSubmitting(true)
    try {
      await onConfirm(report.id, action, resolutionNote || undefined)
      onClose()
    } finally {
      setIsSubmitting(false)
    }
  }

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center">
      <div className="fixed inset-0 bg-black/50" onClick={onClose} />
      <div className="relative bg-background rounded-lg shadow-lg w-full max-w-md p-6">
        <h2 className="text-xl font-semibold mb-4">신고 처리</h2>

        <form onSubmit={handleSubmit} className="space-y-4">
          <div className="bg-muted/30 rounded-lg p-3">
            <p className="text-xs text-muted-foreground mb-1">
              {targetTypeLabels[report.targetType]} 신고
            </p>
            <p className="font-medium text-sm">{report.targetTitle || report.targetId}</p>
            <p className="text-xs text-muted-foreground mt-1">
              사유: {reasonLabels[report.reason]}
            </p>
          </div>

          <div>
            <label className="block text-sm font-medium mb-2">처리 방법</label>
            <div className="space-y-2">
              <label
                className={`flex items-start gap-3 p-3 border rounded-lg cursor-pointer transition-colors ${
                  action === 'RESOLVED' ? 'border-primary bg-primary/5' : 'hover:bg-muted/50'
                }`}
              >
                <input
                  type="radio"
                  name="action"
                  value="RESOLVED"
                  checked={action === 'RESOLVED'}
                  onChange={() => setAction('RESOLVED')}
                  className="mt-1"
                />
                <div>
                  <p className="font-medium">처리 (승인)</p>
                  <p className="text-sm text-muted-foreground">
                    신고를 승인하고 해당 콘텐츠에 조치를 취합니다
                  </p>
                </div>
              </label>
              <label
                className={`flex items-start gap-3 p-3 border rounded-lg cursor-pointer transition-colors ${
                  action === 'REJECTED' ? 'border-primary bg-primary/5' : 'hover:bg-muted/50'
                }`}
              >
                <input
                  type="radio"
                  name="action"
                  value="REJECTED"
                  checked={action === 'REJECTED'}
                  onChange={() => setAction('REJECTED')}
                  className="mt-1"
                />
                <div>
                  <p className="font-medium">기각</p>
                  <p className="text-sm text-muted-foreground">
                    신고를 기각합니다 (콘텐츠에 문제가 없음)
                  </p>
                </div>
              </label>
            </div>
          </div>

          <div>
            <label className="block text-sm font-medium mb-2">
              처리 메모 <span className="text-muted-foreground">(선택)</span>
            </label>
            <textarea
              value={resolutionNote}
              onChange={(e) => setResolutionNote(e.target.value)}
              placeholder="처리 사유나 메모를 입력하세요"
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
              {isSubmitting ? '처리 중...' : action === 'RESOLVED' ? '처리 완료' : '기각'}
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
