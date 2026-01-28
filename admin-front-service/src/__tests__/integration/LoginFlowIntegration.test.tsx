import { render, screen, waitFor, act } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { http, HttpResponse } from 'msw'
import { server } from '../mocks/server'
import { LoginForm } from '@/components/auth/LoginForm'
import { useAuthStore } from '@/lib/stores/authStore'

const BASE_URL = process.env.NEXT_PUBLIC_ADMIN_API_URL || 'http://localhost:8082'

// Create a fresh QueryClient for each test
function createTestQueryClient() {
  return new QueryClient({
    defaultOptions: {
      queries: {
        retry: false,
      },
      mutations: {
        retry: false,
      },
    },
  })
}

function TestWrapper({ children }: { children: React.ReactNode }) {
  const queryClient = createTestQueryClient()
  return <QueryClientProvider client={queryClient}>{children}</QueryClientProvider>
}

describe('로그인 플로우 통합 테스트', () => {
  const user = userEvent.setup()

  beforeEach(() => {
    // Reset auth store before each test
    act(() => {
      useAuthStore.getState().logout()
    })
  })

  describe('1단계: 이메일/비밀번호 로그인', () => {
    it('유효한 자격 증명으로 로그인하면 OTP 단계로 진행한다', async () => {
      render(
        <TestWrapper>
          <LoginForm />
        </TestWrapper>
      )

      // 이메일 입력
      const emailInput = screen.getByRole('textbox', { name: /이메일/i })
      await user.type(emailInput, 'admin@test.com')

      // 비밀번호 입력 (input type="password"는 textbox role이 아님)
      const passwordInput = document.getElementById('password') as HTMLInputElement
      await user.type(passwordInput, 'password123')

      // 로그인 버튼 클릭
      const loginButton = screen.getByRole('button', { name: /^로그인$/i })
      await user.click(loginButton)

      // OTP 입력 화면이 표시되는지 확인
      await waitFor(() => {
        expect(screen.getByText(/OTP 인증/i)).toBeInTheDocument()
      })

      // tempToken이 저장되었는지 확인
      expect(useAuthStore.getState().tempToken).toBe('test-temp-token-12345')
      expect(useAuthStore.getState().status).toBe('otp_required')
    })

    it('잘못된 자격 증명으로 로그인하면 오류 메시지를 표시한다', async () => {
      render(
        <TestWrapper>
          <LoginForm />
        </TestWrapper>
      )

      await user.type(screen.getByRole('textbox', { name: /이메일/i }), 'wrong@test.com')
      await user.type(document.getElementById('password') as HTMLInputElement, 'wrongpassword')
      await user.click(screen.getByRole('button', { name: /^로그인$/i }))

      await waitFor(() => {
        expect(screen.getByRole('alert')).toHaveTextContent(
          /이메일 또는 비밀번호가 올바르지 않습니다/i
        )
      })
    })

    it('유효성 검증 실패 시 필드 오류를 표시한다', async () => {
      render(
        <TestWrapper>
          <LoginForm />
        </TestWrapper>
      )

      // 빈 폼 제출
      await user.click(screen.getByRole('button', { name: /^로그인$/i }))

      await waitFor(() => {
        // 실제 유효성 메시지에 맞춤
        expect(screen.getByText(/이메일을 입력해주세요/i)).toBeInTheDocument()
      })
    })
  })

  describe('2단계: OTP 인증', () => {
    async function goToOtpStep() {
      render(
        <TestWrapper>
          <LoginForm />
        </TestWrapper>
      )

      await user.type(screen.getByRole('textbox', { name: /이메일/i }), 'admin@test.com')
      await user.type(document.getElementById('password') as HTMLInputElement, 'password123')
      await user.click(screen.getByRole('button', { name: /^로그인$/i }))

      await waitFor(() => {
        expect(screen.getByText(/OTP 인증/i)).toBeInTheDocument()
      })
    }

    it('올바른 OTP 코드로 인증하면 토큰이 저장된다', async () => {
      await goToOtpStep()

      // OTP 입력 필드들 찾기 (aria-label로 찾기)
      const otpInputs = screen.getAllByLabelText(/OTP 코드 \d+번째 자리/)

      // 6자리 OTP 입력 (123456)
      for (let i = 0; i < 6; i++) {
        await user.type(otpInputs[i], String(i + 1))
      }

      // 확인 버튼 클릭
      await user.click(screen.getByRole('button', { name: /확인/i }))

      await waitFor(() => {
        const state = useAuthStore.getState()
        expect(state.accessToken).toBe('test-access-token')
        expect(state.refreshToken).toBe('test-refresh-token')
        expect(state.status).toBe('authenticated')
      })
    })

    it('잘못된 OTP 코드로 인증하면 오류 메시지를 표시한다', async () => {
      await goToOtpStep()

      // OTP 입력 필드들 찾기 (aria-label로 찾기)
      const otpInputs = screen.getAllByLabelText(/OTP 코드 \d+번째 자리/)

      // 잘못된 OTP 입력 (000000)
      for (let i = 0; i < 6; i++) {
        await user.type(otpInputs[i], '0')
      }

      // 확인 버튼 클릭
      await user.click(screen.getByRole('button', { name: /확인/i }))

      await waitFor(() => {
        expect(screen.getByText(/OTP 코드가 올바르지 않습니다/i)).toBeInTheDocument()
      })

      // 토큰이 저장되지 않았는지 확인
      expect(useAuthStore.getState().accessToken).toBeNull()
    })

    it('"이전으로 돌아가기" 버튼을 클릭하면 1단계로 돌아간다', async () => {
      await goToOtpStep()

      const backButton = screen.getByRole('button', { name: /이전으로 돌아가기/i })
      await user.click(backButton)

      await waitFor(() => {
        expect(screen.getByText(/관리자 로그인/i)).toBeInTheDocument()
        expect(screen.queryByText(/OTP 인증/i)).not.toBeInTheDocument()
      })
    })
  })

  describe('전체 로그인 플로우', () => {
    it('이메일/비밀번호 → OTP → 인증 완료 전체 플로우가 동작한다', async () => {
      const mockRouterPush = (globalThis as Record<string, unknown>)
        .__mockRouterPush as jest.Mock
      mockRouterPush.mockClear()

      render(
        <TestWrapper>
          <LoginForm />
        </TestWrapper>
      )

      // Step 1: 이메일/비밀번호 입력
      await user.type(screen.getByRole('textbox', { name: /이메일/i }), 'admin@test.com')
      await user.type(document.getElementById('password') as HTMLInputElement, 'password123')
      await user.click(screen.getByRole('button', { name: /^로그인$/i }))

      // Step 2: OTP 화면 대기
      await waitFor(() => {
        expect(screen.getByText(/OTP 인증/i)).toBeInTheDocument()
      })

      // Step 3: OTP 입력
      const otpInputs = screen.getAllByLabelText(/OTP 코드 \d+번째 자리/)
      for (let i = 0; i < 6; i++) {
        await user.type(otpInputs[i], String(i + 1))
      }

      // 확인 버튼 클릭
      await user.click(screen.getByRole('button', { name: /확인/i }))

      // Step 4: 인증 완료 및 리다이렉트 확인
      await waitFor(() => {
        expect(useAuthStore.getState().status).toBe('authenticated')
      })

      await waitFor(() => {
        expect(mockRouterPush).toHaveBeenCalledWith('/')
      })
    })
  })

  describe('서버 오류 처리', () => {
    it('서버 오류 시 적절한 오류 메시지를 표시한다', async () => {
      // 서버 오류를 반환하도록 핸들러 재정의
      server.use(
        http.post(`${BASE_URL}/api/v1/admin/auth/login`, () => {
          return HttpResponse.json(
            { success: false, message: '서버 오류가 발생했습니다' },
            { status: 500 }
          )
        })
      )

      render(
        <TestWrapper>
          <LoginForm />
        </TestWrapper>
      )

      await user.type(screen.getByRole('textbox', { name: /이메일/i }), 'admin@test.com')
      await user.type(document.getElementById('password') as HTMLInputElement, 'password123')
      await user.click(screen.getByRole('button', { name: /^로그인$/i }))

      await waitFor(() => {
        expect(screen.getByRole('alert')).toBeInTheDocument()
      })
    })

    it('네트워크 오류 시 적절한 오류 메시지를 표시한다', async () => {
      server.use(
        http.post(`${BASE_URL}/api/v1/admin/auth/login`, () => {
          return HttpResponse.error()
        })
      )

      render(
        <TestWrapper>
          <LoginForm />
        </TestWrapper>
      )

      await user.type(screen.getByRole('textbox', { name: /이메일/i }), 'admin@test.com')
      await user.type(document.getElementById('password') as HTMLInputElement, 'password123')
      await user.click(screen.getByRole('button', { name: /^로그인$/i }))

      await waitFor(() => {
        const alert = screen.getByRole('alert')
        expect(alert).toBeInTheDocument()
      })
    })
  })
})
