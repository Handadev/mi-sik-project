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
