/**
 * @jest-environment node
 */
import { describe, it, expect, jest, beforeEach } from '@jest/globals'

// Mock fetch globally
const mockFetch = jest.fn() as jest.MockedFunction<typeof fetch>
global.fetch = mockFetch

describe('Token Refresh 로직', () => {
  beforeEach(() => {
    jest.clearAllMocks()
    jest.resetModules()
  })

  describe('refreshAccessToken 함수', () => {
    it('유효한 refresh token으로 새 access token을 받아야 한다', async () => {
      const mockResponse = {
        accessToken: 'new-access-token',
        refreshToken: 'new-refresh-token',
      }

      mockFetch.mockResolvedValueOnce({
        ok: true,
        json: async () => mockResponse,
      } as Response)

      const { refreshAccessToken } = await import('@/lib/auth/token-refresh')

      const token = {
        id: '1',
        email: 'test@example.com',
        accessToken: 'old-access-token',
        refreshToken: 'old-refresh-token',
        accessTokenExpires: Date.now() - 1000, // 만료됨
      }

      const result = await refreshAccessToken(token)

      expect(result.accessToken).toBe('new-access-token')
      expect(result.refreshToken).toBe('new-refresh-token')
      expect(result.accessTokenExpires).toBeGreaterThan(Date.now())
      expect(result.error).toBeUndefined()
    })

    it('refresh 실패 시 에러를 포함한 토큰을 반환해야 한다', async () => {
      mockFetch.mockResolvedValueOnce({
        ok: false,
        status: 401,
        json: async () => ({ message: 'Token expired' }),
      } as Response)

      const { refreshAccessToken } = await import('@/lib/auth/token-refresh')

      const token = {
        id: '1',
        email: 'test@example.com',
        accessToken: 'old-access-token',
        refreshToken: 'invalid-refresh-token',
        accessTokenExpires: Date.now() - 1000,
      }

      const result = await refreshAccessToken(token)

      expect(result.error).toBe('RefreshAccessTokenError')
    })

    it('네트워크 오류 시 에러를 포함한 토큰을 반환해야 한다', async () => {
      mockFetch.mockRejectedValueOnce(new Error('Network error'))

      const { refreshAccessToken } = await import('@/lib/auth/token-refresh')

      const token = {
        id: '1',
        email: 'test@example.com',
        accessToken: 'old-access-token',
        refreshToken: 'old-refresh-token',
        accessTokenExpires: Date.now() - 1000,
      }

      const result = await refreshAccessToken(token)

      expect(result.error).toBe('RefreshAccessTokenError')
    })

    it('refresh token이 없으면 에러를 반환해야 한다', async () => {
      const { refreshAccessToken } = await import('@/lib/auth/token-refresh')

      const token = {
        id: '1',
        email: 'test@example.com',
        accessToken: 'old-access-token',
        accessTokenExpires: Date.now() - 1000,
      }

      const result = await refreshAccessToken(token)

      expect(result.error).toBe('RefreshAccessTokenError')
    })
  })

  describe('shouldRefreshToken 함수', () => {
    it('토큰이 만료되었으면 true를 반환해야 한다', async () => {
      const { shouldRefreshToken } = await import('@/lib/auth/token-refresh')

      const token = {
        accessTokenExpires: Date.now() - 1000, // 이미 만료됨
      }

      expect(shouldRefreshToken(token)).toBe(true)
    })

    it('토큰이 1분 이내에 만료되면 true를 반환해야 한다', async () => {
      const { shouldRefreshToken } = await import('@/lib/auth/token-refresh')

      const token = {
        accessTokenExpires: Date.now() + 30 * 1000, // 30초 후 만료
      }

      expect(shouldRefreshToken(token)).toBe(true)
    })

    it('토큰이 충분히 유효하면 false를 반환해야 한다', async () => {
      const { shouldRefreshToken } = await import('@/lib/auth/token-refresh')

      const token = {
        accessTokenExpires: Date.now() + 10 * 60 * 1000, // 10분 후 만료
      }

      expect(shouldRefreshToken(token)).toBe(false)
    })

    it('accessTokenExpires가 없으면 true를 반환해야 한다', async () => {
      const { shouldRefreshToken } = await import('@/lib/auth/token-refresh')

      const token = {}

      expect(shouldRefreshToken(token)).toBe(true)
    })
  })
})
