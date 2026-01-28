/**
 * 추천 시스템 E2E 테스트
 *
 * 전체 사용자 플로우를 테스트합니다:
 * 1. 홈 페이지 추천 섹션 로드 → 카드 표시 → 추천 이유 확인
 * 2. 추천 카드 클릭 → 음식점 상세 페이지 네비게이션
 * 3. 로그인 상태별 동작 (비로그인/로그인)
 */

import { render, screen, waitFor, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import type { ReactNode } from 'react'
import { useSession } from 'next-auth/react'
import { HomeRecommendations } from '@/components/recommendation/HomeRecommendations'
import * as recommendationApi from '@/lib/api/recommendation'
import {
  mockPopularResponse,
  mockEmptyRecommendationResponse,
} from '@/lib/mocks/recommendation'

// Mock API
jest.mock('@/lib/api/recommendation')

// Mock next/image
jest.mock('next/image', () => ({
  __esModule: true,
  default: (props: React.ImgHTMLAttributes<HTMLImageElement>) => (
    // eslint-disable-next-line @next/next/no-img-element
    <img {...props} alt={props.alt || ''} />
  ),
}))

const mockRecommendationApi = recommendationApi as jest.Mocked<typeof recommendationApi>
const mockUseSession = useSession as jest.Mock
// useRouter는 jest.setup.ts에서 이미 모킹됨
const mockPush = (globalThis as Record<string, unknown>).__mockRouterPush as jest.Mock

function createWrapper() {
  const queryClient = new QueryClient({
    defaultOptions: {
      queries: { retry: false },
      mutations: { retry: false },
    },
  })
  return function Wrapper({ children }: { children: ReactNode }) {
    return <QueryClientProvider client={queryClient}>{children}</QueryClientProvider>
  }
}

describe('추천 시스템 E2E 테스트', () => {
  beforeEach(() => {
    jest.clearAllMocks()
    mockPush?.mockClear()
  })

  describe('홈 추천 플로우', () => {
    beforeEach(() => {
      mockUseSession.mockReturnValue({
        data: null,
        status: 'unauthenticated',
      })
    })

    it('홈 접속 → 추천 섹션 로드 → 카드 표시 플로우가 동작한다', async () => {
      mockRecommendationApi.getPopularRecommendations.mockResolvedValue(mockPopularResponse)

      render(<HomeRecommendations />, { wrapper: createWrapper() })

      // 1. 로딩 상태 확인
      expect(screen.getByLabelText('추천 섹션 로딩 중')).toBeInTheDocument()

      // 2. 제목 로드 확인
      await waitFor(() => {
        expect(screen.getByRole('heading', { name: '인기 맛집' })).toBeInTheDocument()
      })

      // 3. 설명 텍스트 확인
      expect(
        screen.getByText('지금 가장 인기있는 맛집을 확인해보세요')
      ).toBeInTheDocument()

      // 4. 추천 카드 표시 확인
      const cards = screen.getAllByRole('article')
      expect(cards.length).toBeGreaterThan(0)

      // 5. 추천 목록 확인
      expect(screen.getByRole('list', { name: '추천 맛집 목록' })).toBeInTheDocument()
    })

    it('추천 카드에 음식점 정보가 올바르게 표시된다', async () => {
      mockRecommendationApi.getPopularRecommendations.mockResolvedValue(mockPopularResponse)

      render(<HomeRecommendations />, { wrapper: createWrapper() })

      await waitFor(() => {
        expect(screen.getByRole('heading', { name: '인기 맛집' })).toBeInTheDocument()
      })

      // 음식점 이름 확인 (mockRestaurants[0] = '스시 오마카세 미도리')
      const firstCard = screen.getAllByRole('article')[0]
      expect(within(firstCard).getByText('스시 오마카세 미도리')).toBeInTheDocument()

      // 음식 유형 뱃지 확인
      expect(within(firstCard).getByText('일식')).toBeInTheDocument()
    })

    it('추천 이유가 표시된다', async () => {
      mockRecommendationApi.getPopularRecommendations.mockResolvedValue(mockPopularResponse)

      render(<HomeRecommendations />, { wrapper: createWrapper() })

      await waitFor(() => {
        expect(screen.getByText('이번 주 인기 맛집')).toBeInTheDocument()
      })
    })

    it('빈 추천 목록일 때 안내 메시지가 표시된다', async () => {
      mockRecommendationApi.getPopularRecommendations.mockResolvedValue(
        mockEmptyRecommendationResponse
      )

      render(<HomeRecommendations />, { wrapper: createWrapper() })

      await waitFor(() => {
        expect(screen.getByText('추천할 맛집이 없습니다')).toBeInTheDocument()
      })
    })
  })

  describe('추천 → 상세 네비게이션', () => {
    beforeEach(() => {
      mockUseSession.mockReturnValue({
        data: null,
        status: 'unauthenticated',
      })
    })

    it('추천 카드 클릭 시 음식점 상세 페이지로 이동하는 링크가 있다', async () => {
      mockRecommendationApi.getPopularRecommendations.mockResolvedValue(mockPopularResponse)

      render(<HomeRecommendations />, { wrapper: createWrapper() })

      await waitFor(() => {
        expect(screen.getByRole('heading', { name: '인기 맛집' })).toBeInTheDocument()
      })

      // 첫 번째 카드의 링크 확인
      const firstCardLink = screen.getAllByRole('link')[0]
      expect(firstCardLink).toHaveAttribute('href', '/restaurants/mock-1')
    })

    it('더 많은 추천 보기 버튼이 표시되고 클릭 가능하다', async () => {
      const user = userEvent.setup()

      // hasMore: true로 설정
      const responseWithMore = {
        ...mockPopularResponse,
        hasMore: true,
      }
      mockRecommendationApi.getPopularRecommendations.mockResolvedValue(responseWithMore)

      render(<HomeRecommendations />, { wrapper: createWrapper() })

      await waitFor(() => {
        expect(screen.getByRole('heading', { name: '인기 맛집' })).toBeInTheDocument()
      })

      // 더 보기 버튼 확인 및 클릭
      const moreButton = screen.getByRole('button', { name: /더 많은 추천 보기/i })
      expect(moreButton).toBeInTheDocument()
      await user.click(moreButton)

      // 버튼 클릭이 오류 없이 완료됨 (useRouter mock은 jest.setup.ts에서 설정됨)
    })
  })

  describe('로그인 상태별 동작', () => {
    it('비로그인 상태: 인기 맛집 추천을 표시한다', async () => {
      mockUseSession.mockReturnValue({
        data: null,
        status: 'unauthenticated',
      })
      mockRecommendationApi.getPopularRecommendations.mockResolvedValue(mockPopularResponse)

      render(<HomeRecommendations />, { wrapper: createWrapper() })

      await waitFor(() => {
        expect(screen.getByRole('heading', { name: '인기 맛집' })).toBeInTheDocument()
      })

      // 인기 추천 API 호출 확인
      expect(mockRecommendationApi.getPopularRecommendations).toHaveBeenCalled()
    })

    it('로그인 상태: 사용자 정보와 함께 추천을 표시한다', async () => {
      mockUseSession.mockReturnValue({
        data: {
          user: {
            name: '테스트 사용자',
            email: 'test@example.com',
          },
        },
        status: 'authenticated',
      })
      mockRecommendationApi.getPopularRecommendations.mockResolvedValue(mockPopularResponse)

      render(<HomeRecommendations />, { wrapper: createWrapper() })

      await waitFor(() => {
        expect(screen.getByRole('heading', { name: '인기 맛집' })).toBeInTheDocument()
      })

      // 현재 구현은 로그인 여부와 관계없이 인기 맛집 표시 (TODO: 개인화 추천)
      expect(mockRecommendationApi.getPopularRecommendations).toHaveBeenCalled()
    })

    it('세션 로딩 중일 때 스켈레톤이 표시된다', async () => {
      mockUseSession.mockReturnValue({
        data: null,
        status: 'loading',
      })
      mockRecommendationApi.getPopularRecommendations.mockImplementation(
        () => new Promise(() => {}) // 영구 대기
      )

      render(<HomeRecommendations />, { wrapper: createWrapper() })

      // 로딩 스켈레톤 확인
      expect(screen.getByLabelText('추천 섹션 로딩 중')).toBeInTheDocument()
    })
  })
})
