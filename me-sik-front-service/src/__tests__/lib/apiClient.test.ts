/**
 * @jest-environment node
 */
import { describe, it, expect, jest, beforeEach } from '@jest/globals'

// Mock fetch globally
const mockFetch = jest.fn() as jest.MockedFunction<typeof fetch>
global.fetch = mockFetch

// Mock next-auth/react
const mockGetSession = jest.fn()
const mockSignOut = jest.fn()

jest.mock('next-auth/react', () => ({
  getSession: () => mockGetSession(),
  signOut: (options: unknown) => mockSignOut(options),
}))

describe('API Client', () => {
  beforeEach(() => {
    jest.clearAllMocks()
    jest.resetModules()
    process.env.NEXT_PUBLIC_API_URL = 'http://localhost:8080'
  })

  describe('apiClient 함수', () => {
    it('Authorization 헤더에 accessToken을 포함해야 한다', async () => {
      mockGetSession.mockResolvedValueOnce({
        user: {
          id: '1',
          email: 'test@example.com',
          accessToken: 'test-access-token',
        },
      })

      mockFetch.mockResolvedValueOnce({
        ok: true,
        status: 200,
        json: async () => ({ data: 'test' }),
      } as Response)

      const { apiClient } = await import('@/lib/api/client')
      await apiClient('/api/v1/users/me')

      expect(mockFetch).toHaveBeenCalledWith(
        'http://localhost:8080/api/v1/users/me',
        expect.objectContaining({
          headers: expect.objectContaining({
            Authorization: 'Bearer test-access-token',
          }),
        })
      )
    })

    it('세션이 없으면 Authorization 헤더를 포함하지 않아야 한다', async () => {
      mockGetSession.mockResolvedValueOnce(null)

      mockFetch.mockResolvedValueOnce({
        ok: true,
        status: 200,
        json: async () => ({ data: 'public' }),
      } as Response)

      const { apiClient } = await import('@/lib/api/client')
      await apiClient('/api/v1/public')

      const callArgs = mockFetch.mock.calls[0]
      const headers = callArgs?.[1]?.headers as Record<string, string>

      expect(headers?.Authorization).toBeUndefined()
    })

    it('Content-Type 헤더를 기본적으로 포함해야 한다', async () => {
      mockGetSession.mockResolvedValueOnce(null)

      mockFetch.mockResolvedValueOnce({
        ok: true,
        status: 200,
        json: async () => ({}),
      } as Response)

      const { apiClient } = await import('@/lib/api/client')
      await apiClient('/api/v1/test')

      expect(mockFetch).toHaveBeenCalledWith(
        expect.any(String),
        expect.objectContaining({
          headers: expect.objectContaining({
            'Content-Type': 'application/json',
          }),
        })
      )
    })

    it('커스텀 옵션을 전달할 수 있어야 한다', async () => {
      mockGetSession.mockResolvedValueOnce(null)

      mockFetch.mockResolvedValueOnce({
        ok: true,
        status: 200,
        json: async () => ({}),
      } as Response)

      const { apiClient } = await import('@/lib/api/client')
      await apiClient('/api/v1/test', {
        method: 'POST',
        body: { name: 'test' },
      })

      expect(mockFetch).toHaveBeenCalledWith(
        expect.any(String),
        expect.objectContaining({
          method: 'POST',
          body: JSON.stringify({ name: 'test' }),
        })
      )
    })

    it('API 응답 데이터를 반환해야 한다', async () => {
      mockGetSession.mockResolvedValueOnce(null)

      const mockData = { id: '1', name: 'Test User' }
      mockFetch.mockResolvedValueOnce({
        ok: true,
        status: 200,
        json: async () => mockData,
      } as Response)

      const { apiClient } = await import('@/lib/api/client')
      const result = await apiClient<{ id: string; name: string }>(
        '/api/v1/users/1'
      )

      expect(result).toEqual(mockData)
    })
  })

  describe('에러 처리', () => {
    it('401 응답 시 로그아웃 처리해야 한다', async () => {
      mockGetSession.mockResolvedValueOnce({
        user: { accessToken: 'expired-token' },
      })

      mockFetch.mockResolvedValueOnce({
        ok: false,
        status: 401,
        json: async () => ({ code: 'UNAUTHORIZED', message: 'Unauthorized' }),
      } as Response)

      const { apiClient, ApiClientError } = await import('@/lib/api/client')

      await expect(apiClient('/api/v1/protected')).rejects.toThrow(
        ApiClientError
      )

      expect(mockSignOut).toHaveBeenCalledWith({
        redirect: true,
        callbackUrl: '/login',
      })
    })

    it('일반 에러 응답 시 ApiClientError를 throw해야 한다', async () => {
      mockGetSession.mockResolvedValueOnce(null)

      mockFetch.mockResolvedValueOnce({
        ok: false,
        status: 400,
        json: async () => ({
          code: 'VALIDATION_ERROR',
          message: '잘못된 요청입니다',
        }),
      } as Response)

      const { apiClient, ApiClientError } = await import('@/lib/api/client')

      try {
        await apiClient('/api/v1/test')
        expect(true).toBe(false) // should not reach here
      } catch (error) {
        expect(error).toBeInstanceOf(ApiClientError)
        expect((error as InstanceType<typeof ApiClientError>).code).toBe(
          'VALIDATION_ERROR'
        )
      }
    })

    it('에러 응답 파싱 실패 시 INTERNAL_ERROR를 사용해야 한다', async () => {
      mockGetSession.mockResolvedValueOnce(null)

      mockFetch.mockResolvedValueOnce({
        ok: false,
        status: 500,
        json: async () => {
          throw new Error('JSON parse error')
        },
      } as Response)

      const { apiClient, ApiClientError } = await import('@/lib/api/client')

      try {
        await apiClient('/api/v1/test')
        expect(true).toBe(false) // should not reach here
      } catch (error) {
        expect(error).toBeInstanceOf(ApiClientError)
        expect((error as InstanceType<typeof ApiClientError>).code).toBe(
          'INTERNAL_ERROR'
        )
      }
    })
  })

  describe('publicApiClient 함수', () => {
    it('인증 없이 API를 호출해야 한다', async () => {
      mockFetch.mockResolvedValueOnce({
        ok: true,
        status: 200,
        json: async () => ({ success: true }),
      } as Response)

      const { publicApiClient } = await import('@/lib/api/client')
      await publicApiClient('/api/v1/auth/signup', {
        method: 'POST',
        body: { email: 'test@example.com' },
      })

      const callArgs = mockFetch.mock.calls[0]
      const headers = callArgs?.[1]?.headers as Record<string, string>

      expect(headers?.Authorization).toBeUndefined()
    })
  })
})
