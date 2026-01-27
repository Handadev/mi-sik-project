import { render, screen, fireEvent } from '@testing-library/react'
import { ReviewList } from '@/components/review'
import { mockReviews } from '@/lib/mocks/reviews'

describe('ReviewList', () => {
  const reviews = mockReviews.slice(0, 3)

  describe('기본 렌더링', () => {
    it('리뷰 목록을 렌더링한다', () => {
      render(<ReviewList reviews={reviews} />)
      expect(screen.getByText('맛집탐험가')).toBeInTheDocument()
      expect(screen.getByText('미식가김씨')).toBeInTheDocument()
      expect(screen.getByText('푸드러버')).toBeInTheDocument()
    })

    it('각 리뷰가 ReviewCard로 렌더링된다', () => {
      render(<ReviewList reviews={reviews} />)
      const articles = screen.getAllByRole('article')
      expect(articles).toHaveLength(3)
    })
  })

  describe('정렬 옵션', () => {
    it('정렬 드롭다운이 렌더링된다', () => {
      render(<ReviewList reviews={reviews} sortBy="recent" />)
      expect(screen.getByRole('combobox', { name: /정렬/ })).toBeInTheDocument()
    })

    it('현재 정렬 옵션이 표시된다', () => {
      render(<ReviewList reviews={reviews} sortBy="recent" />)
      expect(screen.getByText('최신순')).toBeInTheDocument()
    })

    it('평점 높은순 옵션을 선택할 수 있다', () => {
      const handleSortChange = jest.fn()
      render(
        <ReviewList reviews={reviews} sortBy="recent" onSortChange={handleSortChange} />
      )

      // select 요소의 값 변경
      fireEvent.change(screen.getByRole('combobox', { name: /정렬/ }), {
        target: { value: 'rating' },
      })

      expect(handleSortChange).toHaveBeenCalledWith('rating')
    })

    it('좋아요순 옵션을 선택할 수 있다', () => {
      const handleSortChange = jest.fn()
      render(
        <ReviewList reviews={reviews} sortBy="recent" onSortChange={handleSortChange} />
      )

      fireEvent.change(screen.getByRole('combobox', { name: /정렬/ }), {
        target: { value: 'likes' },
      })

      expect(handleSortChange).toHaveBeenCalledWith('likes')
    })
  })

  describe('더보기 버튼', () => {
    it('hasMore가 true이고 isLoading이 false일 때 더보기 버튼을 표시한다', () => {
      render(<ReviewList reviews={reviews} hasMore={true} isLoading={false} />)
      expect(screen.getByRole('button', { name: /더보기|더 보기/ })).toBeInTheDocument()
    })

    it('hasMore가 false이면 더보기 버튼을 표시하지 않는다', () => {
      render(<ReviewList reviews={reviews} hasMore={false} />)
      expect(screen.queryByRole('button', { name: /더보기|더 보기/ })).not.toBeInTheDocument()
    })

    it('isLoading이 true이면 더보기 버튼을 표시하지 않는다', () => {
      render(<ReviewList reviews={reviews} hasMore={true} isLoading={true} />)
      expect(screen.queryByRole('button', { name: /더보기|더 보기/ })).not.toBeInTheDocument()
    })

    it('더보기 버튼 클릭 시 onLoadMore가 호출된다', () => {
      const handleLoadMore = jest.fn()
      render(
        <ReviewList reviews={reviews} hasMore={true} onLoadMore={handleLoadMore} />
      )

      fireEvent.click(screen.getByRole('button', { name: /더보기|더 보기/ }))
      expect(handleLoadMore).toHaveBeenCalled()
    })
  })

  describe('Empty State', () => {
    it('리뷰가 없으면 기본 메시지를 표시한다', () => {
      render(<ReviewList reviews={[]} />)
      expect(screen.getByText('아직 리뷰가 없습니다')).toBeInTheDocument()
    })

    it('커스텀 emptyMessage를 표시할 수 있다', () => {
      render(<ReviewList reviews={[]} emptyMessage="첫 리뷰를 작성해보세요!" />)
      expect(screen.getByText('첫 리뷰를 작성해보세요!')).toBeInTheDocument()
    })

    it('리뷰가 없으면 정렬 옵션을 표시하지 않는다', () => {
      render(<ReviewList reviews={[]} />)
      expect(screen.queryByRole('combobox', { name: /정렬/ })).not.toBeInTheDocument()
    })
  })

  describe('Loading State', () => {
    it('isLoading이 true이면 스켈레톤을 표시한다', () => {
      render(<ReviewList reviews={[]} isLoading={true} />)
      const skeletons = screen.getAllByTestId('review-skeleton')
      expect(skeletons.length).toBeGreaterThan(0)
    })

    it('isLoading이 true이고 리뷰가 있으면 리뷰와 스켈레톤을 함께 표시한다', () => {
      render(<ReviewList reviews={reviews} isLoading={true} />)
      expect(screen.getByText('맛집탐험가')).toBeInTheDocument()
      expect(screen.getAllByTestId('review-skeleton').length).toBeGreaterThan(0)
    })
  })

  describe('커스텀 className', () => {
    it('추가 className을 적용할 수 있다', () => {
      render(<ReviewList reviews={reviews} className="custom-class" />)
      const container = screen.getByRole('region', { name: /리뷰/ })
      expect(container).toHaveClass('custom-class')
    })
  })

  describe('접근성', () => {
    it('리뷰 목록이 region 역할을 갖는다', () => {
      render(<ReviewList reviews={reviews} />)
      expect(screen.getByRole('region', { name: /리뷰/ })).toBeInTheDocument()
    })
  })
})
