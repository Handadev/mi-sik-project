import { apiClient } from './client'
import type {
  UserListResponse,
  UserDetail,
  UserStatusChangeRequest,
} from '@/types/user'

interface ApiResponse<T> {
  success: boolean
  data: T
  message?: string
}

export interface GetUsersParams {
  page?: number
  size?: number
  status?: string
  search?: string
}

export async function getUsers(
  params: GetUsersParams = {},
  accessToken: string
): Promise<ApiResponse<UserListResponse>> {
  const searchParams = new URLSearchParams()
  if (params.page !== undefined) searchParams.set('page', String(params.page))
  if (params.size !== undefined) searchParams.set('size', String(params.size))
  if (params.status) searchParams.set('status', params.status)
  if (params.search) searchParams.set('search', params.search)

  const query = searchParams.toString()
  const endpoint = `/api/v1/admin/users${query ? `?${query}` : ''}`

  return apiClient<ApiResponse<UserListResponse>>(endpoint, { method: 'GET' }, accessToken)
}

export async function getUserById(
  userId: number,
  accessToken: string
): Promise<ApiResponse<UserDetail>> {
  return apiClient<ApiResponse<UserDetail>>(
    `/api/v1/admin/users/${userId}`,
    { method: 'GET' },
    accessToken
  )
}

export async function updateUserStatus(
  userId: number,
  data: UserStatusChangeRequest,
  accessToken: string
): Promise<ApiResponse<UserDetail>> {
  return apiClient<ApiResponse<UserDetail>>(
    `/api/v1/admin/users/${userId}/status`,
    { method: 'PUT', body: data },
    accessToken
  )
}
