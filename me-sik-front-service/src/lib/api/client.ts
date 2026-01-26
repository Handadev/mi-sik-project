import { getSession, signOut } from 'next-auth/react'
import { ApiError as ApiErrorType, getErrorMessage } from '@/types/api'

const API_URL = process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080'

export class ApiClientError extends Error {
  code: string
  details?: Record<string, string>

  constructor(error: ApiErrorType) {
    super(getErrorMessage(error.code))
    this.name = 'ApiClientError'
    this.code = error.code
    this.details = error.details
  }
}

interface FetchOptions extends Omit<RequestInit, 'body'> {
  body?: unknown
}

/**
 * 인증 없이 사용하는 API 클라이언트 (로그인, 회원가입 등)
 */
export async function publicApiClient<T>(
  endpoint: string,
  options: FetchOptions = {}
): Promise<T> {
  const { body, headers: customHeaders, ...restOptions } = options

  const headers: HeadersInit = {
    'Content-Type': 'application/json',
    ...customHeaders,
  }

  const config: RequestInit = {
    ...restOptions,
    headers,
  }

  if (body) {
    config.body = JSON.stringify(body)
  }

  const response = await fetch(`${API_URL}${endpoint}`, config)

  if (!response.ok) {
    let error: ApiErrorType

    try {
      const errorData = await response.json()
      error = {
        code: errorData.code || 'INTERNAL_ERROR',
        message: errorData.message || 'Unknown error',
        details: errorData.details,
      }
    } catch {
      error = {
        code: 'INTERNAL_ERROR',
        message: 'Failed to parse error response',
      }
    }

    throw new ApiClientError(error)
  }

  if (response.status === 204) {
    return undefined as T
  }

  return response.json()
}

/**
 * 인증이 필요한 API 클라이언트 - 토큰 자동 추가 및 에러 처리
 */
export async function apiClient<T>(
  endpoint: string,
  options: FetchOptions = {}
): Promise<T> {
  const session = await getSession()
  const { body, headers: customHeaders, ...restOptions } = options

  const headers: HeadersInit = {
    'Content-Type': 'application/json',
    ...customHeaders,
  }

  if (session?.user?.accessToken) {
    ;(headers as Record<string, string>)['Authorization'] =
      `Bearer ${session.user.accessToken}`
  }

  const config: RequestInit = {
    ...restOptions,
    headers,
  }

  if (body) {
    config.body = JSON.stringify(body)
  }

  const response = await fetch(`${API_URL}${endpoint}`, config)

  if (response.status === 401) {
    await signOut({ redirect: true, callbackUrl: '/login' })
    throw new ApiClientError({
      code: 'UNAUTHORIZED',
      message: 'Unauthorized',
    })
  }

  if (!response.ok) {
    let error: ApiErrorType

    try {
      const errorData = await response.json()
      error = {
        code: errorData.code || 'INTERNAL_ERROR',
        message: errorData.message || 'Unknown error',
        details: errorData.details,
      }
    } catch {
      error = {
        code: 'INTERNAL_ERROR',
        message: 'Failed to parse error response',
      }
    }

    throw new ApiClientError(error)
  }

  if (response.status === 204) {
    return undefined as T
  }

  return response.json()
}
