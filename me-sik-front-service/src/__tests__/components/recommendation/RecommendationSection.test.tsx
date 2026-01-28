import { render, screen } from '@testing-library/react'
import {
  RecommendationSection,
  RecommendationSectionSkeleton,
} from '@/components/recommendation/RecommendationSection'

describe('RecommendationSection', () => {
  describe('기본 렌더링', () => {
    it('섹션 제목을 렌더링한다', () => {
      render(
        <RecommendationSection title="맛집 추천">
          <div>내용</div>
        </RecommendationSection>
      )
      expect(screen.getByRole('heading', { name: '맛집 추천' })).toBeInTheDocument()
    })

    it('children을 렌더링한다', () => {
      render(
        <RecommendationSection title="테스트">
          <div data-testid="child">자식 요소</div>
        </RecommendationSection>
      )
      expect(screen.getByTestId('child')).toBeInTheDocument()
    })

    it('설명 텍스트가 있으면 렌더링한다', () => {
      render(
        <RecommendationSection
          title="추천"
          description="AI가 분석한 맞춤 추천입니다"
        >
          <div>내용</div>
        </RecommendationSection>
      )
      expect(screen.getByText('AI가 분석한 맞춤 추천입니다')).toBeInTheDocument()
    })

    it('사용자 이름이 있으면 개인화 제목을 표시한다', () => {
      render(
        <RecommendationSection title="을 위한 맛집 추천" userName="홍길동">
          <div>내용</div>
        </RecommendationSection>
      )
      expect(
        screen.getByRole('heading', { name: '홍길동을 위한 맛집 추천' })
      ).toBeInTheDocument()
    })
  })

  describe('접근성', () => {
    it('region 역할을 가진다', () => {
      render(
        <RecommendationSection title="추천">
          <div>내용</div>
        </RecommendationSection>
      )
      expect(screen.getByRole('region')).toBeInTheDocument()
    })

    it('aria-labelledby로 제목과 연결된다', () => {
      render(
        <RecommendationSection title="추천">
          <div>내용</div>
        </RecommendationSection>
      )
      const region = screen.getByRole('region')
      const heading = screen.getByRole('heading')
      expect(region).toHaveAttribute('aria-labelledby', heading.id)
    })
  })

  describe('스타일링', () => {
    it('추가 className을 적용할 수 있다', () => {
      render(
        <RecommendationSection title="추천" className="custom-class">
          <div>내용</div>
        </RecommendationSection>
      )
      expect(screen.getByRole('region')).toHaveClass('custom-class')
    })
  })
})

describe('RecommendationSectionSkeleton', () => {
  it('스켈레톤 UI를 렌더링한다', () => {
    render(<RecommendationSectionSkeleton />)
    expect(screen.getByRole('status')).toBeInTheDocument()
    expect(screen.getByLabelText('추천 섹션 로딩 중')).toBeInTheDocument()
  })

  it('제목 스켈레톤을 표시한다', () => {
    render(<RecommendationSectionSkeleton />)
    expect(screen.getByTestId('title-skeleton')).toBeInTheDocument()
  })

  it('카드 스켈레톤들을 표시한다', () => {
    render(<RecommendationSectionSkeleton count={3} />)
    const cardSkeletons = screen.getAllByTestId('card-skeleton')
    expect(cardSkeletons).toHaveLength(3)
  })
})
