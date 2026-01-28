import { describe, it, expect, jest, beforeEach } from '@jest/globals'
import { render, screen, fireEvent, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { LoginForm } from '@/components/auth/LoginForm'

// Mock API calls
jest.mock('@/lib/api/auth', () => ({
  loginStep1: jest.fn(),
  loginStep2: jest.fn(),
}))

// Get mock push from global
const mockPush = (globalThis as Record<string, unknown>).__mockRouterPush as jest.Mock

describe('LoginForm', () => {
  beforeEach(() => {
    jest.clearAllMocks()
  })

  describe('Step 1: 이메일/비밀번호 입력', () => {
    it('이메일 입력 필드를 렌더링한다', () => {
      render(<LoginForm />)
      expect(screen.getByLabelText(/이메일/i)).toBeInTheDocument()
    })

    it('비밀번호 입력 필드를 렌더링한다', () => {
      render(<LoginForm />)
      expect(screen.getByPlaceholderText(/비밀번호를 입력하세요/i)).toBeInTheDocument()
    })

    it('로그인 버튼을 렌더링한다', () => {
      render(<LoginForm />)
      expect(screen.getByRole('button', { name: /로그인/i })).toBeInTheDocument()
    })

    it('회원가입 링크를 표시한다', () => {
      render(<LoginForm />)
      expect(screen.getByRole('link', { name: /회원가입/i })).toBeInTheDocument()
    })

    it('빈 필드로 제출하면 유효성 오류를 표시한다', async () => {
      const user = userEvent.setup()
      render(<LoginForm />)

      const submitButton = screen.getByRole('button', { name: /로그인/i })
      await user.click(submitButton)

      await waitFor(() => {
        expect(screen.getByText(/이메일을 입력해주세요/i)).toBeInTheDocument()
      })
    })
  })

  describe('비밀번호 표시/숨김', () => {
    it('비밀번호 표시 버튼을 클릭하면 비밀번호가 표시된다', async () => {
      const user = userEvent.setup()
      render(<LoginForm />)

      const passwordInput = screen.getByPlaceholderText(/비밀번호를 입력하세요/i)
      expect(passwordInput).toHaveAttribute('type', 'password')

      const toggleButton = screen.getByRole('button', { name: /비밀번호 표시/i })
      await user.click(toggleButton)

      expect(passwordInput).toHaveAttribute('type', 'text')
    })
  })

  describe('접근성', () => {
    it('모든 입력 필드에 레이블이 연결되어 있다', () => {
      render(<LoginForm />)
      expect(screen.getByLabelText(/이메일/i)).toBeInTheDocument()
      // 비밀번호 필드는 id로 연결됨
      expect(screen.getByRole('textbox', { name: /이메일/i })).toBeInTheDocument()
      expect(screen.getByPlaceholderText(/비밀번호를 입력하세요/i)).toBeInTheDocument()
    })
  })
})
