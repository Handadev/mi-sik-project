import { render, screen, fireEvent } from '@testing-library/react'
import { ReviewCard } from '@/components/review'
import { mockReviews } from '@/lib/mocks/reviews'

describe('ReviewCard', () => {
  const review = mockReviews[0] // 맛집탐험가의 리뷰 (5점, 이미지 3장)

  describe('기본 렌더링', () => {
    it('사용자 닉네임을 렌더링한다', () => {
      render(<ReviewCard review={review} />)
      expect(screen.getByText('맛집탐험가')).toBeInTheDocument()
    })

    it('프로필 이미지가 있으면 Avatar 컴포넌트가 렌더링된다', () => {
      render(<ReviewCard review={review} />)
      // Avatar 컴포넌트가 렌더링됨 (data-slot="avatar")
      const avatar = document.querySelector('[data-slot="avatar"]')
      expect(avatar).toBeInTheDocument()
    })

    it('프로필 이미지가 없으면 닉네임 첫 글자를 표시한다', () => {
      const reviewWithoutImage = {
        ...review,
        user: { ...review.user, profileImage: null },
      }
      render(<ReviewCard review={reviewWithoutImage} />)
      expect(screen.getByText('맛')).toBeInTheDocument() // 맛집탐험가의 첫 글자
    })

    it('리뷰 내용을 렌더링한다', () => {
      render(<ReviewCard review={review} />)
      expect(screen.getByText(/정말 맛있었어요!/)).toBeInTheDocument()
    })
  })

  describe('별점 표시', () => {
    it('5점 리뷰는 별 5개가 채워진다', () => {
      render(<ReviewCard review={review} />)
      const ratingLabel = screen.getByLabelText('평점 5점')
      expect(ratingLabel).toBeInTheDocument()
    })

    it('3점 리뷰는 별 3개가 채워진다', () => {
      const threeStarReview = mockReviews[4] // 3점 리뷰
      render(<ReviewCard review={threeStarReview} />)
      const ratingLabel = screen.getByLabelText('평점 3점')
      expect(ratingLabel).toBeInTheDocument()
    })

    it('4점 리뷰는 별 4개가 채워진다', () => {
      const fourStarReview = mockReviews[1] // 4점 리뷰
      render(<ReviewCard review={fourStarReview} />)
      const ratingLabel = screen.getByLabelText('평점 4점')
      expect(ratingLabel).toBeInTheDocument()
    })
  })

  describe('이미지 표시', () => {
    it('이미지가 있으면 썸네일을 표시한다', () => {
      render(<ReviewCard review={review} />)
      const images = screen.getAllByRole('img', { name: /리뷰 이미지/ })
      expect(images.length).toBeGreaterThan(0)
    })

    it('최대 3장까지만 표시한다', () => {
      const reviewWith5Images = {
        ...review,
        images: [
          'https://example.com/1.jpg',
          'https://example.com/2.jpg',
          'https://example.com/3.jpg',
          'https://example.com/4.jpg',
          'https://example.com/5.jpg',
        ],
      }
      render(<ReviewCard review={reviewWith5Images} />)
      const images = screen.getAllByRole('img', { name: /리뷰 이미지/ })
      expect(images.length).toBe(3)
    })

    it('이미지가 없으면 이미지 영역을 표시하지 않는다', () => {
      const reviewWithoutImages = mockReviews[2] // 이미지 없는 리뷰
      render(<ReviewCard review={reviewWithoutImages} />)
      expect(screen.queryByRole('img', { name: /리뷰 이미지/ })).not.toBeInTheDocument()
    })
  })

  describe('방문일 표시', () => {
    it('방문일을 포맷하여 표시한다', () => {
      render(<ReviewCard review={review} />)
      // "방문: 2026년 1월 20일" 형식으로 표시
      expect(screen.getByText(/방문:/)).toBeInTheDocument()
    })

    it('방문일이 없으면 표시하지 않는다', () => {
      const reviewWithoutVisitDate = {
        ...review,
        visitDate: null,
      }
      render(<ReviewCard review={reviewWithoutVisitDate} />)
      expect(screen.queryByText(/방문:/)).not.toBeInTheDocument()
    })
  })

  describe('좋아요 표시', () => {
    it('좋아요 수를 표시한다', () => {
      render(<ReviewCard review={review} />)
      expect(screen.getByText('42')).toBeInTheDocument()
    })

    it('좋아요 버튼이 렌더링된다', () => {
      render(<ReviewCard review={review} />)
      expect(screen.getByRole('button', { name: /좋아요/ })).toBeInTheDocument()
    })

    it('좋아요 버튼 클릭 시 onLikeClick이 호출된다', () => {
      const handleLike = jest.fn()
      render(<ReviewCard review={review} onLikeClick={handleLike} />)

      fireEvent.click(screen.getByRole('button', { name: /좋아요/ }))
      expect(handleLike).toHaveBeenCalledWith(1) // review.id
    })

    it('onLikeClick이 없을 때 클릭해도 에러가 발생하지 않는다', () => {
      render(<ReviewCard review={review} />)
      expect(() => {
        fireEvent.click(screen.getByRole('button', { name: /좋아요/ }))
      }).not.toThrow()
    })

    it('isLiked가 true면 좋아요 버튼이 활성 상태이다', () => {
      const likedReview = mockReviews[1] // isLiked: true
      render(<ReviewCard review={likedReview} />)
      const likeButton = screen.getByRole('button', { name: /좋아요/ })
      expect(likeButton).toHaveAttribute('aria-pressed', 'true')
    })

    it('isLiked가 false면 좋아요 버튼이 비활성 상태이다', () => {
      render(<ReviewCard review={review} />) // isLiked: false
      const likeButton = screen.getByRole('button', { name: /좋아요/ })
      expect(likeButton).toHaveAttribute('aria-pressed', 'false')
    })
  })

  describe('접근성', () => {
    it('article 요소로 렌더링되어 시맨틱 구조를 갖는다', () => {
      render(<ReviewCard review={review} />)
      expect(screen.getByRole('article')).toBeInTheDocument()
    })

    it('별점에 적절한 aria-label이 있다', () => {
      render(<ReviewCard review={review} />)
      expect(screen.getByLabelText('평점 5점')).toBeInTheDocument()
    })

    it('좋아요 버튼에 aria-pressed 속성이 있다', () => {
      render(<ReviewCard review={review} />)
      const likeButton = screen.getByRole('button', { name: /좋아요/ })
      expect(likeButton).toHaveAttribute('aria-pressed')
    })
  })

  describe('커스텀 className', () => {
    it('추가 className을 적용할 수 있다', () => {
      render(<ReviewCard review={review} className="custom-class" />)
      expect(screen.getByRole('article')).toHaveClass('custom-class')
    })
  })

  describe('리뷰 내용 줄 제한', () => {
    it('line-clamp-3 클래스가 적용된다', () => {
      render(<ReviewCard review={review} />)
      const content = screen.getByText(/정말 맛있었어요!/)
      expect(content).toHaveClass('line-clamp-3')
    })
  })
})
