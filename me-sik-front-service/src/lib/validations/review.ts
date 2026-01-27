import { z } from 'zod'

export const reviewFormSchema = z.object({
  rating: z
    .number()
    .min(1, '별점을 선택해주세요')
    .max(5, '별점은 5점까지만 가능합니다'),
  content: z
    .string()
    .min(10, '리뷰는 10자 이상 작성해주세요')
    .max(1000, '리뷰는 1000자 이하로 작성해주세요'),
  visitDate: z.string().optional(),
  images: z
    .array(z.string())
    .max(5, '이미지는 최대 5장까지 업로드 가능합니다')
    .optional(),
})

export type ReviewFormInput = z.infer<typeof reviewFormSchema>

const reportReasonValues = ['SPAM', 'INAPPROPRIATE', 'FALSE_INFO', 'OTHER'] as const

export const reportFormSchema = z.object({
  reviewId: z.number(),
  reason: z
    .string({ message: '신고 사유를 선택해주세요' })
    .refine((val) => reportReasonValues.includes(val as (typeof reportReasonValues)[number]), {
      message: '신고 사유를 선택해주세요',
    }),
  detail: z.string().max(500, '상세 내용은 500자 이하로 입력해주세요').optional(),
})

export type ReportFormInput = z.infer<typeof reportFormSchema>
