import { describe, it, expect, jest, beforeEach } from '@jest/globals'
import { render, screen, fireEvent } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { RatingInput } from '@/components/review/RatingInput'

const mockOnChange = jest.fn()

const defaultProps = {
  onChange: mockOnChange,
}

describe('RatingInput', () => {
  beforeEach(() => {
    jest.clearAllMocks()
  })

  describe('렌더링', () => {
    it('별 5개가 렌더링된다', () => {
      render(<RatingInput {...defaultProps} />)

      const stars = screen.getAllByRole('radio')
      expect(stars).toHaveLength(5)
    })

    it('role="radiogroup"이 적용된다', () => {
      render(<RatingInput {...defaultProps} />)

      expect(screen.getByRole('radiogroup')).toBeInTheDocument()
    })

    it('aria-label="별점 선택"이 적용된다', () => {
      render(<RatingInput {...defaultProps} />)

      expect(screen.getByRole('radiogroup')).toHaveAttribute('aria-label', '별점 선택')
    })

    it('value가 있으면 해당 별까지 선택 상태로 표시된다', () => {
      render(<RatingInput {...defaultProps} value={3} />)

      const stars = screen.getAllByRole('radio')
      expect(stars[0]).toHaveAttribute('aria-checked', 'true')
      expect(stars[1]).toHaveAttribute('aria-checked', 'true')
      expect(stars[2]).toHaveAttribute('aria-checked', 'true')
      expect(stars[3]).toHaveAttribute('aria-checked', 'false')
      expect(stars[4]).toHaveAttribute('aria-checked', 'false')
    })

    it('showLabel이 true이면 별점 텍스트가 표시된다', () => {
      render(<RatingInput {...defaultProps} value={4} showLabel={true} />)

      expect(screen.getByText('맛있어요')).toBeInTheDocument()
    })

    it('showLabel이 false이면 별점 텍스트가 표시되지 않는다', () => {
      render(<RatingInput {...defaultProps} value={4} showLabel={false} />)

      expect(screen.queryByText('맛있어요')).not.toBeInTheDocument()
    })

    it('showLabel 기본값은 true이다', () => {
      render(<RatingInput {...defaultProps} value={5} />)

      expect(screen.getByText('최고예요!')).toBeInTheDocument()
    })
  })

  describe('클릭 인터랙션', () => {
    it('별 클릭 시 onChange가 호출된다', async () => {
      const user = userEvent.setup()
      render(<RatingInput {...defaultProps} />)

      const stars = screen.getAllByRole('radio')
      await user.click(stars[2]) // 3번째 별 클릭

      expect(mockOnChange).toHaveBeenCalledWith(3)
    })

    it('다른 별 클릭 시 해당 값으로 onChange가 호출된다', async () => {
      const user = userEvent.setup()
      render(<RatingInput {...defaultProps} value={2} />)

      const stars = screen.getAllByRole('radio')
      await user.click(stars[4]) // 5번째 별 클릭

      expect(mockOnChange).toHaveBeenCalledWith(5)
    })
  })

  describe('호버 인터랙션', () => {
    it('별 호버 시 미리보기 상태가 표시된다', async () => {
      const user = userEvent.setup()
      render(<RatingInput {...defaultProps} />)

      const stars = screen.getAllByRole('radio')
      await user.hover(stars[3]) // 4번째 별 호버

      // 호버 상태에서 해당 라벨이 표시되어야 함
      expect(screen.getByText('맛있어요')).toBeInTheDocument()
    })

    it('호버 해제 시 원래 값으로 돌아간다', async () => {
      const user = userEvent.setup()
      render(<RatingInput {...defaultProps} value={2} />)

      const stars = screen.getAllByRole('radio')
      await user.hover(stars[3]) // 4번째 별 호버
      await user.unhover(stars[3]) // 호버 해제

      // 원래 값(2점)의 라벨로 돌아감
      expect(screen.getByText('그저 그래요')).toBeInTheDocument()
    })
  })

  describe('키보드 인터랙션', () => {
    it('ArrowRight 키로 다음 별을 선택할 수 있다', async () => {
      const user = userEvent.setup()
      render(<RatingInput {...defaultProps} value={2} />)

      const radiogroup = screen.getByRole('radiogroup')
      radiogroup.focus()

      await user.keyboard('{ArrowRight}')

      expect(mockOnChange).toHaveBeenCalledWith(3)
    })

    it('ArrowLeft 키로 이전 별을 선택할 수 있다', async () => {
      const user = userEvent.setup()
      render(<RatingInput {...defaultProps} value={3} />)

      const radiogroup = screen.getByRole('radiogroup')
      radiogroup.focus()

      await user.keyboard('{ArrowLeft}')

      expect(mockOnChange).toHaveBeenCalledWith(2)
    })

    it('ArrowRight 키로 5점 이상으로 올라가지 않는다', async () => {
      const user = userEvent.setup()
      render(<RatingInput {...defaultProps} value={5} />)

      const radiogroup = screen.getByRole('radiogroup')
      radiogroup.focus()

      await user.keyboard('{ArrowRight}')

      expect(mockOnChange).not.toHaveBeenCalled()
    })

    it('ArrowLeft 키로 1점 미만으로 내려가지 않는다', async () => {
      const user = userEvent.setup()
      render(<RatingInput {...defaultProps} value={1} />)

      const radiogroup = screen.getByRole('radiogroup')
      radiogroup.focus()

      await user.keyboard('{ArrowLeft}')

      expect(mockOnChange).not.toHaveBeenCalled()
    })

    it('Enter 키로 현재 호버된 별을 선택할 수 있다', async () => {
      const user = userEvent.setup()
      render(<RatingInput {...defaultProps} />)

      const radiogroup = screen.getByRole('radiogroup')
      const stars = screen.getAllByRole('radio')

      // radiogroup에 포커스를 두고 별 위에 호버
      radiogroup.focus()
      await user.hover(stars[2])

      // Enter 키 입력
      await user.keyboard('{Enter}')

      expect(mockOnChange).toHaveBeenCalledWith(3)
    })
  })

  describe('disabled 상태', () => {
    it('disabled일 때 클릭해도 onChange가 호출되지 않는다', async () => {
      const user = userEvent.setup()
      render(<RatingInput {...defaultProps} disabled={true} />)

      const stars = screen.getAllByRole('radio')
      await user.click(stars[2])

      expect(mockOnChange).not.toHaveBeenCalled()
    })

    it('disabled일 때 aria-disabled="true"가 적용된다', () => {
      render(<RatingInput {...defaultProps} disabled={true} />)

      expect(screen.getByRole('radiogroup')).toHaveAttribute('aria-disabled', 'true')
    })
  })

  describe('RATING_LABELS 표시', () => {
    it('1점 선택 시 "별로예요" 라벨이 표시된다', () => {
      render(<RatingInput {...defaultProps} value={1} />)
      expect(screen.getByText('별로예요')).toBeInTheDocument()
    })

    it('2점 선택 시 "그저 그래요" 라벨이 표시된다', () => {
      render(<RatingInput {...defaultProps} value={2} />)
      expect(screen.getByText('그저 그래요')).toBeInTheDocument()
    })

    it('3점 선택 시 "괜찮아요" 라벨이 표시된다', () => {
      render(<RatingInput {...defaultProps} value={3} />)
      expect(screen.getByText('괜찮아요')).toBeInTheDocument()
    })

    it('4점 선택 시 "맛있어요" 라벨이 표시된다', () => {
      render(<RatingInput {...defaultProps} value={4} />)
      expect(screen.getByText('맛있어요')).toBeInTheDocument()
    })

    it('5점 선택 시 "최고예요!" 라벨이 표시된다', () => {
      render(<RatingInput {...defaultProps} value={5} />)
      expect(screen.getByText('최고예요!')).toBeInTheDocument()
    })
  })
})
