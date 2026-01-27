import { describe, it, expect, jest, beforeEach } from '@jest/globals'
import { render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { LikeButton } from '@/components/review/LikeButton'

describe('LikeButton', () => {
  const defaultProps = {
    reviewId: 1,
    initialLiked: false,
    initialCount: 10,
  }

  beforeEach(() => {
    jest.clearAllMocks()
  })

  describe('초기 상태 렌더링', () => {
    it('좋아요하지 않은 상태에서 빈 하트 아이콘을 렌더링한다', () => {
      render(<LikeButton {...defaultProps} />)
      const button = screen.getByRole('button', { name: /좋아요/ })
      expect(button).toHaveAttribute('aria-pressed', 'false')
    })

    it('좋아요한 상태에서 채워진 하트 아이콘을 렌더링한다', () => {
      render(<LikeButton {...defaultProps} initialLiked={true} />)
      const button = screen.getByRole('button', { name: /좋아요 취소/ })
      expect(button).toHaveAttribute('aria-pressed', 'true')
    })

    it('좋아요 수를 표시한다 (showCount=true)', () => {
      render(<LikeButton {...defaultProps} showCount={true} />)
      expect(screen.getByText('10')).toBeInTheDocument()
    })

    it('showCount=false일 때 좋아요 수를 표시하지 않는다', () => {
      render(<LikeButton {...defaultProps} showCount={false} />)
      expect(screen.queryByText('10')).not.toBeInTheDocument()
    })

    it('기본값으로 showCount=true이다', () => {
      render(<LikeButton {...defaultProps} />)
      expect(screen.getByText('10')).toBeInTheDocument()
    })
  })

  describe('클릭 동작', () => {
    it('클릭 시 좋아요 상태가 토글된다', async () => {
      const user = userEvent.setup()
      render(<LikeButton {...defaultProps} />)

      const button = screen.getByRole('button', { name: /좋아요/ })
      expect(button).toHaveAttribute('aria-pressed', 'false')

      await user.click(button)

      await waitFor(() => {
        expect(button).toHaveAttribute('aria-pressed', 'true')
      })
    })

    it('클릭 시 좋아요 수가 증가한다 (좋아요 추가)', async () => {
      const user = userEvent.setup()
      render(<LikeButton {...defaultProps} />)

      await user.click(screen.getByRole('button', { name: /좋아요/ }))

      await waitFor(() => {
        expect(screen.getByText('11')).toBeInTheDocument()
      })
    })

    it('클릭 시 좋아요 수가 감소한다 (좋아요 취소)', async () => {
      const user = userEvent.setup()
      render(<LikeButton {...defaultProps} initialLiked={true} initialCount={10} />)

      await user.click(screen.getByRole('button', { name: /좋아요 취소/ }))

      await waitFor(() => {
        expect(screen.getByText('9')).toBeInTheDocument()
      })
    })
  })

  describe('onToggle 콜백', () => {
    it('클릭 시 onToggle 콜백이 호출된다', async () => {
      const user = userEvent.setup()
      const handleToggle = jest.fn()
      render(<LikeButton {...defaultProps} onToggle={handleToggle} />)

      await user.click(screen.getByRole('button', { name: /좋아요/ }))

      await waitFor(() => {
        expect(handleToggle).toHaveBeenCalledWith(1, true) // reviewId, isLiked
      })
    })

    it('좋아요 취소 시 onToggle에 false가 전달된다', async () => {
      const user = userEvent.setup()
      const handleToggle = jest.fn()
      render(<LikeButton {...defaultProps} initialLiked={true} onToggle={handleToggle} />)

      await user.click(screen.getByRole('button', { name: /좋아요 취소/ }))

      await waitFor(() => {
        expect(handleToggle).toHaveBeenCalledWith(1, false)
      })
    })

    it('onToggle이 없어도 에러 없이 동작한다', async () => {
      const user = userEvent.setup()
      render(<LikeButton {...defaultProps} />)

      await expect(async () => {
        await user.click(screen.getByRole('button', { name: /좋아요/ }))
      }).not.toThrow()
    })
  })

  describe('사이즈 옵션', () => {
    it('size="sm"일 때 작은 버튼으로 렌더링된다', () => {
      render(<LikeButton {...defaultProps} size="sm" />)
      const button = screen.getByRole('button', { name: /좋아요/ })
      expect(button).toHaveClass('h-8')
    })

    it('size="md"일 때 중간 버튼으로 렌더링된다', () => {
      render(<LikeButton {...defaultProps} size="md" />)
      const button = screen.getByRole('button', { name: /좋아요/ })
      expect(button).toHaveClass('h-9')
    })

    it('size="lg"일 때 큰 버튼으로 렌더링된다', () => {
      render(<LikeButton {...defaultProps} size="lg" />)
      const button = screen.getByRole('button', { name: /좋아요/ })
      expect(button).toHaveClass('h-10')
    })

    it('기본 사이즈는 md이다', () => {
      render(<LikeButton {...defaultProps} />)
      const button = screen.getByRole('button', { name: /좋아요/ })
      expect(button).toHaveClass('h-9')
    })
  })

  describe('접근성', () => {
    it('좋아요하지 않은 상태에서 aria-label="좋아요"', () => {
      render(<LikeButton {...defaultProps} />)
      expect(screen.getByRole('button', { name: '좋아요' })).toBeInTheDocument()
    })

    it('좋아요한 상태에서 aria-label="좋아요 취소"', () => {
      render(<LikeButton {...defaultProps} initialLiked={true} />)
      expect(screen.getByRole('button', { name: '좋아요 취소' })).toBeInTheDocument()
    })

    it('aria-pressed 속성이 올바르게 설정된다', () => {
      render(<LikeButton {...defaultProps} initialLiked={false} />)
      const button = screen.getByRole('button', { name: /좋아요/ })
      expect(button).toHaveAttribute('aria-pressed', 'false')
    })

    it('focus-visible 스타일이 적용된다', () => {
      render(<LikeButton {...defaultProps} />)
      const button = screen.getByRole('button', { name: /좋아요/ })
      expect(button).toHaveClass('focus-visible:ring-2')
    })
  })

  describe('커스텀 className', () => {
    it('추가 className을 적용할 수 있다', () => {
      render(<LikeButton {...defaultProps} className="custom-class" />)
      const button = screen.getByRole('button', { name: /좋아요/ })
      expect(button).toHaveClass('custom-class')
    })
  })
})
