import { describe, it, expect, jest, beforeEach } from '@jest/globals'
import { renderHook, waitFor } from '@testing-library/react'
import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import type { ReactNode } from 'react'

// Mock API functions
const mockSearchRestaurants = jest.fn()
const mockGetCategories = jest.fn()
const mockGetPopularRestaurants = jest.fn()

jest.mock('@/lib/api/restaurant', () => ({
  searchRestaurants: () => mockSearchRestaurants(),
  getCategories: () => mockGetCategories(),
  getPopularRestaurants: () => mockGetPopularRestaurants(),
}))

// Test fixtures
const mockRestaurantListResponse = {
  restaurants: [
    {
      id: 'test-1',
      name: '테스트 맛집',
      address: '서울시 중구',
      coordinates: { longitude: 126.978, latitude: 37.566 },
      phone: null,
      foodTypes: ['한식'],
      parkingYn: 'AVAILABLE',
      valetYn: null,
      province: 'SEOUL',
      score: {
        blueRibbon: null,
        sikSin: { sikSinCount: 3, userScore: 4.5 },
        michelin: null,
      },
      operatingHour: null,
      menu: null,
      distance: null,
      createdAt: '2024-01-01T00:00:00Z',
    },
  ],
  pageInfo: {
    page: 0,
    size: 20,
    totalElements: 1,
    totalPages: 1,
    hasNext: false,
    hasPrevious: false,
  },
}

const mockCategoriesResponse = [
  { name: '한식', count: 100 },
  { name: '일식', count: 80 },
  { name: '중식', count: 60 },
]

describe('useRestaurants hooks', () => {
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

  describe('useSearchRestaurants', () => {
    it('검색 결과를 반환해야 한다', async () => {
      mockSearchRestaurants.mockResolvedValueOnce(mockRestaurantListResponse)

      const { useSearchRestaurants } = await import(
        '@/lib/hooks/useRestaurants'
      )
      const { result } = renderHook(() => useSearchRestaurants({ q: '맛집' }), {
        wrapper,
      })

      await waitFor(() => {
        expect(result.current.isSuccess).toBe(true)
      })

      expect(result.current.data?.restaurants).toHaveLength(1)
      expect(result.current.data?.restaurants[0].name).toBe('테스트 맛집')
    })

    it('검색 파라미터가 변경되면 새로운 쿼리를 실행해야 한다', async () => {
      mockSearchRestaurants.mockResolvedValue(mockRestaurantListResponse)

      const { useSearchRestaurants } = await import(
        '@/lib/hooks/useRestaurants'
      )

      const { result, rerender } = renderHook(
        ({ params }) => useSearchRestaurants(params),
        {
          wrapper,
          initialProps: { params: { q: '한식' } },
        }
      )

      await waitFor(() => {
        expect(result.current.isSuccess).toBe(true)
      })

      rerender({ params: { q: '일식' } })

      await waitFor(() => {
        expect(mockSearchRestaurants).toHaveBeenCalledTimes(2)
      })
    })
  })

  describe('useCategories', () => {
    it('카테고리 목록을 반환해야 한다', async () => {
      mockGetCategories.mockResolvedValueOnce(mockCategoriesResponse)

      const { useCategories } = await import('@/lib/hooks/useRestaurants')
      const { result } = renderHook(() => useCategories(), { wrapper })

      await waitFor(() => {
        expect(result.current.isSuccess).toBe(true)
      })

      expect(result.current.data).toHaveLength(3)
      expect(result.current.data?.[0].name).toBe('한식')
      expect(result.current.data?.[0].count).toBe(100)
    })

    it('카테고리 데이터는 캐시되어야 한다', async () => {
      mockGetCategories.mockResolvedValue(mockCategoriesResponse)

      const { useCategories } = await import('@/lib/hooks/useRestaurants')

      const { result: result1 } = renderHook(() => useCategories(), { wrapper })
      await waitFor(() => expect(result1.current.isSuccess).toBe(true))

      const { result: result2 } = renderHook(() => useCategories(), { wrapper })
      await waitFor(() => expect(result2.current.isSuccess).toBe(true))

      // staleTime으로 인해 1번만 호출되어야 함
      expect(mockGetCategories).toHaveBeenCalledTimes(1)
    })
  })

  describe('usePopularRestaurants', () => {
    it('인기 레스토랑 목록을 반환해야 한다', async () => {
      mockGetPopularRestaurants.mockResolvedValueOnce(mockRestaurantListResponse)

      const { usePopularRestaurants } = await import(
        '@/lib/hooks/useRestaurants'
      )
      const { result } = renderHook(() => usePopularRestaurants(), { wrapper })

      await waitFor(() => {
        expect(result.current.isSuccess).toBe(true)
      })

      expect(result.current.data?.restaurants).toHaveLength(1)
    })

    it('페이지네이션 파라미터를 지원해야 한다', async () => {
      mockGetPopularRestaurants.mockResolvedValueOnce(mockRestaurantListResponse)

      const { usePopularRestaurants } = await import(
        '@/lib/hooks/useRestaurants'
      )
      const { result } = renderHook(
        () => usePopularRestaurants({ page: 1, size: 10 }),
        { wrapper }
      )

      await waitFor(() => {
        expect(result.current.isSuccess).toBe(true)
      })

      expect(mockGetPopularRestaurants).toHaveBeenCalled()
    })
  })
})
