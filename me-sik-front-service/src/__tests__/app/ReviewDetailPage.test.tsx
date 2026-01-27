import { render, screen, fireEvent } from '@testing-library/react'
import { notFound } from 'next/navigation'
import ReviewDetailPage from '@/app/(main)/reviews/[id]/page'

// Mock next/navigation
jest.mock('next/navigation', () => ({
  notFound: jest.fn(),
  useRouter: () => ({
    push: jest.fn(),
    back: jest.fn(),
  }),
}))

// Mock next/link
jest.mock('next/link', () => {
  return function MockLink({ children, href }: { children: React.ReactNode; href: string }) {
    return <a href={href}>{children}</a>
  }
})

// Mock reviews data
jest.mock('@/lib/mocks/reviews', () => ({
  getReviewById: (id: number) => {
    if (id === 1) {
      return {
        id: 1,
        userId: 1,
        restaurantId: 'mock-1',
        rating: 5,
        content:
          '정말 맛있었어요! 오마카세 코스가 정말 훌륭했습니다. 신선한 재료와 셰프의 세심한 손길이 느껴지는 요리였어요. 특히 오토로가 입에서 살살 녹았습니다. 다음에 또 방문하고 싶네요.',
        visitDate: '2026-01-20',
        likeCount: 42,
        isLiked: false,
        images: [
          'https://picsum.photos/seed/food1/400/300',
          'https://picsum.photos/seed/food2/400/300',
          'https://picsum.photos/seed/food3/400/300',
        ],
        user: {
          id: 1,
          nickname: '맛집탐험가',
          profileImage: 'https://picsum.photos/seed/user1/100/100',
        },
        createdAt: '2026-01-21T10:30:00Z',
        updatedAt: '2026-01-21T10:30:00Z',
      }
    }
    if (id === 3) {
      return {
        id: 3,
        userId: 3,
        restaurantId: 'mock-1',
        rating: 5,
        content: '최고의 스시 경험이었습니다. 예약이 어려운 편이지만 그만한 가치가 있어요.',
        visitDate: '2026-01-15',
        likeCount: 28,
        isLiked: false,
        images: [],
        user: {
          id: 3,
          nickname: '푸드러버',
          profileImage: null,
        },
        createdAt: '2026-01-16T09:00:00Z',
        updatedAt: '2026-01-16T09:00:00Z',
      }
    }
    return undefined
  },
}))

describe('ReviewDetailPage', () => {
  beforeEach(() => {
    jest.clearAllMocks()
  })

  describe('페이지 렌더링', () => {
    it('사용자 닉네임을 렌더링한다', async () => {
      const params = Promise.resolve({ id: '1' })
      render(await ReviewDetailPage({ params }))
      expect(screen.getByText('맛집탐험가')).toBeInTheDocument()
    })

    it('리뷰 전체 내용을 렌더링한다 (line-clamp 없음)', async () => {
      const params = Promise.resolve({ id: '1' })
      render(await ReviewDetailPage({ params }))
      const content = screen.getByText(/정말 맛있었어요!/)
      expect(content).toBeInTheDocument()
      expect(content).not.toHaveClass('line-clamp-3')
    })

    it('별점을 표시한다', async () => {
      const params = Promise.resolve({ id: '1' })
      render(await ReviewDetailPage({ params }))
      expect(screen.getByLabelText('평점 5점')).toBeInTheDocument()
    })

    it('방문일을 표시한다', async () => {
      const params = Promise.resolve({ id: '1' })
      render(await ReviewDetailPage({ params }))
      expect(screen.getByText(/방문:/)).toBeInTheDocument()
    })

    it('좋아요 수를 표시한다', async () => {
      const params = Promise.resolve({ id: '1' })
      render(await ReviewDetailPage({ params }))
      expect(screen.getByText('42')).toBeInTheDocument()
    })

    it('작성일을 표시한다', async () => {
      const params = Promise.resolve({ id: '1' })
      render(await ReviewDetailPage({ params }))
      expect(screen.getByText(/2026년 1월 21일/)).toBeInTheDocument()
    })
  })

  describe('이미지 갤러리', () => {
    it('이미지가 있으면 갤러리를 표시한다', async () => {
      const params = Promise.resolve({ id: '1' })
      render(await ReviewDetailPage({ params }))
      const images = screen.getAllByRole('img', { name: /리뷰 이미지/ })
      expect(images.length).toBe(3)
    })

    it('이미지가 없으면 갤러리를 표시하지 않는다', async () => {
      const params = Promise.resolve({ id: '3' })
      render(await ReviewDetailPage({ params }))
      expect(screen.queryByRole('img', { name: /리뷰 이미지/ })).not.toBeInTheDocument()
    })
  })

  describe('액션 버튼', () => {
    it('좋아요 버튼이 렌더링된다', async () => {
      const params = Promise.resolve({ id: '1' })
      render(await ReviewDetailPage({ params }))
      expect(screen.getByRole('button', { name: /좋아요/ })).toBeInTheDocument()
    })

    it('작성자(userId === 1)인 경우 수정/삭제 버튼이 표시된다', async () => {
      const params = Promise.resolve({ id: '1' })
      render(await ReviewDetailPage({ params }))
      expect(screen.getByRole('button', { name: /수정/ })).toBeInTheDocument()
      expect(screen.getByRole('button', { name: /삭제/ })).toBeInTheDocument()
    })

    it('작성자가 아닌 경우 수정/삭제 버튼이 표시되지 않는다', async () => {
      const params = Promise.resolve({ id: '3' }) // userId: 3
      render(await ReviewDetailPage({ params }))
      expect(screen.queryByRole('button', { name: /수정/ })).not.toBeInTheDocument()
      expect(screen.queryByRole('button', { name: /삭제/ })).not.toBeInTheDocument()
    })

    it('더보기(점 3개) 메뉴 버튼이 렌더링된다', async () => {
      const params = Promise.resolve({ id: '1' })
      render(await ReviewDetailPage({ params }))
      expect(screen.getByRole('button', { name: /더보기/ })).toBeInTheDocument()
    })
  })

  describe('네비게이션', () => {
    it('뒤로가기 버튼이 렌더링된다', async () => {
      const params = Promise.resolve({ id: '1' })
      render(await ReviewDetailPage({ params }))
      expect(screen.getByRole('button', { name: /뒤로/ })).toBeInTheDocument()
    })
  })

  describe('404 처리', () => {
    it('존재하지 않는 ID로 접근 시 notFound를 호출한다', async () => {
      const params = Promise.resolve({ id: '999' })

      try {
        await ReviewDetailPage({ params })
      } catch {
        // notFound()는 예외를 throw함
      }

      expect(notFound).toHaveBeenCalled()
    })

    it('잘못된 ID 형식으로 접근 시 notFound를 호출한다', async () => {
      const params = Promise.resolve({ id: 'invalid' })

      try {
        await ReviewDetailPage({ params })
      } catch {
        // notFound()는 예외를 throw함
      }

      expect(notFound).toHaveBeenCalled()
    })
  })

  describe('접근성', () => {
    it('main 요소로 감싸져 있다', async () => {
      const params = Promise.resolve({ id: '1' })
      render(await ReviewDetailPage({ params }))
      expect(screen.getByRole('main')).toBeInTheDocument()
    })

    it('article 요소로 리뷰 컨텐츠가 감싸져 있다', async () => {
      const params = Promise.resolve({ id: '1' })
      render(await ReviewDetailPage({ params }))
      expect(screen.getByRole('article')).toBeInTheDocument()
    })

    it('프로필 이미지가 없으면 닉네임 첫 글자를 표시한다', async () => {
      const params = Promise.resolve({ id: '3' }) // 프로필 이미지 없음
      render(await ReviewDetailPage({ params }))
      expect(screen.getByText('푸')).toBeInTheDocument() // 푸드러버의 첫 글자
    })
  })
})
