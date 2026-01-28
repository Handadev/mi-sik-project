export interface Admin {
  id: string
  email: string
  name: string
  role: AdminRole
  createdAt: string
  lastLoginAt?: string
}

export type AdminRole = 'SUPER_ADMIN' | 'ADMIN' | 'MODERATOR'

export interface LoginStep1Response {
  status: 'OTP_REQUIRED'
  tempToken: string
  message: string
}

export interface LoginStep2Response {
  accessToken: string
  refreshToken: string
  expiresIn: number
}

export interface SignupResponse {
  message: string
  email: string
}

export interface OtpSetupResponse {
  qrCodeUrl: string
  secret: string
  message: string
}

export interface EmailVerificationResponse {
  verified: boolean
  message: string
}

export type AuthStatus =
  | 'idle'
  | 'loading'
  | 'authenticated'
  | 'unauthenticated'
  | 'otp_required'
  | 'email_verification_required'
  | 'otp_setup_required'
