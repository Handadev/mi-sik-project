'use client'

import * as React from 'react'
import { useAuthStore } from '@/lib/stores/authStore'
import { getReports, getReportById, processReport } from '@/lib/api/reports'
import { ReportTable } from '@/components/reports/ReportTable'
import { ReportDetailModal } from '@/components/reports/ReportDetailModal'
import { ReportProcessDialog } from '@/components/reports/ReportProcessDialog'
import type { Report, ReportDetail, PageInfo } from '@/types/report'
import { Button } from '@/components/ui/button'
import { RefreshCw } from 'lucide-react'
import { toast } from 'sonner'

export default function ReportsPage() {
  const { accessToken } = useAuthStore()

  const [reports, setReports] = React.useState<Report[]>([])
  const [pageInfo, setPageInfo] = React.useState<PageInfo | null>(null)
  const [isLoading, setIsLoading] = React.useState(true)
  const [error, setError] = React.useState<string | null>(null)

  const [statusFilter, setStatusFilter] = React.useState<string>('')
  const [targetTypeFilter, setTargetTypeFilter] = React.useState<string>('')
  const [currentPage, setCurrentPage] = React.useState(0)

  const [selectedReport, setSelectedReport] = React.useState<ReportDetail | null>(null)
  const [isDetailOpen, setIsDetailOpen] = React.useState(false)
  const [processReportItem, setProcessReportItem] = React.useState<Report | null>(null)
  const [isProcessOpen, setIsProcessOpen] = React.useState(false)

  const fetchReports = React.useCallback(async () => {
    if (!accessToken) return

    setIsLoading(true)
    setError(null)

    try {
      const response = await getReports(
        {
          page: currentPage,
          size: 20,
          status: statusFilter || undefined,
          targetType: targetTypeFilter || undefined,
        },
        accessToken
      )

      if (response.success && response.data) {
        setReports(response.data.reports)
        setPageInfo(response.data.pageInfo)
      } else {
        setError(response.message || '신고 목록을 불러오는데 실패했습니다')
      }
    } catch (err) {
      setError('신고 목록을 불러오는데 실패했습니다')
    } finally {
      setIsLoading(false)
    }
  }, [accessToken, currentPage, statusFilter, targetTypeFilter])

  React.useEffect(() => {
    fetchReports()
  }, [fetchReports])

  const handleRowClick = async (report: Report) => {
    if (!accessToken) return

    try {
      const response = await getReportById(report.id, accessToken)
      if (response.success && response.data) {
        setSelectedReport(response.data)
        setIsDetailOpen(true)
      } else {
        toast.error(response.message || '신고 정보를 불러오는데 실패했습니다')
      }
    } catch (err) {
      toast.error('신고 정보를 불러오는데 실패했습니다')
    }
  }

  const handleProcessClick = (report: Report) => {
    setProcessReportItem(report)
    setIsProcessOpen(true)
  }

  const handleProcess = async (
    reportId: number,
    status: 'RESOLVED' | 'REJECTED',
    resolutionNote?: string
  ) => {
    if (!accessToken) return

    try {
      const response = await processReport(reportId, { status, resolutionNote }, accessToken)
      if (response.success) {
        toast.success(status === 'RESOLVED' ? '신고가 처리되었습니다' : '신고가 기각되었습니다')
        fetchReports()
      } else {
        toast.error(response.message || '처리에 실패했습니다')
      }
    } catch (err) {
      toast.error('처리에 실패했습니다')
    }
  }

  return (
    <main className="flex-1 space-y-6 p-6">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold">신고 관리</h1>
        <Button onClick={fetchReports} variant="outline" size="sm">
          <RefreshCw className="mr-2 h-4 w-4" />
          새로고침
        </Button>
      </div>

      <div className="flex items-center gap-4">
        <select
          value={statusFilter}
          onChange={(e) => {
            setStatusFilter(e.target.value)
            setCurrentPage(0)
          }}
          className="px-3 py-2 border rounded-md bg-background"
        >
          <option value="">전체 상태</option>
          <option value="PENDING">대기</option>
          <option value="RESOLVED">처리됨</option>
          <option value="REJECTED">기각</option>
        </select>

        <select
          value={targetTypeFilter}
          onChange={(e) => {
            setTargetTypeFilter(e.target.value)
            setCurrentPage(0)
          }}
          className="px-3 py-2 border rounded-md bg-background"
        >
          <option value="">전체 대상</option>
          <option value="REVIEW">리뷰</option>
          <option value="RESTAURANT">레스토랑</option>
          <option value="USER">사용자</option>
        </select>
      </div>

      {error && (
        <div className="flex flex-col items-center justify-center py-12 text-center">
          <p className="text-muted-foreground mb-4">{error}</p>
          <Button onClick={fetchReports} variant="outline">
            <RefreshCw className="mr-2 h-4 w-4" />
            다시 시도
          </Button>
        </div>
      )}

      {!error && (
        <div className="rounded-lg border bg-card">
          <ReportTable
            reports={reports}
            isLoading={isLoading}
            onRowClick={handleRowClick}
            onProcess={handleProcessClick}
          />

          {pageInfo && pageInfo.totalPages > 1 && (
            <div className="flex items-center justify-between px-4 py-3 border-t">
              <p className="text-sm text-muted-foreground">
                총 {pageInfo.totalElements}건 중 {currentPage * 20 + 1}-
                {Math.min((currentPage + 1) * 20, pageInfo.totalElements)}건 표시
              </p>
              <div className="flex gap-2">
                <Button
                  variant="outline"
                  size="sm"
                  disabled={!pageInfo.hasPrevious}
                  onClick={() => setCurrentPage((p) => p - 1)}
                >
                  이전
                </Button>
                <span className="flex items-center px-3 text-sm">
                  {currentPage + 1} / {pageInfo.totalPages}
                </span>
                <Button
                  variant="outline"
                  size="sm"
                  disabled={!pageInfo.hasNext}
                  onClick={() => setCurrentPage((p) => p + 1)}
                >
                  다음
                </Button>
              </div>
            </div>
          )}
        </div>
      )}

      <ReportDetailModal
        report={selectedReport}
        isOpen={isDetailOpen}
        onClose={() => {
          setIsDetailOpen(false)
          setSelectedReport(null)
        }}
        onProcess={(report) => {
          setIsDetailOpen(false)
          setProcessReportItem(report)
          setIsProcessOpen(true)
        }}
      />

      <ReportProcessDialog
        report={processReportItem}
        isOpen={isProcessOpen}
        onClose={() => {
          setIsProcessOpen(false)
          setProcessReportItem(null)
        }}
        onConfirm={handleProcess}
      />
    </main>
  )
}
