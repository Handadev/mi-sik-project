'use client'

import { useState } from 'react'
import dynamic from 'next/dynamic'
import Image from 'next/image'
import { useRouter } from 'next/navigation'
import { ArrowLeft, Star, ThumbsUp, MoreVertical, Pencil, Trash2, Flag } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { Avatar, AvatarImage, AvatarFallback } from '@/components/ui/avatar'
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuTrigger,
} from '@/components/ui/dropdown-menu'
import {
  AlertDialog,
  AlertDialogAction,
  AlertDialogCancel,
  AlertDialogContent,
  AlertDialogDescription,
  AlertDialogFooter,
  AlertDialogHeader,
  AlertDialogTitle,
} from '@/components/ui/alert-dialog'
import { cn } from '@/lib/utils'
import { formatDate } from '@/lib/utils/format'
import type { Review, ReportFormData } from '@/types/review'
import { RATING_LABELS } from '@/types/review'

// Lazy load ReportModal for bundle optimization
const ReportModal = dynamic(
  () => import('@/components/review/ReportModal').then((mod) => ({ default: mod.ReportModal })),
  { ssr: false }
)

interface ReviewDetailClientProps {
  review: Review
}

// Mock에서는 userId === 1 을 현재 로그인한 사용자로 간주
const CURRENT_USER_ID = 1

export function ReviewDetailClient({ review }: ReviewDetailClientProps) {
  const router = useRouter()
  const [isLiked, setIsLiked] = useState(review.isLiked)
  const [likeCount, setLikeCount] = useState(review.likeCount)
  const [showDeleteDialog, setShowDeleteDialog] = useState(false)
  const [showReportModal, setShowReportModal] = useState(false)

  const isOwner = review.userId === CURRENT_USER_ID

  const handleBack = () => {
    router.back()
  }

  const handleLikeClick = () => {
    setIsLiked((prev) => !prev)
    setLikeCount((prev) => (isLiked ? prev - 1 : prev + 1))
  }

  const handleEdit = () => {
    // TODO: 리뷰 수정 페이지로 이동
    router.push(`/reviews/${review.id}/edit`)
  }

  const handleDelete = () => {
    setShowDeleteDialog(true)
  }

  const confirmDelete = () => {
    // TODO: 실제 삭제 API 호출
    setShowDeleteDialog(false)
    router.push(`/restaurants/${review.restaurantId}`)
  }

  const handleReport = () => {
    setShowReportModal(true)
  }

  const handleReportSubmit = async (data: ReportFormData) => {
    // TODO: 실제 신고 API 호출
    console.log('Report submitted:', data)
    // 성공 시 토스트 메시지 표시 가능
  }

  return (
    <main className="min-h-screen bg-background">
      {/* 헤더 */}
      <header className="sticky top-0 z-10 flex items-center justify-between border-b bg-background px-4 py-3">
        <Button variant="ghost" size="icon" onClick={handleBack} aria-label="뒤로 가기">
          <ArrowLeft className="h-5 w-5" />
        </Button>
        <h1 className="text-lg font-semibold">리뷰 상세</h1>
        <DropdownMenu>
          <DropdownMenuTrigger asChild>
            <Button variant="ghost" size="icon" aria-label="더보기 메뉴">
              <MoreVertical className="h-5 w-5" />
            </Button>
          </DropdownMenuTrigger>
          <DropdownMenuContent align="end">
            <DropdownMenuItem onClick={handleReport}>
              <Flag className="mr-2 h-4 w-4" />
              신고하기
            </DropdownMenuItem>
          </DropdownMenuContent>
        </DropdownMenu>
      </header>

      <article className="mx-auto max-w-2xl p-4">
        {/* 사용자 정보 + 별점 */}
        <div className="flex items-start gap-4">
          <Avatar className="h-12 w-12">
            {review.user.profileImage ? (
              <AvatarImage
                src={review.user.profileImage}
                alt={`${review.user.nickname} 프로필`}
              />
            ) : null}
            <AvatarFallback className="text-lg">{review.user.nickname.charAt(0)}</AvatarFallback>
          </Avatar>
          <div className="flex-1">
            <p className="font-medium">{review.user.nickname}</p>
            {/* 큰 별점 */}
            <div className="mt-1 flex items-center gap-1" aria-label={`평점 ${review.rating}점`}>
              {Array.from({ length: 5 }).map((_, index) => (
                <Star
                  key={index}
                  className={cn(
                    'h-5 w-5',
                    index < review.rating
                      ? 'fill-yellow-400 text-yellow-400'
                      : 'fill-muted text-muted'
                  )}
                  aria-hidden="true"
                />
              ))}
              <span className="ml-2 text-sm text-muted-foreground">
                {RATING_LABELS[review.rating]}
              </span>
            </div>
          </div>
        </div>

        {/* 리뷰 내용 (전체 표시, line-clamp 없음) */}
        <p className="mt-4 whitespace-pre-wrap text-foreground">{review.content}</p>

        {/* 이미지 갤러리 */}
        {review.images.length > 0 && (
          <div className="mt-4 grid gap-2 grid-cols-1 sm:grid-cols-2 lg:grid-cols-3">
            {review.images.map((imageUrl, index) => (
              <div
                key={index}
                className="relative aspect-[4/3] overflow-hidden rounded-lg bg-muted"
              >
                <Image
                  src={imageUrl}
                  alt={`리뷰 이미지 ${index + 1}`}
                  fill
                  sizes="(max-width: 640px) 100vw, (max-width: 1024px) 50vw, 33vw"
                  className="object-cover"
                />
              </div>
            ))}
          </div>
        )}

        {/* 메타 정보 */}
        <div className="mt-6 flex flex-wrap items-center gap-4 text-sm text-muted-foreground">
          {review.visitDate && <span>방문: {formatDate(review.visitDate)}</span>}
          <span>작성: {formatDate(review.createdAt)}</span>
        </div>

        {/* 액션 버튼 */}
        <div className="mt-6 flex items-center justify-between border-t pt-4">
          <Button
            variant="ghost"
            className={cn('gap-2', isLiked && 'text-primary')}
            onClick={handleLikeClick}
            aria-label="좋아요"
            aria-pressed={isLiked}
          >
            <ThumbsUp className={cn('h-5 w-5', isLiked && 'fill-current')} aria-hidden="true" />
            <span>{likeCount}</span>
          </Button>

          {/* 작성자만 수정/삭제 버튼 표시 */}
          {isOwner && (
            <div className="flex gap-2">
              <Button variant="outline" size="sm" onClick={handleEdit} aria-label="수정하기">
                <Pencil className="mr-1 h-4 w-4" />
                수정
              </Button>
              <Button
                variant="outline"
                size="sm"
                onClick={handleDelete}
                className="text-destructive hover:text-destructive"
                aria-label="삭제하기"
              >
                <Trash2 className="mr-1 h-4 w-4" />
                삭제
              </Button>
            </div>
          )}
        </div>
      </article>

      {/* 삭제 확인 다이얼로그 */}
      <AlertDialog open={showDeleteDialog} onOpenChange={setShowDeleteDialog}>
        <AlertDialogContent>
          <AlertDialogHeader>
            <AlertDialogTitle>리뷰를 삭제하시겠습니까?</AlertDialogTitle>
            <AlertDialogDescription>
              삭제된 리뷰는 복구할 수 없습니다. 정말 삭제하시겠습니까?
            </AlertDialogDescription>
          </AlertDialogHeader>
          <AlertDialogFooter>
            <AlertDialogCancel>취소</AlertDialogCancel>
            <AlertDialogAction onClick={confirmDelete} className="bg-destructive text-destructive-foreground hover:bg-destructive/90">
              삭제
            </AlertDialogAction>
          </AlertDialogFooter>
        </AlertDialogContent>
      </AlertDialog>

      {/* 신고 모달 */}
      <ReportModal
        open={showReportModal}
        onOpenChange={setShowReportModal}
        reviewId={review.id}
        onSubmit={handleReportSubmit}
      />
    </main>
  )
}
