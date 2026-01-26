import { create } from 'zustand'

export type SortOption = 'distance' | 'rating' | 'review'

interface FilterState {
  searchQuery: string
  category: string
  sort: SortOption
  minRating: number | null

  setSearchQuery: (query: string) => void
  setCategory: (category: string) => void
  setSort: (sort: SortOption) => void
  setMinRating: (rating: number | null) => void
  resetFilters: () => void
}

const initialState = {
  searchQuery: '',
  category: '',
  sort: 'rating' as SortOption,
  minRating: null,
}

export const useFilterStore = create<FilterState>((set) => ({
  ...initialState,

  setSearchQuery: (query) => set({ searchQuery: query }),
  setCategory: (category) => set({ category }),
  setSort: (sort) => set({ sort }),
  setMinRating: (rating) => set({ minRating: rating }),
  resetFilters: () => set(initialState),
}))
