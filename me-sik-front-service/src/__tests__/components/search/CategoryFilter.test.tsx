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

// Mock useMainCategories hook
const mockUseMainCategories = jest.fn()

jest.mock('@/lib/hooks/useRestaurants', () => ({
  useMainCategories: () => mockUseMainCategories(),
}))

const mockMainCategories = [
  { code: 'KOREAN', label: '한식', count: 100 },
  { code: 'JAPANESE', label: '일식', count: 80 },
  { code: 'CHINESE', label: '중식', count: 60 },
  { code: 'WESTERN', label: '양식', count: 40 },
  { code: 'ASIAN', label: '아시안', count: 30 },
  { code: 'CAFE', label: '카페', count: 25 },
  { code: 'MEAT', label: '고기', count: 45 },
  { code: 'SEAFOOD', label: '해산물', count: 35 },
  { code: 'OTHER', label: '기타', count: 15 },
]

describe('CategoryFilter 컴포넌트', () => {
  beforeEach(() => {
    jest.clearAllMocks()
    mockUseMainCategories.mockReturnValue({
      data: mockMainCategories,
      isLoading: false,
      error: null,
    })
  })

  it('대분류 카테고리 목록이 렌더링되어야 한다', async () => {
    const CategoryFilter = (
      await import('@/components/search/CategoryFilter')
    ).default
    render(<CategoryFilter />)

    expect(screen.getByText('전체')).toBeInTheDocument()
    expect(screen.getByText('한식')).toBeInTheDocument()
    expect(screen.getByText('일식')).toBeInTheDocument()
    expect(screen.getByText('중식')).toBeInTheDocument()
    expect(screen.getByText('양식')).toBeInTheDocument()
    expect(screen.getByText('아시안')).toBeInTheDocument()
    expect(screen.getByText('카페')).toBeInTheDocument()
    expect(screen.getByText('고기')).toBeInTheDocument()
    expect(screen.getByText('해산물')).toBeInTheDocument()
    expect(screen.getByText('기타')).toBeInTheDocument()
  })

  it('로딩 중일 때 스켈레톤이 표시되어야 한다', async () => {
    mockUseMainCategories.mockReturnValue({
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

  it('카테고리 클릭 시 onCategoryChange가 code와 함께 호출되어야 한다', async () => {
    const onCategoryChange = jest.fn()
    const CategoryFilter = (
      await import('@/components/search/CategoryFilter')
    ).default
    render(<CategoryFilter onCategoryChange={onCategoryChange} />)

    const koreanTab = screen.getByText('한식')
    fireEvent.click(koreanTab)

    expect(onCategoryChange).toHaveBeenCalledWith('KOREAN')
  })

  it('선택된 카테고리가 code로 하이라이트되어야 한다', async () => {
    const CategoryFilter = (
      await import('@/components/search/CategoryFilter')
    ).default
    render(<CategoryFilter selectedCategory="JAPANESE" />)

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
        selectedCategory="KOREAN"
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

  it('각 대분류 카테고리에 개수가 표시되어야 한다', async () => {
    const CategoryFilter = (
      await import('@/components/search/CategoryFilter')
    ).default
    render(<CategoryFilter showCount />)

    expect(screen.getByText(/100/)).toBeInTheDocument() // 한식
    expect(screen.getByText(/80/)).toBeInTheDocument() // 일식
  })

  it('9개의 대분류 카테고리가 정확한 순서로 표시되어야 한다', async () => {
    const CategoryFilter = (
      await import('@/components/search/CategoryFilter')
    ).default
    render(<CategoryFilter />)

    const tabs = screen.getAllByRole('tab')
    // 전체 + 9개 대분류 = 10개
    expect(tabs).toHaveLength(10)
    expect(tabs[0]).toHaveTextContent('전체')
    expect(tabs[1]).toHaveTextContent('한식')
    expect(tabs[2]).toHaveTextContent('일식')
    expect(tabs[3]).toHaveTextContent('중식')
    expect(tabs[4]).toHaveTextContent('양식')
    expect(tabs[5]).toHaveTextContent('아시안')
    expect(tabs[6]).toHaveTextContent('카페')
    expect(tabs[7]).toHaveTextContent('고기')
    expect(tabs[8]).toHaveTextContent('해산물')
    expect(tabs[9]).toHaveTextContent('기타')
  })
})
