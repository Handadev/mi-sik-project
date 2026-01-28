import { render, screen } from '@testing-library/react'
import { ServiceStatusCard, ServiceStatus } from '@/components/dashboard/ServiceStatusCard'

const mockServices: ServiceStatus[] = [
  {
    name: 'User Service',
    status: 'healthy',
    latency: 45,
    lastChecked: '2026-01-28T10:30:00Z',
  },
  {
    name: 'Restaurant Service',
    status: 'healthy',
    latency: 120,
    lastChecked: '2026-01-28T10:30:00Z',
  },
  {
    name: 'Review Service',
    status: 'degraded',
    latency: 350,
    lastChecked: '2026-01-28T10:30:00Z',
  },
  {
    name: 'Crawling Service',
    status: 'unhealthy',
    latency: null,
    lastChecked: '2026-01-28T10:30:00Z',
  },
]

describe('ServiceStatusCard', () => {
  describe('렌더링', () => {
    it('제목을 표시한다', () => {
      render(<ServiceStatusCard services={[]} />)

      expect(screen.getByRole('heading', { name: /서비스 상태/i })).toBeInTheDocument()
    })

    it('서비스 목록을 표시한다', () => {
      render(<ServiceStatusCard services={mockServices} />)

      expect(screen.getByText('User Service')).toBeInTheDocument()
      expect(screen.getByText('Restaurant Service')).toBeInTheDocument()
      expect(screen.getByText('Review Service')).toBeInTheDocument()
      expect(screen.getByText('Crawling Service')).toBeInTheDocument()
    })

    it('서비스가 없을 때 빈 상태 메시지를 표시한다', () => {
      render(<ServiceStatusCard services={[]} />)

      expect(screen.getByText('등록된 서비스가 없습니다')).toBeInTheDocument()
    })
  })

  describe('상태 표시', () => {
    it('healthy 상태를 녹색 배지로 표시한다', () => {
      render(<ServiceStatusCard services={[mockServices[0]]} />)

      const badge = screen.getByText('정상')
      expect(badge).toHaveClass('bg-green-100', 'text-green-700')
    })

    it('degraded 상태를 노란색 배지로 표시한다', () => {
      render(<ServiceStatusCard services={[mockServices[2]]} />)

      const badge = screen.getByText('지연')
      expect(badge).toHaveClass('bg-yellow-100', 'text-yellow-700')
    })

    it('unhealthy 상태를 빨간색 배지로 표시한다', () => {
      render(<ServiceStatusCard services={[mockServices[3]]} />)

      const badge = screen.getByText('오류')
      expect(badge).toHaveClass('bg-red-100', 'text-red-700')
    })
  })

  describe('응답 시간 표시', () => {
    it('응답 시간을 ms 단위로 표시한다', () => {
      render(<ServiceStatusCard services={[mockServices[0]]} />)

      expect(screen.getByText('45ms')).toBeInTheDocument()
    })

    it('응답 시간이 null일 때 - 로 표시한다', () => {
      render(<ServiceStatusCard services={[mockServices[3]]} />)

      expect(screen.getByText('-')).toBeInTheDocument()
    })

    it('응답 시간이 200ms 이상이면 경고 스타일을 적용한다', () => {
      render(<ServiceStatusCard services={[mockServices[2]]} />)

      const latencyElement = screen.getByText('350ms')
      expect(latencyElement).toHaveClass('text-yellow-600')
    })
  })

  describe('접근성', () => {
    it('적절한 테이블 구조를 가진다', () => {
      render(<ServiceStatusCard services={mockServices} />)

      expect(screen.getByRole('table')).toBeInTheDocument()
    })

    it('테이블 헤더를 가진다', () => {
      render(<ServiceStatusCard services={mockServices} />)

      expect(screen.getByRole('columnheader', { name: /서비스/i })).toBeInTheDocument()
      expect(screen.getByRole('columnheader', { name: /상태/i })).toBeInTheDocument()
      expect(screen.getByRole('columnheader', { name: /응답 시간/i })).toBeInTheDocument()
    })

    it('각 상태 배지에 aria-label을 가진다', () => {
      render(<ServiceStatusCard services={mockServices} />)

      expect(screen.getByLabelText('User Service 서비스 상태: 정상')).toBeInTheDocument()
      expect(screen.getByLabelText('Review Service 서비스 상태: 지연')).toBeInTheDocument()
      expect(screen.getByLabelText('Crawling Service 서비스 상태: 오류')).toBeInTheDocument()
    })
  })

  describe('로딩 상태', () => {
    it('로딩 중일 때 스켈레톤을 표시한다', () => {
      render(<ServiceStatusCard services={[]} isLoading />)

      expect(screen.getByTestId('service-status-skeleton')).toBeInTheDocument()
    })

    it('로딩 중일 때 테이블을 표시하지 않는다', () => {
      render(<ServiceStatusCard services={mockServices} isLoading />)

      expect(screen.queryByRole('table')).not.toBeInTheDocument()
    })
  })

  describe('마지막 확인 시간', () => {
    it('마지막 확인 시간을 표시한다', () => {
      render(<ServiceStatusCard services={mockServices} />)

      expect(screen.getByText(/마지막 확인:/i)).toBeInTheDocument()
    })
  })
})
