import { describe, it, expect, jest, beforeEach } from '@jest/globals'
import { render, screen } from '@testing-library/react'
import { Sidebar } from '@/components/layout/Sidebar'

// Mocks
jest.mock('next/navigation', () => ({
  useRouter: () => ({ push: jest.fn() }),
  usePathname: () => '/',
  useSearchParams: () => new URLSearchParams(),
}))

describe('Sidebar', () => {
  beforeEach(() => {
    jest.clearAllMocks()
  })

  describe('렌더링', () => {
    it('카테고리 섹션을 렌더링한다', () => {
      render(<Sidebar />)
      expect(screen.getByText('카테고리')).toBeInTheDocument()
    })

    it('정렬 섹션을 렌더링한다', () => {
      render(<Sidebar />)
      expect(screen.getByText('정렬')).toBeInTheDocument()
    })

    it('필터 섹션을 렌더링한다', () => {
      render(<Sidebar />)
      expect(screen.getByText('필터')).toBeInTheDocument()
    })
  })

  describe('카테고리 필터', () => {
    it('전체, 한식, 중식, 일식, 양식, 카페 옵션을 표시한다', () => {
      render(<Sidebar />)

      expect(screen.getByLabelText('전체')).toBeInTheDocument()
      expect(screen.getByLabelText('한식')).toBeInTheDocument()
      expect(screen.getByLabelText('중식')).toBeInTheDocument()
      expect(screen.getByLabelText('일식')).toBeInTheDocument()
      expect(screen.getByLabelText('양식')).toBeInTheDocument()
      expect(screen.getByLabelText('카페')).toBeInTheDocument()
    })

    it('카테고리가 radio button으로 구현되어 있다', () => {
      render(<Sidebar />)
      const koreanRadio = screen.getByLabelText('한식')
      expect(koreanRadio).toHaveAttribute('type', 'radio')
      expect(koreanRadio).toHaveAttribute('name', 'category')
    })
  })

  describe('정렬 옵션', () => {
    it('거리순, 평점순, 리뷰순 옵션을 표시한다', () => {
      render(<Sidebar />)

      expect(screen.getByLabelText('거리순')).toBeInTheDocument()
      expect(screen.getByLabelText('평점순')).toBeInTheDocument()
      expect(screen.getByLabelText('리뷰순')).toBeInTheDocument()
    })

    it('정렬이 radio button으로 구현되어 있다', () => {
      render(<Sidebar />)
      const ratingRadio = screen.getByLabelText('평점순')
      expect(ratingRadio).toHaveAttribute('type', 'radio')
      expect(ratingRadio).toHaveAttribute('name', 'sort')
    })
  })

  describe('추가 필터', () => {
    it('영업중 필터 체크박스를 표시한다', () => {
      render(<Sidebar />)
      const checkbox = screen.getByLabelText('영업중')
      expect(checkbox).toBeInTheDocument()
      expect(checkbox).toHaveAttribute('type', 'checkbox')
    })

    it('주차가능 필터 체크박스를 표시한다', () => {
      render(<Sidebar />)
      const checkbox = screen.getByLabelText('주차가능')
      expect(checkbox).toBeInTheDocument()
      expect(checkbox).toHaveAttribute('type', 'checkbox')
    })
  })

  describe('접근성', () => {
    it('사이드바에 complementary 역할이 있다', () => {
      render(<Sidebar />)
      expect(screen.getByRole('complementary')).toBeInTheDocument()
    })

    it('필터 그룹에 적절한 heading이 있다', () => {
      render(<Sidebar />)
      expect(screen.getByRole('heading', { name: '카테고리' })).toBeInTheDocument()
      expect(screen.getByRole('heading', { name: '정렬' })).toBeInTheDocument()
      expect(screen.getByRole('heading', { name: '필터' })).toBeInTheDocument()
    })

    it('사이드바에 aria-label이 있다', () => {
      render(<Sidebar />)
      expect(screen.getByRole('complementary')).toHaveAttribute('aria-label')
    })
  })

  describe('반응형', () => {
    it('collapsed prop이 true면 축소된 상태로 렌더링한다', () => {
      const { container } = render(<Sidebar collapsed />)
      expect(container.firstChild).toHaveClass('w-16')
    })

    it('collapsed prop이 false면 확장된 상태로 렌더링한다', () => {
      const { container } = render(<Sidebar collapsed={false} />)
      expect(container.firstChild).toHaveClass('w-64')
    })
  })
})

// Note: 필터 상호작용(URL 파라미터 업데이트)은 E2E 테스트(Playwright)에서 검증
// Jest의 mock hoisting 특성상 동적 router mock이 어려움
