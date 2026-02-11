import { describe, it, expect, jest, beforeEach } from '@jest/globals'
import { renderHook, waitFor } from '@testing-library/react'
import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import type { ReactNode } from 'react'

// Mock API functions
const mockGetMapMarkers = jest.fn()

jest.mock('@/lib/api/restaurant', () => ({
  getMapMarkers: () => mockGetMapMarkers(),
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

  it('줌 레벨과 무관하게 항상 markers API를 호출해야 한다', async () => {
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
    expect(result.current.markers).toHaveLength(2)
  })

  it('줌 레벨 15에서도 markers API를 호출해야 한다', async () => {
    mockGetMapMarkers.mockResolvedValueOnce(mockMarkerResponse)

    const { useMapMarkers } = await import('@/lib/hooks/map/useMapMarkers')
    const { result } = renderHook(
      () =>
        useMapMarkers({
          center: { lat: 37.5665, lng: 126.978 },
          zoom: 15,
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
    expect(result.current.markers).toHaveLength(2)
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
})
