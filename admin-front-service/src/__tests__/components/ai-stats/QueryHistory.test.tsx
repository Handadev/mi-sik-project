import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { QueryHistory } from '@/components/ai-stats/QueryHistory'
import type { AiStatsHistoryItem } from '@/types/ai-stats'

describe('QueryHistory', () => {
  const mockOnSelect = jest.fn()
  const mockOnDelete = jest.fn()

  const mockItems: AiStatsHistoryItem[] = [
    {
      queryId: '1',
      query: '이번달 리뷰가 많은 음식점 10개',
      status: 'completed',
      createdAt: '2026-01-28T10:00:00Z',
    },
    {
      queryId: '2',
      query: '최근 7일간 신규 가입자 추이',
      status: 'completed',
      createdAt: '2026-01-27T15:30:00Z',
    },
    {
      queryId: '3',
      query: '실패한 질의',
      status: 'failed',
      createdAt: '2026-01-26T09:00:00Z',
    },
  ]

  beforeEach(() => {
    mockOnSelect.mockClear()
    mockOnDelete.mockClear()
  })

  describe('렌더링', () => {
    it('최근 질의 제목을 표시한다', () => {
      render(
        <QueryHistory items={mockItems} onSelect={mockOnSelect} onDelete={mockOnDelete} />
      )

      expect(screen.getByText(/최근 질의/i)).toBeInTheDocument()
    })

    it('질의 목록을 표시한다', () => {
      render(
        <QueryHistory items={mockItems} onSelect={mockOnSelect} onDelete={mockOnDelete} />
      )

      expect(screen.getByText('이번달 리뷰가 많은 음식점 10개')).toBeInTheDocument()
      expect(screen.getByText('최근 7일간 신규 가입자 추이')).toBeInTheDocument()
    })

    it('상태에 따라 아이콘을 표시한다', () => {
      render(
        <QueryHistory items={mockItems} onSelect={mockOnSelect} onDelete={mockOnDelete} />
      )

      const successIcons = screen.getAllByTestId('status-completed')
      const failedIcons = screen.getAllByTestId('status-failed')

      expect(successIcons).toHaveLength(2)
      expect(failedIcons).toHaveLength(1)
    })

    it('빈 배열이면 빈 상태 메시지를 표시한다', () => {
      render(
        <QueryHistory items={[]} onSelect={mockOnSelect} onDelete={mockOnDelete} />
      )

      expect(screen.getByText(/최근 질의가 없습니다/i)).toBeInTheDocument()
    })
  })

  describe('선택 동작', () => {
    it('질의 항목 클릭 시 onSelect를 호출한다', async () => {
      const user = userEvent.setup()
      render(
        <QueryHistory items={mockItems} onSelect={mockOnSelect} onDelete={mockOnDelete} />
      )

      await user.click(screen.getByText('이번달 리뷰가 많은 음식점 10개'))

      expect(mockOnSelect).toHaveBeenCalledWith('이번달 리뷰가 많은 음식점 10개')
    })
  })

  describe('삭제 동작', () => {
    it('삭제 버튼 클릭 시 onDelete를 호출한다', async () => {
      const user = userEvent.setup()
      render(
        <QueryHistory items={mockItems} onSelect={mockOnSelect} onDelete={mockOnDelete} />
      )

      const deleteButtons = screen.getAllByRole('button', { name: /삭제/i })
      await user.click(deleteButtons[0])

      expect(mockOnDelete).toHaveBeenCalledWith('1')
    })

    it('삭제 버튼 클릭 시 이벤트 버블링을 방지한다', async () => {
      const user = userEvent.setup()
      render(
        <QueryHistory items={mockItems} onSelect={mockOnSelect} onDelete={mockOnDelete} />
      )

      const deleteButtons = screen.getAllByRole('button', { name: /삭제/i })
      await user.click(deleteButtons[0])

      expect(mockOnSelect).not.toHaveBeenCalled()
    })
  })

  describe('로딩 상태', () => {
    it('로딩 중일 때 스켈레톤을 표시한다', () => {
      render(
        <QueryHistory
          items={[]}
          onSelect={mockOnSelect}
          onDelete={mockOnDelete}
          isLoading
        />
      )

      expect(screen.getByTestId('history-skeleton')).toBeInTheDocument()
    })
  })

  describe('접근성', () => {
    it('목록은 list role을 가진다', () => {
      render(
        <QueryHistory items={mockItems} onSelect={mockOnSelect} onDelete={mockOnDelete} />
      )

      expect(screen.getByRole('list')).toBeInTheDocument()
    })

    it('각 항목은 listitem role을 가진다', () => {
      render(
        <QueryHistory items={mockItems} onSelect={mockOnSelect} onDelete={mockOnDelete} />
      )

      expect(screen.getAllByRole('listitem')).toHaveLength(3)
    })
  })
})
