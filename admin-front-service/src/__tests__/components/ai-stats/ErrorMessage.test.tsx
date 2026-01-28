import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { ErrorMessage } from '@/components/ai-stats/ErrorMessage'

describe('ErrorMessage', () => {
  const mockOnRetry = jest.fn()

  beforeEach(() => {
    mockOnRetry.mockClear()
  })

  describe('렌더링', () => {
    it('에러 코드를 표시한다', () => {
      render(<ErrorMessage code="QUERY_FAILED" message="질의 처리에 실패했습니다" />)

      expect(screen.getByText('QUERY_FAILED')).toBeInTheDocument()
    })

    it('에러 메시지를 표시한다', () => {
      render(<ErrorMessage code="QUERY_FAILED" message="질의 처리에 실패했습니다" />)

      expect(screen.getByText('질의 처리에 실패했습니다')).toBeInTheDocument()
    })

    it('제안 메시지가 있으면 표시한다', () => {
      render(
        <ErrorMessage
          code="QUERY_FAILED"
          message="질의 처리에 실패했습니다"
          suggestion="다른 질문으로 시도해보세요"
        />
      )

      expect(screen.getByText(/다른 질문으로 시도해보세요/)).toBeInTheDocument()
    })

    it('제안 메시지가 없으면 표시하지 않는다', () => {
      render(<ErrorMessage code="QUERY_FAILED" message="질의 처리에 실패했습니다" />)

      expect(screen.queryByRole('note')).not.toBeInTheDocument()
    })
  })

  describe('다시 시도 버튼', () => {
    it('onRetry가 제공되면 다시 시도 버튼을 표시한다', () => {
      render(
        <ErrorMessage
          code="QUERY_FAILED"
          message="질의 처리에 실패했습니다"
          onRetry={mockOnRetry}
        />
      )

      expect(screen.getByRole('button', { name: /다시 시도/i })).toBeInTheDocument()
    })

    it('onRetry가 없으면 다시 시도 버튼을 표시하지 않는다', () => {
      render(<ErrorMessage code="QUERY_FAILED" message="질의 처리에 실패했습니다" />)

      expect(screen.queryByRole('button')).not.toBeInTheDocument()
    })

    it('다시 시도 버튼 클릭 시 onRetry를 호출한다', async () => {
      const user = userEvent.setup()
      render(
        <ErrorMessage
          code="QUERY_FAILED"
          message="질의 처리에 실패했습니다"
          onRetry={mockOnRetry}
        />
      )

      await user.click(screen.getByRole('button', { name: /다시 시도/i }))

      expect(mockOnRetry).toHaveBeenCalledTimes(1)
    })
  })

  describe('접근성', () => {
    it('role="alert"를 가진다', () => {
      render(<ErrorMessage code="QUERY_FAILED" message="질의 처리에 실패했습니다" />)

      expect(screen.getByRole('alert')).toBeInTheDocument()
    })

    it('에러 아이콘에 aria-hidden이 있다', () => {
      render(<ErrorMessage code="QUERY_FAILED" message="질의 처리에 실패했습니다" />)

      const icon = screen.getByTestId('error-icon')
      expect(icon).toHaveAttribute('aria-hidden', 'true')
    })
  })
})
