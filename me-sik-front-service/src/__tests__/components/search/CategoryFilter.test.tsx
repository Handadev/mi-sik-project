import { describe, it, expect, jest, beforeEach } from '@jest/globals'
import { render, screen, fireEvent } from '@testing-library/react'

// Mock next/navigation
const mockPush = jest.fn()
const mockSearchParams = new URLSearchParams()

jest.mock('next/navigation', () => ({
  useRouter: () => ({
    push: mockPush,
    replace: jest.fn(),
  }),
  usePathname: () => '/search',
  useSearchParams: () => mockSearchParams,
}))

// Mock useCategories hook
const mockUseCategories = jest.fn()

jest.mock('@/lib/hooks/useRestaurants', () => ({
  useCategories: () => mockUseCategories(),
}))

const mockCategories = [
  { name: '한식', count: 100 },
  { name: '일식', count: 80 },
  { name: '중식', count: 60 },
  { name: '양식', count: 40 },
]

describe('CategoryFilter 컴포넌트', () => {
  beforeEach(() => {
    jest.clearAllMocks()
    mockUseCategories.mockReturnValue({
      data: mockCategories,
      isLoading: false,
      error: null,
    })
  })

  it('카테고리 목록이 렌더링되어야 한다', async () => {
    const CategoryFilter = (
      await import('@/components/search/CategoryFilter')
    ).default
    render(<CategoryFilter />)

    expect(screen.getByText('전체')).toBeInTheDocument()
    expect(screen.getByText('한식')).toBeInTheDocument()
    expect(screen.getByText('일식')).toBeInTheDocument()
    expect(screen.getByText('중식')).toBeInTheDocument()
    expect(screen.getByText('양식')).toBeInTheDocument()
  })

  it('로딩 중일 때 스켈레톤이 표시되어야 한다', async () => {
    mockUseCategories.mockReturnValue({
      data: undefined,
      isLoading: true,
      error: null,
    })

    const CategoryFilter = (
      await import('@/components/search/CategoryFilter')
    ).default
    render(<CategoryFilter />)

    expect(screen.getByTestId('category-skeleton')).toBeInTheDocument()
  })

  it('카테고리 클릭 시 onCategoryChange가 호출되어야 한다', async () => {
    const onCategoryChange = jest.fn()
    const CategoryFilter = (
      await import('@/components/search/CategoryFilter')
    ).default
    render(<CategoryFilter onCategoryChange={onCategoryChange} />)

    const koreanTab = screen.getByText('한식')
    fireEvent.click(koreanTab)

    expect(onCategoryChange).toHaveBeenCalledWith('한식')
  })

  it('선택된 카테고리가 표시되어야 한다', async () => {
    const CategoryFilter = (
      await import('@/components/search/CategoryFilter')
    ).default
    render(<CategoryFilter selectedCategory="일식" />)

    const japaneseTab = screen.getByRole('tab', { name: /일식/i })
    expect(japaneseTab).toHaveAttribute('aria-selected', 'true')
  })

  it('전체 탭 클릭 시 빈 문자열로 호출되어야 한다', async () => {
    const onCategoryChange = jest.fn()
    const CategoryFilter = (
      await import('@/components/search/CategoryFilter')
    ).default
    render(
      <CategoryFilter
        onCategoryChange={onCategoryChange}
        selectedCategory="한식"
      />
    )

    const allTab = screen.getByText('전체')
    fireEvent.click(allTab)

    expect(onCategoryChange).toHaveBeenCalledWith('')
  })

  it('접근성: role=tablist 속성이 있어야 한다', async () => {
    const CategoryFilter = (
      await import('@/components/search/CategoryFilter')
    ).default
    render(<CategoryFilter />)

    expect(screen.getByRole('tablist')).toBeInTheDocument()
  })

  it('각 카테고리에 개수가 표시되어야 한다', async () => {
    const CategoryFilter = (
      await import('@/components/search/CategoryFilter')
    ).default
    render(<CategoryFilter showCount />)

    expect(screen.getByText(/100/)).toBeInTheDocument()
    expect(screen.getByText(/80/)).toBeInTheDocument()
  })
})
