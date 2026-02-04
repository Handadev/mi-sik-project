/**
 * FilterEmptyState 컴포넌트 테스트 (TDD)
 */

import { describe, it, expect, jest } from '@jest/globals'
import { render, screen, fireEvent } from '@testing-library/react'
import '@testing-library/jest-dom'
import { FilterEmptyState } from '@/components/common/FilterEmptyState'

describe('FilterEmptyState', () => {
  describe('렌더링', () => {
    it('기본 메시지를 표시해야 함', () => {
      render(<FilterEmptyState />)

      expect(screen.getByText('조건에 맞는 맛집이 없어요')).toBeInTheDocument()
    })

    it('커스텀 메시지를 표시해야 함', () => {
      render(<FilterEmptyState message="검색 결과가 없습니다" />)

      expect(screen.getByText('검색 결과가 없습니다')).toBeInTheDocument()
    })

    it('필터 초기화 버튼을 표시해야 함', () => {
      render(<FilterEmptyState onReset={() => {}} />)

      expect(screen.getByRole('button', { name: '필터 초기화' })).toBeInTheDocument()
    })

    it('onReset이 없으면 버튼을 표시하지 않아야 함', () => {
      render(<FilterEmptyState />)

      expect(screen.queryByRole('button', { name: '필터 초기화' })).not.toBeInTheDocument()
    })

    it('className prop이 적용되어야 함', () => {
      render(<FilterEmptyState className="custom-class" />)

      const container = screen.getByRole('status')
      expect(container).toHaveClass('custom-class')
    })

    it('SearchX 아이콘을 표시해야 함', () => {
      render(<FilterEmptyState />)

      expect(screen.getByTestId('filter-empty-state-icon')).toBeInTheDocument()
    })
  })

  describe('인터랙션', () => {
    it('필터 초기화 버튼 클릭 시 onReset을 호출해야 함', () => {
      const mockOnReset = jest.fn()
      render(<FilterEmptyState onReset={mockOnReset} />)

      fireEvent.click(screen.getByRole('button', { name: '필터 초기화' }))

      expect(mockOnReset).toHaveBeenCalledTimes(1)
    })
  })

  describe('접근성', () => {
    it('role="status"가 있어야 함', () => {
      render(<FilterEmptyState />)

      expect(screen.getByRole('status')).toBeInTheDocument()
    })

    it('aria-live="polite"가 있어야 함', () => {
      render(<FilterEmptyState />)

      const container = screen.getByRole('status')
      expect(container).toHaveAttribute('aria-live', 'polite')
    })
  })
})
