import { render, screen } from '@testing-library/react'
import { PersonalizedList } from '@/components/recommendation/PersonalizedList'
import {
  mockRecommendedRestaurants,
  mockEmptyRecommendationResponse,
} from '@/lib/mocks/recommendation'

describe('PersonalizedList', () => {
  describe('기본 렌더링', () => {
    it('추천 카드 리스트를 렌더링한다', () => {
      render(<PersonalizedList recommendations={mockRecommendedRestaurants} />)
      expect(screen.getAllByRole('article')).toHaveLength(mockRecommendedRestaurants.length)
    })

    it('각 레스토랑 이름을 표시한다', () => {
      render(<PersonalizedList recommendations={mockRecommendedRestaurants} />)
      mockRecommendedRestaurants.forEach((r) => {
        expect(screen.getByText(r.name)).toBeInTheDocument()
      })
    })
  })

  describe('레이아웃', () => {
    it('기본 레이아웃은 scroll이다', () => {
      render(<PersonalizedList recommendations={mockRecommendedRestaurants} />)
      const container = screen.getByTestId('recommendation-list')
      expect(container).toHaveClass('overflow-x-auto')
    })

    it('grid 레이아웃을 지정할 수 있다', () => {
      render(
        <PersonalizedList
          recommendations={mockRecommendedRestaurants}
          layout="grid"
        />
      )
      const container = screen.getByTestId('recommendation-list')
      expect(container).toHaveClass('grid')
    })

    it('scroll 레이아웃에서는 snap-x 스크롤을 지원한다', () => {
      render(<PersonalizedList recommendations={mockRecommendedRestaurants} />)
      const container = screen.getByTestId('recommendation-list')
      expect(container).toHaveClass('snap-x')
    })
  })

  describe('더 보기 버튼', () => {
    it('showMoreButton이 true면 더 보기 버튼을 표시한다', () => {
      render(
        <PersonalizedList
          recommendations={mockRecommendedRestaurants}
          showMoreButton
          onMoreClick={() => {}}
        />
      )
      expect(screen.getByRole('button', { name: /더 보기|더 많은/ })).toBeInTheDocument()
    })

    it('showMoreButton이 false면 더 보기 버튼을 표시하지 않는다', () => {
      render(
        <PersonalizedList
          recommendations={mockRecommendedRestaurants}
          showMoreButton={false}
        />
      )
      expect(screen.queryByRole('button', { name: /더 보기|더 많은/ })).not.toBeInTheDocument()
    })
  })

  describe('빈 상태', () => {
    it('추천이 없으면 빈 상태 메시지를 표시한다', () => {
      render(<PersonalizedList recommendations={[]} />)
      expect(screen.getByText(/추천할 맛집이 없습니다/)).toBeInTheDocument()
    })

    it('커스텀 빈 상태 메시지를 표시할 수 있다', () => {
      render(
        <PersonalizedList
          recommendations={[]}
          emptyMessage="아직 추천 데이터가 부족해요"
        />
      )
      expect(screen.getByText('아직 추천 데이터가 부족해요')).toBeInTheDocument()
    })
  })

  describe('거리 표시', () => {
    it('showDistance가 true면 각 카드에 거리를 표시한다', () => {
      render(
        <PersonalizedList
          recommendations={mockRecommendedRestaurants}
          showDistance
        />
      )
      const distanceElements = screen.getAllByTestId('distance')
      expect(distanceElements.length).toBeGreaterThan(0)
    })
  })

  describe('로딩 상태', () => {
    it('isLoading이 true면 스켈레톤을 표시한다', () => {
      render(<PersonalizedList recommendations={[]} isLoading />)
      expect(screen.getByLabelText('추천 목록 로딩 중')).toBeInTheDocument()
    })

    it('isLoading이 false면 스켈레톤을 표시하지 않는다', () => {
      render(<PersonalizedList recommendations={mockRecommendedRestaurants} isLoading={false} />)
      expect(screen.queryByRole('status')).not.toBeInTheDocument()
    })
  })

  describe('에러 상태', () => {
    it('error가 있으면 에러 메시지를 표시한다', () => {
      render(
        <PersonalizedList
          recommendations={[]}
          error="추천을 불러오는데 실패했습니다"
        />
      )
      expect(screen.getByText('추천을 불러오는데 실패했습니다')).toBeInTheDocument()
    })
  })

  describe('접근성', () => {
    it('list 역할을 가진다', () => {
      render(<PersonalizedList recommendations={mockRecommendedRestaurants} />)
      expect(screen.getByRole('list')).toBeInTheDocument()
    })

    it('aria-label을 가진다', () => {
      render(<PersonalizedList recommendations={mockRecommendedRestaurants} />)
      expect(screen.getByRole('list')).toHaveAttribute('aria-label', '추천 맛집 목록')
    })
  })
})
