import { describe, it, expect, beforeEach, jest } from '@jest/globals'
import { render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { LoginForm } from '@/components/auth/LoginForm'

const mockSignIn = jest.fn()
jest.mock('next-auth/react', () => ({
  signIn: (...args: unknown[]) => mockSignIn(...args),
}))

describe('LoginForm', () => {
  beforeEach(() => {
    jest.clearAllMocks()
    mockSignIn.mockResolvedValue({ ok: true })
  })

  describe('렌더링', () => {
    it('이메일 입력 필드를 표시한다', () => {
      render(<LoginForm />)
      expect(screen.getByLabelText(/이메일/i)).toBeInTheDocument()
    })

    it('비밀번호 입력 필드를 표시한다', () => {
      render(<LoginForm />)
      expect(screen.getByPlaceholderText(/비밀번호를 입력하세요/i)).toBeInTheDocument()
    })

    it('로그인 버튼을 표시한다', () => {
      render(<LoginForm />)
      expect(screen.getByRole('button', { name: /로그인/i })).toBeInTheDocument()
    })

    it('Google 로그인 버튼을 표시한다', () => {
      render(<LoginForm />)
      expect(screen.getByText(/Google로 계속하기/i)).toBeInTheDocument()
    })

    it('회원가입 링크를 표시한다', () => {
      render(<LoginForm />)
      expect(screen.getByText(/계정이 없으신가요/i)).toBeInTheDocument()
      expect(screen.getByRole('link', { name: /회원가입/i })).toHaveAttribute('href', '/signup')
    })

    it('비밀번호 찾기 링크를 표시한다', () => {
      render(<LoginForm />)
      expect(screen.getByRole('link', { name: /비밀번호를 잊으셨나요/i })).toBeInTheDocument()
    })
  })

  describe('유효성 검사', () => {
    it('빈 이메일로 제출 시 에러 메시지를 표시한다', async () => {
      const user = userEvent.setup()
      render(<LoginForm />)

      await user.click(screen.getByRole('button', { name: /로그인/i }))

      await waitFor(() => {
        expect(screen.getByText(/이메일을 입력해주세요/i)).toBeInTheDocument()
      })
    })

    it('빈 비밀번호로 제출 시 에러 메시지를 표시한다', async () => {
      const user = userEvent.setup()
      render(<LoginForm />)

      await user.type(screen.getByLabelText(/이메일/i), 'test@example.com')
      await user.click(screen.getByRole('button', { name: /로그인/i }))

      await waitFor(() => {
        expect(screen.getByText(/비밀번호를 입력해주세요/i)).toBeInTheDocument()
      })
    })

    // Note: 브라우저 기본 이메일 유효성 검사와 Zod 검사 충돌로 E2E에서 검증
    it.skip('잘못된 이메일 형식 시 에러 메시지를 표시한다', async () => {
      const user = userEvent.setup()
      render(<LoginForm />)

      await user.type(screen.getByLabelText(/이메일/i), 'invalid-email')
      await user.type(screen.getByLabelText(/비밀번호/i), 'password123')
      await user.click(screen.getByRole('button', { name: /로그인/i }))

      await waitFor(() => {
        expect(screen.getByText(/올바른 이메일 형식이 아닙니다/i)).toBeInTheDocument()
      })
    })
  })

  describe('비밀번호 표시/숨김', () => {
    it('비밀번호 표시 버튼 클릭 시 비밀번호가 표시된다', async () => {
      const user = userEvent.setup()
      render(<LoginForm />)

      const passwordInput = screen.getByPlaceholderText(/비밀번호를 입력하세요/i)
      expect(passwordInput).toHaveAttribute('type', 'password')

      const toggleButton = screen.getByRole('button', { name: /비밀번호 표시/i })
      await user.click(toggleButton)

      expect(passwordInput).toHaveAttribute('type', 'text')
    })
  })
})
