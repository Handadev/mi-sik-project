import { describe, it, expect, beforeEach, jest } from '@jest/globals'
import { render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { SignupForm } from '@/components/auth/SignupForm'

const mockPush = jest.fn()
jest.mock('next/navigation', () => ({
  useRouter: () => ({ push: mockPush }),
}))

describe('SignupForm', () => {
  beforeEach(() => {
    jest.clearAllMocks()
  })

  describe('렌더링', () => {
    it('이메일 입력 필드를 표시한다', () => {
      render(<SignupForm />)
      expect(screen.getByLabelText(/이메일/i)).toBeInTheDocument()
    })

    it('비밀번호 입력 필드를 표시한다', () => {
      render(<SignupForm />)
      expect(screen.getByLabelText(/^비밀번호$/i)).toBeInTheDocument()
    })

    it('비밀번호 확인 입력 필드를 표시한다', () => {
      render(<SignupForm />)
      expect(screen.getByLabelText(/비밀번호 확인/i)).toBeInTheDocument()
    })

    it('닉네임 입력 필드를 표시한다', () => {
      render(<SignupForm />)
      expect(screen.getByLabelText(/닉네임/i)).toBeInTheDocument()
    })

    it('이용약관 동의 체크박스를 표시한다', () => {
      render(<SignupForm />)
      expect(screen.getByLabelText(/이용약관/i)).toBeInTheDocument()
    })

    it('회원가입 버튼을 표시한다', () => {
      render(<SignupForm />)
      expect(screen.getByRole('button', { name: /회원가입/i })).toBeInTheDocument()
    })

    it('Google 로그인 버튼을 표시한다', () => {
      render(<SignupForm />)
      expect(screen.getByText(/Google로 계속하기/i)).toBeInTheDocument()
    })

    it('로그인 페이지 링크를 표시한다', () => {
      render(<SignupForm />)
      expect(screen.getByText(/이미 계정이 있으신가요/i)).toBeInTheDocument()
      expect(screen.getByRole('link', { name: /로그인/i })).toHaveAttribute('href', '/login')
    })
  })

  describe('유효성 검사', () => {
    it('빈 폼 제출 시 에러 메시지를 표시한다', async () => {
      const user = userEvent.setup()
      render(<SignupForm />)

      await user.click(screen.getByRole('button', { name: /회원가입/i }))

      await waitFor(() => {
        expect(screen.getByText(/이메일을 입력해주세요/i)).toBeInTheDocument()
      })
    })

    // Note: 브라우저 기본 이메일 유효성 검사와 Zod 검사 충돌로 E2E에서 검증
    it.skip('잘못된 이메일 형식 시 에러 메시지를 표시한다', async () => {
      const user = userEvent.setup()
      render(<SignupForm />)

      await user.type(screen.getByLabelText(/이메일/i), 'invalid-email')
      await user.type(screen.getByLabelText(/^비밀번호$/i), 'Test1234!')
      await user.type(screen.getByLabelText(/비밀번호 확인/i), 'Test1234!')
      await user.type(screen.getByLabelText(/닉네임/i), '테스트유저')
      await user.click(screen.getByLabelText(/이용약관/i))
      await user.click(screen.getByRole('button', { name: /회원가입/i }))

      await waitFor(() => {
        expect(screen.getByText(/올바른 이메일 형식이 아닙니다/i)).toBeInTheDocument()
      })
    })

    it('비밀번호 불일치 시 에러 메시지를 표시한다', async () => {
      const user = userEvent.setup()
      render(<SignupForm />)

      await user.type(screen.getByLabelText(/^비밀번호$/i), 'Test1234!')
      await user.type(screen.getByLabelText(/비밀번호 확인/i), 'Different1234!')
      await user.click(screen.getByRole('button', { name: /회원가입/i }))

      await waitFor(() => {
        expect(screen.getByText(/비밀번호가 일치하지 않습니다/i)).toBeInTheDocument()
      })
    })

    it('약관 미동의 시 에러 메시지를 표시한다', async () => {
      const user = userEvent.setup()
      render(<SignupForm />)

      await user.type(screen.getByLabelText(/이메일/i), 'test@example.com')
      await user.type(screen.getByLabelText(/^비밀번호$/i), 'Test1234!')
      await user.type(screen.getByLabelText(/비밀번호 확인/i), 'Test1234!')
      await user.type(screen.getByLabelText(/닉네임/i), '테스트유저')
      await user.click(screen.getByRole('button', { name: /회원가입/i }))

      await waitFor(() => {
        expect(screen.getByText(/이용약관에 동의해주세요/i)).toBeInTheDocument()
      })
    })
  })

  describe('비밀번호 표시/숨김', () => {
    it('비밀번호 표시 버튼 클릭 시 비밀번호가 표시된다', async () => {
      const user = userEvent.setup()
      render(<SignupForm />)

      const passwordInput = screen.getByLabelText(/^비밀번호$/i)
      expect(passwordInput).toHaveAttribute('type', 'password')

      const toggleButton = screen.getAllByRole('button', { name: /비밀번호 표시/i })[0]
      await user.click(toggleButton)

      expect(passwordInput).toHaveAttribute('type', 'text')
    })
  })
})
