import { describe, it, expect, jest, beforeEach } from '@jest/globals'
import { render, screen, fireEvent, act } from '@testing-library/react'

// Mock useRouter
const mockPush = jest.fn()
const mockSearchParams = new URLSearchParams()

jest.mock('next/navigation', () => ({
  useRouter: () => ({
    push: mockPush,
    replace: jest.fn(),
    prefetch: jest.fn(),
  }),
  usePathname: () => '/search',
  useSearchParams: () => mockSearchParams,
}))

describe('SearchBar 컴포넌트', () => {
  beforeEach(() => {
    jest.clearAllMocks()
    jest.useFakeTimers()
  })

  afterEach(() => {
    jest.useRealTimers()
  })

  it('검색 입력 필드가 렌더링되어야 한다', async () => {
    const SearchBar = (await import('@/components/search/SearchBar')).default
    render(<SearchBar />)

    expect(
      screen.getByPlaceholderText(/검색어를 입력/i)
    ).toBeInTheDocument()
  })

  it('검색어를 입력할 수 있어야 한다', async () => {
    const SearchBar = (await import('@/components/search/SearchBar')).default
    render(<SearchBar />)

    const input = screen.getByPlaceholderText(/검색어를 입력/i)
    fireEvent.change(input, { target: { value: '맛집' } })

    expect(input).toHaveValue('맛집')
  })

  it('debounce가 적용되어야 한다 (300ms)', async () => {
    const onSearch = jest.fn()
    const SearchBar = (await import('@/components/search/SearchBar')).default
    render(<SearchBar onSearch={onSearch} />)

    const input = screen.getByPlaceholderText(/검색어를 입력/i)

    await act(async () => {
      fireEvent.change(input, { target: { value: '한식' } })
    })

    // 300ms 전에는 호출되지 않아야 함
    expect(onSearch).not.toHaveBeenCalled()

    // 300ms 후에 호출되어야 함
    await act(async () => {
      jest.advanceTimersByTime(300)
    })

    expect(onSearch).toHaveBeenCalledWith('한식')
  })

  it('Enter 키로 즉시 검색할 수 있어야 한다', async () => {
    const onSearch = jest.fn()
    const SearchBar = (await import('@/components/search/SearchBar')).default
    render(<SearchBar onSearch={onSearch} />)

    const input = screen.getByPlaceholderText(/검색어를 입력/i)

    await act(async () => {
      fireEvent.change(input, { target: { value: '스시' } })
      fireEvent.keyDown(input, { key: 'Enter', code: 'Enter' })
    })

    expect(onSearch).toHaveBeenCalledWith('스시')
  })

  it('2자 미만 입력은 무시해야 한다', async () => {
    const onSearch = jest.fn()
    const SearchBar = (await import('@/components/search/SearchBar')).default
    render(<SearchBar onSearch={onSearch} />)

    const input = screen.getByPlaceholderText(/검색어를 입력/i)

    await act(async () => {
      fireEvent.change(input, { target: { value: '한' } })
      jest.advanceTimersByTime(300)
    })

    expect(onSearch).not.toHaveBeenCalled()
  })

  it('클리어 버튼이 입력이 있을 때만 표시되어야 한다', async () => {
    const SearchBar = (await import('@/components/search/SearchBar')).default
    render(<SearchBar />)

    // 초기에는 클리어 버튼이 없어야 함
    expect(screen.queryByRole('button', { name: /지우기|clear/i })).not.toBeInTheDocument()

    const input = screen.getByPlaceholderText(/검색어를 입력/i)
    fireEvent.change(input, { target: { value: '테스트' } })

    // 입력 후에는 클리어 버튼이 있어야 함
    expect(screen.getByRole('button', { name: /지우기|clear/i })).toBeInTheDocument()
  })

  it('클리어 버튼 클릭 시 입력이 지워져야 한다', async () => {
    const SearchBar = (await import('@/components/search/SearchBar')).default
    render(<SearchBar />)

    const input = screen.getByPlaceholderText(/검색어를 입력/i)
    fireEvent.change(input, { target: { value: '테스트' } })

    const clearButton = screen.getByRole('button', { name: /지우기|clear/i })
    fireEvent.click(clearButton)

    expect(input).toHaveValue('')
  })

  it('접근성: searchbox 역할이 있어야 한다', async () => {
    const SearchBar = (await import('@/components/search/SearchBar')).default
    render(<SearchBar />)

    expect(screen.getByRole('searchbox')).toBeInTheDocument()
  })

  it('접근성: 검색 입력 필드에 semantic label이 연결되어야 한다', async () => {
    const SearchBar = (await import('@/components/search/SearchBar')).default
    render(<SearchBar />)

    const input = screen.getByRole('searchbox')
    expect(input).toHaveAttribute('id', 'search-input')

    const label = document.querySelector('label[for="search-input"]')
    expect(label).toBeInTheDocument()
    expect(label).toHaveTextContent('검색')
  })
})
