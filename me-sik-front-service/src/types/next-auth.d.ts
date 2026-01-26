import { DefaultSession, DefaultUser } from 'next-auth'
import { DefaultJWT } from 'next-auth/jwt'

declare module 'next-auth' {
  interface Session {
    user: {
      id: string
      nickname?: string
      profileImageUrl?: string
      provider?: 'LOCAL' | 'GOOGLE'
      createdAt?: string
      accessToken?: string
      refreshToken?: string
    } & DefaultSession['user']
    error?: string
  }

  interface User extends DefaultUser {
    nickname?: string
    profileImageUrl?: string
    provider?: 'LOCAL' | 'GOOGLE'
    createdAt?: string
    accessToken?: string
    refreshToken?: string
  }
}

declare module 'next-auth/jwt' {
  interface JWT extends DefaultJWT {
    id?: string
    accessToken?: string
    refreshToken?: string
    accessTokenExpires?: number
    error?: string
  }
}
