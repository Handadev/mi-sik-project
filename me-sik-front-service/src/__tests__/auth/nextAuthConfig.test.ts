/**
 * @jest-environment node
 */
import { describe, it, expect, jest, beforeEach } from '@jest/globals'

// Mock next-auth providers
jest.mock('next-auth/providers/credentials', () => ({
  __esModule: true,
  default: jest.fn((config) => ({
    id: config.id || 'credentials',
    name: config.name || 'Credentials',
    type: 'credentials',
    credentials: config.credentials,
    authorize: config.authorize,
  })),
}))

// Mock fetch globally
const mockFetch = jest.fn() as jest.MockedFunction<typeof fetch>
global.fetch = mockFetch

describe('NextAuth 설정', () => {
  beforeEach(() => {
    jest.clearAllMocks()
    jest.resetModules()
  })

  describe('auth.config.ts', () => {
    it('JWT 세션 전략이 설정되어 있어야 한다', async () => {
      const { authConfig } = await import('@/auth.config')

      expect(authConfig.session?.strategy).toBe('jwt')
    })

    it('Credentials Provider가 설정되어 있어야 한다', async () => {
      const { authConfig } = await import('@/auth.config')

      const credentialsProvider = authConfig.providers?.find(
        (p: { id?: string }) => p.id === 'credentials'
      )
      expect(credentialsProvider).toBeDefined()
    })

    it('로그인 페이지가 /login으로 설정되어 있어야 한다', async () => {
      const { authConfig } = await import('@/auth.config')

      expect(authConfig.pages?.signIn).toBe('/login')
    })

    it('에러 페이지가 /login으로 설정되어 있어야 한다', async () => {
      const { authConfig } = await import('@/auth.config')

      expect(authConfig.pages?.error).toBe('/login')
    })
  })

  describe('Credentials Provider authorize', () => {
    it('올바른 자격 증명으로 로그인 시 사용자 정보를 반환해야 한다', async () => {
      const mockUser = {
        userId: '1',
        email: 'test@example.com',
        nickname: 'TestUser',
        accessToken: 'mock-access-token',
        refreshToken: 'mock-refresh-token',
      }

      mockFetch.mockResolvedValueOnce({
        ok: true,
        json: async () => mockUser,
      } as Response)

      const { authConfig } = await import('@/auth.config')
      const credentialsProvider = authConfig.providers?.find(
        (p: { id?: string }) => p.id === 'credentials'
      ) as { authorize?: (credentials: Record<string, unknown>) => Promise<unknown> }

      const result = await credentialsProvider?.authorize?.({
        email: 'test@example.com',
        password: 'Password123!',
      })

      expect(result).toEqual({
        id: mockUser.userId,
        email: mockUser.email,
        name: mockUser.nickname,
        accessToken: mockUser.accessToken,
        refreshToken: mockUser.refreshToken,
      })
    })

    it('잘못된 자격 증명으로 로그인 시 null을 반환해야 한다', async () => {
      mockFetch.mockResolvedValueOnce({
        ok: false,
        status: 401,
        json: async () => ({ message: 'Invalid credentials' }),
      } as Response)

      const { authConfig } = await import('@/auth.config')
      const credentialsProvider = authConfig.providers?.find(
        (p: { id?: string }) => p.id === 'credentials'
      ) as { authorize?: (credentials: Record<string, unknown>) => Promise<unknown> }

      const result = await credentialsProvider?.authorize?.({
        email: 'test@example.com',
        password: 'wrongpassword',
      })

      expect(result).toBeNull()
    })

    it('자격 증명이 없으면 null을 반환해야 한다', async () => {
      const { authConfig } = await import('@/auth.config')
      const credentialsProvider = authConfig.providers?.find(
        (p: { id?: string }) => p.id === 'credentials'
      ) as { authorize?: (credentials: Record<string, unknown>) => Promise<unknown> }

      const result = await credentialsProvider?.authorize?.({})

      expect(result).toBeNull()
    })
  })

  describe('JWT Callback', () => {
    it('최초 로그인 시 사용자 토큰 정보를 JWT에 저장해야 한다', async () => {
      const { authConfig } = await import('@/auth.config')

      const mockUser = {
        id: '1',
        email: 'test@example.com',
        name: 'TestUser',
        accessToken: 'mock-access-token',
        refreshToken: 'mock-refresh-token',
      }

      const token = {}

      const result = await authConfig.callbacks?.jwt?.({
        token,
        user: mockUser,
        account: null,
        trigger: 'signIn',
      } as Parameters<NonNullable<typeof authConfig.callbacks>['jwt']>[0])

      expect(result).toMatchObject({
        id: '1',
        accessToken: 'mock-access-token',
        refreshToken: 'mock-refresh-token',
      })
    })

    it('기존 토큰이 있으면 유지해야 한다', async () => {
      const { authConfig } = await import('@/auth.config')

      const existingToken = {
        id: '1',
        email: 'test@example.com',
        accessToken: 'existing-access-token',
        refreshToken: 'existing-refresh-token',
        accessTokenExpires: Date.now() + 15 * 60 * 1000,
      }

      const result = await authConfig.callbacks?.jwt?.({
        token: existingToken,
        user: undefined as unknown as Parameters<NonNullable<typeof authConfig.callbacks>['jwt']>[0]['user'],
        account: null,
        trigger: 'update',
      } as Parameters<NonNullable<typeof authConfig.callbacks>['jwt']>[0])

      expect(result).toMatchObject({
        accessToken: 'existing-access-token',
        refreshToken: 'existing-refresh-token',
      })
    })
  })

  describe('Google OAuth Provider', () => {
    it('google-oauth Provider가 설정되어 있어야 한다', async () => {
      const { authConfig } = await import('@/auth.config')

      const googleOAuthProvider = authConfig.providers?.find(
        (p: { id?: string }) => p.id === 'google-oauth'
      )
      expect(googleOAuthProvider).toBeDefined()
    })

    it('올바른 authorization code로 로그인 시 사용자 정보를 반환해야 한다', async () => {
      const mockUser = {
        userId: '1',
        email: 'test@example.com',
        nickname: 'GoogleUser',
        accessToken: 'mock-access-token',
        refreshToken: 'mock-refresh-token',
      }

      // API response wrapper
      mockFetch.mockResolvedValueOnce({
        ok: true,
        json: async () => ({
          success: true,
          data: mockUser,
        }),
      } as Response)

      const { authConfig } = await import('@/auth.config')
      const googleOAuthProvider = authConfig.providers?.find(
        (p: { id?: string }) => p.id === 'google-oauth'
      ) as { authorize?: (credentials: Record<string, unknown>) => Promise<unknown> }

      const result = await googleOAuthProvider?.authorize?.({
        code: 'valid-authorization-code',
      })

      expect(result).toEqual({
        id: mockUser.userId,
        email: mockUser.email,
        name: mockUser.nickname,
        accessToken: mockUser.accessToken,
        refreshToken: mockUser.refreshToken,
      })
    })

    it('잘못된 authorization code로 로그인 시 null을 반환해야 한다', async () => {
      mockFetch.mockResolvedValueOnce({
        ok: false,
        status: 400,
        json: async () => ({ message: 'Invalid authorization code' }),
      } as Response)

      const { authConfig } = await import('@/auth.config')
      const googleOAuthProvider = authConfig.providers?.find(
        (p: { id?: string }) => p.id === 'google-oauth'
      ) as { authorize?: (credentials: Record<string, unknown>) => Promise<unknown> }

      const result = await googleOAuthProvider?.authorize?.({
        code: 'invalid-code',
      })

      expect(result).toBeNull()
    })

    it('authorization code가 없으면 null을 반환해야 한다', async () => {
      const { authConfig } = await import('@/auth.config')
      const googleOAuthProvider = authConfig.providers?.find(
        (p: { id?: string }) => p.id === 'google-oauth'
      ) as { authorize?: (credentials: Record<string, unknown>) => Promise<unknown> }

      const result = await googleOAuthProvider?.authorize?.({})

      expect(result).toBeNull()
    })
  })

  describe('Session Callback', () => {
    it('세션에 사용자 ID와 accessToken을 포함해야 한다', async () => {
      const { authConfig } = await import('@/auth.config')

      const mockToken = {
        id: '1',
        email: 'test@example.com',
        accessToken: 'mock-access-token',
        refreshToken: 'mock-refresh-token',
      }

      const mockSession = {
        user: {
          email: 'test@example.com',
        },
        expires: new Date().toISOString(),
      }

      const result = await authConfig.callbacks?.session?.({
        session: mockSession,
        token: mockToken,
      } as Parameters<NonNullable<typeof authConfig.callbacks>['session']>[0])

      expect(result?.user?.id).toBe('1')
      expect(result?.user?.accessToken).toBe('mock-access-token')
    })

    it('토큰에 에러가 있으면 세션에 에러를 포함해야 한다', async () => {
      const { authConfig } = await import('@/auth.config')

      const mockToken = {
        id: '1',
        email: 'test@example.com',
        error: 'RefreshAccessTokenError',
      }

      const mockSession = {
        user: {
          email: 'test@example.com',
        },
        expires: new Date().toISOString(),
      }

      const result = await authConfig.callbacks?.session?.({
        session: mockSession,
        token: mockToken,
      } as Parameters<NonNullable<typeof authConfig.callbacks>['session']>[0])

      expect(result?.error).toBe('RefreshAccessTokenError')
    })
  })
})
