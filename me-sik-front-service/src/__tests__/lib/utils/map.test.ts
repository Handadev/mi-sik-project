/**
 * map 유틸리티 함수 테스트
 */

import { describe, it, expect, beforeEach, afterEach, jest } from '@jest/globals'

// Mock naver maps
const mockProjection = {
  fromCoordToOffset: jest.fn((latLng) => ({
    x: 100,
    y: 200,
  })),
  fromOffsetToCoord: jest.fn((point) => ({
    lat: () => 37.5665,
    lng: () => 126.978,
  })),
}

const mockMap = {
  getProjection: jest.fn(() => mockProjection),
  panTo: jest.fn(),
}

const mockNaverMaps = {
  LatLng: jest.fn((lat, lng) => ({ lat: () => lat, lng: () => lng })),
  Point: jest.fn((x, y) => ({ x, y })),
}

describe('map 유틸리티 함수', () => {
  beforeEach(() => {
    jest.clearAllMocks()

    // window.naver 모킹
    Object.defineProperty(window, 'naver', {
      value: { maps: mockNaverMaps },
      writable: true,
      configurable: true,
    })
  })

  afterEach(() => {
    // @ts-expect-error - 테스트 후 정리
    delete window.naver
  })

  describe('panToWithOffset', () => {
    it('지도를 특정 좌표로 이동해야 함', async () => {
      const { panToWithOffset } = await import('@/lib/utils/map')

      panToWithOffset(mockMap as unknown as naver.maps.Map, { lat: 37.5665, lng: 126.978 })

      expect(mockMap.panTo).toHaveBeenCalled()
    })

    it('픽셀 오프셋을 적용해야 함', async () => {
      const { panToWithOffset, DETAIL_PANEL_OFFSET } = await import('@/lib/utils/map')

      panToWithOffset(
        mockMap as unknown as naver.maps.Map,
        { lat: 37.5665, lng: 126.978 },
        DETAIL_PANEL_OFFSET
      )

      // Point가 오프셋 적용된 값으로 호출되었는지 확인
      expect(mockNaverMaps.Point).toHaveBeenCalledWith(100 - DETAIL_PANEL_OFFSET, 200)
    })

    it('애니메이션 옵션이 적용되어야 함', async () => {
      const { panToWithOffset } = await import('@/lib/utils/map')

      panToWithOffset(
        mockMap as unknown as naver.maps.Map,
        { lat: 37.5665, lng: 126.978 },
        0,
        300
      )

      const panToCall = mockMap.panTo.mock.calls[0]
      expect(panToCall[1]).toEqual({
        duration: 300,
        easing: 'easeOutCubic',
      })
    })

    it('map이 null이면 아무 작업도 하지 않아야 함', async () => {
      const { panToWithOffset } = await import('@/lib/utils/map')

      panToWithOffset(null as unknown as naver.maps.Map, { lat: 37.5665, lng: 126.978 })

      expect(mockMap.panTo).not.toHaveBeenCalled()
    })
  })

  describe('panTo', () => {
    it('지도를 특정 좌표로 이동해야 함', async () => {
      const { panTo } = await import('@/lib/utils/map')

      panTo(mockMap as unknown as naver.maps.Map, { lat: 37.5665, lng: 126.978 })

      expect(mockMap.panTo).toHaveBeenCalled()
    })

    it('애니메이션 300ms 기본값이 적용되어야 함', async () => {
      const { panTo } = await import('@/lib/utils/map')

      panTo(mockMap as unknown as naver.maps.Map, { lat: 37.5665, lng: 126.978 })

      const panToCall = mockMap.panTo.mock.calls[0]
      expect(panToCall[1]).toEqual({
        duration: 300,
        easing: 'easeOutCubic',
      })
    })
  })
})
