import { publicApiClient, apiClient } from './client'
import type {
  LoginStep1Response,
  LoginStep2Response,
  SignupResponse,
  OtpSetupResponse,
  EmailVerificationResponse,
} from '@/types/auth'
import type { ApiResponse } from '@/types/api'

export async function signup(data: {
  email: string
  password: string
  name: string
}): Promise<ApiResponse<SignupResponse>> {
  return publicApiClient('/api/v1/admin/auth/signup', {
    method: 'POST',
    body: data,
  })
}

export async function verifyEmail(
  token: string
): Promise<ApiResponse<EmailVerificationResponse>> {
  return publicApiClient('/api/v1/admin/auth/verify-email', {
    method: 'POST',
    body: { token },
  })
}

export async function loginStep1(data: {
  email: string
  password: string
}): Promise<ApiResponse<LoginStep1Response>> {
  return publicApiClient('/api/v1/admin/auth/login', {
    method: 'POST',
    body: data,
  })
}

export async function loginStep2(data: {
  tempToken: string
  otpCode: string
}): Promise<ApiResponse<LoginStep2Response>> {
  return publicApiClient('/api/v1/admin/auth/login/otp', {
    method: 'POST',
    body: data,
  })
}

export async function setupOtp(
  accessToken: string
): Promise<ApiResponse<OtpSetupResponse>> {
  return apiClient(
    '/api/v1/admin/auth/otp/setup',
    { method: 'POST' },
    accessToken
  )
}

export async function verifyOtpSetup(
  otpCode: string,
  accessToken: string
): Promise<ApiResponse<{ verified: boolean }>> {
  return apiClient(
    '/api/v1/admin/auth/otp/verify',
    {
      method: 'POST',
      body: { otpCode },
    },
    accessToken
  )
}

export async function logout(accessToken: string): Promise<void> {
  return apiClient(
    '/api/v1/admin/auth/logout',
    { method: 'POST' },
    accessToken
  )
}

export async function refreshToken(
  refreshToken: string
): Promise<ApiResponse<LoginStep2Response>> {
  return publicApiClient('/api/v1/admin/auth/refresh', {
    method: 'POST',
    body: { refreshToken },
  })
}

export async function requestOtpRecovery(email: string): Promise<ApiResponse<{ message: string }>> {
  return publicApiClient('/api/v1/admin/auth/otp/recovery', {
    method: 'POST',
    body: { email },
  })
}
