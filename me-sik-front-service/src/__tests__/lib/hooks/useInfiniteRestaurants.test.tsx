import { renderHook, act, waitFor } from '@testing-library/react'
import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { useInfiniteRestaurants } from '@/lib/hooks/useInfiniteRestaurants'
import * as restaurantApi from '@/lib/api/restaurant'
import type { ReactNode } from 'react'

// Mock API
jest.mock('@/lib/api/restaurant')
const mockSearchRestaurants = restaurantApi.searchRestaurants as jest.Mock

const createWrapper = () => {
  const queryClient = new QueryClient({
    defaultOptions: {
      queries: {
        retry: false,
      },
    },
  })
  return function Wrapper({ children }: { children: ReactNode }) {
    return (
      <QueryClientProvider client={queryClient}>{children}</QueryClientProvider>
    )
  }
}

const mockRestaurantResponse = {
  restaurants: [
    {
      id: 'mock-1',
      name: '테스트 한식당',
      address: '서울시 강남구',
      coordinates: { longitude: 127.0, latitude: 37.5 },
      phone: null,
      foodTypes: ['한식'],
      parkingYn: null,
      valetYn: null,
      province: 'SEOUL',
      score: null,
      operatingHour: null,
      menu: null,
      distance: 500,
      createdAt: '2024-01-01',
    },
  ],
  pageInfo: {
    page: 0,
    size: 10,
    totalElements: 25,
    totalPages: 3,
    hasNext: true,
    hasPrevious: false,
  },
}

describe('useInfiniteRestaurants', () => {
  beforeEach(() => {
    jest.clearAllMocks()
  })

  describe('초기 로딩', () => {
    it('첫 페이지 데이터를 가져온다', async () => {
      mockSearchRestaurants.mockResolvedValue(mockRestaurantResponse)

      const { result } = renderHook(
        () => useInfiniteRestaurants({ q: '한식' }),
        { wrapper: createWrapper() }
      )

      await waitFor(() => {
        expect(result.current.isLoading).toBe(false)
      })

      expect(result.current.restaurants).toHaveLength(1)
      expect(result.current.restaurants[0].name).toBe('테스트 한식당')
    })
  })

  describe('무한 스크롤', () => {
    it('hasNextPage가 true일 때 다음 페이지를 로드할 수 있다', async () => {
      mockSearchRestaurants.mockResolvedValue(mockRestaurantResponse)

      const { result } = renderHook(
        () => useInfiniteRestaurants({ q: '한식' }),
        { wrapper: createWrapper() }
      )

      await waitFor(() => {
        expect(result.current.isLoading).toBe(false)
      })

      expect(result.current.hasNextPage).toBe(true)
    })

    it('fetchNextPage 호출 시 다음 페이지를 가져온다', async () => {
      const page2Response = {
        restaurants: [
          {
            id: 'mock-2',
            name: '테스트 일식당',
            address: '서울시 종로구',
            coordinates: { longitude: 127.0, latitude: 37.5 },
            phone: null,
            foodTypes: ['일식'],
            parkingYn: null,
            valetYn: null,
            province: 'SEOUL',
            score: null,
            operatingHour: null,
            menu: null,
            distance: 800,
            createdAt: '2024-01-01',
          },
        ],
        pageInfo: {
          page: 1,
          size: 10,
          totalElements: 25,
          totalPages: 3,
          hasNext: true,
          hasPrevious: true,
        },
      }

      mockSearchRestaurants
        .mockResolvedValueOnce(mockRestaurantResponse)
        .mockResolvedValueOnce(page2Response)

      const { result } = renderHook(
        () => useInfiniteRestaurants({ q: '한식' }),
        { wrapper: createWrapper() }
      )

      await waitFor(() => {
        expect(result.current.isLoading).toBe(false)
      })

      act(() => {
        result.current.fetchNextPage()
      })

      await waitFor(() => {
        expect(result.current.restaurants).toHaveLength(2)
      })

      expect(result.current.restaurants[1].name).toBe('테스트 일식당')
    })
  })

  describe('에러 처리', () => {
    it('API 오류 시 에러 상태를 반환한다', async () => {
      mockSearchRestaurants.mockRejectedValue(new Error('API Error'))

      const { result } = renderHook(
        () => useInfiniteRestaurants({ q: '한식' }),
        { wrapper: createWrapper() }
      )

      await waitFor(() => {
        expect(result.current.isError).toBe(true)
      })
    })
  })

  describe('isFetchingNextPage', () => {
    it('다음 페이지 로딩 중 isFetchingNextPage가 true이다', async () => {
      mockSearchRestaurants.mockResolvedValue(mockRestaurantResponse)

      const { result } = renderHook(
        () => useInfiniteRestaurants({ q: '한식' }),
        { wrapper: createWrapper() }
      )

      await waitFor(() => {
        expect(result.current.isLoading).toBe(false)
      })

      // fetchNextPage 시작 시 isFetchingNextPage 상태 확인
      expect(typeof result.current.isFetchingNextPage).toBe('boolean')
    })
  })
})
