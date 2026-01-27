import { create } from 'zustand'
import type { Restaurant } from '@/types/restaurant'

interface MapState {
  currentLocation: { lat: number; lng: number } | null
  mapCenter: { lat: number; lng: number }
  zoomLevel: number
  selectedRestaurant: Restaurant | null

  setCurrentLocation: (location: { lat: number; lng: number } | null) => void
  setMapCenter: (center: { lat: number; lng: number }) => void
  setZoomLevel: (level: number) => void
  setSelectedRestaurant: (restaurant: Restaurant | null) => void
  clearSelectedRestaurant: () => void
  reset: () => void
}

const initialState = {
  currentLocation: null,
  mapCenter: { lat: 37.5665, lng: 126.978 }, // 서울시청 기본값
  zoomLevel: 14,
  selectedRestaurant: null,
}

export const useMapStore = create<MapState>((set) => ({
  ...initialState,

  setCurrentLocation: (location) => set({ currentLocation: location }),
  setMapCenter: (center) => set({ mapCenter: center }),
  setZoomLevel: (level) => set({ zoomLevel: level }),
  setSelectedRestaurant: (restaurant) => set({ selectedRestaurant: restaurant }),
  clearSelectedRestaurant: () => set({ selectedRestaurant: null }),
  reset: () => set(initialState),
}))
