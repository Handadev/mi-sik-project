import { describe, it, expect, jest, beforeEach } from '@jest/globals'

// jest.mock은 hoisting되므로 jest.fn()을 factory 내에서 생성
jest.mock('sonner', () => {
  const mockError = jest.fn()
  return {
    toast: { error: mockError },
    __mockToastError: mockError,
  }
})

jest.mock('@/lib/stores/authStore', () => {
  const mockLogout = jest.fn()
  return {
    useAuthStore: {
      getState: () => ({ logout: mockLogout }),
    },
    __mockLogout: mockLogout,
  }
})

// eslint-disable-next-line @typescript-eslint/no-explicit-any
const { __mockToastError: mockToastError } = jest.requireMock('sonner') as any
// eslint-disable-next-line @typescript-eslint/no-explicit-any
const { __mockLogout: mockLogout } = jest.requireMock('@/lib/stores/authStore') as any

import {
  parseAuthErrorCode,
  getAuthErrorMessage,
  handleUnauthorized,
  resetHandling401,
} from '@/lib/api/handle401'

beforeEach(() => {
  mockToastError.mockClear()
  mockLogout.mockClear()
  resetHandling401()
})

describe('parseAuthErrorCode', () => {
  it('admin-service 포맷에서 code를 추출한다', () => {
    const result = parseAuthErrorCode({
      code: 'SESSION_INACTIVE',
      message: '세션이 비활성 상태입니다',
    })
    expect(result).toBe('SESSION_INACTIVE')
  })

  it('gateway 포맷에서 error.code를 추출한다', () => {
    const result = parseAuthErrorCode({
      success: false,
      error: { code: 'TOKEN_EXPIRED', message: 'Token expired' },
    })
    expect(result).toBe('TOKEN_EXPIRED')
  })

  it('gateway 포맷에서 UNAUTHORIZED 코드를 추출한다', () => {
    const result = parseAuthErrorCode({
      success: false,
      error: { code: 'UNAUTHORIZED', message: 'Unauthorized' },
    })
    expect(result).toBe('UNAUTHORIZED')
  })

  it('null body이면 UNAUTHORIZED를 반환한다', () => {
    expect(parseAuthErrorCode(null)).toBe('UNAUTHORIZED')
  })

  it('undefined body이면 UNAUTHORIZED를 반환한다', () => {
    expect(parseAuthErrorCode(undefined)).toBe('UNAUTHORIZED')
  })

  it('빈 객체이면 UNAUTHORIZED를 반환한다', () => {
    expect(parseAuthErrorCode({})).toBe('UNAUTHORIZED')
  })

  it('문자열 body이면 UNAUTHORIZED를 반환한다', () => {
    expect(parseAuthErrorCode('some string')).toBe('UNAUTHORIZED')
  })
})

describe('getAuthErrorMessage', () => {
  it('SESSION_INACTIVE 메시지를 반환한다', () => {
    expect(getAuthErrorMessage('SESSION_INACTIVE')).toBe(
      '30분간 활동이 없어 자동 로그아웃되었습니다'
    )
  })

  it('TOKEN_EXPIRED 메시지를 반환한다', () => {
    expect(getAuthErrorMessage('TOKEN_EXPIRED')).toBe('세션이 만료되었습니다')
  })

  it('UNAUTHORIZED 기본 메시지를 반환한다', () => {
    expect(getAuthErrorMessage('UNAUTHORIZED')).toBe('로그인이 필요합니다')
  })

  it('알 수 없는 코드에 대해 기본 메시지를 반환한다', () => {
    expect(getAuthErrorMessage('UNKNOWN_CODE')).toBe('로그인이 필요합니다')
  })
})

describe('handleUnauthorized', () => {
  it('SESSION_INACTIVE body에 대해 토스트를 표시하고 로그아웃한다', () => {
    const code = handleUnauthorized({
      code: 'SESSION_INACTIVE',
      message: '세션이 비활성 상태입니다',
    })

    expect(code).toBe('SESSION_INACTIVE')
    expect(mockToastError).toHaveBeenCalledWith(
      '30분간 활동이 없어 자동 로그아웃되었습니다'
    )
    expect(mockLogout).toHaveBeenCalled()
  })

  it('gateway 포맷 TOKEN_EXPIRED body를 처리한다', () => {
    const code = handleUnauthorized({
      success: false,
      error: { code: 'TOKEN_EXPIRED', message: 'Token expired' },
    })

    expect(code).toBe('TOKEN_EXPIRED')
    expect(mockToastError).toHaveBeenCalledWith('세션이 만료되었습니다')
    expect(mockLogout).toHaveBeenCalled()
  })

  it('null body에 대해 기본 UNAUTHORIZED로 처리한다', () => {
    const code = handleUnauthorized(null)

    expect(code).toBe('UNAUTHORIZED')
    expect(mockToastError).toHaveBeenCalledWith('로그인이 필요합니다')
    expect(mockLogout).toHaveBeenCalled()
  })

  it('병렬 호출 시 토스트/로그아웃을 1회만 실행한다', () => {
    handleUnauthorized({ code: 'SESSION_INACTIVE', message: '' })
    handleUnauthorized({ code: 'SESSION_INACTIVE', message: '' })
    handleUnauthorized({ code: 'SESSION_INACTIVE', message: '' })

    expect(mockToastError).toHaveBeenCalledTimes(1)
    expect(mockLogout).toHaveBeenCalledTimes(1)
  })

  it('resetHandling401 후에는 다시 실행할 수 있다', () => {
    handleUnauthorized({ code: 'SESSION_INACTIVE', message: '' })
    expect(mockToastError).toHaveBeenCalledTimes(1)

    resetHandling401()
    handleUnauthorized({ code: 'SESSION_INACTIVE', message: '' })
    expect(mockToastError).toHaveBeenCalledTimes(2)
  })
})
