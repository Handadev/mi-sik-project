import type { JWT } from 'next-auth/jwt'

const API_URL = process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080'

// 토큰 갱신 버퍼 시간 (1분 전에 갱신)
const TOKEN_REFRESH_BUFFER = 60 * 1000

interface TokenWithExpiry extends JWT {
  accessToken?: string
  refreshToken?: string
  accessTokenExpires?: number
  error?: string
}

/**
 * 토큰을 갱신해야 하는지 확인
 */
export function shouldRefreshToken(token: Partial<TokenWithExpiry>): boolean {
  if (!token.accessTokenExpires) {
    return true
  }

  // 만료 1분 전부터 갱신 시도
  return Date.now() >= token.accessTokenExpires - TOKEN_REFRESH_BUFFER
}

/**
 * Access Token을 갱신
 */
export async function refreshAccessToken(
  token: TokenWithExpiry
): Promise<TokenWithExpiry> {
  if (!token.refreshToken) {
    return {
      ...token,
      error: 'RefreshAccessTokenError',
    }
  }

  try {
    const response = await fetch(`${API_URL}/api/v1/auth/refresh`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify({
        refreshToken: token.refreshToken,
      }),
    })

    if (!response.ok) {
      return {
        ...token,
        error: 'RefreshAccessTokenError',
      }
    }

    const data = await response.json()

    return {
      ...token,
      accessToken: data.accessToken,
      refreshToken: data.refreshToken ?? token.refreshToken,
      accessTokenExpires: Date.now() + 15 * 60 * 1000, // 15분
      error: undefined,
    }
  } catch (error) {
    console.error('Token refresh error:', error)
    return {
      ...token,
      error: 'RefreshAccessTokenError',
    }
  }
}
