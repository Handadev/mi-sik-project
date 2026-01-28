'use client'

import * as React from 'react'
import { useAuthStore } from '@/lib/stores/authStore'
import { getReviews, getReviewById, updateReviewStatus } from '@/lib/api/reviews'
import { ReviewTable } from '@/components/reviews/ReviewTable'
import { ReviewDetailModal } from '@/components/reviews/ReviewDetailModal'
import { ReviewStatusChangeDialog } from '@/components/reviews/ReviewStatusChangeDialog'
import type { Review, ReviewDetail, ReviewStatus, PageInfo } from '@/types/review'
import { Button } from '@/components/ui/button'
import { RefreshCw } from 'lucide-react'
import { toast } from 'sonner'

export default function ReviewsPage() {
  const { accessToken } = useAuthStore()

  const [reviews, setReviews] = React.useState<Review[]>([])
  const [pageInfo, setPageInfo] = React.useState<PageInfo | null>(null)
  const [isLoading, setIsLoading] = React.useState(true)
  const [error, setError] = React.useState<string | null>(null)

  const [statusFilter, setStatusFilter] = React.useState<string>('')
  const [currentPage, setCurrentPage] = React.useState(0)

  const [selectedReview, setSelectedReview] = React.useState<ReviewDetail | null>(null)
  const [isDetailOpen, setIsDetailOpen] = React.useState(false)
  const [statusChangeReview, setStatusChangeReview] = React.useState<Review | null>(null)
  const [isStatusChangeOpen, setIsStatusChangeOpen] = React.useState(false)

  const fetchReviews = React.useCallback(async () => {
    if (!accessToken) return

    setIsLoading(true)
    setError(null)

    try {
      const response = await getReviews(
        {
          page: currentPage,
          size: 20,
          status: statusFilter || undefined,
        },
        accessToken
      )

      if (response.success && response.data) {
        setReviews(response.data.reviews)
        setPageInfo(response.data.pageInfo)
      } else {
        setError(response.message || '리뷰 목록을 불러오는데 실패했습니다')
      }
    } catch (err) {
      setError('리뷰 목록을 불러오는데 실패했습니다')
    } finally {
      setIsLoading(false)
    }
  }, [accessToken, currentPage, statusFilter])

  React.useEffect(() => {
    fetchReviews()
  }, [fetchReviews])

  const handleRowClick = async (review: Review) => {
    if (!accessToken) return

    try {
      const response = await getReviewById(review.id, accessToken)
      if (response.success && response.data) {
        setSelectedReview(response.data)
        setIsDetailOpen(true)
      } else {
        toast.error(response.message || '리뷰 정보를 불러오는데 실패했습니다')
      }
    } catch (err) {
      toast.error('리뷰 정보를 불러오는데 실패했습니다')
    }
  }

  const handleStatusChangeClick = (review: Review) => {
    setStatusChangeReview(review)
    setIsStatusChangeOpen(true)
  }

  const handleStatusChange = async (reviewId: string, status: ReviewStatus, reason?: string) => {
    if (!accessToken) return

    try {
      const response = await updateReviewStatus(reviewId, { status, reason }, accessToken)
      if (response.success) {
        toast.success('리뷰 상태가 변경되었습니다')
        fetchReviews()
      } else {
        toast.error(response.message || '상태 변경에 실패했습니다')
      }
    } catch (err) {
      toast.error('상태 변경에 실패했습니다')
    }
  }

  return (
    <main className="flex-1 space-y-6 p-6">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold">리뷰 관리</h1>
        <Button onClick={fetchReviews} variant="outline" size="sm">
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
          <option value="VISIBLE">표시</option>
          <option value="HIDDEN">숨김</option>
          <option value="DELETED">삭제됨</option>
        </select>
      </div>

      {error && (
        <div className="flex flex-col items-center justify-center py-12 text-center">
          <p className="text-muted-foreground mb-4">{error}</p>
          <Button onClick={fetchReviews} variant="outline">
            <RefreshCw className="mr-2 h-4 w-4" />
            다시 시도
          </Button>
        </div>
      )}

      {!error && (
        <div className="rounded-lg border bg-card">
          <ReviewTable
            reviews={reviews}
            isLoading={isLoading}
            onRowClick={handleRowClick}
            onStatusChange={handleStatusChangeClick}
          />

          {pageInfo && pageInfo.totalPages > 1 && (
            <div className="flex items-center justify-between px-4 py-3 border-t">
              <p className="text-sm text-muted-foreground">
                총 {pageInfo.totalElements}개 중 {currentPage * 20 + 1}-
                {Math.min((currentPage + 1) * 20, pageInfo.totalElements)}개 표시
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

      <ReviewDetailModal
        review={selectedReview}
        isOpen={isDetailOpen}
        onClose={() => {
          setIsDetailOpen(false)
          setSelectedReview(null)
        }}
        onStatusChange={(review) => {
          setIsDetailOpen(false)
          setStatusChangeReview(review)
          setIsStatusChangeOpen(true)
        }}
      />

      <ReviewStatusChangeDialog
        review={statusChangeReview}
        isOpen={isStatusChangeOpen}
        onClose={() => {
          setIsStatusChangeOpen(false)
          setStatusChangeReview(null)
        }}
        onConfirm={handleStatusChange}
      />
    </main>
  )
}
