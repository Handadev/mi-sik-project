import { describe, it, expect } from '@jest/globals'
import {
  reviewFormSchema,
  type ReviewFormInput,
} from '@/lib/validations/review'

describe('reviewFormSchema', () => {
  const validData: ReviewFormInput = {
    rating: 4,
    content: '정말 맛있는 음식이었습니다. 또 방문하고 싶어요!',
    visitDate: '2026-01-20',
    images: [],
  }

  describe('rating validation', () => {
    it('유효한 별점(1-5)을 허용한다', () => {
      const result = reviewFormSchema.safeParse(validData)
      expect(result.success).toBe(true)
    })

    it('별점 1점을 허용한다', () => {
      const result = reviewFormSchema.safeParse({ ...validData, rating: 1 })
      expect(result.success).toBe(true)
    })

    it('별점 5점을 허용한다', () => {
      const result = reviewFormSchema.safeParse({ ...validData, rating: 5 })
      expect(result.success).toBe(true)
    })

    it('별점 0점은 거부한다', () => {
      const result = reviewFormSchema.safeParse({ ...validData, rating: 0 })
      expect(result.success).toBe(false)
      if (!result.success) {
        expect(result.error.issues[0].message).toBe('별점을 선택해주세요')
      }
    })

    it('별점 6점 이상은 거부한다', () => {
      const result = reviewFormSchema.safeParse({ ...validData, rating: 6 })
      expect(result.success).toBe(false)
      if (!result.success) {
        expect(result.error.issues[0].message).toBe('별점은 5점까지만 가능합니다')
      }
    })

    it('별점이 없으면 거부한다', () => {
      const { rating, ...dataWithoutRating } = validData
      const result = reviewFormSchema.safeParse(dataWithoutRating)
      expect(result.success).toBe(false)
    })
  })

  describe('content validation', () => {
    it('10자 이상 1000자 이하 내용을 허용한다', () => {
      const result = reviewFormSchema.safeParse(validData)
      expect(result.success).toBe(true)
    })

    it('10자 미만 내용은 거부한다', () => {
      const result = reviewFormSchema.safeParse({ ...validData, content: '맛있어요' })
      expect(result.success).toBe(false)
      if (!result.success) {
        expect(result.error.issues[0].message).toBe('리뷰는 10자 이상 작성해주세요')
      }
    })

    it('빈 내용은 거부한다', () => {
      const result = reviewFormSchema.safeParse({ ...validData, content: '' })
      expect(result.success).toBe(false)
      if (!result.success) {
        expect(result.error.issues[0].message).toBe('리뷰는 10자 이상 작성해주세요')
      }
    })

    it('1000자 초과 내용은 거부한다', () => {
      const longContent = '가'.repeat(1001)
      const result = reviewFormSchema.safeParse({ ...validData, content: longContent })
      expect(result.success).toBe(false)
      if (!result.success) {
        expect(result.error.issues[0].message).toBe('리뷰는 1000자 이하로 작성해주세요')
      }
    })

    it('정확히 10자 내용을 허용한다', () => {
      const result = reviewFormSchema.safeParse({ ...validData, content: '가나다라마바사아자차' })
      expect(result.success).toBe(true)
    })

    it('정확히 1000자 내용을 허용한다', () => {
      const exactContent = '가'.repeat(1000)
      const result = reviewFormSchema.safeParse({ ...validData, content: exactContent })
      expect(result.success).toBe(true)
    })
  })

  describe('visitDate validation', () => {
    it('방문일이 있으면 허용한다', () => {
      const result = reviewFormSchema.safeParse(validData)
      expect(result.success).toBe(true)
    })

    it('방문일이 없어도 허용한다 (optional)', () => {
      const { visitDate, ...dataWithoutVisitDate } = validData
      const result = reviewFormSchema.safeParse(dataWithoutVisitDate)
      expect(result.success).toBe(true)
    })

    it('빈 문자열 방문일도 허용한다', () => {
      const result = reviewFormSchema.safeParse({ ...validData, visitDate: '' })
      expect(result.success).toBe(true)
    })
  })

  describe('images validation', () => {
    it('이미지 배열이 비어있어도 허용한다', () => {
      const result = reviewFormSchema.safeParse({ ...validData, images: [] })
      expect(result.success).toBe(true)
    })

    it('이미지가 없어도 허용한다 (optional)', () => {
      const { images, ...dataWithoutImages } = validData
      const result = reviewFormSchema.safeParse(dataWithoutImages)
      expect(result.success).toBe(true)
    })

    it('이미지 5장까지 허용한다', () => {
      const result = reviewFormSchema.safeParse({
        ...validData,
        images: [
          'https://example.com/1.jpg',
          'https://example.com/2.jpg',
          'https://example.com/3.jpg',
          'https://example.com/4.jpg',
          'https://example.com/5.jpg',
        ],
      })
      expect(result.success).toBe(true)
    })

    it('이미지 6장 이상은 거부한다', () => {
      const result = reviewFormSchema.safeParse({
        ...validData,
        images: [
          'https://example.com/1.jpg',
          'https://example.com/2.jpg',
          'https://example.com/3.jpg',
          'https://example.com/4.jpg',
          'https://example.com/5.jpg',
          'https://example.com/6.jpg',
        ],
      })
      expect(result.success).toBe(false)
      if (!result.success) {
        expect(result.error.issues[0].message).toBe('이미지는 최대 5장까지 업로드 가능합니다')
      }
    })
  })
})
