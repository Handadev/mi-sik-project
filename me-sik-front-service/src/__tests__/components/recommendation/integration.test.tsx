import { render, screen, waitFor } from '@testing-library/react'
import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { useSession } from 'next-auth/react'
import { HomeRecommendations } from '@/components/recommendation/HomeRecommendations'
import * as recommendationApi from '@/lib/api/recommendation'
import { mockPopularResponse } from '@/lib/mocks/recommendation'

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

describe('HomeRecommendations 통합 테스트', () => {
  const mockUseSession = useSession as jest.Mock

  beforeEach(() => {
    jest.clearAllMocks()
  })

  describe('인기 맛집 표시', () => {
    beforeEach(() => {
      mockUseSession.mockReturnValue({
        data: null,
        status: 'unauthenticated',
      })
    })

    it('인기 맛집 섹션을 표시한다', async () => {
      mockRecommendationApi.getPopularRecommendations.mockResolvedValueOnce(
        mockPopularResponse
      )

      render(<HomeRecommendations />, { wrapper: createWrapper() })

      await waitFor(() => {
        expect(
          screen.getByRole('heading', { name: '인기 맛집' })
        ).toBeInTheDocument()
      })
    })

    it('추천 카드들을 표시한다', async () => {
      mockRecommendationApi.getPopularRecommendations.mockResolvedValueOnce(
        mockPopularResponse
      )

      render(<HomeRecommendations />, { wrapper: createWrapper() })

      await waitFor(() => {
        const articles = screen.getAllByRole('article')
        expect(articles.length).toBeGreaterThan(0)
      })
    })

    it('추천 이유를 표시한다', async () => {
      mockRecommendationApi.getPopularRecommendations.mockResolvedValueOnce(
        mockPopularResponse
      )

      render(<HomeRecommendations />, { wrapper: createWrapper() })

      await waitFor(() => {
        expect(screen.getByText('이번 주 인기 맛집')).toBeInTheDocument()
      })
    })
  })

  describe('로딩 상태', () => {
    it('로딩 중일 때 스켈레톤을 표시한다', () => {
      mockUseSession.mockReturnValue({
        data: null,
        status: 'unauthenticated',
      })
      mockRecommendationApi.getPopularRecommendations.mockImplementation(
        () => new Promise(() => {})
      )

      render(<HomeRecommendations />, { wrapper: createWrapper() })

      expect(screen.getByLabelText('추천 섹션 로딩 중')).toBeInTheDocument()
    })
  })

  describe('접근성', () => {
    it('섹션은 region 역할을 가진다', async () => {
      mockUseSession.mockReturnValue({
        data: null,
        status: 'unauthenticated',
      })
      mockRecommendationApi.getPopularRecommendations.mockResolvedValueOnce(
        mockPopularResponse
      )

      render(<HomeRecommendations />, { wrapper: createWrapper() })

      await waitFor(() => {
        expect(screen.getByRole('region')).toBeInTheDocument()
      })
    })

    it('추천 목록은 list 역할을 가진다', async () => {
      mockUseSession.mockReturnValue({
        data: null,
        status: 'unauthenticated',
      })
      mockRecommendationApi.getPopularRecommendations.mockResolvedValueOnce(
        mockPopularResponse
      )

      render(<HomeRecommendations />, { wrapper: createWrapper() })

      await waitFor(() => {
        expect(screen.getByRole('list')).toBeInTheDocument()
      })
    })
  })
})
