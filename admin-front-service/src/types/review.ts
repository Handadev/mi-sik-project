export interface Review {
  id: string
  userId: number
  userNickname: string
  restaurantId: string
  restaurantName: string
  rating: number
  content: string
  imageUrls: string[]
  status: ReviewStatus
  createdAt: string
}

export interface ReviewDetail extends Review {
  likeCount: number
  reportCount: number
  updatedAt: string
}

export type ReviewStatus = 'VISIBLE' | 'HIDDEN' | 'DELETED'

export interface ReviewListResponse {
  reviews: Review[]
  pageInfo: PageInfo
}

export interface PageInfo {
  page: number
  size: number
  totalElements: number
  totalPages: number
  hasNext: boolean
  hasPrevious: boolean
}

export interface ReviewStatusChangeRequest {
  status: ReviewStatus
  reason?: string
}
