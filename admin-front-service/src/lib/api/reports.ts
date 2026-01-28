import { apiClient } from './client'
import type {
  ReportListResponse,
  ReportDetail,
  ReportProcessRequest,
} from '@/types/report'

interface ApiResponse<T> {
  success: boolean
  data: T
  message?: string
}

export interface GetReportsParams {
  page?: number
  size?: number
  status?: string
  targetType?: string
  reason?: string
}

export async function getReports(
  params: GetReportsParams = {},
  accessToken: string
): Promise<ApiResponse<ReportListResponse>> {
  const searchParams = new URLSearchParams()
  if (params.page !== undefined) searchParams.set('page', String(params.page))
  if (params.size !== undefined) searchParams.set('size', String(params.size))
  if (params.status) searchParams.set('status', params.status)
  if (params.targetType) searchParams.set('targetType', params.targetType)
  if (params.reason) searchParams.set('reason', params.reason)

  const query = searchParams.toString()
  const endpoint = `/api/v1/admin/reports${query ? `?${query}` : ''}`

  return apiClient<ApiResponse<ReportListResponse>>(endpoint, { method: 'GET' }, accessToken)
}

export async function getReportById(
  reportId: number,
  accessToken: string
): Promise<ApiResponse<ReportDetail>> {
  return apiClient<ApiResponse<ReportDetail>>(
    `/api/v1/admin/reports/${reportId}`,
    { method: 'GET' },
    accessToken
  )
}

export async function processReport(
  reportId: number,
  data: ReportProcessRequest,
  accessToken: string
): Promise<ApiResponse<ReportDetail>> {
  return apiClient<ApiResponse<ReportDetail>>(
    `/api/v1/admin/reports/${reportId}`,
    { method: 'PUT', body: data },
    accessToken
  )
}
