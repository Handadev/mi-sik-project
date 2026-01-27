import { render, screen, fireEvent, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { FavoriteButton } from '@/components/restaurant/FavoriteButton'

// Mock sonner toast
jest.mock('sonner', () => ({
  toast: {
    success: jest.fn(),
    error: jest.fn(),
  },
}))

import { toast } from 'sonner'

describe('FavoriteButton', () => {
  const mockRestaurantId = 'test-restaurant-1'

  beforeEach(() => {
    jest.clearAllMocks()
  })

  describe('기본 렌더링', () => {
    it('즐겨찾기 버튼이 렌더링된다', () => {
      render(<FavoriteButton restaurantId={mockRestaurantId} />)
      expect(
        screen.getByRole('button', { name: '즐겨찾기 추가' })
      ).toBeInTheDocument()
    })

    it('초기 상태가 false일 때 빈 하트 아이콘이 표시된다', () => {
      render(
        <FavoriteButton restaurantId={mockRestaurantId} initialFavorited={false} />
      )
      const button = screen.getByRole('button', { name: '즐겨찾기 추가' })
      expect(button).toHaveAttribute('aria-pressed', 'false')
    })

    it('초기 상태가 true일 때 채워진 하트 아이콘이 표시된다', () => {
      render(
        <FavoriteButton restaurantId={mockRestaurantId} initialFavorited={true} />
      )
      const button = screen.getByRole('button', { name: '즐겨찾기 해제' })
      expect(button).toHaveAttribute('aria-pressed', 'true')
    })
  })

  describe('토글 동작', () => {
    it('클릭 시 상태가 토글된다', async () => {
      render(<FavoriteButton restaurantId={mockRestaurantId} />)
      const button = screen.getByRole('button', { name: '즐겨찾기 추가' })

      await userEvent.click(button)

      expect(button).toHaveAttribute('aria-pressed', 'true')
      expect(button).toHaveAccessibleName('즐겨찾기 해제')
    })

    it('두 번 클릭하면 원래 상태로 돌아온다', async () => {
      render(<FavoriteButton restaurantId={mockRestaurantId} />)
      const button = screen.getByRole('button', { name: '즐겨찾기 추가' })

      await userEvent.click(button)
      await userEvent.click(button)

      expect(button).toHaveAttribute('aria-pressed', 'false')
    })
  })

  describe('onToggle 콜백', () => {
    it('클릭 시 onToggle이 호출된다', async () => {
      const handleToggle = jest.fn().mockResolvedValue(undefined)
      render(
        <FavoriteButton
          restaurantId={mockRestaurantId}
          onToggle={handleToggle}
        />
      )

      await userEvent.click(screen.getByRole('button'))

      expect(handleToggle).toHaveBeenCalledWith(mockRestaurantId, true)
    })

    it('onToggle이 Promise를 반환하면 완료될 때까지 대기한다', async () => {
      let resolvePromise: () => void
      const handleToggle = jest.fn().mockImplementation(
        () =>
          new Promise<void>((resolve) => {
            resolvePromise = resolve
          })
      )

      render(
        <FavoriteButton
          restaurantId={mockRestaurantId}
          onToggle={handleToggle}
        />
      )

      const button = screen.getByRole('button')
      await userEvent.click(button)

      // Promise 해결
      resolvePromise!()

      await waitFor(() => {
        expect(handleToggle).toHaveBeenCalled()
      })
    })

    it('onToggle 실패 시 상태가 롤백된다', async () => {
      const handleToggle = jest
        .fn()
        .mockRejectedValue(new Error('Network error'))
      render(
        <FavoriteButton
          restaurantId={mockRestaurantId}
          initialFavorited={false}
          onToggle={handleToggle}
        />
      )

      const button = screen.getByRole('button')
      await userEvent.click(button)

      // 롤백 확인
      await waitFor(() => {
        expect(button).toHaveAttribute('aria-pressed', 'false')
      })
    })
  })

  describe('Toast 메시지', () => {
    it('즐겨찾기 추가 시 성공 토스트가 표시된다', async () => {
      render(
        <FavoriteButton restaurantId={mockRestaurantId} initialFavorited={false} />
      )

      await userEvent.click(screen.getByRole('button'))

      await waitFor(() => {
        expect(toast.success).toHaveBeenCalledWith('즐겨찾기에 추가했습니다')
      })
    })

    it('즐겨찾기 해제 시 성공 토스트가 표시된다', async () => {
      render(
        <FavoriteButton restaurantId={mockRestaurantId} initialFavorited={true} />
      )

      await userEvent.click(screen.getByRole('button'))

      await waitFor(() => {
        expect(toast.success).toHaveBeenCalledWith('즐겨찾기에서 제거했습니다')
      })
    })

    it('실패 시 에러 토스트가 표시된다', async () => {
      const handleToggle = jest
        .fn()
        .mockRejectedValue(new Error('Network error'))
      render(
        <FavoriteButton
          restaurantId={mockRestaurantId}
          onToggle={handleToggle}
        />
      )

      await userEvent.click(screen.getByRole('button'))

      await waitFor(() => {
        expect(toast.error).toHaveBeenCalledWith('오류가 발생했습니다')
      })
    })
  })

  describe('접근성', () => {
    it('적절한 aria-label이 있다', () => {
      render(<FavoriteButton restaurantId={mockRestaurantId} />)
      expect(
        screen.getByRole('button', { name: '즐겨찾기 추가' })
      ).toBeInTheDocument()
    })

    it('aria-pressed 속성이 올바르게 설정된다', () => {
      render(
        <FavoriteButton restaurantId={mockRestaurantId} initialFavorited={true} />
      )
      expect(screen.getByRole('button')).toHaveAttribute('aria-pressed', 'true')
    })

    it('focus-visible 스타일이 적용된다', () => {
      render(<FavoriteButton restaurantId={mockRestaurantId} />)
      const button = screen.getByRole('button')
      // focus-visible:ring-2 클래스가 적용되어야 함
      expect(button).toHaveClass('focus-visible:ring-2')
    })
  })

  describe('이벤트 전파', () => {
    it('클릭 이벤트가 상위로 전파되지 않는다', async () => {
      const parentClick = jest.fn()
      render(
        <div onClick={parentClick}>
          <FavoriteButton restaurantId={mockRestaurantId} />
        </div>
      )

      await userEvent.click(screen.getByRole('button'))

      expect(parentClick).not.toHaveBeenCalled()
    })
  })

  describe('커스텀 className', () => {
    it('추가 className을 적용할 수 있다', () => {
      render(
        <FavoriteButton restaurantId={mockRestaurantId} className="custom-class" />
      )
      expect(screen.getByRole('button')).toHaveClass('custom-class')
    })
  })
})
