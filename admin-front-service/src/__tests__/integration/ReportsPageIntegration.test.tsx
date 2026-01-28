import { render, screen, waitFor, act } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { http, HttpResponse } from 'msw'
import { server } from '../mocks/server'
import ReportsPage from '@/app/(dashboard)/reports/page'
import { useAuthStore } from '@/lib/stores/authStore'

const BASE_URL = process.env.NEXT_PUBLIC_ADMIN_API_URL || 'http://localhost:8082'

function createTestQueryClient() {
  return new QueryClient({
    defaultOptions: {
      queries: { retry: false },
      mutations: { retry: false },
    },
  })
}

function TestWrapper({ children }: { children: React.ReactNode }) {
  const queryClient = createTestQueryClient()
  return <QueryClientProvider client={queryClient}>{children}</QueryClientProvider>
}

describe('신고 관리 페이지 통합 테스트', () => {
  const user = userEvent.setup()

  beforeEach(() => {
    // Set authenticated state
    act(() => {
      useAuthStore.setState({
        accessToken: 'test-access-token',
        refreshToken: 'test-refresh-token',
        status: 'authenticated',
        admin: {
          id: '1',
          email: 'admin@test.com',
          name: '테스트 관리자',
          role: 'ADMIN',
          createdAt: '2026-01-01T00:00:00Z',
        },
      })
    })
  })

  afterEach(() => {
    act(() => {
      useAuthStore.getState().logout()
    })
  })

  describe('신고 목록 조회', () => {
    it('페이지 로드 시 신고 목록을 표시한다', async () => {
      render(
        <TestWrapper>
          <ReportsPage />
        </TestWrapper>
      )

      // 페이지 제목 확인
      expect(screen.getByText('신고 관리')).toBeInTheDocument()

      // 신고 데이터 로드 대기 (reason은 테이블에서 한글로 표시됨)
      await waitFor(() => {
        expect(screen.getByText('스팸')).toBeInTheDocument()
      })
    })

    it('새로고침 버튼 클릭 시 데이터를 다시 불러온다', async () => {
      render(
        <TestWrapper>
          <ReportsPage />
        </TestWrapper>
      )

      await waitFor(() => {
        expect(screen.getByText('스팸')).toBeInTheDocument()
      })

      const refreshButton = screen.getByRole('button', { name: /새로고침/i })
      await user.click(refreshButton)

      await waitFor(() => {
        expect(screen.getByText('스팸')).toBeInTheDocument()
      })
    })
  })

  describe('신고 필터링', () => {
    it('상태로 신고를 필터링한다', async () => {
      server.use(
        http.get(`${BASE_URL}/api/v1/admin/reports`, ({ request }) => {
          const url = new URL(request.url)
          const status = url.searchParams.get('status')

          if (status === 'PENDING') {
            return HttpResponse.json({
              success: true,
              data: {
                reports: [
                  {
                    id: 1,
                    reporterId: 1,
                    reporterNickname: '신고자1',
                    targetType: 'REVIEW',
                    targetId: '101',
                    targetTitle: '신고된 리뷰',
                    reason: 'SPAM',
                    description: '대기 중인 신고',
                    status: 'PENDING',
                    createdAt: '2026-01-15T10:00:00Z',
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
              },
            })
          }

          return HttpResponse.json({
            success: true,
            data: {
              reports: [
                {
                  id: 1,
                  reporterId: 1,
                  targetType: 'REVIEW',
                  targetId: '101',
                  reason: 'SPAM',
                  description: '스팸 콘텐츠입니다',
                  status: 'PENDING',
                  createdAt: '2026-01-15T10:00:00Z',
                },
                {
                  id: 2,
                  reporterId: 2,
                  targetType: 'RESTAURANT',
                  targetId: '201',
                  reason: 'FALSE_INFO',
                  description: '허위 정보입니다',
                  status: 'RESOLVED',
                  createdAt: '2026-01-16T11:00:00Z',
                },
              ],
              pageInfo: {
                page: 0,
                size: 20,
                totalElements: 2,
                totalPages: 1,
                hasNext: false,
                hasPrevious: false,
              },
            },
          })
        })
      )

      render(
        <TestWrapper>
          <ReportsPage />
        </TestWrapper>
      )

      await waitFor(() => {
        expect(screen.getByText('스팸')).toBeInTheDocument()
      })

      // 상태 필터 선택 (첫 번째 select)
      const statusSelects = screen.getAllByRole('combobox')
      await user.selectOptions(statusSelects[0], 'PENDING')

      // PENDING 상태에서는 '대기' 배지가 표시됨 (테이블 내 badge)
      await waitFor(() => {
        // 테이블 내의 상태 배지를 찾음 (class로 구분)
        const pendingBadges = screen.getAllByText('대기')
        // option과 badge 둘 다 존재
        expect(pendingBadges.length).toBeGreaterThanOrEqual(2)
      })
    })

    it('대상 유형으로 신고를 필터링한다', async () => {
      server.use(
        http.get(`${BASE_URL}/api/v1/admin/reports`, ({ request }) => {
          const url = new URL(request.url)
          const targetType = url.searchParams.get('targetType')

          if (targetType === 'REVIEW') {
            return HttpResponse.json({
              success: true,
              data: {
                reports: [
                  {
                    id: 1,
                    reporterId: 1,
                    targetType: 'REVIEW',
                    targetId: '101',
                    reason: 'SPAM',
                    description: '리뷰 관련 신고',
                    status: 'PENDING',
                    createdAt: '2026-01-15T10:00:00Z',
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
              },
            })
          }

          return HttpResponse.json({
            success: true,
            data: {
              reports: [
                {
                  id: 1,
                  reporterId: 1,
                  targetType: 'REVIEW',
                  targetId: '101',
                  reason: 'SPAM',
                  description: '스팸 콘텐츠입니다',
                  status: 'PENDING',
                  createdAt: '2026-01-15T10:00:00Z',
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
            },
          })
        })
      )

      render(
        <TestWrapper>
          <ReportsPage />
        </TestWrapper>
      )

      await waitFor(() => {
        expect(screen.getByText('스팸')).toBeInTheDocument()
      })

      // 대상 유형 필터 선택 (두 번째 select)
      const targetTypeSelects = screen.getAllByRole('combobox')
      await user.selectOptions(targetTypeSelects[1], 'REVIEW')

      // 리뷰 대상 신고만 표시됨 (targetType이 '리뷰'로 표시)
      await waitFor(() => {
        // 테이블과 select option 모두에 '리뷰' 텍스트가 존재
        const reviewTexts = screen.getAllByText('리뷰')
        expect(reviewTexts.length).toBeGreaterThanOrEqual(2)
      })
    })
  })

  describe('에러 처리', () => {
    it('API 오류 시 오류 메시지를 표시한다', async () => {
      server.use(
        http.get(`${BASE_URL}/api/v1/admin/reports`, () => {
          return HttpResponse.json(
            { success: false, message: '서버 오류가 발생했습니다' },
            { status: 500 }
          )
        })
      )

      render(
        <TestWrapper>
          <ReportsPage />
        </TestWrapper>
      )

      await waitFor(() => {
        expect(screen.getByText(/신고 목록을 불러오는데 실패했습니다/i)).toBeInTheDocument()
      })

      // 다시 시도 버튼 확인
      expect(screen.getByRole('button', { name: /다시 시도/i })).toBeInTheDocument()
    })
  })
})
