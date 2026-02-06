import { ApiError as ApiErrorType, getErrorMessage } from '@/types/api'
import { handleUnauthorized, getAuthErrorMessage } from '@/lib/api/handle401'

const ADMIN_API_URL = process.env.NEXT_PUBLIC_ADMIN_API_URL || 'http://localhost:8080'

export class ApiClientError extends Error {
  code: string
  details?: Record<string, string>

  constructor(error: ApiErrorType) {
    super(getErrorMessage(error.code))
    this.name = 'ApiClientError'
    this.code = error.code
    this.details = undefined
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
    credentials: 'include',
  }

  if (body) {
    config.body = JSON.stringify(body)
  }

  const response = await fetch(`${ADMIN_API_URL}${endpoint}`, config)

  if (!response.ok) {
    let error: ApiErrorType

    try {
      const errorData = await response.json()
      error = {
        code: errorData.code || 'INTERNAL_ERROR',
        message: errorData.message || 'Unknown error',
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
  options: FetchOptions = {},
  accessToken?: string
): Promise<T> {
  const { body, headers: customHeaders, ...restOptions } = options

  const headers: HeadersInit = {
    'Content-Type': 'application/json',
    ...customHeaders,
  }

  if (accessToken) {
    ;(headers as Record<string, string>)['Authorization'] = `Bearer ${accessToken}`
  }

  const config: RequestInit = {
    ...restOptions,
    headers,
    credentials: 'include',
  }

  if (body) {
    config.body = JSON.stringify(body)
  }

  let response: Response
  try {
    response = await fetch(`${ADMIN_API_URL}${endpoint}`, config)
  } catch (error) {
    // CORS 차단 등으로 fetch 자체가 TypeError를 던지는 경우
    // 401 응답과 동일하게 처리
    if (error instanceof TypeError) {
      const errorCode = handleUnauthorized(null)
      throw new ApiClientError({
        code: errorCode,
        message: getAuthErrorMessage(errorCode),
      })
    }
    throw error
  }

  if (response.status === 401) {
    let responseBody: unknown = null
    try {
      responseBody = await response.json()
    } catch {
      // body 파싱 실패 시 null로 진행
    }
    const errorCode = handleUnauthorized(responseBody)
    throw new ApiClientError({
      code: errorCode,
      message: getAuthErrorMessage(errorCode),
    })
  }

  if (!response.ok) {
    let error: ApiErrorType

    try {
      const errorData = await response.json()
      error = {
        code: errorData.code || 'INTERNAL_ERROR',
        message: errorData.message || 'Unknown error',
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
