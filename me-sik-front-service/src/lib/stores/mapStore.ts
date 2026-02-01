import { create } from 'zustand'
import type { Restaurant } from '@/types/restaurant'
import { DEFAULT_CENTER, DEFAULT_ZOOM } from '@/lib/map'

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
  mapCenter: DEFAULT_CENTER,
  zoomLevel: DEFAULT_ZOOM,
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
