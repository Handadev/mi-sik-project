import { publicApiClient, apiClient } from './client'
import type { Review, ReviewFormData, ReviewPageInfo } from '@/types/review'

interface ApiResponseWrapper<T> {
  success: boolean
  data: T
}

interface BackendReviewDTO {
  id: number
  userId: number
  userNickname: string | null
  restaurantId: string
  rating: number
  content: string
  visitDate: string | null
  likeCount: number
  status: string
  imageUrls: string[]
  isLiked: boolean
  createdAt: string
}

interface BackendReviewListResponse {
  reviews: BackendReviewDTO[]
  pageInfo: {
    page: number
    size: number
    totalElements: number
    totalPages: number
    hasNext: boolean
    hasPrevious: boolean
  }
}

export interface ReviewListResponse {
  reviews: Review[]
  pageInfo: ReviewPageInfo
}

interface GetReviewsParams {
  cursorId?: number
  size?: number
}

function transformReview(dto: BackendReviewDTO): Review {
  return {
    id: dto.id,
    userId: dto.userId,
    restaurantId: dto.restaurantId,
    rating: dto.rating,
    content: dto.content,
    visitDate: dto.visitDate,
    likeCount: dto.likeCount,
    isLiked: dto.isLiked,
    images: dto.imageUrls,
    user: {
      id: dto.userId,
      nickname: dto.userNickname ?? '익명',
      profileImage: null,
    },
    createdAt: dto.createdAt,
    updatedAt: dto.createdAt,
  }
}

export async function getReviewsByRestaurantId(
  restaurantId: string,
  params: GetReviewsParams = {}
): Promise<ReviewListResponse> {
  const queryParams = new URLSearchParams()

  if (params.cursorId !== undefined) {
    queryParams.set('cursorId', params.cursorId.toString())
  }
  queryParams.set('size', (params.size ?? 10).toString())

  const endpoint = `/api/v1/restaurants/${restaurantId}/reviews?${queryParams.toString()}`

  const response =
    await publicApiClient<ApiResponseWrapper<BackendReviewListResponse>>(endpoint)

  return {
    reviews: response.data.reviews.map(transformReview),
    pageInfo: response.data.pageInfo,
  }
}

export async function getReviewById(reviewId: number): Promise<Review> {
  const response = await publicApiClient<ApiResponseWrapper<BackendReviewDTO>>(
    `/api/v1/reviews/${reviewId}`
  )
  return transformReview(response.data)
}

export async function createReview(data: ReviewFormData & { restaurantId: string }): Promise<Review> {
  const response = await apiClient<ApiResponseWrapper<BackendReviewDTO>>(
    '/api/v1/reviews',
    {
      method: 'POST',
      body: {
        restaurantId: data.restaurantId,
        rating: data.rating,
        content: data.content,
        visitDate: data.visitDate,
        imageUrls: data.images,
      },
    }
  )
  return transformReview(response.data)
}

export async function getAverageRating(restaurantId: string): Promise<number> {
  const response = await publicApiClient<ApiResponseWrapper<number>>(
    `/api/v1/restaurants/${restaurantId}/reviews/rating`
  )
  return response.data
}

export async function getReviewCount(restaurantId: string): Promise<number> {
  const response = await publicApiClient<ApiResponseWrapper<number>>(
    `/api/v1/restaurants/${restaurantId}/reviews/count`
  )
  return response.data
}
