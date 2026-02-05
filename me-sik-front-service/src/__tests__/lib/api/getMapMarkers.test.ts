import { describe, it, expect, jest, beforeEach } from '@jest/globals'

// Mock fetch
const mockFetch = jest.fn()
global.fetch = mockFetch as unknown as typeof fetch

describe('getMapMarkers API', () => {
  beforeEach(() => {
    jest.clearAllMocks()
  })

  const mockMarkerResponse = {
    success: true,
    data: {
      markers: [
        {
          id: 'marker-1',
          name: '테스트 한식당',
          lat: 37.5665,
          lng: 126.978,
          foodTypes: ['한식'],
          mainCategory: 'KOREAN',
        },
        {
          id: 'marker-2',
          name: '테스트 일식당',
          lat: 37.567,
          lng: 126.979,
          foodTypes: ['일식'],
          mainCategory: 'JAPANESE',
        },
      ],
      resolution: 6,
      totalCount: 2,
    },
  }

  it('마커 데이터를 올바르게 조회해야 한다', async () => {
    mockFetch.mockResolvedValueOnce({
      ok: true,
      json: async () => mockMarkerResponse,
    })

    const { getMapMarkers } = await import('@/lib/api/restaurant')
    const result = await getMapMarkers({
      lat: 37.5665,
      lng: 126.978,
      zoom: 12,
    })

    expect(result.markers).toHaveLength(2)
    expect(result.markers[0].id).toBe('marker-1')
    expect(result.markers[0].name).toBe('테스트 한식당')
    expect(result.resolution).toBe(6)
    expect(result.totalCount).toBe(2)
  })

  it('줌 레벨 파라미터를 올바르게 전달해야 한다', async () => {
    mockFetch.mockResolvedValueOnce({
      ok: true,
      json: async () => mockMarkerResponse,
    })

    const { getMapMarkers } = await import('@/lib/api/restaurant')
    await getMapMarkers({
      lat: 37.5665,
      lng: 126.978,
      zoom: 15,
    })

    expect(mockFetch).toHaveBeenCalledWith(
      expect.stringContaining('zoom=15'),
      expect.any(Object)
    )
  })

  it('줌 레벨 미지정 시 기본값을 사용해야 한다', async () => {
    mockFetch.mockResolvedValueOnce({
      ok: true,
      json: async () => mockMarkerResponse,
    })

    const { getMapMarkers } = await import('@/lib/api/restaurant')
    await getMapMarkers({
      lat: 37.5665,
      lng: 126.978,
    })

    // zoom 파라미터가 URL에 없어야 함
    expect(mockFetch).toHaveBeenCalledWith(
      expect.not.stringContaining('zoom='),
      expect.any(Object)
    )
  })

  it('lat, lng 파라미터를 올바르게 전달해야 한다', async () => {
    mockFetch.mockResolvedValueOnce({
      ok: true,
      json: async () => mockMarkerResponse,
    })

    const { getMapMarkers } = await import('@/lib/api/restaurant')
    await getMapMarkers({
      lat: 37.5665,
      lng: 126.978,
    })

    expect(mockFetch).toHaveBeenCalledWith(
      expect.stringContaining('lat=37.5665'),
      expect.any(Object)
    )
    expect(mockFetch).toHaveBeenCalledWith(
      expect.stringContaining('lng=126.978'),
      expect.any(Object)
    )
  })
})
