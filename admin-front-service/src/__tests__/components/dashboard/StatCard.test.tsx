import { render, screen } from '@testing-library/react'
import { StatCard } from '@/components/dashboard/StatCard'

describe('StatCard', () => {
  describe('렌더링', () => {
    it('제목을 표시한다', () => {
      render(<StatCard title="총 사용자" value={1234} />)

      expect(screen.getByText('총 사용자')).toBeInTheDocument()
    })

    it('숫자 값을 포맷팅하여 표시한다', () => {
      render(<StatCard title="총 사용자" value={1234567} />)

      expect(screen.getByText('1,234,567')).toBeInTheDocument()
    })

    it('아이콘을 표시한다', () => {
      render(<StatCard title="총 사용자" value={100} icon="users" />)

      expect(screen.getByTestId('stat-icon-users')).toBeInTheDocument()
    })

    it('변화율을 표시한다 (양수)', () => {
      render(<StatCard title="총 사용자" value={100} change={12.5} />)

      expect(screen.getByText('+12.5%')).toBeInTheDocument()
    })

    it('변화율을 표시한다 (음수)', () => {
      render(<StatCard title="총 사용자" value={100} change={-5.2} />)

      expect(screen.getByText('-5.2%')).toBeInTheDocument()
    })

    it('변화율이 0이면 표시하지 않는다', () => {
      render(<StatCard title="총 사용자" value={100} change={0} />)

      expect(screen.queryByText('%')).not.toBeInTheDocument()
    })
  })

  describe('스타일링', () => {
    it('양수 변화율은 녹색으로 표시한다', () => {
      render(<StatCard title="총 사용자" value={100} change={12.5} />)

      const changeElement = screen.getByText('+12.5%')
      expect(changeElement).toHaveClass('text-green-600')
    })

    it('음수 변화율은 빨간색으로 표시한다', () => {
      render(<StatCard title="총 사용자" value={100} change={-5.2} />)

      const changeElement = screen.getByText('-5.2%')
      expect(changeElement).toHaveClass('text-red-600')
    })
  })

  describe('접근성', () => {
    it('적절한 heading 구조를 가진다', () => {
      render(<StatCard title="총 사용자" value={100} />)

      expect(screen.getByRole('heading', { level: 3 })).toHaveTextContent('총 사용자')
    })

    it('변화율에 aria-label을 제공한다', () => {
      render(<StatCard title="총 사용자" value={100} change={12.5} />)

      const changeElement = screen.getByText('+12.5%')
      expect(changeElement).toHaveAttribute('aria-label', '전월 대비 12.5% 증가')
    })

    it('음수 변화율에 적절한 aria-label을 제공한다', () => {
      render(<StatCard title="총 사용자" value={100} change={-5.2} />)

      const changeElement = screen.getByText('-5.2%')
      expect(changeElement).toHaveAttribute('aria-label', '전월 대비 5.2% 감소')
    })
  })

  describe('아이콘 타입', () => {
    it('users 아이콘을 렌더링한다', () => {
      render(<StatCard title="총 사용자" value={100} icon="users" />)
      expect(screen.getByTestId('stat-icon-users')).toBeInTheDocument()
    })

    it('store 아이콘을 렌더링한다', () => {
      render(<StatCard title="총 맛집" value={100} icon="store" />)
      expect(screen.getByTestId('stat-icon-store')).toBeInTheDocument()
    })

    it('message-square 아이콘을 렌더링한다', () => {
      render(<StatCard title="총 리뷰" value={100} icon="message-square" />)
      expect(screen.getByTestId('stat-icon-message-square')).toBeInTheDocument()
    })

    it('flag 아이콘을 렌더링한다', () => {
      render(<StatCard title="신고 건수" value={100} icon="flag" />)
      expect(screen.getByTestId('stat-icon-flag')).toBeInTheDocument()
    })
  })

  describe('로딩 상태', () => {
    it('로딩 중일 때 스켈레톤을 표시한다', () => {
      render(<StatCard title="총 사용자" value={0} isLoading />)

      expect(screen.getByTestId('stat-card-skeleton')).toBeInTheDocument()
    })

    it('로딩 중일 때 값을 표시하지 않는다', () => {
      render(<StatCard title="총 사용자" value={1234} isLoading />)

      expect(screen.queryByText('1,234')).not.toBeInTheDocument()
    })
  })
})
