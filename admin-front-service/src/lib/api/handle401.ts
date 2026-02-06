import { ERROR_CODES, ERROR_MESSAGES } from '@/types/api'

let isHandling401 = false

const AUTH_ERROR_MESSAGES: Record<string, string> = {
  [ERROR_CODES.SESSION_INACTIVE]: ERROR_MESSAGES[ERROR_CODES.SESSION_INACTIVE],
  [ERROR_CODES.INACTIVE_TIMEOUT]: ERROR_MESSAGES[ERROR_CODES.INACTIVE_TIMEOUT],
  [ERROR_CODES.TOKEN_EXPIRED]: ERROR_MESSAGES[ERROR_CODES.TOKEN_EXPIRED],
  [ERROR_CODES.UNAUTHORIZED]: ERROR_MESSAGES[ERROR_CODES.UNAUTHORIZED],
}

const DEFAULT_MESSAGE = ERROR_MESSAGES[ERROR_CODES.UNAUTHORIZED]

/**
 * 401 응답 body에서 에러 코드를 추출한다.
 * Gateway 포맷: { success: false, error: { code, message } }
 * Admin-service 포맷: { code, message }
 */
export function parseAuthErrorCode(body: unknown): string {
  if (!body || typeof body !== 'object') {
    return 'UNAUTHORIZED'
  }

  const obj = body as Record<string, unknown>

  // Gateway 포맷: { error: { code: "..." } }
  if (obj.error && typeof obj.error === 'object') {
    const errorObj = obj.error as Record<string, unknown>
    if (typeof errorObj.code === 'string') {
      return errorObj.code
    }
  }

  // Admin-service 포맷: { code: "..." }
  if (typeof obj.code === 'string') {
    return obj.code
  }

  return 'UNAUTHORIZED'
}

/**
 * 에러 코드에 해당하는 한국어 메시지를 반환한다.
 */
export function getAuthErrorMessage(code: string): string {
  return AUTH_ERROR_MESSAGES[code] || DEFAULT_MESSAGE
}

/**
 * 풀 리로드로 /login 페이지로 이동한다.
 * React 컨텍스트 밖이므로 window.location을 사용한다.
 */
export function redirectToLogin(): void {
  window.location.href = '/login'
}

/**
 * 401 응답을 글로벌로 처리한다.
 * toast → logout → redirect를 수행하고, 병렬 API 호출 시 1회만 실행한다.
 * @returns 추출된 에러 코드
 */
export function handleUnauthorized(body: unknown): string {
  const code = parseAuthErrorCode(body)
  const message = getAuthErrorMessage(code)

  if (!isHandling401) {
    isHandling401 = true

    // Lazy import: 모듈 초기화 시점이 아닌 실행 시점에 가져와야
    // jest.mock이 확실히 적용됨
    // eslint-disable-next-line @typescript-eslint/no-require-imports
    const { toast } = require('sonner')
    // eslint-disable-next-line @typescript-eslint/no-require-imports
    const { useAuthStore } = require('@/lib/stores/authStore')

    toast.error(message)
    useAuthStore.getState().logout()
    redirectToLogin()
  }

  return code
}

/**
 * 중복 방지 플래그를 리셋한다. (테스트용)
 */
export function resetHandling401(): void {
  isHandling401 = false
}
