export interface Restaurant {
  id: string
  name: string
  category: string
  address: string
  phone?: string
  status: RestaurantStatus
  averageRating: number
  reviewCount: number
  createdAt: string
}

export interface RestaurantDetail extends Restaurant {
  description?: string
  businessHours?: string
  imageUrls: string[]
  latitude?: number
  longitude?: number
  updatedAt: string
}

export type RestaurantStatus = 'ACTIVE' | 'INACTIVE' | 'PENDING' | 'REJECTED'

export interface RestaurantListResponse {
  restaurants: Restaurant[]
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

export interface RestaurantStatusChangeRequest {
  status: RestaurantStatus
  reason?: string
}
