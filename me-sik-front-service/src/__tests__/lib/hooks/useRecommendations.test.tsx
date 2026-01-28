import { renderHook, waitFor } from '@testing-library/react'
import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { useSession } from 'next-auth/react'
import {
  useRecommendations,
  usePopularRecommendations,
  useNearbyRecommendations,
  recommendationKeys,
} from '@/lib/hooks/useRecommendations'
import * as recommendationApi from '@/lib/api/recommendation'
import {
  mockPopularResponse,
  mockNearbyResponse,
} from '@/lib/mocks/recommendation'

jest.mock('@/lib/api/recommendation')

const mockRecommendationApi = recommendationApi as jest.Mocked<
  typeof recommendationApi
>

const createWrapper = () => {
  const queryClient = new QueryClient({
    defaultOptions: {
      queries: {
        retry: false,
      },
    },
  })
  return function Wrapper({ children }: { children: React.ReactNode }) {
    return (
      <QueryClientProvider client={queryClient}>{children}</QueryClientProvider>
    )
  }
}

describe('recommendationKeys', () => {
  it('all 키를 생성한다', () => {
    expect(recommendationKeys.all).toEqual(['recommendations'])
  })

  it('popular 키를 생성한다', () => {
    expect(recommendationKeys.popular()).toEqual([
      'recommendations',
      'popular',
      undefined,
    ])
  })

  it('popular 키에 파라미터를 포함한다', () => {
    const params = { size: 10 }
    expect(recommendationKeys.popular(params)).toEqual([
      'recommendations',
      'popular',
      params,
    ])
  })

  it('nearby 키를 생성한다', () => {
    const params = { lat: 37.5, lng: 127.0 }
    expect(recommendationKeys.nearby(params)).toEqual([
      'recommendations',
      'nearby',
      params,
    ])
  })
})

describe('usePopularRecommendations', () => {
  beforeEach(() => {
    jest.clearAllMocks()
  })

  it('인기 추천을 가져온다', async () => {
    mockRecommendationApi.getPopularRecommendations.mockResolvedValueOnce(
      mockPopularResponse
    )

    const { result } = renderHook(() => usePopularRecommendations(), {
      wrapper: createWrapper(),
    })

    await waitFor(() => {
      expect(result.current.isSuccess).toBe(true)
    })

    expect(result.current.data).toEqual(mockPopularResponse)
  })

  it('파라미터를 전달할 수 있다', async () => {
    mockRecommendationApi.getPopularRecommendations.mockResolvedValueOnce(
      mockPopularResponse
    )

    const params = { size: 5 }
    const { result } = renderHook(() => usePopularRecommendations(params), {
      wrapper: createWrapper(),
    })

    await waitFor(() => {
      expect(result.current.isSuccess).toBe(true)
    })

    expect(
      mockRecommendationApi.getPopularRecommendations
    ).toHaveBeenCalledWith(params)
  })
})

describe('useNearbyRecommendations', () => {
  beforeEach(() => {
    jest.clearAllMocks()
  })

  it('주변 추천을 가져온다', async () => {
    mockRecommendationApi.getNearbyRecommendations.mockResolvedValueOnce(
      mockNearbyResponse
    )

    const params = { lat: 37.5, lng: 127.0 }
    const { result } = renderHook(() => useNearbyRecommendations(params), {
      wrapper: createWrapper(),
    })

    await waitFor(() => {
      expect(result.current.isSuccess).toBe(true)
    })

    expect(result.current.data).toEqual(mockNearbyResponse)
  })

  it('위치 정보가 없으면 쿼리를 실행하지 않는다', async () => {
    const params = { lat: 0, lng: 0 }
    const { result } = renderHook(() => useNearbyRecommendations(params), {
      wrapper: createWrapper(),
    })

    expect(result.current.isFetching).toBe(false)
    expect(mockRecommendationApi.getNearbyRecommendations).not.toHaveBeenCalled()
  })
})

describe('useRecommendations', () => {
  const mockUseSession = useSession as jest.Mock

  beforeEach(() => {
    jest.clearAllMocks()
  })

  it('로그인 사용자에게 인기 추천을 반환한다', async () => {
    mockUseSession.mockReturnValue({
      data: { user: { name: '홍길동' } },
      status: 'authenticated',
    })
    mockRecommendationApi.getPopularRecommendations.mockResolvedValueOnce(
      mockPopularResponse
    )

    const { result } = renderHook(() => useRecommendations(), {
      wrapper: createWrapper(),
    })

    await waitFor(() => {
      expect(result.current.isSuccess).toBe(true)
    })

    expect(result.current.data).toEqual(mockPopularResponse)
    expect(result.current.userName).toBe('홍길동')
    expect(result.current.isAuthenticated).toBe(true)
  })

  it('비로그인 사용자에게 인기 추천을 반환한다', async () => {
    mockUseSession.mockReturnValue({
      data: null,
      status: 'unauthenticated',
    })
    mockRecommendationApi.getPopularRecommendations.mockResolvedValueOnce(
      mockPopularResponse
    )

    const { result } = renderHook(() => useRecommendations(), {
      wrapper: createWrapper(),
    })

    await waitFor(() => {
      expect(result.current.isSuccess).toBe(true)
    })

    expect(result.current.data).toEqual(mockPopularResponse)
    expect(result.current.userName).toBeUndefined()
    expect(result.current.isAuthenticated).toBe(false)
  })
})
