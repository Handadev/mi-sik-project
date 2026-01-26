import { describe, it, expect, jest, beforeEach } from '@jest/globals'
import { render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { ProfileEditForm } from '@/components/user/ProfileEditForm'

// ProfileEditForm의 주요 기능 테스트
// API 호출 테스트는 통합 테스트에서 수행

const defaultProps = {
  initialNickname: '테스트유저',
  initialProfileImageUrl: 'https://example.com/avatar.jpg',
  onSuccess: jest.fn(),
}

describe('ProfileEditForm', () => {
  beforeEach(() => {
    jest.clearAllMocks()
  })

  it('초기값으로 폼이 렌더링된다', () => {
    render(<ProfileEditForm {...defaultProps} />)

    const nicknameInput = screen.getByLabelText(/닉네임/i)
    expect(nicknameInput).toHaveValue('테스트유저')
  })

  it('닉네임 입력 필드가 존재한다', () => {
    render(<ProfileEditForm {...defaultProps} />)
    expect(screen.getByLabelText(/닉네임/i)).toBeInTheDocument()
  })

  it('프로필 이미지 URL 입력 필드가 존재한다', () => {
    render(<ProfileEditForm {...defaultProps} />)
    expect(screen.getByLabelText(/프로필 이미지/i)).toBeInTheDocument()
  })

  it('저장 버튼이 존재한다', () => {
    render(<ProfileEditForm {...defaultProps} />)
    expect(screen.getByRole('button', { name: /저장/i })).toBeInTheDocument()
  })

  it('닉네임이 2자 미만이면 에러를 표시한다', async () => {
    const user = userEvent.setup()
    render(<ProfileEditForm {...defaultProps} />)

    const nicknameInput = screen.getByLabelText(/닉네임/i)
    await user.clear(nicknameInput)
    await user.type(nicknameInput, '가')

    const submitButton = screen.getByRole('button', { name: /저장/i })
    await user.click(submitButton)

    await waitFor(() => {
      expect(screen.getByText(/2자 이상/i)).toBeInTheDocument()
    })
  })

  it('닉네임이 20자 초과면 에러를 표시한다', async () => {
    const user = userEvent.setup()
    render(<ProfileEditForm {...defaultProps} />)

    const nicknameInput = screen.getByLabelText(/닉네임/i)
    await user.clear(nicknameInput)
    await user.type(nicknameInput, '가나다라마바사아자차카타파하가나다라마바사')

    const submitButton = screen.getByRole('button', { name: /저장/i })
    await user.click(submitButton)

    await waitFor(() => {
      expect(screen.getByText(/20자 이하/i)).toBeInTheDocument()
    })
  })

  it('프로필 이미지 URL 초기값이 설정된다', () => {
    render(<ProfileEditForm {...defaultProps} />)

    const imageInput = screen.getByLabelText(/프로필 이미지/i)
    expect(imageInput).toHaveValue('https://example.com/avatar.jpg')
  })
})
