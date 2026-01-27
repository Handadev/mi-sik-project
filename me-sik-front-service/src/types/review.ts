// Review Types - 리뷰 관련 타입 정의

export interface ReviewUser {
  id: number
  nickname: string
  profileImage: string | null
}

export interface Review {
  id: number
  userId: number
  restaurantId: string
  rating: number
  content: string
  visitDate: string | null
  likeCount: number
  isLiked: boolean
  images: string[]
  user: ReviewUser
  createdAt: string
  updatedAt: string
}

export interface ReviewFormData {
  rating: number
  content: string
  visitDate?: string
  images?: string[]
}

export interface ReviewListResponse {
  reviews: Review[]
  pageInfo: ReviewPageInfo
}

export interface ReviewPageInfo {
  page: number
  size: number
  totalElements: number
  totalPages: number
  hasNext: boolean
  hasPrevious: boolean
}

export interface ReviewSortOption {
  value: 'recent' | 'rating' | 'likes'
  label: string
}

export const REVIEW_SORT_OPTIONS: ReviewSortOption[] = [
  { value: 'recent', label: '최신순' },
  { value: 'rating', label: '평점 높은순' },
  { value: 'likes', label: '좋아요순' },
]

export const RATING_LABELS: Record<number, string> = {
  1: '별로예요',
  2: '그저 그래요',
  3: '괜찮아요',
  4: '맛있어요',
  5: '최고예요!',
}

// Report Types - 신고 관련 타입 정의
export type ReportReason = 'SPAM' | 'INAPPROPRIATE' | 'FALSE_INFO' | 'OTHER'

export interface ReportFormData {
  reviewId: number
  reason: ReportReason
  detail?: string
}

export const REPORT_REASONS: Record<ReportReason, string> = {
  SPAM: '스팸/광고',
  INAPPROPRIATE: '부적절한 내용',
  FALSE_INFO: '허위 정보',
  OTHER: '기타',
}
