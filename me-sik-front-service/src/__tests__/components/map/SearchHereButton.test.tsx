/**
 * SearchHereButton 컴포넌트 테스트
 */

import { describe, it, expect, beforeEach, jest } from '@jest/globals'
import { render, screen, fireEvent, waitFor } from '@testing-library/react'
import '@testing-library/jest-dom'

// Mock state
let mockShouldRefreshMarkers = false

// mapStore mock
jest.mock('@/lib/stores/mapStore', () => ({
  useMapStore: (selector: (state: { shouldRefreshMarkers: boolean }) => boolean) => {
    return selector({ shouldRefreshMarkers: mockShouldRefreshMarkers })
  },
}))

describe('SearchHereButton', () => {
  const mockOnSearch = jest.fn()

  beforeEach(() => {
    jest.clearAllMocks()
    mockOnSearch.mockResolvedValue(undefined)
    mockShouldRefreshMarkers = false
  })

  describe('표시 조건', () => {
    it('shouldRefreshMarkers=false일 때 렌더링되지 않아야 함', async () => {
      mockShouldRefreshMarkers = false

      const SearchHereButton = (await import('@/components/map/SearchHereButton')).default

      const { container } = render(<SearchHereButton onSearch={mockOnSearch} />)

      expect(container.firstChild).toBeNull()
    })

    it('shouldRefreshMarkers=true일 때 버튼이 표시되어야 함', async () => {
      mockShouldRefreshMarkers = true

      const SearchHereButton = (await import('@/components/map/SearchHereButton')).default

      render(<SearchHereButton onSearch={mockOnSearch} />)

      expect(screen.getByRole('button')).toBeInTheDocument()
      expect(screen.getByText(/여기 음식점 보기/i)).toBeInTheDocument()
    })
  })

  describe('클릭 동작', () => {
    it('클릭 시 onSearch 콜백이 호출되어야 함', async () => {
      mockShouldRefreshMarkers = true

      const SearchHereButton = (await import('@/components/map/SearchHereButton')).default

      render(<SearchHereButton onSearch={mockOnSearch} />)

      const button = screen.getByRole('button')
      fireEvent.click(button)

      expect(mockOnSearch).toHaveBeenCalledTimes(1)
    })
  })

  describe('로딩 상태', () => {
    it('isLoading=true일 때 스피너가 표시되어야 함', async () => {
      mockShouldRefreshMarkers = true

      const SearchHereButton = (await import('@/components/map/SearchHereButton')).default

      render(<SearchHereButton onSearch={mockOnSearch} isLoading={true} />)

      const spinnerIcon = document.querySelector('.animate-spin')
      expect(spinnerIcon).toBeInTheDocument()
    })

    it('isLoading=true일 때 버튼이 비활성화되어야 함', async () => {
      mockShouldRefreshMarkers = true

      const SearchHereButton = (await import('@/components/map/SearchHereButton')).default

      render(<SearchHereButton onSearch={mockOnSearch} isLoading={true} />)

      const button = screen.getByRole('button')
      expect(button).toBeDisabled()
    })

    it('isLoading=false일 때 스피너가 애니메이션되지 않아야 함', async () => {
      mockShouldRefreshMarkers = true

      const SearchHereButton = (await import('@/components/map/SearchHereButton')).default

      render(<SearchHereButton onSearch={mockOnSearch} isLoading={false} />)

      const spinnerIcon = document.querySelector('.animate-spin')
      expect(spinnerIcon).not.toBeInTheDocument()
    })
  })

  describe('스타일', () => {
    it('화면 하단 중앙에 위치해야 함', async () => {
      mockShouldRefreshMarkers = true

      const SearchHereButton = (await import('@/components/map/SearchHereButton')).default

      render(<SearchHereButton onSearch={mockOnSearch} />)

      const button = screen.getByRole('button')
      expect(button).toHaveClass('absolute')
      expect(button).toHaveClass('bottom-4')
      expect(button).toHaveClass('left-1/2')
      expect(button).toHaveClass('-translate-x-1/2')
    })

    it('둥근 모서리(rounded-full)를 가져야 함', async () => {
      mockShouldRefreshMarkers = true

      const SearchHereButton = (await import('@/components/map/SearchHereButton')).default

      render(<SearchHereButton onSearch={mockOnSearch} />)

      const button = screen.getByRole('button')
      expect(button).toHaveClass('rounded-full')
    })
  })

  describe('접근성', () => {
    it('버튼에 접근성 레이블이 있어야 함', async () => {
      mockShouldRefreshMarkers = true

      const SearchHereButton = (await import('@/components/map/SearchHereButton')).default

      render(<SearchHereButton onSearch={mockOnSearch} />)

      const button = screen.getByRole('button')
      expect(button).toHaveAttribute('aria-label')
    })
  })
})
