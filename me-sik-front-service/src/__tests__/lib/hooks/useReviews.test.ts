import { describe, it, expect } from '@jest/globals'
import {
  useRestaurantReviews,
  useReviewDetail,
  useCreateReview,
  useAverageRating,
  useReviewCount,
  reviewKeys,
} from '@/lib/hooks/useReviews'

describe('useReviews hooks', () => {
  describe('reviewKeys', () => {
    it('all 키를 생성한다', () => {
      expect(reviewKeys.all).toEqual(['reviews'])
    })

    it('restaurant 키를 생성한다', () => {
      expect(reviewKeys.restaurant('rest-1')).toEqual(['reviews', 'restaurant', 'rest-1'])
    })

    it('detail 키를 생성한다', () => {
      expect(reviewKeys.detail(1)).toEqual(['reviews', 'detail', 1])
    })

    it('rating 키를 생성한다', () => {
      expect(reviewKeys.rating('rest-1')).toEqual(['reviews', 'rating', 'rest-1'])
    })

    it('count 키를 생성한다', () => {
      expect(reviewKeys.count('rest-1')).toEqual(['reviews', 'count', 'rest-1'])
    })
  })

  describe('훅 exports', () => {
    it('useRestaurantReviews 훅이 export된다', () => {
      expect(typeof useRestaurantReviews).toBe('function')
    })

    it('useReviewDetail 훅이 export된다', () => {
      expect(typeof useReviewDetail).toBe('function')
    })

    it('useCreateReview 훅이 export된다', () => {
      expect(typeof useCreateReview).toBe('function')
    })

    it('useAverageRating 훅이 export된다', () => {
      expect(typeof useAverageRating).toBe('function')
    })

    it('useReviewCount 훅이 export된다', () => {
      expect(typeof useReviewCount).toBe('function')
    })
  })
})
