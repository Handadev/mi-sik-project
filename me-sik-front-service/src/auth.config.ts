import type { NextAuthConfig } from 'next-auth'
import Credentials from 'next-auth/providers/credentials'
import {
  refreshAccessToken,
  shouldRefreshToken,
} from '@/lib/auth/token-refresh'

// 서버 사이드에서는 Docker 내부 네트워크 주소 사용
const API_URL = process.env.API_BASE_URL || process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080'

export const authConfig: NextAuthConfig = {
  secret: process.env.AUTH_SECRET || process.env.NEXTAUTH_SECRET,
  providers: [
    Credentials({
      id: 'credentials',
      name: 'Credentials',
      credentials: {
        email: { label: 'Email', type: 'email' },
        password: { label: 'Password', type: 'password' },
      },
      async authorize(credentials) {
        if (!credentials?.email || !credentials?.password) {
          return null
        }

        try {
          const response = await fetch(`${API_URL}/api/v1/auth/login`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
              email: credentials.email,
              password: credentials.password,
            }),
          })

          if (!response.ok) {
            return null
          }

          const data = await response.json()

          return {
            id: data.userId,
            email: data.email,
            name: data.nickname,
            accessToken: data.accessToken,
            refreshToken: data.refreshToken,
          }
        } catch (error) {
          console.error('Auth error:', error)
          return null
        }
      },
    }),
    // Google OAuth Provider - 백엔드 OAuth 콜백 연동
    Credentials({
      id: 'google-oauth',
      name: 'Google OAuth',
      credentials: {
        code: { label: 'Authorization Code', type: 'text' },
      },
      async authorize(credentials) {
        if (!credentials?.code) {
          return null
        }

        try {
          const response = await fetch(
            `${API_URL}/api/v1/auth/oauth/google/callback?code=${encodeURIComponent(credentials.code as string)}`,
            {
              method: 'GET',
              headers: { 'Content-Type': 'application/json' },
            }
          )

          if (!response.ok) {
            return null
          }

          const result = await response.json()
          const data = result.data || result

          return {
            id: data.userId,
            email: data.email,
            name: data.nickname,
            accessToken: data.accessToken,
            refreshToken: data.refreshToken,
          }
        } catch (error) {
          console.error('Google OAuth error:', error)
          return null
        }
      },
    }),
  ],

  session: {
    strategy: 'jwt',
    maxAge: 7 * 24 * 60 * 60, // 7일 (Refresh Token 만료와 동일)
  },

  pages: {
    signIn: '/login',
    error: '/login',
  },

  callbacks: {
    async jwt({ token, user }) {
      // 최초 로그인 시 user 객체가 존재
      if (user) {
        token.id = user.id
        token.accessToken = user.accessToken
        token.refreshToken = user.refreshToken
        token.accessTokenExpires = Date.now() + 15 * 60 * 1000 // 15분
      }

      // 토큰 갱신이 필요한지 확인
      if (shouldRefreshToken(token)) {
        return refreshAccessToken(token)
      }

      return token
    },

    async session({ session, token }) {
      if (token) {
        session.user.id = token.id as string
        session.user.accessToken = token.accessToken as string

        if (token.error) {
          session.error = token.error as string
        }
      }

      return session
    },
  },

  trustHost: true,
}
