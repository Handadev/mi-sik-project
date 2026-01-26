import { publicApiClient } from './client'
import {
  SignupRequest,
  SignupResponse,
  OAuthUrlResponse,
} from '@/types/auth'

/**
 * 회원가입 API
 */
export async function signup(data: SignupRequest): Promise<SignupResponse> {
  return publicApiClient<SignupResponse>('/api/v1/auth/signup', {
    method: 'POST',
    body: data,
  })
}

/**
 * Google OAuth 인증 URL 조회
 */
export async function getGoogleOAuthUrl(): Promise<OAuthUrlResponse> {
  return publicApiClient<OAuthUrlResponse>('/api/v1/auth/oauth/google/url', {
    method: 'GET',
  })
}
