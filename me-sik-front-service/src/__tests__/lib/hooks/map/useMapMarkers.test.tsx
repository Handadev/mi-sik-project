import { describe, it, expect, jest, beforeEach } from '@jest/globals'
import { renderHook, waitFor, act } from '@testing-library/react'
import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import type { ReactNode } from 'react'

// Mock API functions
const mockGetMapMarkers = jest.fn()
const mockGetViewportRestaurants = jest.fn()

jest.mock('@/lib/api/restaurant', () => ({
  getMapMarkers: () => mockGetMapMarkers(),
  getViewportRestaurants: () => mockGetViewportRestaurants(),
}))

// Test fixtures
const mockMarkerResponse = {
  markers: [
    {
      id: 'marker-1',
      name: '테스트 한식당',
      lat: 37.5665,
      lng: 126.978,
      foodTypes: ['한식'],
      mainCategory: 'KOREAN' as const,
    },
    {
      id: 'marker-2',
      name: '테스트 일식당',
      lat: 37.567,
      lng: 126.979,
      foodTypes: ['일식'],
      mainCategory: 'JAPANESE' as const,
    },
  ],
  resolution: 6,
  totalCount: 2,
}

const mockViewportResponse = {
  restaurants: [
    {
      id: 'rest-1',
      name: '근처 한식당',
      address: '서울시 중구',
      coordinates: { longitude: 126.978, latitude: 37.5665 },
      phone: null,
      foodTypes: ['한식'],
      mainCategory: 'KOREAN',
      mainCategoryLabel: '한식',
      parkingYn: null,
      valetYn: null,
      province: 'SEOUL',
      score: null,
      operatingHour: null,
      menu: null,
      distance: 100,
      avgRating: 4.5,
      reviewCount: 10,
      createdAt: '2024-01-01T00:00:00Z',
    },
  ],
  pageInfo: {
    page: 0,
    size: 100,
    totalElements: 1,
    totalPages: 1,
    hasNext: false,
    hasPrevious: false,
  },
}

describe('useMapMarkers hook', () => {
  let queryClient: QueryClient

  const wrapper = ({ children }: { children: ReactNode }) => (
    <QueryClientProvider client={queryClient}>{children}</QueryClientProvider>
  )

  beforeEach(() => {
    jest.clearAllMocks()
    queryClient = new QueryClient({
      defaultOptions: {
        queries: {
          retry: false,
        },
      },
    })
  })

  it('줌 레벨 < 13일 때 markers API를 사용해야 한다', async () => {
    mockGetMapMarkers.mockResolvedValueOnce(mockMarkerResponse)

    const { useMapMarkers } = await import('@/lib/hooks/map/useMapMarkers')
    const { result } = renderHook(
      () =>
        useMapMarkers({
          center: { lat: 37.5665, lng: 126.978 },
          zoom: 10,
        }),
      { wrapper }
    )

    await waitFor(
      () => {
        expect(result.current.isLoading).toBe(false)
      },
      { timeout: 1000 }
    )

    expect(mockGetMapMarkers).toHaveBeenCalled()
    expect(mockGetViewportRestaurants).not.toHaveBeenCalled()
    expect(result.current.markers).toHaveLength(2)
  })

  it('줌 레벨 >= 13이고 bounds가 있을 때 viewport API를 사용해야 한다', async () => {
    mockGetViewportRestaurants.mockResolvedValueOnce(mockViewportResponse)

    const mockBounds = { swLat: 37.5, swLng: 126.9, neLat: 37.6, neLng: 127.0 }
    const { useMapMarkers } = await import('@/lib/hooks/map/useMapMarkers')
    const { result } = renderHook(
      () =>
        useMapMarkers({
          center: { lat: 37.5665, lng: 126.978 },
          zoom: 15,
          bounds: mockBounds,
        }),
      { wrapper }
    )

    await waitFor(
      () => {
        expect(result.current.isLoading).toBe(false)
      },
      { timeout: 1000 }
    )

    expect(mockGetViewportRestaurants).toHaveBeenCalled()
    expect(mockGetMapMarkers).not.toHaveBeenCalled()
    expect(result.current.markers).toHaveLength(1)
  })

  it('clusterMarkers 형식으로 변환되어야 한다', async () => {
    mockGetMapMarkers.mockResolvedValueOnce(mockMarkerResponse)

    const { useMapMarkers } = await import('@/lib/hooks/map/useMapMarkers')
    const { result } = renderHook(
      () =>
        useMapMarkers({
          center: { lat: 37.5665, lng: 126.978 },
          zoom: 10,
        }),
      { wrapper }
    )

    await waitFor(
      () => {
        expect(result.current.isLoading).toBe(false)
      },
      { timeout: 1000 }
    )

    expect(result.current.clusterMarkers).toHaveLength(2)
    expect(result.current.clusterMarkers[0]).toEqual({
      id: 'marker-1',
      lat: 37.5665,
      lng: 126.978,
      title: '테스트 한식당',
      data: { foodTypes: ['한식'] },
    })
  })

  it('enabled=false일 때 쿼리를 실행하지 않아야 한다', async () => {
    const { useMapMarkers } = await import('@/lib/hooks/map/useMapMarkers')
    const { result } = renderHook(
      () =>
        useMapMarkers({
          center: { lat: 37.5665, lng: 126.978 },
          zoom: 10,
          enabled: false,
        }),
      { wrapper }
    )

    expect(result.current.markers).toHaveLength(0)
    expect(mockGetMapMarkers).not.toHaveBeenCalled()
  })

  it('에러 발생 시 isError가 true여야 한다', async () => {
    mockGetMapMarkers.mockRejectedValueOnce(new Error('Network error'))

    const { useMapMarkers } = await import('@/lib/hooks/map/useMapMarkers')
    const { result } = renderHook(
      () =>
        useMapMarkers({
          center: { lat: 37.5665, lng: 126.978 },
          zoom: 10,
        }),
      { wrapper }
    )

    await waitFor(
      () => {
        expect(result.current.isError).toBe(true)
      },
      { timeout: 1000 }
    )

    expect(result.current.error).toBeTruthy()
  })

  describe('autoFetch 옵션', () => {
    it('autoFetch=false일 때 center/zoom 변경 시 API를 호출하지 않아야 한다', async () => {
      const { useMapMarkers } = await import('@/lib/hooks/map/useMapMarkers')
      const { result, rerender } = renderHook(
        ({ center, zoom }) =>
          useMapMarkers({
            center,
            zoom,
            autoFetch: false,
          }),
        {
          wrapper,
          initialProps: { center: { lat: 37.5665, lng: 126.978 }, zoom: 10 },
        }
      )

      // 초기에는 호출되지 않아야 함
      expect(mockGetMapMarkers).not.toHaveBeenCalled()

      // center 변경
      rerender({ center: { lat: 37.57, lng: 126.98 }, zoom: 10 })

      // 디바운스 대기
      await act(async () => {
        await new Promise((resolve) => setTimeout(resolve, 400))
      })

      // 여전히 호출되지 않아야 함
      expect(mockGetMapMarkers).not.toHaveBeenCalled()
      expect(mockGetViewportRestaurants).not.toHaveBeenCalled()
    })

    it('autoFetch=false일 때 refetch() 명시 호출로만 API를 실행해야 한다', async () => {
      mockGetMapMarkers.mockResolvedValueOnce(mockMarkerResponse)

      const { useMapMarkers } = await import('@/lib/hooks/map/useMapMarkers')
      const { result } = renderHook(
        () =>
          useMapMarkers({
            center: { lat: 37.5665, lng: 126.978 },
            zoom: 10,
            autoFetch: false,
          }),
        { wrapper }
      )

      // 초기에는 호출되지 않아야 함
      expect(mockGetMapMarkers).not.toHaveBeenCalled()

      // 명시적 refetch 호출
      await act(async () => {
        result.current.refetch()
      })

      await waitFor(
        () => {
          expect(mockGetMapMarkers).toHaveBeenCalled()
        },
        { timeout: 1000 }
      )

      expect(result.current.markers).toHaveLength(2)
    })

    it('autoFetch 기본값(true)일 때는 기존처럼 자동 호출되어야 한다', async () => {
      mockGetMapMarkers.mockResolvedValueOnce(mockMarkerResponse)

      const { useMapMarkers } = await import('@/lib/hooks/map/useMapMarkers')
      const { result } = renderHook(
        () =>
          useMapMarkers({
            center: { lat: 37.5665, lng: 126.978 },
            zoom: 10,
          }),
        { wrapper }
      )

      await waitFor(
        () => {
          expect(result.current.isLoading).toBe(false)
        },
        { timeout: 1000 }
      )

      expect(mockGetMapMarkers).toHaveBeenCalled()
    })

    it('initialFetch=true일 때 첫 마운트에서 한 번 자동 호출되어야 한다', async () => {
      mockGetMapMarkers.mockResolvedValueOnce(mockMarkerResponse)

      const { useMapMarkers } = await import('@/lib/hooks/map/useMapMarkers')
      const { result } = renderHook(
        () =>
          useMapMarkers({
            center: { lat: 37.5665, lng: 126.978 },
            zoom: 10,
            autoFetch: false,
            initialFetch: true,
          }),
        { wrapper }
      )

      await waitFor(
        () => {
          expect(mockGetMapMarkers).toHaveBeenCalledTimes(1)
        },
        { timeout: 1000 }
      )

      await waitFor(
        () => {
          expect(result.current.markers).toHaveLength(2)
        },
        { timeout: 1000 }
      )
    })
  })
})
