import { render, screen, within } from '@testing-library/react'
import { RecentActivityList, Activity } from '@/components/dashboard/RecentActivityList'

const mockActivities: Activity[] = [
  {
    id: '1',
    type: 'user_signup',
    message: '새로운 사용자가 가입했습니다',
    timestamp: '2026-01-28T10:30:00Z',
    actor: '홍길동',
  },
  {
    id: '2',
    type: 'review_created',
    message: '새로운 리뷰가 등록되었습니다',
    timestamp: '2026-01-28T10:25:00Z',
    actor: '김철수',
  },
  {
    id: '3',
    type: 'report_submitted',
    message: '신고가 접수되었습니다',
    timestamp: '2026-01-28T10:20:00Z',
    actor: '이영희',
  },
  {
    id: '4',
    type: 'restaurant_added',
    message: '새로운 맛집이 등록되었습니다',
    timestamp: '2026-01-28T10:15:00Z',
    actor: '관리자',
  },
]

describe('RecentActivityList', () => {
  describe('렌더링', () => {
    it('제목을 표시한다', () => {
      render(<RecentActivityList activities={[]} />)

      expect(screen.getByRole('heading', { name: /최근 활동/i })).toBeInTheDocument()
    })

    it('활동 목록을 표시한다', () => {
      render(<RecentActivityList activities={mockActivities} />)

      expect(screen.getByText('새로운 사용자가 가입했습니다')).toBeInTheDocument()
      expect(screen.getByText('새로운 리뷰가 등록되었습니다')).toBeInTheDocument()
      expect(screen.getByText('신고가 접수되었습니다')).toBeInTheDocument()
      expect(screen.getByText('새로운 맛집이 등록되었습니다')).toBeInTheDocument()
    })

    it('활동자 이름을 표시한다', () => {
      render(<RecentActivityList activities={mockActivities} />)

      expect(screen.getByText('홍길동')).toBeInTheDocument()
      expect(screen.getByText('김철수')).toBeInTheDocument()
    })

    it('상대 시간을 표시한다', () => {
      render(<RecentActivityList activities={mockActivities} />)

      // 시간 관련 텍스트가 있는지 확인 (정확한 시간은 현재 시간에 따라 달라짐)
      const timeElements = screen.getAllByTestId('activity-time')
      expect(timeElements).toHaveLength(mockActivities.length)
    })

    it('활동이 없을 때 빈 상태 메시지를 표시한다', () => {
      render(<RecentActivityList activities={[]} />)

      expect(screen.getByText('최근 활동이 없습니다')).toBeInTheDocument()
    })
  })

  describe('활동 타입별 아이콘', () => {
    it('user_signup 타입에 사용자 아이콘을 표시한다', () => {
      render(<RecentActivityList activities={[mockActivities[0]]} />)

      expect(screen.getByTestId('activity-icon-user_signup')).toBeInTheDocument()
    })

    it('review_created 타입에 리뷰 아이콘을 표시한다', () => {
      render(<RecentActivityList activities={[mockActivities[1]]} />)

      expect(screen.getByTestId('activity-icon-review_created')).toBeInTheDocument()
    })

    it('report_submitted 타입에 신고 아이콘을 표시한다', () => {
      render(<RecentActivityList activities={[mockActivities[2]]} />)

      expect(screen.getByTestId('activity-icon-report_submitted')).toBeInTheDocument()
    })

    it('restaurant_added 타입에 맛집 아이콘을 표시한다', () => {
      render(<RecentActivityList activities={[mockActivities[3]]} />)

      expect(screen.getByTestId('activity-icon-restaurant_added')).toBeInTheDocument()
    })
  })

  describe('접근성', () => {
    it('활동 목록에 적절한 role을 가진다', () => {
      render(<RecentActivityList activities={mockActivities} />)

      expect(screen.getByRole('list')).toBeInTheDocument()
    })

    it('각 활동 항목에 listitem role을 가진다', () => {
      render(<RecentActivityList activities={mockActivities} />)

      const listItems = screen.getAllByRole('listitem')
      expect(listItems).toHaveLength(mockActivities.length)
    })

    it('시간에 datetime 속성을 가진다', () => {
      render(<RecentActivityList activities={[mockActivities[0]]} />)

      const timeElement = screen.getByTestId('activity-time')
      expect(timeElement).toHaveAttribute('datetime', '2026-01-28T10:30:00Z')
    })
  })

  describe('로딩 상태', () => {
    it('로딩 중일 때 스켈레톤을 표시한다', () => {
      render(<RecentActivityList activities={[]} isLoading />)

      expect(screen.getByTestId('activity-list-skeleton')).toBeInTheDocument()
    })

    it('로딩 중일 때 활동 목록을 표시하지 않는다', () => {
      render(<RecentActivityList activities={mockActivities} isLoading />)

      expect(screen.queryByRole('list')).not.toBeInTheDocument()
    })
  })

  describe('최대 표시 개수', () => {
    it('기본값으로 최대 5개의 활동을 표시한다', () => {
      const manyActivities = Array.from({ length: 10 }, (_, i) => ({
        id: String(i),
        type: 'user_signup' as const,
        message: `활동 ${i}`,
        timestamp: '2026-01-28T10:00:00Z',
        actor: `사용자 ${i}`,
      }))

      render(<RecentActivityList activities={manyActivities} />)

      const listItems = screen.getAllByRole('listitem')
      expect(listItems).toHaveLength(5)
    })

    it('maxItems prop으로 최대 표시 개수를 변경할 수 있다', () => {
      const manyActivities = Array.from({ length: 10 }, (_, i) => ({
        id: String(i),
        type: 'user_signup' as const,
        message: `활동 ${i}`,
        timestamp: '2026-01-28T10:00:00Z',
        actor: `사용자 ${i}`,
      }))

      render(<RecentActivityList activities={manyActivities} maxItems={3} />)

      const listItems = screen.getAllByRole('listitem')
      expect(listItems).toHaveLength(3)
    })
  })
})
