import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { QueryInput } from '@/components/ai-stats/QueryInput'

describe('QueryInput', () => {
  const mockOnSubmit = jest.fn()

  beforeEach(() => {
    mockOnSubmit.mockClear()
  })

  describe('렌더링', () => {
    it('입력 필드를 렌더링한다', () => {
      render(<QueryInput onSubmit={mockOnSubmit} />)

      expect(screen.getByRole('textbox')).toBeInTheDocument()
    })

    it('분석하기 버튼을 렌더링한다', () => {
      render(<QueryInput onSubmit={mockOnSubmit} />)

      expect(screen.getByRole('button', { name: /분석/i })).toBeInTheDocument()
    })

    it('placeholder를 표시한다', () => {
      render(<QueryInput onSubmit={mockOnSubmit} placeholder="질문을 입력하세요" />)

      expect(screen.getByPlaceholderText('질문을 입력하세요')).toBeInTheDocument()
    })

    it('기본값을 표시한다', () => {
      render(<QueryInput onSubmit={mockOnSubmit} defaultValue="테스트 질문" />)

      expect(screen.getByRole('textbox')).toHaveValue('테스트 질문')
    })
  })

  describe('제출 동작', () => {
    it('버튼 클릭으로 제출한다', async () => {
      const user = userEvent.setup()
      render(<QueryInput onSubmit={mockOnSubmit} />)

      await user.type(screen.getByRole('textbox'), '이번달 리뷰 통계')
      await user.click(screen.getByRole('button', { name: /분석/i }))

      expect(mockOnSubmit).toHaveBeenCalledWith('이번달 리뷰 통계')
    })

    it('Enter 키로 제출한다', async () => {
      const user = userEvent.setup()
      render(<QueryInput onSubmit={mockOnSubmit} />)

      await user.type(screen.getByRole('textbox'), '이번달 리뷰 통계{Enter}')

      expect(mockOnSubmit).toHaveBeenCalledWith('이번달 리뷰 통계')
    })

    it('빈 값은 제출하지 않는다', async () => {
      const user = userEvent.setup()
      render(<QueryInput onSubmit={mockOnSubmit} />)

      await user.click(screen.getByRole('button', { name: /분석/i }))

      expect(mockOnSubmit).not.toHaveBeenCalled()
    })

    it('공백만 있는 값은 제출하지 않는다', async () => {
      const user = userEvent.setup()
      render(<QueryInput onSubmit={mockOnSubmit} />)

      await user.type(screen.getByRole('textbox'), '   ')
      await user.click(screen.getByRole('button', { name: /분석/i }))

      expect(mockOnSubmit).not.toHaveBeenCalled()
    })

    it('제출 후 입력 필드를 비운다', async () => {
      const user = userEvent.setup()
      render(<QueryInput onSubmit={mockOnSubmit} />)

      await user.type(screen.getByRole('textbox'), '테스트 질문')
      await user.click(screen.getByRole('button', { name: /분석/i }))

      expect(screen.getByRole('textbox')).toHaveValue('')
    })
  })

  describe('로딩 상태', () => {
    it('로딩 중일 때 버튼이 비활성화된다', () => {
      render(<QueryInput onSubmit={mockOnSubmit} isLoading />)

      expect(screen.getByRole('button', { name: /분석/i })).toBeDisabled()
    })

    it('로딩 중일 때 입력 필드가 비활성화된다', () => {
      render(<QueryInput onSubmit={mockOnSubmit} isLoading />)

      expect(screen.getByRole('textbox')).toBeDisabled()
    })

    it('로딩 중일 때 로딩 표시가 나타난다', () => {
      render(<QueryInput onSubmit={mockOnSubmit} isLoading />)

      expect(screen.getByRole('button')).toHaveTextContent(/분석 중/i)
    })
  })

  describe('접근성', () => {
    it('입력 필드에 적절한 label이 있다', () => {
      render(<QueryInput onSubmit={mockOnSubmit} />)

      expect(screen.getByLabelText(/통계 질의/i)).toBeInTheDocument()
    })

    it('로딩 상태를 aria-busy로 전달한다', () => {
      render(<QueryInput onSubmit={mockOnSubmit} isLoading />)

      expect(screen.getByRole('form')).toHaveAttribute('aria-busy', 'true')
    })
  })
})
