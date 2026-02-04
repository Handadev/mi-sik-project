import { describe, it, expect, beforeEach } from '@jest/globals'
import { useMapStore } from '@/lib/stores/mapStore'
import { DEFAULT_ZOOM } from '@/lib/map'
import type { Restaurant } from '@/types/restaurant'

// 테스트용 레스토랑 데이터
const mockRestaurant: Restaurant = {
  id: 'test-123',
  name: '테스트 맛집',
  address: '서울시 강남구',
  coordinates: { latitude: 37.5665, longitude: 126.978 },
  phone: '02-1234-5678',
  foodTypes: ['한식'],
  mainCategory: 'KOREAN',
  mainCategoryLabel: '한식',
  parkingYn: null,
  valetYn: null,
  province: 'SEOUL',
  score: null,
  operatingHour: null,
  menu: null,
  distance: null,
  avgRating: null,
  reviewCount: null,
  createdAt: new Date().toISOString(),
}

const mockRestaurant2: Restaurant = {
  id: 'test-456',
  name: '테스트 맛집 2',
  address: '서울시 서초구',
  coordinates: { latitude: 37.5000, longitude: 127.000 },
  phone: '02-9876-5432',
  foodTypes: ['양식'],
  mainCategory: 'WESTERN',
  mainCategoryLabel: '양식',
  parkingYn: null,
  valetYn: null,
  province: 'SEOUL',
  score: null,
  operatingHour: null,
  menu: null,
  distance: null,
  avgRating: null,
  reviewCount: null,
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

    it('zoomLevel이 기본값으로 초기화되어야 한다', () => {
      expect(useMapStore.getState().zoomLevel).toBe(DEFAULT_ZOOM)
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
      expect(state.zoomLevel).toBe(DEFAULT_ZOOM)
      expect(state.selectedRestaurant).toBeNull()
    })
  })

  // ========== 신규 상태 테스트 ==========

  describe('신규 상태 - isDetailPanelOpen', () => {
    it('초기값이 false여야 한다', () => {
      expect(useMapStore.getState().isDetailPanelOpen).toBe(false)
    })

    it('setIsDetailPanelOpen으로 true로 설정 가능', () => {
      useMapStore.getState().setIsDetailPanelOpen(true)
      expect(useMapStore.getState().isDetailPanelOpen).toBe(true)
    })

    it('setIsDetailPanelOpen으로 false로 설정 가능', () => {
      useMapStore.getState().setIsDetailPanelOpen(true)
      useMapStore.getState().setIsDetailPanelOpen(false)
      expect(useMapStore.getState().isDetailPanelOpen).toBe(false)
    })
  })

  describe('신규 상태 - hoveredRestaurantId', () => {
    it('초기값이 null이어야 한다', () => {
      expect(useMapStore.getState().hoveredRestaurantId).toBeNull()
    })

    it('setHoveredRestaurantId로 ID 설정 가능', () => {
      useMapStore.getState().setHoveredRestaurantId('restaurant-123')
      expect(useMapStore.getState().hoveredRestaurantId).toBe('restaurant-123')
    })

    it('setHoveredRestaurantId로 null로 해제 가능', () => {
      useMapStore.getState().setHoveredRestaurantId('restaurant-123')
      useMapStore.getState().setHoveredRestaurantId(null)
      expect(useMapStore.getState().hoveredRestaurantId).toBeNull()
    })
  })

  describe('신규 상태 - shouldRefreshMarkers', () => {
    it('초기값이 false여야 한다', () => {
      expect(useMapStore.getState().shouldRefreshMarkers).toBe(false)
    })

    it('setShouldRefreshMarkers로 true로 설정 가능', () => {
      useMapStore.getState().setShouldRefreshMarkers(true)
      expect(useMapStore.getState().shouldRefreshMarkers).toBe(true)
    })

    it('setShouldRefreshMarkers로 false로 설정 가능', () => {
      useMapStore.getState().setShouldRefreshMarkers(true)
      useMapStore.getState().setShouldRefreshMarkers(false)
      expect(useMapStore.getState().shouldRefreshMarkers).toBe(false)
    })
  })

  describe('신규 상태 - lastSearchCenter', () => {
    it('초기값이 null이어야 한다', () => {
      expect(useMapStore.getState().lastSearchCenter).toBeNull()
    })

    it('setLastSearchCenter로 좌표 설정 가능', () => {
      const center = { lat: 37.5, lng: 127.0 }
      useMapStore.getState().setLastSearchCenter(center)
      expect(useMapStore.getState().lastSearchCenter).toEqual(center)
    })

    it('setLastSearchCenter로 null로 해제 가능', () => {
      useMapStore.getState().setLastSearchCenter({ lat: 37.5, lng: 127.0 })
      useMapStore.getState().setLastSearchCenter(null)
      expect(useMapStore.getState().lastSearchCenter).toBeNull()
    })
  })

  describe('openDetailPanel', () => {
    it('restaurant 설정 + isDetailPanelOpen=true가 되어야 한다', () => {
      useMapStore.getState().openDetailPanel(mockRestaurant)

      const state = useMapStore.getState()
      expect(state.selectedRestaurant).toEqual(mockRestaurant)
      expect(state.isDetailPanelOpen).toBe(true)
    })

    it('다른 restaurant로 교체 가능', () => {
      useMapStore.getState().openDetailPanel(mockRestaurant)
      useMapStore.getState().openDetailPanel(mockRestaurant2)

      const state = useMapStore.getState()
      expect(state.selectedRestaurant).toEqual(mockRestaurant2)
      expect(state.isDetailPanelOpen).toBe(true)
    })
  })

  describe('closeDetailPanel', () => {
    it('selectedRestaurant=null + isDetailPanelOpen=false가 되어야 한다', () => {
      useMapStore.getState().openDetailPanel(mockRestaurant)
      useMapStore.getState().closeDetailPanel()

      const state = useMapStore.getState()
      expect(state.selectedRestaurant).toBeNull()
      expect(state.isDetailPanelOpen).toBe(false)
    })

    it('이미 닫힌 상태에서 호출해도 문제 없어야 한다', () => {
      useMapStore.getState().closeDetailPanel()

      const state = useMapStore.getState()
      expect(state.selectedRestaurant).toBeNull()
      expect(state.isDetailPanelOpen).toBe(false)
    })
  })

  describe('reset 확장', () => {
    it('신규 상태들도 초기값으로 리셋되어야 한다', () => {
      // 모든 신규 상태 변경
      useMapStore.getState().setIsDetailPanelOpen(true)
      useMapStore.getState().setHoveredRestaurantId('test-id')
      useMapStore.getState().setShouldRefreshMarkers(true)
      useMapStore.getState().setLastSearchCenter({ lat: 35.0, lng: 128.0 })

      // 리셋
      useMapStore.getState().reset()

      // 신규 상태 초기값 확인
      const state = useMapStore.getState()
      expect(state.isDetailPanelOpen).toBe(false)
      expect(state.hoveredRestaurantId).toBeNull()
      expect(state.shouldRefreshMarkers).toBe(false)
      expect(state.lastSearchCenter).toBeNull()
    })
  })
})
