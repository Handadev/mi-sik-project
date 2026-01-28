import { apiClient } from './client'
import type {
  ReviewListResponse,
  ReviewDetail,
  ReviewStatusChangeRequest,
} from '@/types/review'

interface ApiResponse<T> {
  success: boolean
  data: T
  message?: string
}

export interface GetReviewsParams {
  page?: number
  size?: number
  status?: string
  userId?: number
  restaurantId?: string
}

export async function getReviews(
  params: GetReviewsParams = {},
  accessToken: string
): Promise<ApiResponse<ReviewListResponse>> {
  const searchParams = new URLSearchParams()
  if (params.page !== undefined) searchParams.set('page', String(params.page))
  if (params.size !== undefined) searchParams.set('size', String(params.size))
  if (params.status) searchParams.set('status', params.status)
  if (params.userId !== undefined) searchParams.set('userId', String(params.userId))
  if (params.restaurantId) searchParams.set('restaurantId', params.restaurantId)

  const query = searchParams.toString()
  const endpoint = `/api/v1/admin/reviews${query ? `?${query}` : ''}`

  return apiClient<ApiResponse<ReviewListResponse>>(endpoint, { method: 'GET' }, accessToken)
}

export async function getReviewById(
  reviewId: string,
  accessToken: string
): Promise<ApiResponse<ReviewDetail>> {
  return apiClient<ApiResponse<ReviewDetail>>(
    `/api/v1/admin/reviews/${reviewId}`,
    { method: 'GET' },
    accessToken
  )
}

export async function updateReviewStatus(
  reviewId: string,
  data: ReviewStatusChangeRequest,
  accessToken: string
): Promise<ApiResponse<ReviewDetail>> {
  return apiClient<ApiResponse<ReviewDetail>>(
    `/api/v1/admin/reviews/${reviewId}/status`,
    { method: 'PUT', body: data },
    accessToken
  )
}
