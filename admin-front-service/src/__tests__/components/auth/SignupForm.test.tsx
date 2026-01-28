import { describe, it, expect, jest, beforeEach } from '@jest/globals'
import { render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { SignupForm } from '@/components/auth/SignupForm'

// Mock API calls
jest.mock('@/lib/api/auth', () => ({
  signup: jest.fn(),
}))

describe('SignupForm', () => {
  beforeEach(() => {
    jest.clearAllMocks()
  })

  describe('렌더링', () => {
    it('이메일 입력 필드를 렌더링한다', () => {
      render(<SignupForm />)
      expect(screen.getByLabelText(/이메일/i)).toBeInTheDocument()
    })

    it('이름 입력 필드를 렌더링한다', () => {
      render(<SignupForm />)
      expect(screen.getByLabelText(/이름/i)).toBeInTheDocument()
    })

    it('비밀번호 입력 필드를 렌더링한다', () => {
      render(<SignupForm />)
      expect(screen.getByPlaceholderText(/비밀번호를 입력하세요/i)).toBeInTheDocument()
    })

    it('비밀번호 확인 입력 필드를 렌더링한다', () => {
      render(<SignupForm />)
      expect(screen.getByPlaceholderText(/비밀번호를 다시 입력하세요/i)).toBeInTheDocument()
    })

    it('회원가입 버튼을 렌더링한다', () => {
      render(<SignupForm />)
      expect(screen.getByRole('button', { name: /회원가입/i })).toBeInTheDocument()
    })

    it('로그인 링크를 표시한다', () => {
      render(<SignupForm />)
      expect(screen.getByRole('link', { name: /로그인/i })).toBeInTheDocument()
    })
  })

  describe('유효성 검사', () => {
    it('빈 필드로 제출하면 유효성 오류를 표시한다', async () => {
      const user = userEvent.setup()
      render(<SignupForm />)

      const submitButton = screen.getByRole('button', { name: /회원가입/i })
      await user.click(submitButton)

      await waitFor(() => {
        expect(screen.getByText(/이메일을 입력해주세요/i)).toBeInTheDocument()
      })
    })

    it('비밀번호 요구사항을 표시한다', () => {
      render(<SignupForm />)
      expect(screen.getByText(/8자 이상/i)).toBeInTheDocument()
      expect(screen.getByText(/대문자/i)).toBeInTheDocument()
      expect(screen.getByText(/소문자/i)).toBeInTheDocument()
      expect(screen.getByText(/숫자/i)).toBeInTheDocument()
      expect(screen.getByText(/특수문자/i)).toBeInTheDocument()
    })
  })
})
