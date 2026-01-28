import { describe, it, expect, jest, beforeEach } from '@jest/globals'
import { render, screen, fireEvent, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { OtpInputForm } from '@/components/auth/OtpInputForm'

describe('OtpInputForm', () => {
  const mockOnSubmit = jest.fn()
  const defaultProps = {
    onSubmit: mockOnSubmit,
    remainingTime: 300,
    isLoading: false,
  }

  beforeEach(() => {
    jest.clearAllMocks()
  })

  describe('렌더링', () => {
    it('6개의 OTP 입력 필드를 렌더링한다', () => {
      render(<OtpInputForm {...defaultProps} />)
      const inputs = screen.getAllByRole('textbox')
      expect(inputs).toHaveLength(6)
    })

    it('제출 버튼을 표시한다', () => {
      render(<OtpInputForm {...defaultProps} />)
      expect(screen.getByRole('button', { name: /확인/i })).toBeInTheDocument()
    })

    it('남은 시간을 표시한다', () => {
      render(<OtpInputForm {...defaultProps} remainingTime={180} />)
      expect(screen.getByText(/3:00/)).toBeInTheDocument()
    })

    it('시간이 만료되면 만료 메시지를 표시한다', () => {
      render(<OtpInputForm {...defaultProps} remainingTime={0} />)
      expect(screen.getByText(/만료되었습니다/i)).toBeInTheDocument()
    })
  })

  describe('입력 동작', () => {
    it('숫자만 입력할 수 있다', async () => {
      const user = userEvent.setup()
      render(<OtpInputForm {...defaultProps} />)

      const inputs = screen.getAllByRole('textbox')
      await user.type(inputs[0], 'a')
      expect(inputs[0]).toHaveValue('')

      await user.type(inputs[0], '1')
      expect(inputs[0]).toHaveValue('1')
    })

    it('숫자 입력 시 다음 필드로 자동 이동한다', async () => {
      const user = userEvent.setup()
      render(<OtpInputForm {...defaultProps} />)

      const inputs = screen.getAllByRole('textbox')
      await user.type(inputs[0], '1')

      expect(document.activeElement).toBe(inputs[1])
    })

    it('Backspace로 이전 필드로 이동한다', async () => {
      const user = userEvent.setup()
      render(<OtpInputForm {...defaultProps} />)

      const inputs = screen.getAllByRole('textbox')
      await user.type(inputs[0], '1')
      await user.type(inputs[1], '{backspace}')

      expect(document.activeElement).toBe(inputs[0])
    })

    it('6자리 붙여넣기가 가능하다', async () => {
      render(<OtpInputForm {...defaultProps} />)

      const inputs = screen.getAllByRole('textbox')

      // Simulate paste event
      const pasteEvent = new Event('paste', { bubbles: true }) as ClipboardEvent
      Object.defineProperty(pasteEvent, 'clipboardData', {
        value: {
          getData: () => '123456',
        },
      })

      fireEvent(inputs[0], pasteEvent)

      await waitFor(() => {
        expect(inputs[0]).toHaveValue('1')
        expect(inputs[1]).toHaveValue('2')
        expect(inputs[2]).toHaveValue('3')
        expect(inputs[3]).toHaveValue('4')
        expect(inputs[4]).toHaveValue('5')
        expect(inputs[5]).toHaveValue('6')
      })
    })
  })

  describe('제출', () => {
    it('6자리 입력 완료 시 onSubmit을 호출한다', async () => {
      const user = userEvent.setup()
      render(<OtpInputForm {...defaultProps} />)

      const inputs = screen.getAllByRole('textbox')
      for (let i = 0; i < 6; i++) {
        await user.type(inputs[i], String(i + 1))
      }

      await user.click(screen.getByRole('button', { name: /확인/i }))

      expect(mockOnSubmit).toHaveBeenCalledWith('123456')
    })

    it('6자리 미만이면 제출 버튼이 비활성화된다', async () => {
      const user = userEvent.setup()
      render(<OtpInputForm {...defaultProps} />)

      const inputs = screen.getAllByRole('textbox')
      await user.type(inputs[0], '1')
      await user.type(inputs[1], '2')
      await user.type(inputs[2], '3')

      expect(screen.getByRole('button', { name: /확인/i })).toBeDisabled()
    })

    it('로딩 중일 때 버튼이 비활성화된다', () => {
      render(<OtpInputForm {...defaultProps} isLoading={true} />)
      expect(screen.getByRole('button', { name: /확인/i })).toBeDisabled()
    })

    it('시간 만료 시 버튼이 비활성화된다', () => {
      render(<OtpInputForm {...defaultProps} remainingTime={0} />)
      expect(screen.getByRole('button', { name: /확인/i })).toBeDisabled()
    })
  })

  describe('에러 처리', () => {
    it('에러 메시지를 표시한다', () => {
      render(<OtpInputForm {...defaultProps} error="잘못된 OTP 코드입니다" />)
      expect(screen.getByText('잘못된 OTP 코드입니다')).toBeInTheDocument()
    })
  })

  describe('접근성', () => {
    it('각 입력 필드에 적절한 레이블이 있다', () => {
      render(<OtpInputForm {...defaultProps} />)
      const inputs = screen.getAllByRole('textbox')
      inputs.forEach((input, index) => {
        expect(input).toHaveAttribute('aria-label', `OTP 코드 ${index + 1}번째 자리`)
      })
    })

    it('inputMode가 numeric이다', () => {
      render(<OtpInputForm {...defaultProps} />)
      const inputs = screen.getAllByRole('textbox')
      inputs.forEach((input) => {
        expect(input).toHaveAttribute('inputMode', 'numeric')
      })
    })
  })
})
