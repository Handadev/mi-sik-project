export interface ApiResponse<T> {
  success: boolean
  data?: T
  message?: string
}

export interface ApiError {
  code: string
  message: string
  timestamp?: string
}

export const ERROR_CODES = {
  DUPLICATE_EMAIL: 'DUPLICATE_EMAIL',
  INVALID_CREDENTIALS: 'INVALID_CREDENTIALS',
  INVALID_OTP: 'INVALID_OTP',
  OTP_EXPIRED: 'OTP_EXPIRED',
  OTP_NOT_SETUP: 'OTP_NOT_SETUP',
  EMAIL_NOT_VERIFIED: 'EMAIL_NOT_VERIFIED',
  VALIDATION_ERROR: 'VALIDATION_ERROR',
  RATE_LIMIT_EXCEEDED: 'RATE_LIMIT_EXCEEDED',
  UNAUTHORIZED: 'UNAUTHORIZED',
  TOKEN_EXPIRED: 'TOKEN_EXPIRED',
  INACTIVE_TIMEOUT: 'INACTIVE_TIMEOUT',
  SESSION_INACTIVE: 'SESSION_INACTIVE',
  INTERNAL_ERROR: 'INTERNAL_ERROR',
} as const

export type ErrorCode = (typeof ERROR_CODES)[keyof typeof ERROR_CODES]

export const ERROR_MESSAGES: Record<ErrorCode, string> = {
  [ERROR_CODES.DUPLICATE_EMAIL]: '이미 등록된 이메일입니다',
  [ERROR_CODES.INVALID_CREDENTIALS]: '이메일 또는 비밀번호가 올바르지 않습니다',
  [ERROR_CODES.INVALID_OTP]: 'OTP 코드가 올바르지 않습니다',
  [ERROR_CODES.OTP_EXPIRED]: 'OTP 인증 시간이 만료되었습니다',
  [ERROR_CODES.OTP_NOT_SETUP]: 'OTP 설정이 필요합니다',
  [ERROR_CODES.EMAIL_NOT_VERIFIED]: '이메일 인증이 필요합니다',
  [ERROR_CODES.VALIDATION_ERROR]: '입력값을 다시 확인해주세요',
  [ERROR_CODES.RATE_LIMIT_EXCEEDED]: '잠시 후 다시 시도해주세요',
  [ERROR_CODES.UNAUTHORIZED]: '로그인이 필요합니다',
  [ERROR_CODES.TOKEN_EXPIRED]: '세션이 만료되었습니다',
  [ERROR_CODES.INACTIVE_TIMEOUT]: '30분간 활동이 없어 자동 로그아웃되었습니다',
  [ERROR_CODES.SESSION_INACTIVE]: '30분간 활동이 없어 자동 로그아웃되었습니다',
  [ERROR_CODES.INTERNAL_ERROR]: '서버 오류가 발생했습니다',
}

export function getErrorMessage(code: string): string {
  return ERROR_MESSAGES[code as ErrorCode] || '알 수 없는 오류가 발생했습니다'
}
