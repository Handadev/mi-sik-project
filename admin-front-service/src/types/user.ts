export interface User {
  id: number
  email: string
  nickname: string
  profileImageUrl?: string
  provider: string
  status: UserStatus
  createdAt: string
}

export interface UserDetail extends User {
  reviewCount?: number
  lastActivityAt?: string
}

export type UserStatus = 'ACTIVE' | 'INACTIVE' | 'SUSPENDED'

export interface UserListResponse {
  users: User[]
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

export interface UserStatusChangeRequest {
  status: UserStatus
  reason?: string
}
