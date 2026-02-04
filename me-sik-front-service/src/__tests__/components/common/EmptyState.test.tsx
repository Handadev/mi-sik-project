/**
 * EmptyState 컴포넌트 테스트 (TDD)
 */

import { describe, it, expect } from '@jest/globals'
import { render, screen } from '@testing-library/react'
import '@testing-library/jest-dom'
import { Search } from 'lucide-react'
import { EmptyState } from '@/components/common/EmptyState'

describe('EmptyState', () => {
  describe('렌더링', () => {
    it('기본 메시지를 표시해야 함', () => {
      render(<EmptyState />)

      expect(screen.getByText('이 지역에는 등록된 맛집이 없어요')).toBeInTheDocument()
    })

    it('기본 서브 메시지를 표시해야 함', () => {
      render(<EmptyState />)

      expect(screen.getByText('다른 지역을 탐색해 보세요')).toBeInTheDocument()
    })

    it('기본 아이콘(MapPin)을 표시해야 함', () => {
      render(<EmptyState />)

      const icon = screen.getByTestId('empty-state-icon')
      expect(icon).toBeInTheDocument()
    })

    it('커스텀 메시지를 표시해야 함', () => {
      render(<EmptyState message="검색 결과가 없습니다" />)

      expect(screen.getByText('검색 결과가 없습니다')).toBeInTheDocument()
    })

    it('커스텀 서브 메시지를 표시해야 함', () => {
      render(<EmptyState subMessage="다른 검색어로 시도해 보세요" />)

      expect(screen.getByText('다른 검색어로 시도해 보세요')).toBeInTheDocument()
    })

    it('커스텀 아이콘을 표시해야 함', () => {
      render(<EmptyState icon={<Search data-testid="custom-icon" />} />)

      expect(screen.getByTestId('custom-icon')).toBeInTheDocument()
    })

    it('className prop이 적용되어야 함', () => {
      render(<EmptyState className="custom-class" />)

      const container = screen.getByRole('status')
      expect(container).toHaveClass('custom-class')
    })
  })

  describe('접근성', () => {
    it('role="status"가 있어야 함', () => {
      render(<EmptyState />)

      expect(screen.getByRole('status')).toBeInTheDocument()
    })

    it('aria-live="polite"가 있어야 함', () => {
      render(<EmptyState />)

      const container = screen.getByRole('status')
      expect(container).toHaveAttribute('aria-live', 'polite')
    })
  })
})
