import { describe, it, expect, jest, beforeEach } from '@jest/globals'
import { http, HttpResponse } from 'msw'
import { server } from '../../mocks/server'
import { apiClient, ApiClientError } from '@/lib/api/client'

const BASE_URL = process.env.NEXT_PUBLIC_ADMIN_API_URL || 'http://localhost:8082'

// Mock sonner toast
jest.mock('sonner', () => {
  const mockError = jest.fn()
  return {
    toast: { error: mockError },
    __mockToastError: mockError,
  }
})

// Mock authStore
jest.mock('@/lib/stores/authStore', () => {
  const mockLogout = jest.fn()
  return {
    useAuthStore: {
      getState: () => ({ logout: mockLogout }),
    },
    __mockLogout: mockLogout,
  }
})

// eslint-disable-next-line @typescript-eslint/no-explicit-any
const { __mockToastError: mockToastError } = jest.requireMock('sonner') as any
// eslint-disable-next-line @typescript-eslint/no-explicit-any
const { __mockLogout: mockLogout } = jest.requireMock('@/lib/stores/authStore') as any

beforeEach(async () => {
  mockToastError.mockClear()
  mockLogout.mockClear()
  // Reset the isHandling401 flag
  const { resetHandling401 } = await import('@/lib/api/handle401')
  resetHandling401()
})

describe('apiClient 401 handling', () => {
  it('401 + SESSION_INACTIVE body → handleUnauthorized 호출 + 에러 코드 검증', async () => {
    server.use(
      http.get(`${BASE_URL}/api/v1/test`, () => {
        return HttpResponse.json(
          { code: 'SESSION_INACTIVE', message: '세션이 비활성 상태입니다' },
          { status: 401 }
        )
      })
    )

    await expect(apiClient('/api/v1/test', {}, 'test-token')).rejects.toThrow(
      ApiClientError
    )

    try {
      await apiClient('/api/v1/test', {}, 'test-token')
    } catch (error) {
      expect(error).toBeInstanceOf(ApiClientError)
      const apiError = error as ApiClientError
      expect(apiError.code).toBe('SESSION_INACTIVE')
    }

    expect(mockToastError).toHaveBeenCalledWith(
      '30분간 활동이 없어 자동 로그아웃되었습니다'
    )
    expect(mockLogout).toHaveBeenCalled()
  })

  it('401 + gateway 포맷 TOKEN_EXPIRED → 올바른 코드 추출', async () => {
    server.use(
      http.get(`${BASE_URL}/api/v1/test`, () => {
        return HttpResponse.json(
          {
            success: false,
            error: { code: 'TOKEN_EXPIRED', message: 'Token expired' },
          },
          { status: 401 }
        )
      })
    )

    try {
      await apiClient('/api/v1/test', {}, 'test-token')
    } catch (error) {
      expect(error).toBeInstanceOf(ApiClientError)
      const apiError = error as ApiClientError
      expect(apiError.code).toBe('TOKEN_EXPIRED')
    }
  })

  it('401 + 파싱 불가 body → UNAUTHORIZED로 폴백 처리', async () => {
    server.use(
      http.get(`${BASE_URL}/api/v1/test`, () => {
        return new HttpResponse('Unauthorized', {
          status: 401,
          headers: { 'Content-Type': 'text/plain' },
        })
      })
    )

    try {
      await apiClient('/api/v1/test', {}, 'test-token')
    } catch (error) {
      expect(error).toBeInstanceOf(ApiClientError)
      const apiError = error as ApiClientError
      expect(apiError.code).toBe('UNAUTHORIZED')
    }
  })

  it('fetch()가 TypeError 던질 때 handleUnauthorized 호출 + ApiClientError 던짐', async () => {
    // CORS 차단으로 인한 TypeError 시뮬레이션
    server.use(
      http.get(`${BASE_URL}/api/v1/test`, () => {
        return HttpResponse.error()
      })
    )

    await expect(apiClient('/api/v1/test', {}, 'test-token')).rejects.toThrow(
      ApiClientError
    )

    expect(mockToastError).toHaveBeenCalled()
    expect(mockLogout).toHaveBeenCalled()
  })

  it('fetch() TypeError 시 에러 코드가 UNAUTHORIZED', async () => {
    server.use(
      http.get(`${BASE_URL}/api/v1/test`, () => {
        return HttpResponse.error()
      })
    )

    try {
      await apiClient('/api/v1/test', {}, 'test-token')
    } catch (error) {
      expect(error).toBeInstanceOf(ApiClientError)
      const apiError = error as ApiClientError
      expect(apiError.code).toBe('UNAUTHORIZED')
    }
  })

  it('401이 아닌 에러는 기존 방식으로 처리한다', async () => {
    server.use(
      http.get(`${BASE_URL}/api/v1/test`, () => {
        return HttpResponse.json(
          { code: 'INTERNAL_ERROR', message: '서버 오류' },
          { status: 500 }
        )
      })
    )

    try {
      await apiClient('/api/v1/test', {}, 'test-token')
    } catch (error) {
      expect(error).toBeInstanceOf(ApiClientError)
      const apiError = error as ApiClientError
      expect(apiError.code).toBe('INTERNAL_ERROR')
    }

    // 401이 아니므로 toast/logout 호출하지 않음
    expect(mockToastError).not.toHaveBeenCalled()
    expect(mockLogout).not.toHaveBeenCalled()
  })
})
