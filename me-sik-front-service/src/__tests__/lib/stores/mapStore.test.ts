import { describe, it, expect, beforeEach } from '@jest/globals'
import { useMapStore } from '@/lib/stores/mapStore'
import type { Restaurant } from '@/types/restaurant'

// 테스트용 레스토랑 데이터
const mockRestaurant: Restaurant = {
  id: 'test-123',
  name: '테스트 맛집',
  address: '서울시 강남구',
  coordinates: { latitude: 37.5665, longitude: 126.978 },
  phone: '02-1234-5678',
  foodTypes: ['한식'],
  parkingYn: null,
  valetYn: null,
  province: 'SEOUL',
  score: null,
  operatingHour: null,
  menu: null,
  distance: null,
  createdAt: new Date().toISOString(),
}

describe('mapStore', () => {
  beforeEach(() => {
    // 각 테스트 전에 스토어 리셋
    useMapStore.getState().reset()
  })

  describe('초기 상태', () => {
    it('currentLocation이 null이어야 한다', () => {
      expect(useMapStore.getState().currentLocation).toBeNull()
    })

    it('mapCenter가 서울시청 좌표로 초기화되어야 한다', () => {
      const { mapCenter } = useMapStore.getState()
      expect(mapCenter.lat).toBe(37.5665)
      expect(mapCenter.lng).toBe(126.978)
    })

    it('zoomLevel이 14로 초기화되어야 한다', () => {
      expect(useMapStore.getState().zoomLevel).toBe(14)
    })

    it('selectedRestaurant가 null이어야 한다', () => {
      expect(useMapStore.getState().selectedRestaurant).toBeNull()
    })
  })

  describe('setCurrentLocation', () => {
    it('현재 위치를 설정할 수 있어야 한다', () => {
      const location = { lat: 37.5, lng: 127.0 }
      useMapStore.getState().setCurrentLocation(location)
      expect(useMapStore.getState().currentLocation).toEqual(location)
    })

    it('현재 위치를 null로 설정할 수 있어야 한다', () => {
      useMapStore.getState().setCurrentLocation({ lat: 37.5, lng: 127.0 })
      useMapStore.getState().setCurrentLocation(null)
      expect(useMapStore.getState().currentLocation).toBeNull()
    })
  })

  describe('setMapCenter', () => {
    it('지도 중심을 변경할 수 있어야 한다', () => {
      const newCenter = { lat: 35.1796, lng: 129.0756 } // 부산
      useMapStore.getState().setMapCenter(newCenter)
      expect(useMapStore.getState().mapCenter).toEqual(newCenter)
    })
  })

  describe('setZoomLevel', () => {
    it('줌 레벨을 변경할 수 있어야 한다', () => {
      useMapStore.getState().setZoomLevel(16)
      expect(useMapStore.getState().zoomLevel).toBe(16)
    })
  })

  describe('setSelectedRestaurant', () => {
    it('레스토랑을 선택할 수 있어야 한다', () => {
      useMapStore.getState().setSelectedRestaurant(mockRestaurant)
      expect(useMapStore.getState().selectedRestaurant).toEqual(mockRestaurant)
    })

    it('선택을 null로 해제할 수 있어야 한다', () => {
      useMapStore.getState().setSelectedRestaurant(mockRestaurant)
      useMapStore.getState().setSelectedRestaurant(null)
      expect(useMapStore.getState().selectedRestaurant).toBeNull()
    })
  })

  describe('clearSelectedRestaurant', () => {
    it('선택된 레스토랑을 해제해야 한다', () => {
      useMapStore.getState().setSelectedRestaurant(mockRestaurant)
      useMapStore.getState().clearSelectedRestaurant()
      expect(useMapStore.getState().selectedRestaurant).toBeNull()
    })
  })

  describe('reset', () => {
    it('모든 상태를 초기값으로 리셋해야 한다', () => {
      // 상태 변경
      useMapStore.getState().setCurrentLocation({ lat: 35.0, lng: 128.0 })
      useMapStore.getState().setMapCenter({ lat: 35.0, lng: 128.0 })
      useMapStore.getState().setZoomLevel(18)
      useMapStore.getState().setSelectedRestaurant(mockRestaurant)

      // 리셋
      useMapStore.getState().reset()

      // 초기값 확인
      const state = useMapStore.getState()
      expect(state.currentLocation).toBeNull()
      expect(state.mapCenter).toEqual({ lat: 37.5665, lng: 126.978 })
      expect(state.zoomLevel).toBe(14)
      expect(state.selectedRestaurant).toBeNull()
    })
  })
})
