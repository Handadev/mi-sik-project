import { useInfiniteQuery } from '@tanstack/react-query'
import { searchRestaurants } from '@/lib/api/restaurant'
import type { SearchParams, Restaurant } from '@/types/restaurant'

interface UseInfiniteRestaurantsParams extends Omit<SearchParams, 'page'> {
  enabled?: boolean
}

interface UseInfiniteRestaurantsResult {
  restaurants: Restaurant[]
  isLoading: boolean
  isError: boolean
  error: Error | null
  hasNextPage: boolean
  isFetchingNextPage: boolean
  fetchNextPage: () => void
  refetch: () => void
}

export function useInfiniteRestaurants(
  params: UseInfiniteRestaurantsParams
): UseInfiniteRestaurantsResult {
  const { enabled = true, ...searchParams } = params

  const query = useInfiniteQuery({
    queryKey: ['restaurants', 'infinite', searchParams],
    queryFn: async ({ pageParam = 0 }) => {
      const response = await searchRestaurants({
        ...searchParams,
        page: pageParam,
      })
      return response
    },
    initialPageParam: 0,
    getNextPageParam: (lastPage) => {
      if (lastPage.pageInfo.hasNext) {
        return lastPage.pageInfo.page + 1
      }
      return undefined
    },
    enabled,
    staleTime: 5 * 60 * 1000, // 5분
  })

  // 모든 페이지의 레스토랑을 하나의 배열로 병합
  const restaurants = query.data?.pages.flatMap((page) => page.restaurants) ?? []

  return {
    restaurants,
    isLoading: query.isLoading,
    isError: query.isError,
    error: query.error,
    hasNextPage: query.hasNextPage ?? false,
    isFetchingNextPage: query.isFetchingNextPage,
    fetchNextPage: query.fetchNextPage,
    refetch: query.refetch,
  }
}
