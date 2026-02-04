/**
 * ErrorState 컴포넌트 테스트 (TDD)
 */

import { describe, it, expect, jest } from '@jest/globals'
import { render, screen, fireEvent } from '@testing-library/react'
import '@testing-library/jest-dom'
import { ErrorState } from '@/components/common/ErrorState'

describe('ErrorState', () => {
  describe('렌더링', () => {
    it('기본 메시지를 표시해야 함', () => {
      render(<ErrorState />)

      expect(screen.getByText('문제가 발생했어요')).toBeInTheDocument()
    })

    it('커스텀 메시지를 표시해야 함', () => {
      render(<ErrorState message="네트워크 오류가 발생했습니다" />)

      expect(screen.getByText('네트워크 오류가 발생했습니다')).toBeInTheDocument()
    })

    it('다시 시도 버튼을 표시해야 함', () => {
      render(<ErrorState onRetry={() => {}} />)

      expect(screen.getByRole('button', { name: '다시 시도' })).toBeInTheDocument()
    })

    it('onRetry가 없으면 버튼을 표시하지 않아야 함', () => {
      render(<ErrorState />)

      expect(screen.queryByRole('button', { name: '다시 시도' })).not.toBeInTheDocument()
    })

    it('className prop이 적용되어야 함', () => {
      render(<ErrorState className="custom-class" />)

      const container = screen.getByRole('alert')
      expect(container).toHaveClass('custom-class')
    })

    it('AlertCircle 아이콘을 표시해야 함', () => {
      render(<ErrorState />)

      expect(screen.getByTestId('error-state-icon')).toBeInTheDocument()
    })
  })

  describe('인터랙션', () => {
    it('다시 시도 버튼 클릭 시 onRetry를 호출해야 함', () => {
      const mockOnRetry = jest.fn()
      render(<ErrorState onRetry={mockOnRetry} />)

      fireEvent.click(screen.getByRole('button', { name: '다시 시도' }))

      expect(mockOnRetry).toHaveBeenCalledTimes(1)
    })
  })

  describe('접근성', () => {
    it('role="alert"가 있어야 함', () => {
      render(<ErrorState />)

      expect(screen.getByRole('alert')).toBeInTheDocument()
    })

    it('aria-live="assertive"가 있어야 함', () => {
      render(<ErrorState />)

      const container = screen.getByRole('alert')
      expect(container).toHaveAttribute('aria-live', 'assertive')
    })
  })
})
