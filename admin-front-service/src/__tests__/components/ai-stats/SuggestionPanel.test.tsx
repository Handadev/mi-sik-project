import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { SuggestionPanel } from '@/components/ai-stats/SuggestionPanel'
import type { AiStatsSuggestion } from '@/types/ai-stats'

describe('SuggestionPanel', () => {
  const mockOnSelect = jest.fn()

  const mockSuggestions: AiStatsSuggestion[] = [
    { id: '1', text: '이번달 리뷰가 많은 음식점 10개', category: '리뷰' },
    { id: '2', text: '최근 7일간 신규 가입자 추이', category: '사용자' },
    { id: '3', text: '카테고리별 음식점 분포', category: '음식점' },
  ]

  beforeEach(() => {
    mockOnSelect.mockClear()
  })

  describe('렌더링', () => {
    it('추천 질문 제목을 표시한다', () => {
      render(<SuggestionPanel suggestions={mockSuggestions} onSelect={mockOnSelect} />)

      expect(screen.getByText(/추천 질문/i)).toBeInTheDocument()
    })

    it('추천 질문들을 표시한다', () => {
      render(<SuggestionPanel suggestions={mockSuggestions} onSelect={mockOnSelect} />)

      expect(screen.getByText('이번달 리뷰가 많은 음식점 10개')).toBeInTheDocument()
      expect(screen.getByText('최근 7일간 신규 가입자 추이')).toBeInTheDocument()
      expect(screen.getByText('카테고리별 음식점 분포')).toBeInTheDocument()
    })

    it('카테고리를 표시한다', () => {
      render(<SuggestionPanel suggestions={mockSuggestions} onSelect={mockOnSelect} />)

      expect(screen.getByText('리뷰')).toBeInTheDocument()
      expect(screen.getByText('사용자')).toBeInTheDocument()
      expect(screen.getByText('음식점')).toBeInTheDocument()
    })

    it('빈 배열이면 아무것도 렌더링하지 않는다', () => {
      const { container } = render(
        <SuggestionPanel suggestions={[]} onSelect={mockOnSelect} />
      )

      expect(container.firstChild).toBeNull()
    })
  })

  describe('선택 동작', () => {
    it('추천 질문 클릭 시 onSelect를 호출한다', async () => {
      const user = userEvent.setup()
      render(<SuggestionPanel suggestions={mockSuggestions} onSelect={mockOnSelect} />)

      await user.click(screen.getByText('이번달 리뷰가 많은 음식점 10개'))

      expect(mockOnSelect).toHaveBeenCalledWith('이번달 리뷰가 많은 음식점 10개')
    })

    it('여러 추천 질문을 선택할 수 있다', async () => {
      const user = userEvent.setup()
      render(<SuggestionPanel suggestions={mockSuggestions} onSelect={mockOnSelect} />)

      await user.click(screen.getByText('이번달 리뷰가 많은 음식점 10개'))
      await user.click(screen.getByText('최근 7일간 신규 가입자 추이'))

      expect(mockOnSelect).toHaveBeenCalledTimes(2)
      expect(mockOnSelect).toHaveBeenNthCalledWith(1, '이번달 리뷰가 많은 음식점 10개')
      expect(mockOnSelect).toHaveBeenNthCalledWith(2, '최근 7일간 신규 가입자 추이')
    })
  })

  describe('로딩 상태', () => {
    it('로딩 중일 때 스켈레톤을 표시한다', () => {
      render(<SuggestionPanel suggestions={[]} onSelect={mockOnSelect} isLoading />)

      expect(screen.getByTestId('suggestion-skeleton')).toBeInTheDocument()
    })

    it('로딩 중일 때 추천 질문을 표시하지 않는다', () => {
      render(
        <SuggestionPanel suggestions={mockSuggestions} onSelect={mockOnSelect} isLoading />
      )

      expect(screen.queryByText('이번달 리뷰가 많은 음식점 10개')).not.toBeInTheDocument()
    })
  })

  describe('접근성', () => {
    it('추천 질문은 버튼으로 렌더링된다', () => {
      render(<SuggestionPanel suggestions={mockSuggestions} onSelect={mockOnSelect} />)

      const buttons = screen.getAllByRole('button')
      expect(buttons).toHaveLength(3)
    })

    it('섹션에 적절한 heading이 있다', () => {
      render(<SuggestionPanel suggestions={mockSuggestions} onSelect={mockOnSelect} />)

      expect(screen.getByRole('heading', { level: 3 })).toHaveTextContent(/추천 질문/i)
    })
  })
})
