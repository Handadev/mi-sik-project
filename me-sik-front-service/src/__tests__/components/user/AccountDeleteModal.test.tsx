import { describe, it, expect, jest, beforeEach } from '@jest/globals'
import { render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { AccountDeleteModal } from '@/components/user/AccountDeleteModal'

describe('AccountDeleteModal', () => {
  const defaultProps = {
    open: true,
    onOpenChange: jest.fn(),
  }

  beforeEach(() => {
    jest.clearAllMocks()
  })

  it('모달이 열리면 경고 메시지를 표시한다', () => {
    render(<AccountDeleteModal {...defaultProps} />)
    expect(screen.getByText(/탈퇴하시겠습니까/i)).toBeInTheDocument()
  })

  it('비밀번호 입력 필드가 존재한다', () => {
    render(<AccountDeleteModal {...defaultProps} />)
    expect(screen.getByLabelText(/비밀번호/i)).toBeInTheDocument()
  })

  it('확인 텍스트 입력 필드가 존재한다', () => {
    render(<AccountDeleteModal {...defaultProps} />)
    expect(screen.getByLabelText(/확인/i)).toBeInTheDocument()
  })

  it('탈퇴하기 버튼이 존재한다', () => {
    render(<AccountDeleteModal {...defaultProps} />)
    expect(screen.getByRole('button', { name: /탈퇴하기/i })).toBeInTheDocument()
  })

  it('취소 버튼이 존재한다', () => {
    render(<AccountDeleteModal {...defaultProps} />)
    expect(screen.getByRole('button', { name: /취소/i })).toBeInTheDocument()
  })

  it('확인 텍스트가 "탈퇴합니다"가 아니면 에러를 표시한다', async () => {
    const user = userEvent.setup()
    render(<AccountDeleteModal {...defaultProps} />)

    await user.type(screen.getByLabelText(/비밀번호/i), 'password123!')
    await user.type(screen.getByLabelText(/확인/i), '잘못된 텍스트')

    await user.click(screen.getByRole('button', { name: /탈퇴하기/i }))

    await waitFor(() => {
      expect(screen.getByText(/정확히 입력/i)).toBeInTheDocument()
    })
  })

  it('삭제될 데이터 목록을 표시한다', () => {
    render(<AccountDeleteModal {...defaultProps} />)
    expect(screen.getByText(/작성한 리뷰/i)).toBeInTheDocument()
    expect(screen.getByText(/즐겨찾기/i)).toBeInTheDocument()
    expect(screen.getByText(/프로필 정보/i)).toBeInTheDocument()
  })
})
