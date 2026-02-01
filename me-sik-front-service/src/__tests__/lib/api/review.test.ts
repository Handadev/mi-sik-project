import { describe, it, expect, jest, beforeEach } from '@jest/globals'

const mockFetch = jest.fn()
global.fetch = mockFetch as unknown as typeof fetch

jest.mock('next-auth/react', () => ({
  getSession: jest.fn().mockResolvedValue({
    user: { accessToken: 'test-token' },
  }),
  signOut: jest.fn(),
}))

describe('review API', () => {
  beforeEach(() => {
    jest.clearAllMocks()
    jest.resetModules()
  })

  describe('getReviewsByRestaurantId', () => {
    const mockReviewListResponse = {
      success: true,
      data: {
        reviews: [
          {
            id: 1,
            userId: 100,
            userNickname: '테스터',
            restaurantId: 'rest-1',
            rating: 4,
            content: '맛있어요!',
            visitDate: '2024-01-15',
            likeCount: 5,
            status: 'ACTIVE',
            imageUrls: [],
            isLiked: false,
            createdAt: '2024-01-20T10:00:00',
          },
        ],
        pageInfo: {
          page: 0,
          size: 10,
          totalElements: 1,
          totalPages: 1,
          hasNext: false,
          hasPrevious: false,
        },
      },
    }

    it('레스토랑 ID로 리뷰 목록을 조회한다', async () => {
      mockFetch.mockResolvedValueOnce({
        ok: true,
        status: 200,
        json: async () => mockReviewListResponse,
      })

      const { getReviewsByRestaurantId } = await import('@/lib/api/review')
      const result = await getReviewsByRestaurantId('rest-1')

      expect(mockFetch).toHaveBeenCalledWith(
        expect.stringContaining('/api/v1/restaurants/rest-1/reviews'),
        expect.any(Object)
      )
      expect(result.reviews).toHaveLength(1)
      expect(result.reviews[0].id).toBe(1)
      expect(result.reviews[0].user.nickname).toBe('테스터')
    })

    it('cursorId와 size 파라미터를 전달한다', async () => {
      mockFetch.mockResolvedValueOnce({
        ok: true,
        status: 200,
        json: async () => ({
          success: true,
          data: {
            reviews: [],
            pageInfo: {
              page: 0,
              size: 20,
              totalElements: 0,
              totalPages: 0,
              hasNext: false,
              hasPrevious: false,
            },
          },
        }),
      })

      const { getReviewsByRestaurantId } = await import('@/lib/api/review')
      await getReviewsByRestaurantId('rest-1', { cursorId: 5, size: 20 })

      expect(mockFetch).toHaveBeenCalledWith(
        expect.stringContaining('cursorId=5'),
        expect.any(Object)
      )
      expect(mockFetch).toHaveBeenCalledWith(
        expect.stringContaining('size=20'),
        expect.any(Object)
      )
    })
  })

  describe('getReviewById', () => {
    it('리뷰 ID로 단일 리뷰를 조회한다', async () => {
      const mockResponse = {
        success: true,
        data: {
          id: 1,
          userId: 100,
          userNickname: '테스터',
          restaurantId: 'rest-1',
          rating: 5,
          content: '최고의 맛집!',
          visitDate: '2024-01-15',
          likeCount: 10,
          status: 'ACTIVE',
          imageUrls: ['https://example.com/image1.jpg'],
          isLiked: true,
          createdAt: '2024-01-20T10:00:00',
        },
      }

      mockFetch.mockResolvedValueOnce({
        ok: true,
        status: 200,
        json: async () => mockResponse,
      })

      const { getReviewById } = await import('@/lib/api/review')
      const result = await getReviewById(1)

      expect(mockFetch).toHaveBeenCalledWith(
        expect.stringContaining('/api/v1/reviews/1'),
        expect.any(Object)
      )
      expect(result.id).toBe(1)
      expect(result.rating).toBe(5)
    })
  })

  describe('createReview', () => {
    it('새 리뷰를 생성한다', async () => {
      const mockResponse = {
        success: true,
        data: {
          id: 2,
          userId: 100,
          userNickname: '테스터',
          restaurantId: 'rest-1',
          rating: 4,
          content: '좋아요!',
          visitDate: '2024-01-20',
          likeCount: 0,
          status: 'ACTIVE',
          imageUrls: [],
          isLiked: false,
          createdAt: '2024-01-21T10:00:00',
        },
      }

      mockFetch.mockResolvedValueOnce({
        ok: true,
        status: 200,
        json: async () => mockResponse,
      })

      const { createReview } = await import('@/lib/api/review')
      const result = await createReview({
        restaurantId: 'rest-1',
        rating: 4,
        content: '좋아요!',
        visitDate: '2024-01-20',
      })

      expect(mockFetch).toHaveBeenCalledWith(
        expect.stringContaining('/api/v1/reviews'),
        expect.objectContaining({
          method: 'POST',
        })
      )
      expect(result.id).toBe(2)
    })
  })

  describe('getAverageRating', () => {
    it('레스토랑 평균 평점을 조회한다', async () => {
      mockFetch.mockResolvedValueOnce({
        ok: true,
        status: 200,
        json: async () => ({
          success: true,
          data: 4.5,
        }),
      })

      const { getAverageRating } = await import('@/lib/api/review')
      const result = await getAverageRating('rest-1')

      expect(mockFetch).toHaveBeenCalledWith(
        expect.stringContaining('/api/v1/restaurants/rest-1/reviews/rating'),
        expect.any(Object)
      )
      expect(result).toBe(4.5)
    })
  })

  describe('getReviewCount', () => {
    it('레스토랑 리뷰 수를 조회한다', async () => {
      mockFetch.mockResolvedValueOnce({
        ok: true,
        status: 200,
        json: async () => ({
          success: true,
          data: 15,
        }),
      })

      const { getReviewCount } = await import('@/lib/api/review')
      const result = await getReviewCount('rest-1')

      expect(mockFetch).toHaveBeenCalledWith(
        expect.stringContaining('/api/v1/restaurants/rest-1/reviews/count'),
        expect.any(Object)
      )
      expect(result).toBe(15)
    })
  })
})
