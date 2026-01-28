import { render, screen } from '@testing-library/react'
import {
  RecommendationCard,
  RecommendationCardSkeleton,
} from '@/components/recommendation/RecommendationCard'
import { mockRecommendedRestaurants } from '@/lib/mocks/recommendation'

describe('RecommendationCard', () => {
  const restaurant = mockRecommendedRestaurants[0]

  describe('기본 렌더링', () => {
    it('레스토랑 이름을 렌더링한다', () => {
      render(<RecommendationCard restaurant={restaurant} />)
      expect(screen.getByRole('heading', { name: restaurant.name })).toBeInTheDocument()
    })

    it('카테고리 태그를 렌더링한다', () => {
      render(<RecommendationCard restaurant={restaurant} />)
      expect(screen.getByText('일식')).toBeInTheDocument()
    })

    it('추천 이유 텍스트를 렌더링한다', () => {
      render(<RecommendationCard restaurant={restaurant} />)
      expect(screen.getByText('일식을 자주 드셔서 추천해요')).toBeInTheDocument()
    })

    it('평점을 렌더링한다', () => {
      render(<RecommendationCard restaurant={restaurant} />)
      expect(screen.getByText('4.8')).toBeInTheDocument()
    })
  })

  describe('이미지 렌더링', () => {
    it('이미지 URL이 있으면 이미지를 렌더링한다', () => {
      const restaurantWithImage = {
        ...restaurant,
        imageUrl: 'https://example.com/image.jpg',
      }
      render(<RecommendationCard restaurant={restaurantWithImage} />)
      const img = screen.getByRole('img', { name: /대표 이미지/ })
      expect(img).toBeInTheDocument()
    })

    it('이미지 URL이 없으면 플레이스홀더를 표시한다', () => {
      render(<RecommendationCard restaurant={restaurant} />)
      expect(screen.getByText('이미지')).toBeInTheDocument()
    })
  })

  describe('거리 표시', () => {
    it('showDistance가 true일 때 거리를 표시한다', () => {
      render(<RecommendationCard restaurant={restaurant} showDistance />)
      const distanceEl = screen.getByTestId('distance')
      expect(distanceEl).toHaveTextContent('850m')
    })

    it('showDistance가 false일 때 거리를 표시하지 않는다', () => {
      render(<RecommendationCard restaurant={restaurant} showDistance={false} />)
      expect(screen.queryByTestId('distance')).not.toBeInTheDocument()
    })

    it('1km 이상 거리는 km 단위로 표시한다', () => {
      const farRestaurant = {
        ...mockRecommendedRestaurants[1],
        distance: 1200,
      }
      render(<RecommendationCard restaurant={farRestaurant} showDistance />)
      const distanceEl = screen.getByTestId('distance')
      expect(distanceEl).toHaveTextContent('1.2km')
    })

    it('거리 정보가 없으면 거리를 표시하지 않는다', () => {
      const noDistanceRestaurant = {
        ...restaurant,
        distance: null,
      }
      render(<RecommendationCard restaurant={noDistanceRestaurant} showDistance />)
      expect(screen.queryByTestId('distance')).not.toBeInTheDocument()
    })
  })

  describe('호버 애니메이션', () => {
    it('group 클래스가 적용되어 호버 효과를 지원한다', () => {
      render(<RecommendationCard restaurant={restaurant} />)
      const card = screen.getByRole('article')
      expect(card).toHaveClass('group')
    })
  })

  describe('링크 동작', () => {
    it('레스토랑 상세 페이지로 링크된다', () => {
      render(<RecommendationCard restaurant={restaurant} />)
      const link = screen.getByRole('link')
      expect(link).toHaveAttribute('href', `/restaurants/${restaurant.id}`)
    })
  })

  describe('접근성', () => {
    it('article 역할을 가진다', () => {
      render(<RecommendationCard restaurant={restaurant} />)
      expect(screen.getByRole('article')).toBeInTheDocument()
    })

    it('aria-label로 레스토랑 이름을 제공한다', () => {
      render(<RecommendationCard restaurant={restaurant} />)
      const article = screen.getByRole('article')
      expect(article).toHaveAttribute('aria-label', `${restaurant.name} 추천 카드`)
    })
  })

  describe('스타일링', () => {
    it('추가 className을 적용할 수 있다', () => {
      render(<RecommendationCard restaurant={restaurant} className="custom-class" />)
      expect(screen.getByRole('article')).toHaveClass('custom-class')
    })
  })
})

describe('RecommendationCardSkeleton', () => {
  it('스켈레톤 UI를 렌더링한다', () => {
    render(<RecommendationCardSkeleton />)
    expect(screen.getByRole('status')).toBeInTheDocument()
    expect(screen.getByLabelText('추천 카드 로딩 중')).toBeInTheDocument()
  })

  it('이미지 스켈레톤을 표시한다', () => {
    render(<RecommendationCardSkeleton />)
    expect(screen.getByTestId('image-skeleton')).toBeInTheDocument()
  })

  it('텍스트 스켈레톤을 표시한다', () => {
    render(<RecommendationCardSkeleton />)
    expect(screen.getByTestId('title-skeleton')).toBeInTheDocument()
    expect(screen.getByTestId('reason-skeleton')).toBeInTheDocument()
  })
})
