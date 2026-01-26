import { describe, it, expect, jest, beforeEach } from '@jest/globals'
import { render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { PasswordChangeForm } from '@/components/user/PasswordChangeForm'

// PasswordChangeForm의 주요 기능 테스트

describe('PasswordChangeForm', () => {
  beforeEach(() => {
    jest.clearAllMocks()
  })

  it('현재 비밀번호 입력 필드가 존재한다', () => {
    render(<PasswordChangeForm />)
    expect(screen.getByLabelText(/현재 비밀번호/i)).toBeInTheDocument()
  })

  it('새 비밀번호 입력 필드가 존재한다', () => {
    render(<PasswordChangeForm />)
    expect(screen.getByLabelText(/^새 비밀번호$/i)).toBeInTheDocument()
  })

  it('비밀번호 확인 입력 필드가 존재한다', () => {
    render(<PasswordChangeForm />)
    expect(screen.getByLabelText(/비밀번호 확인/i)).toBeInTheDocument()
  })

  it('변경 버튼이 존재한다', () => {
    render(<PasswordChangeForm />)
    expect(screen.getByRole('button', { name: /변경/i })).toBeInTheDocument()
  })

  it('새 비밀번호가 8자 미만이면 에러를 표시한다', async () => {
    const user = userEvent.setup()
    render(<PasswordChangeForm />)

    await user.type(screen.getByLabelText(/현재 비밀번호/i), 'current123!')
    await user.type(screen.getByLabelText(/^새 비밀번호$/i), 'short1!')
    await user.type(screen.getByLabelText(/비밀번호 확인/i), 'short1!')

    await user.click(screen.getByRole('button', { name: /변경/i }))

    await waitFor(() => {
      expect(screen.getByText(/8자 이상/i)).toBeInTheDocument()
    })
  })

  it('비밀번호 불일치 시 에러를 표시한다', async () => {
    const user = userEvent.setup()
    render(<PasswordChangeForm />)

    await user.type(screen.getByLabelText(/현재 비밀번호/i), 'current123!')
    await user.type(screen.getByLabelText(/^새 비밀번호$/i), 'NewPassword1!')
    await user.type(screen.getByLabelText(/비밀번호 확인/i), 'DifferentPass1!')

    await user.click(screen.getByRole('button', { name: /변경/i }))

    await waitFor(() => {
      expect(screen.getByText(/일치하지 않습니다/i)).toBeInTheDocument()
    })
  })

  it('비밀번호 표시/숨김 토글이 동작한다', async () => {
    const user = userEvent.setup()
    render(<PasswordChangeForm />)

    const currentPasswordInput = screen.getByLabelText(/현재 비밀번호/i)
    expect(currentPasswordInput).toHaveAttribute('type', 'password')

    const toggleButtons = screen.getAllByRole('button', { name: /비밀번호/i })
    await user.click(toggleButtons[0])

    expect(currentPasswordInput).toHaveAttribute('type', 'text')
  })
})
