/**
 * @jest-environment node
 */
import { describe, it, expect, jest, beforeEach } from '@jest/globals'
import { NextRequest, NextResponse } from 'next/server'

// Mock next-auth
const mockAuth = jest.fn()
jest.mock('@/auth', () => ({
  auth: () => mockAuth(),
}))

describe('인증 미들웨어', () => {
  beforeEach(() => {
    jest.clearAllMocks()
    jest.resetModules()
  })

  describe('middleware 설정', () => {
    it('middleware.ts 파일이 존재해야 한다', async () => {
      const fs = await import('fs')
      const path = await import('path')

      const filePath = path.join(process.cwd(), 'src/middleware.ts')
      const exists = fs.existsSync(filePath)

      expect(exists).toBe(true)
    })

    it('matcher 설정이 보호 라우트를 포함해야 한다', async () => {
      const { config } = await import('@/middleware')

      expect(config.matcher).toContain('/mypage/:path*')
      expect(config.matcher).toContain('/reviews/write')
    })
  })

  describe('보호 라우트 접근', () => {
    it('미인증 사용자가 /mypage 접근 시 /login으로 리다이렉트해야 한다', async () => {
      mockAuth.mockResolvedValueOnce(null)

      const { middleware } = await import('@/middleware')

      const request = new NextRequest(new URL('http://localhost:3000/mypage'))
      const response = await middleware(request)

      expect(response?.status).toBe(307)
      expect(response?.headers.get('location')).toContain('/login')
    })

    it('미인증 사용자가 /reviews/write 접근 시 /login으로 리다이렉트해야 한다', async () => {
      mockAuth.mockResolvedValueOnce(null)

      const { middleware } = await import('@/middleware')

      const request = new NextRequest(
        new URL('http://localhost:3000/reviews/write')
      )
      const response = await middleware(request)

      expect(response?.status).toBe(307)
      expect(response?.headers.get('location')).toContain('/login')
    })

    it('인증된 사용자는 보호 라우트에 접근할 수 있어야 한다', async () => {
      mockAuth.mockResolvedValueOnce({
        user: { id: '1', email: 'test@example.com' },
      })

      const { middleware } = await import('@/middleware')

      const request = new NextRequest(new URL('http://localhost:3000/mypage'))
      const response = await middleware(request)

      // 리다이렉트 없이 통과 (undefined 또는 NextResponse.next())
      expect(
        response === undefined ||
          response?.status === 200 ||
          !response?.headers.has('location')
      ).toBe(true)
    })

    it('리다이렉트 시 원래 URL을 callbackUrl로 저장해야 한다', async () => {
      mockAuth.mockResolvedValueOnce(null)

      const { middleware } = await import('@/middleware')

      const request = new NextRequest(
        new URL('http://localhost:3000/mypage/settings')
      )
      const response = await middleware(request)

      const location = response?.headers.get('location')
      expect(location).toContain('callbackUrl=')
      expect(location).toContain(encodeURIComponent('/mypage/settings'))
    })
  })

  describe('공개 라우트 접근', () => {
    it('로그인 페이지는 matcher에 포함되지 않아야 한다', async () => {
      const { config } = await import('@/middleware')

      // /login은 matcher에 포함되지 않으므로 middleware가 실행되지 않음
      const matchesLogin = config.matcher.some((pattern: string) => {
        if (pattern.includes(':path*')) {
          const basePattern = pattern.replace('/:path*', '')
          return '/login'.startsWith(basePattern)
        }
        return pattern === '/login'
      })

      expect(matchesLogin).toBe(false)
    })

    it('홈 페이지는 matcher에 포함되지 않아야 한다', async () => {
      const { config } = await import('@/middleware')

      const matchesHome = config.matcher.some((pattern: string) => {
        if (pattern.includes(':path*')) {
          const basePattern = pattern.replace('/:path*', '')
          return '/'.startsWith(basePattern)
        }
        return pattern === '/'
      })

      expect(matchesHome).toBe(false)
    })
  })
})
