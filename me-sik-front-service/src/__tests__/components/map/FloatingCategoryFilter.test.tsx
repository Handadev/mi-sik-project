/**
 * FloatingCategoryFilter 컴포넌트 테스트 (TDD)
 */

import { describe, it, expect, jest } from '@jest/globals'
import { render, screen, fireEvent } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import '@testing-library/jest-dom'
import { FloatingCategoryFilter } from '@/components/map/FloatingCategoryFilter'

const CATEGORIES = ['전체', '한식', '일식', '중식', '양식', '고기', '카페', '분식']

describe('FloatingCategoryFilter', () => {
  describe('렌더링', () => {
    it('모든 카테고리 탭을 표시해야 함', () => {
      render(<FloatingCategoryFilter />)

      CATEGORIES.forEach((category) => {
        expect(screen.getByRole('tab', { name: category })).toBeInTheDocument()
      })
    })

    it('기본 선택 카테고리가 "전체"이어야 함', () => {
      render(<FloatingCategoryFilter />)

      const allTab = screen.getByRole('tab', { name: '전체' })
      expect(allTab).toHaveAttribute('aria-selected', 'true')
    })

    it('selectedCategory prop에 따라 선택 상태가 변경되어야 함', () => {
      render(<FloatingCategoryFilter selectedCategory="한식" />)

      const koreanTab = screen.getByRole('tab', { name: '한식' })
      expect(koreanTab).toHaveAttribute('aria-selected', 'true')

      const allTab = screen.getByRole('tab', { name: '전체' })
      expect(allTab).toHaveAttribute('aria-selected', 'false')
    })

    it('className prop이 적용되어야 함', () => {
      render(<FloatingCategoryFilter className="custom-class" />)

      const container = screen.getByRole('tablist')
      expect(container).toHaveClass('custom-class')
    })
  })

  describe('인터랙션', () => {
    it('카테고리 클릭 시 onCategoryChange를 호출해야 함', async () => {
      const mockOnChange = jest.fn()
      render(<FloatingCategoryFilter onCategoryChange={mockOnChange} />)

      fireEvent.click(screen.getByRole('tab', { name: '한식' }))

      expect(mockOnChange).toHaveBeenCalledWith('한식')
    })

    it('선택된 카테고리 클릭 시에도 onCategoryChange를 호출해야 함', async () => {
      const mockOnChange = jest.fn()
      render(
        <FloatingCategoryFilter
          selectedCategory="전체"
          onCategoryChange={mockOnChange}
        />
      )

      fireEvent.click(screen.getByRole('tab', { name: '전체' }))

      expect(mockOnChange).toHaveBeenCalledWith('전체')
    })
  })

  describe('키보드 네비게이션', () => {
    it('오른쪽 방향키로 다음 카테고리로 이동해야 함', async () => {
      const user = userEvent.setup()
      render(<FloatingCategoryFilter selectedCategory="전체" />)

      const allTab = screen.getByRole('tab', { name: '전체' })
      allTab.focus()

      await user.keyboard('{ArrowRight}')

      const koreanTab = screen.getByRole('tab', { name: '한식' })
      expect(koreanTab).toHaveFocus()
    })

    it('왼쪽 방향키로 이전 카테고리로 이동해야 함', async () => {
      const user = userEvent.setup()
      render(<FloatingCategoryFilter selectedCategory="한식" />)

      const koreanTab = screen.getByRole('tab', { name: '한식' })
      koreanTab.focus()

      await user.keyboard('{ArrowLeft}')

      const allTab = screen.getByRole('tab', { name: '전체' })
      expect(allTab).toHaveFocus()
    })

    it('마지막 카테고리에서 오른쪽 방향키 시 첫 번째로 이동해야 함', async () => {
      const user = userEvent.setup()
      render(<FloatingCategoryFilter selectedCategory="분식" />)

      const lastTab = screen.getByRole('tab', { name: '분식' })
      lastTab.focus()

      await user.keyboard('{ArrowRight}')

      const firstTab = screen.getByRole('tab', { name: '전체' })
      expect(firstTab).toHaveFocus()
    })

    it('첫 번째 카테고리에서 왼쪽 방향키 시 마지막으로 이동해야 함', async () => {
      const user = userEvent.setup()
      render(<FloatingCategoryFilter selectedCategory="전체" />)

      const firstTab = screen.getByRole('tab', { name: '전체' })
      firstTab.focus()

      await user.keyboard('{ArrowLeft}')

      const lastTab = screen.getByRole('tab', { name: '분식' })
      expect(lastTab).toHaveFocus()
    })

    it('Enter 키로 카테고리를 선택해야 함', async () => {
      const user = userEvent.setup()
      const mockOnChange = jest.fn()
      render(<FloatingCategoryFilter onCategoryChange={mockOnChange} />)

      const koreanTab = screen.getByRole('tab', { name: '한식' })
      koreanTab.focus()

      await user.keyboard('{Enter}')

      expect(mockOnChange).toHaveBeenCalledWith('한식')
    })

    it('Space 키로 카테고리를 선택해야 함', async () => {
      const user = userEvent.setup()
      const mockOnChange = jest.fn()
      render(<FloatingCategoryFilter onCategoryChange={mockOnChange} />)

      const koreanTab = screen.getByRole('tab', { name: '한식' })
      koreanTab.focus()

      await user.keyboard(' ')

      expect(mockOnChange).toHaveBeenCalledWith('한식')
    })
  })

  describe('접근성', () => {
    it('컨테이너에 role="tablist"가 있어야 함', () => {
      render(<FloatingCategoryFilter />)

      expect(screen.getByRole('tablist')).toBeInTheDocument()
    })

    it('컨테이너에 aria-label이 있어야 함', () => {
      render(<FloatingCategoryFilter />)

      const tablist = screen.getByRole('tablist')
      expect(tablist).toHaveAttribute('aria-label', '카테고리 필터')
    })

    it('각 탭에 role="tab"이 있어야 함', () => {
      render(<FloatingCategoryFilter />)

      const tabs = screen.getAllByRole('tab')
      expect(tabs).toHaveLength(CATEGORIES.length)
    })

    it('각 탭에 aria-selected가 있어야 함', () => {
      render(<FloatingCategoryFilter selectedCategory="한식" />)

      const tabs = screen.getAllByRole('tab')
      tabs.forEach((tab) => {
        expect(tab).toHaveAttribute('aria-selected')
      })
    })
  })

  describe('스타일', () => {
    it('선택된 탭은 활성화 스타일을 가져야 함', () => {
      render(<FloatingCategoryFilter selectedCategory="한식" />)

      const koreanTab = screen.getByRole('tab', { name: '한식' })
      // Tailwind 클래스 확인 대신 data 속성으로 확인
      expect(koreanTab).toHaveAttribute('data-selected', 'true')
    })

    it('선택되지 않은 탭은 비활성화 스타일을 가져야 함', () => {
      render(<FloatingCategoryFilter selectedCategory="한식" />)

      const allTab = screen.getByRole('tab', { name: '전체' })
      expect(allTab).toHaveAttribute('data-selected', 'false')
    })
  })
})
