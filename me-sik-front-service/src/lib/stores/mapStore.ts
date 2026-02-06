import { create } from 'zustand'
import type { Restaurant, MapBounds } from '@/types/restaurant'
import { DEFAULT_CENTER, DEFAULT_ZOOM } from '@/lib/map'

interface MapState {
  // 기존 상태
  currentLocation: { lat: number; lng: number } | null
  mapCenter: { lat: number; lng: number }
  zoomLevel: number
  selectedRestaurant: Restaurant | null

  // 신규 상태
  isDetailPanelOpen: boolean
  hoveredRestaurantId: string | null
  shouldRefreshMarkers: boolean
  lastSearchCenter: { lat: number; lng: number } | null
  mapBounds: MapBounds | null

  // 기존 액션
  setCurrentLocation: (location: { lat: number; lng: number } | null) => void
  setMapCenter: (center: { lat: number; lng: number }) => void
  setZoomLevel: (level: number) => void
  setSelectedRestaurant: (restaurant: Restaurant | null) => void
  clearSelectedRestaurant: () => void
  reset: () => void

  // 신규 액션
  setIsDetailPanelOpen: (open: boolean) => void
  setHoveredRestaurantId: (id: string | null) => void
  setShouldRefreshMarkers: (should: boolean) => void
  setLastSearchCenter: (center: { lat: number; lng: number } | null) => void
  setMapBounds: (bounds: MapBounds | null) => void
  openDetailPanel: (restaurant: Restaurant) => void
  closeDetailPanel: () => void
}

const initialState = {
  // 기존
  currentLocation: null,
  mapCenter: DEFAULT_CENTER,
  zoomLevel: DEFAULT_ZOOM,
  selectedRestaurant: null,
  // 신규
  isDetailPanelOpen: false,
  hoveredRestaurantId: null,
  shouldRefreshMarkers: false,
  lastSearchCenter: null,
  mapBounds: null,
}

export const useMapStore = create<MapState>((set) => ({
  ...initialState,

  // 기존 액션
  setCurrentLocation: (location) => set({ currentLocation: location }),
  setMapCenter: (center) => set({ mapCenter: center }),
  setZoomLevel: (level) => set({ zoomLevel: level }),
  setSelectedRestaurant: (restaurant) => set({ selectedRestaurant: restaurant }),
  clearSelectedRestaurant: () => set({ selectedRestaurant: null }),
  reset: () => set(initialState),

  // 신규 액션
  setIsDetailPanelOpen: (open) => set({ isDetailPanelOpen: open }),
  setHoveredRestaurantId: (id) => set({ hoveredRestaurantId: id }),
  setShouldRefreshMarkers: (should) => set({ shouldRefreshMarkers: should }),
  setLastSearchCenter: (center) => set({ lastSearchCenter: center }),
  setMapBounds: (bounds) => set({ mapBounds: bounds }),
  openDetailPanel: (restaurant) =>
    set({ selectedRestaurant: restaurant, isDetailPanelOpen: true }),
  closeDetailPanel: () =>
    set({ selectedRestaurant: null, isDetailPanelOpen: false }),
}))
