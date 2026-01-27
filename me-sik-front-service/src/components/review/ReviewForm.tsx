'use client'

import { useState } from 'react'
import { useForm, Controller } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { Loader2, ImagePlus } from 'lucide-react'

import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { Textarea } from '@/components/ui/textarea'
import { Label } from '@/components/ui/label'
import { FormError } from '@/components/auth/FormError'
import { RatingInput } from '@/components/review/RatingInput'
import { reviewFormSchema, type ReviewFormInput } from '@/lib/validations/review'
import type { ReviewFormData } from '@/types/review'

interface ReviewFormProps {
  restaurantId: string
  restaurantName?: string
  onSubmit: (data: ReviewFormData) => Promise<void>
  onCancel?: () => void
  isSubmitting?: boolean
}

export function ReviewForm({
  restaurantId,
  restaurantName,
  onSubmit,
  onCancel,
  isSubmitting = false,
}: ReviewFormProps) {
  const [contentLength, setContentLength] = useState(0)

  const {
    register,
    handleSubmit,
    control,
    formState: { errors },
    watch,
  } = useForm<ReviewFormInput>({
    resolver: zodResolver(reviewFormSchema),
    defaultValues: {
      rating: 0,
      content: '',
      visitDate: '',
      images: [],
    },
  })

  const handleFormSubmit = async (data: ReviewFormInput) => {
    const formData: ReviewFormData = {
      rating: data.rating,
      content: data.content,
      visitDate: data.visitDate || undefined,
      images: data.images,
    }
    await onSubmit(formData)
  }

  const handleContentChange = (e: React.ChangeEvent<HTMLTextAreaElement>) => {
    setContentLength(e.target.value.length)
  }

  return (
    <form onSubmit={handleSubmit(handleFormSubmit)} className="space-y-6">
      {restaurantName && (
        <div className="text-lg font-semibold">{restaurantName}</div>
      )}

      {/* 별점 입력 */}
      <div className="space-y-2">
        <Label>별점</Label>
        <Controller
          name="rating"
          control={control}
          render={({ field }) => (
            <RatingInput
              value={field.value}
              onChange={field.onChange}
              disabled={isSubmitting}
              showLabel={true}
            />
          )}
        />
        <FormError message={errors.rating?.message} />
      </div>

      {/* 리뷰 내용 */}
      <div className="space-y-2">
        <Label htmlFor="content">리뷰 내용</Label>
        <Textarea
          id="content"
          placeholder="음식, 서비스, 분위기 등 방문 경험을 자세히 적어주세요. (10자 이상)"
          rows={5}
          disabled={isSubmitting}
          {...register('content', {
            onChange: handleContentChange,
          })}
          aria-invalid={!!errors.content}
        />
        <div className="flex justify-between text-sm">
          <FormError message={errors.content?.message} />
          <span className="text-muted-foreground ml-auto">
            {contentLength}/1000
          </span>
        </div>
      </div>

      {/* 방문일 */}
      <div className="space-y-2">
        <Label htmlFor="visitDate">방문일</Label>
        <Input
          id="visitDate"
          type="date"
          disabled={isSubmitting}
          {...register('visitDate')}
        />
        <FormError message={errors.visitDate?.message} />
      </div>

      {/* 이미지 업로드 (placeholder) */}
      <div className="space-y-2">
        <Label>이미지 업로드</Label>
        <div className="border-2 border-dashed border-gray-300 rounded-lg p-6 text-center">
          <ImagePlus className="h-10 w-10 mx-auto text-gray-400 mb-2" aria-hidden="true" />
          <p className="text-sm text-muted-foreground">
            이미지를 드래그하거나 클릭하여 업로드 (최대 5장)
          </p>
          <p className="text-xs text-muted-foreground mt-1">
            JPG, PNG, GIF 형식 지원
          </p>
        </div>
      </div>

      {/* 버튼 그룹 */}
      <div className="flex gap-3 pt-4">
        {onCancel && (
          <Button
            type="button"
            variant="outline"
            onClick={onCancel}
            disabled={isSubmitting}
            className="flex-1"
          >
            취소
          </Button>
        )}
        <Button
          type="submit"
          disabled={isSubmitting}
          className={onCancel ? 'flex-1' : 'w-full'}
        >
          {isSubmitting ? (
            <>
              <Loader2 className="mr-2 h-4 w-4 animate-spin" aria-hidden="true" />
              등록 중...
            </>
          ) : (
            '리뷰 등록'
          )}
        </Button>
      </div>
    </form>
  )
}
