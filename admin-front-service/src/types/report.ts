export interface Report {
  id: number
  reporterId: number
  reporterNickname?: string
  targetType: ReportTargetType
  targetId: string
  targetTitle?: string
  reason: ReportReason
  description?: string
  status: ReportStatus
  createdAt: string
}

export interface ReportDetail extends Report {
  processedBy?: number
  processedByName?: string
  processedAt?: string
  resolutionNote?: string
  updatedAt: string
}

export type ReportTargetType = 'REVIEW' | 'RESTAURANT' | 'USER'
export type ReportReason = 'SPAM' | 'INAPPROPRIATE' | 'FALSE_INFO' | 'OTHER'
export type ReportStatus = 'PENDING' | 'RESOLVED' | 'REJECTED'

export interface ReportListResponse {
  reports: Report[]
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

export interface ReportProcessRequest {
  status: 'RESOLVED' | 'REJECTED'
  resolutionNote?: string
}
