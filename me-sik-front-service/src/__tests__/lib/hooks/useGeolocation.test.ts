import { describe, it, expect, jest, beforeEach, afterEach } from '@jest/globals'
import { renderHook, waitFor, act } from '@testing-library/react'

// Geolocation 모킹을 위한 타입
interface MockGeolocation {
  getCurrentPosition: jest.Mock
  watchPosition: jest.Mock
  clearWatch: jest.Mock
}

describe('useGeolocation hook', () => {
  let mockGeolocation: MockGeolocation

  beforeEach(() => {
    // Geolocation API 모킹
    mockGeolocation = {
      getCurrentPosition: jest.fn(),
      watchPosition: jest.fn(),
      clearWatch: jest.fn(),
    }

    Object.defineProperty(navigator, 'geolocation', {
      value: mockGeolocation,
      configurable: true,
      writable: true,
    })
  })

  afterEach(() => {
    jest.clearAllMocks()
  })

  it('초기 상태는 loading=true, position=null이어야 한다', async () => {
    // 위치 조회가 계속 pending 상태를 유지
    mockGeolocation.getCurrentPosition.mockImplementation(() => {
      // 콜백을 호출하지 않음 (pending 상태 유지)
    })

    const { useGeolocation } = await import('@/lib/hooks/useGeolocation')
    const { result } = renderHook(() => useGeolocation())

    expect(result.current.isLoading).toBe(true)
    expect(result.current.position).toBeNull()
    expect(result.current.error).toBeNull()
  })

  it('위치 조회 성공 시 position이 설정되어야 한다', async () => {
    const mockPosition = {
      coords: {
        latitude: 37.5665,
        longitude: 126.978,
        accuracy: 100,
      },
      timestamp: Date.now(),
    }

    mockGeolocation.getCurrentPosition.mockImplementation((success) => {
      success(mockPosition)
    })

    const { useGeolocation } = await import('@/lib/hooks/useGeolocation')
    const { result } = renderHook(() => useGeolocation())

    await waitFor(() => {
      expect(result.current.isLoading).toBe(false)
    })

    expect(result.current.position).toEqual({
      lat: 37.5665,
      lng: 126.978,
    })
    expect(result.current.error).toBeNull()
  })

  it('위치 권한 거부 시 error가 설정되고 기본 위치를 반환해야 한다', async () => {
    const mockError = {
      code: 1, // PERMISSION_DENIED
      message: '위치 권한이 거부되었습니다',
    }

    mockGeolocation.getCurrentPosition.mockImplementation((_, error) => {
      error(mockError)
    })

    const { useGeolocation, DEFAULT_POSITION } = await import(
      '@/lib/hooks/useGeolocation'
    )
    const { result } = renderHook(() => useGeolocation())

    await waitFor(() => {
      expect(result.current.isLoading).toBe(false)
    })

    expect(result.current.position).toEqual(DEFAULT_POSITION)
    expect(result.current.error).toBeTruthy()
    expect(result.current.error?.code).toBe(1)
  })

  it('위치 조회 실패(POSITION_UNAVAILABLE) 시 기본 위치를 반환해야 한다', async () => {
    const mockError = {
      code: 2, // POSITION_UNAVAILABLE
      message: '위치를 사용할 수 없습니다',
    }

    mockGeolocation.getCurrentPosition.mockImplementation((_, error) => {
      error(mockError)
    })

    const { useGeolocation, DEFAULT_POSITION } = await import(
      '@/lib/hooks/useGeolocation'
    )
    const { result } = renderHook(() => useGeolocation())

    await waitFor(() => {
      expect(result.current.isLoading).toBe(false)
    })

    expect(result.current.position).toEqual(DEFAULT_POSITION)
    expect(result.current.error?.code).toBe(2)
  })

  it('위치 조회 타임아웃 시 기본 위치를 반환해야 한다', async () => {
    const mockError = {
      code: 3, // TIMEOUT
      message: '위치 조회 시간이 초과되었습니다',
    }

    mockGeolocation.getCurrentPosition.mockImplementation((_, error) => {
      error(mockError)
    })

    const { useGeolocation, DEFAULT_POSITION } = await import(
      '@/lib/hooks/useGeolocation'
    )
    const { result } = renderHook(() => useGeolocation())

    await waitFor(() => {
      expect(result.current.isLoading).toBe(false)
    })

    expect(result.current.position).toEqual(DEFAULT_POSITION)
    expect(result.current.error?.code).toBe(3)
  })

  it('Geolocation API가 지원되지 않는 환경에서 기본 위치를 반환해야 한다', async () => {
    // Geolocation API 제거
    Object.defineProperty(navigator, 'geolocation', {
      value: undefined,
      configurable: true,
      writable: true,
    })

    const { useGeolocation, DEFAULT_POSITION } = await import(
      '@/lib/hooks/useGeolocation'
    )
    const { result } = renderHook(() => useGeolocation())

    await waitFor(() => {
      expect(result.current.isLoading).toBe(false)
    })

    expect(result.current.position).toEqual(DEFAULT_POSITION)
    expect(result.current.error).toBeTruthy()
  })

  it('enabled=false일 때 위치 조회를 하지 않아야 한다', async () => {
    const { useGeolocation } = await import('@/lib/hooks/useGeolocation')
    const { result } = renderHook(() => useGeolocation({ enabled: false }))

    expect(mockGeolocation.getCurrentPosition).not.toHaveBeenCalled()
    expect(result.current.isLoading).toBe(false)
    expect(result.current.position).toBeNull()
  })

  it('retry 함수 호출 시 위치를 다시 조회해야 한다', async () => {
    let callCount = 0
    const mockPosition = {
      coords: {
        latitude: 37.5665,
        longitude: 126.978,
        accuracy: 100,
      },
      timestamp: Date.now(),
    }

    mockGeolocation.getCurrentPosition.mockImplementation((success, error) => {
      callCount++
      if (callCount === 1) {
        error({ code: 3, message: 'Timeout' })
      } else {
        success(mockPosition)
      }
    })

    const { useGeolocation } = await import('@/lib/hooks/useGeolocation')
    const { result } = renderHook(() => useGeolocation())

    // 첫 번째 호출 - 실패
    await waitFor(() => {
      expect(result.current.error).toBeTruthy()
    })

    // retry 호출
    act(() => {
      result.current.retry()
    })

    // 두 번째 호출 - 성공
    await waitFor(() => {
      expect(result.current.position).toEqual({
        lat: 37.5665,
        lng: 126.978,
      })
    })

    expect(mockGeolocation.getCurrentPosition).toHaveBeenCalledTimes(2)
  })

  it('옵션(timeout, maximumAge 등)이 전달되어야 한다', async () => {
    mockGeolocation.getCurrentPosition.mockImplementation((success) => {
      success({
        coords: { latitude: 37.5665, longitude: 126.978, accuracy: 100 },
        timestamp: Date.now(),
      })
    })

    const { useGeolocation } = await import('@/lib/hooks/useGeolocation')
    renderHook(() =>
      useGeolocation({
        timeout: 5000,
        maximumAge: 60000,
        enableHighAccuracy: true,
      })
    )

    expect(mockGeolocation.getCurrentPosition).toHaveBeenCalledWith(
      expect.any(Function),
      expect.any(Function),
      {
        timeout: 5000,
        maximumAge: 60000,
        enableHighAccuracy: true,
      }
    )
  })
})
