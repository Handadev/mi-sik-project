export interface ApiResponse<T> {
  success: boolean
  data?: T
  error?: ApiError
}

export interface ApiError {
  code: string
  message: string
  details?: Record<string, string>
}

export const ERROR_CODES = {
  DUPLICATE_EMAIL: 'DUPLICATE_EMAIL',
  INVALID_CREDENTIALS: 'INVALID_CREDENTIALS',
  INVALID_PASSWORD: 'INVALID_PASSWORD',
  VALIDATION_ERROR: 'VALIDATION_ERROR',
  RATE_LIMIT_EXCEEDED: 'RATE_LIMIT_EXCEEDED',
  UNAUTHORIZED: 'UNAUTHORIZED',
  INTERNAL_ERROR: 'INTERNAL_ERROR',
} as const

export type ErrorCode = (typeof ERROR_CODES)[keyof typeof ERROR_CODES]

export const ERROR_MESSAGES: Record<ErrorCode, string> = {
  [ERROR_CODES.DUPLICATE_EMAIL]: '이미 등록된 이메일입니다',
  [ERROR_CODES.INVALID_CREDENTIALS]: '이메일 또는 비밀번호가 올바르지 않습니다',
  [ERROR_CODES.INVALID_PASSWORD]: '현재 비밀번호가 올바르지 않습니다',
  [ERROR_CODES.VALIDATION_ERROR]: '입력값을 다시 확인해주세요',
  [ERROR_CODES.RATE_LIMIT_EXCEEDED]: '잠시 후 다시 시도해주세요',
  [ERROR_CODES.UNAUTHORIZED]: '로그인이 필요합니다',
  [ERROR_CODES.INTERNAL_ERROR]: '서버 오류가 발생했습니다',
}

export function getErrorMessage(code: string): string {
  return ERROR_MESSAGES[code as ErrorCode] || '알 수 없는 오류가 발생했습니다'
}
