'use client'

import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { Loader2 } from 'lucide-react'

import { Button } from '@/components/ui/button'
import { Label } from '@/components/ui/label'
import { Textarea } from '@/components/ui/textarea'
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from '@/components/ui/dialog'
import { reportFormSchema, type ReportFormInput } from '@/lib/validations/review'
import { REPORT_REASONS, type ReportFormData, type ReportReason } from '@/types/review'
import { cn } from '@/lib/utils'

export interface ReportModalProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  reviewId: number
  onSubmit?: (data: ReportFormData) => Promise<void>
}

export function ReportModal({ open, onOpenChange, reviewId, onSubmit }: ReportModalProps) {
  const {
    register,
    handleSubmit,
    watch,
    reset,
    formState: { errors, isSubmitting },
  } = useForm<ReportFormInput>({
    resolver: zodResolver(reportFormSchema),
    defaultValues: {
      reviewId,
      reason: undefined,
      detail: undefined,
    },
  })

  const selectedReason = watch('reason')

  const onFormSubmit = async (data: ReportFormInput) => {
    const submitData: ReportFormData = {
      reviewId: data.reviewId,
      reason: data.reason as ReportReason,
      detail: data.detail,
    }

    await onSubmit?.(submitData)
    handleClose()
  }

  const handleClose = () => {
    reset()
    onOpenChange(false)
  }

  return (
    <Dialog open={open} onOpenChange={handleClose}>
      <DialogContent className="sm:max-w-md">
        <DialogHeader>
          <DialogTitle>리뷰 신고</DialogTitle>
          <DialogDescription>
            부적절한 리뷰를 신고해 주세요. 검토 후 조치됩니다.
          </DialogDescription>
        </DialogHeader>

        <form onSubmit={handleSubmit(onFormSubmit)} className="space-y-4">
          <div className="space-y-3">
            <Label id="reason-label">신고 사유</Label>
            <div
              role="radiogroup"
              aria-labelledby="reason-label"
              aria-describedby={errors.reason ? 'reason-error' : undefined}
              className="space-y-2"
            >
              {(Object.keys(REPORT_REASONS) as ReportReason[]).map((key) => (
                <div key={key} className="flex items-center space-x-2">
                  <input
                    type="radio"
                    id={`reason-${key}`}
                    value={key}
                    {...register('reason')}
                    className={cn(
                      'h-4 w-4 border-input text-primary',
                      'focus:ring-2 focus:ring-ring focus:ring-offset-2'
                    )}
                    aria-label={REPORT_REASONS[key]}
                  />
                  <Label htmlFor={`reason-${key}`} className="font-normal cursor-pointer">
                    {REPORT_REASONS[key]}
                  </Label>
                </div>
              ))}
            </div>
            {errors.reason && (
              <p id="reason-error" className="text-sm text-destructive" role="alert">
                {errors.reason.message}
              </p>
            )}
          </div>

          {selectedReason === 'OTHER' && (
            <div className="space-y-2">
              <Label htmlFor="detail">상세 내용</Label>
              <Textarea
                id="detail"
                placeholder="신고 사유를 상세히 입력해주세요"
                className="min-h-[100px]"
                aria-label="상세 내용"
                aria-describedby={errors.detail ? 'detail-error' : undefined}
                {...register('detail')}
              />
              {errors.detail && (
                <p id="detail-error" className="text-sm text-destructive" role="alert">
                  {errors.detail.message}
                </p>
              )}
            </div>
          )}

          <DialogFooter className="gap-2 sm:gap-0">
            <Button type="button" variant="outline" onClick={handleClose}>
              취소
            </Button>
            <Button
              type="submit"
              variant="destructive"
              disabled={isSubmitting}
              className="focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-2"
            >
              {isSubmitting ? (
                <>
                  <Loader2 className="mr-2 h-4 w-4 animate-spin" aria-hidden="true" />
                  처리 중…
                </>
              ) : (
                '신고하기'
              )}
            </Button>
          </DialogFooter>
        </form>
      </DialogContent>
    </Dialog>
  )
}
