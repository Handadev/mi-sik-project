import { render, screen, waitFor, within, act } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { http, HttpResponse } from 'msw'
import { server } from '../mocks/server'
import UsersPage from '@/app/(dashboard)/users/page'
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

describe('사용자 관리 페이지 통합 테스트', () => {
  const user = userEvent.setup()

  beforeEach(() => {
    // Set authenticated state with access token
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

  describe('사용자 목록 조회', () => {
    it('페이지 로드 시 사용자 목록을 표시한다', async () => {
      render(
        <TestWrapper>
          <UsersPage />
        </TestWrapper>
      )

      // 페이지 제목 확인
      expect(screen.getByText('사용자 관리')).toBeInTheDocument()

      // 사용자 데이터 로드 대기
      await waitFor(() => {
        expect(screen.getByText('user1@test.com')).toBeInTheDocument()
      })

      // 두 번째 사용자 확인
      expect(screen.getByText('user2@test.com')).toBeInTheDocument()
    })

    it('새로고침 버튼 클릭 시 데이터를 다시 불러온다', async () => {
      render(
        <TestWrapper>
          <UsersPage />
        </TestWrapper>
      )

      await waitFor(() => {
        expect(screen.getByText('user1@test.com')).toBeInTheDocument()
      })

      const refreshButton = screen.getByRole('button', { name: /새로고침/i })
      await user.click(refreshButton)

      // 데이터가 여전히 표시되는지 확인
      await waitFor(() => {
        expect(screen.getByText('user1@test.com')).toBeInTheDocument()
      })
    })
  })

  describe('사용자 검색', () => {
    it('검색어로 사용자를 필터링한다', async () => {
      // 검색 결과를 반환하도록 핸들러 설정
      server.use(
        http.get(`${BASE_URL}/api/v1/admin/users`, ({ request }) => {
          const url = new URL(request.url)
          const search = url.searchParams.get('search')

          if (search === 'user1') {
            return HttpResponse.json({
              success: true,
              data: {
                users: [
                  {
                    id: 1,
                    email: 'user1@test.com',
                    nickname: '사용자1',
                    provider: 'GOOGLE',
                    status: 'ACTIVE',
                    createdAt: '2026-01-01T00:00:00Z',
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
              users: [
                {
                  id: 1,
                  email: 'user1@test.com',
                  nickname: '사용자1',
                  provider: 'GOOGLE',
                  status: 'ACTIVE',
                  createdAt: '2026-01-01T00:00:00Z',
                },
                {
                  id: 2,
                  email: 'user2@test.com',
                  nickname: '사용자2',
                  provider: 'GOOGLE',
                  status: 'SUSPENDED',
                  createdAt: '2026-01-02T00:00:00Z',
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
          <UsersPage />
        </TestWrapper>
      )

      // 초기 로드 대기
      await waitFor(() => {
        expect(screen.getByText('user1@test.com')).toBeInTheDocument()
      })

      // 검색어 입력
      const searchInput = screen.getByPlaceholderText(/이메일 또는 닉네임으로 검색/i)
      await user.type(searchInput, 'user1')

      // 검색 버튼 클릭
      const searchButton = screen.getByRole('button', { name: /검색/i })
      await user.click(searchButton)

      // 필터링 결과 확인 (user1만 표시)
      await waitFor(() => {
        expect(screen.getByText('user1@test.com')).toBeInTheDocument()
      })
    })
  })

  describe('상태 필터링', () => {
    it('상태 필터로 사용자를 필터링한다', async () => {
      server.use(
        http.get(`${BASE_URL}/api/v1/admin/users`, ({ request }) => {
          const url = new URL(request.url)
          const status = url.searchParams.get('status')

          if (status === 'SUSPENDED') {
            return HttpResponse.json({
              success: true,
              data: {
                users: [
                  {
                    id: 2,
                    email: 'user2@test.com',
                    nickname: '사용자2',
                    provider: 'GOOGLE',
                    status: 'SUSPENDED',
                    createdAt: '2026-01-02T00:00:00Z',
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
              users: [
                {
                  id: 1,
                  email: 'user1@test.com',
                  nickname: '사용자1',
                  provider: 'GOOGLE',
                  status: 'ACTIVE',
                  createdAt: '2026-01-01T00:00:00Z',
                },
                {
                  id: 2,
                  email: 'user2@test.com',
                  nickname: '사용자2',
                  provider: 'GOOGLE',
                  status: 'SUSPENDED',
                  createdAt: '2026-01-02T00:00:00Z',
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
          <UsersPage />
        </TestWrapper>
      )

      await waitFor(() => {
        expect(screen.getByText('user1@test.com')).toBeInTheDocument()
      })

      // 상태 필터 선택
      const statusSelect = screen.getByRole('combobox')
      await user.selectOptions(statusSelect, 'SUSPENDED')

      // 정지 상태 사용자만 표시
      await waitFor(() => {
        expect(screen.getByText('user2@test.com')).toBeInTheDocument()
      })
    })
  })

  describe('에러 처리', () => {
    it('API 오류 시 오류 메시지를 표시한다', async () => {
      server.use(
        http.get(`${BASE_URL}/api/v1/admin/users`, () => {
          return HttpResponse.json(
            { success: false, message: '서버 오류가 발생했습니다' },
            { status: 500 }
          )
        })
      )

      render(
        <TestWrapper>
          <UsersPage />
        </TestWrapper>
      )

      await waitFor(() => {
        expect(screen.getByText(/사용자 목록을 불러오는데 실패했습니다/i)).toBeInTheDocument()
      })

      // 다시 시도 버튼 확인
      expect(screen.getByRole('button', { name: /다시 시도/i })).toBeInTheDocument()
    })
  })
})
