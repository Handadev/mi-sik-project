export interface SignupRequest {
  email: string
  password: string
  nickname: string
}

export interface SignupResponse {
  userId: string
  email: string
  nickname: string
  createdAt: string
}

export interface LoginRequest {
  email: string
  password: string
}

export interface LoginResponse {
  userId: string
  email: string
  nickname: string
  accessToken: string
  refreshToken: string
}

export interface RefreshTokenResponse {
  accessToken: string
  refreshToken: string
}

export interface UserProfile {
  id: string
  email: string
  nickname: string
  profileImageUrl?: string
  provider: 'LOCAL' | 'GOOGLE'
  createdAt: string
}

export interface OAuthUrlResponse {
  authorizationUrl: string
}
