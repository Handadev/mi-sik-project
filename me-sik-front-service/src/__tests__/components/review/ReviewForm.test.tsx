import { describe, it, expect, jest, beforeEach } from '@jest/globals'
import { render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { ReviewForm } from '@/components/review/ReviewForm'

const mockOnSubmit = jest.fn<() => Promise<void>>().mockResolvedValue(undefined)
const mockOnCancel = jest.fn()

const defaultProps = {
  restaurantId: 'restaurant-123',
  restaurantName: '맛있는 식당',
  onSubmit: mockOnSubmit,
  onCancel: mockOnCancel,
  isSubmitting: false,
}

describe('ReviewForm', () => {
  beforeEach(() => {
    jest.clearAllMocks()
  })

  describe('렌더링', () => {
    it('음식점 이름이 표시된다', () => {
      render(<ReviewForm {...defaultProps} />)

      expect(screen.getByText('맛있는 식당')).toBeInTheDocument()
    })

    it('별점 입력 컴포넌트가 렌더링된다', () => {
      render(<ReviewForm {...defaultProps} />)

      expect(screen.getByRole('radiogroup', { name: '별점 선택' })).toBeInTheDocument()
    })

    it('리뷰 내용 입력 필드가 렌더링된다', () => {
      render(<ReviewForm {...defaultProps} />)

      expect(screen.getByLabelText(/리뷰 내용/i)).toBeInTheDocument()
    })

    it('방문일 입력 필드가 렌더링된다', () => {
      render(<ReviewForm {...defaultProps} />)

      expect(screen.getByLabelText(/방문일/i)).toBeInTheDocument()
    })

    it('제출 버튼이 렌더링된다', () => {
      render(<ReviewForm {...defaultProps} />)

      expect(screen.getByRole('button', { name: /리뷰 등록/i })).toBeInTheDocument()
    })

    it('취소 버튼이 렌더링된다', () => {
      render(<ReviewForm {...defaultProps} />)

      expect(screen.getByRole('button', { name: /취소/i })).toBeInTheDocument()
    })

    it('이미지 업로드 영역이 렌더링된다', () => {
      render(<ReviewForm {...defaultProps} />)

      expect(screen.getByText(/이미지 업로드/i)).toBeInTheDocument()
    })
  })

  describe('폼 검증', () => {
    it('별점 없이 제출하면 에러를 표시한다', async () => {
      const user = userEvent.setup()
      render(<ReviewForm {...defaultProps} />)

      // 내용만 입력
      const contentInput = screen.getByLabelText(/리뷰 내용/i)
      await user.type(contentInput, '정말 맛있는 음식이었습니다!')

      // 제출 버튼 클릭
      const submitButton = screen.getByRole('button', { name: /리뷰 등록/i })
      await user.click(submitButton)

      await waitFor(() => {
        expect(screen.getByText(/별점을 선택해주세요/i)).toBeInTheDocument()
      })
    })

    it('리뷰 내용이 10자 미만이면 에러를 표시한다', async () => {
      const user = userEvent.setup()
      render(<ReviewForm {...defaultProps} />)

      // 별점 선택
      const stars = screen.getAllByRole('radio')
      await user.click(stars[3])

      // 짧은 내용 입력
      const contentInput = screen.getByLabelText(/리뷰 내용/i)
      await user.type(contentInput, '맛있다')

      // 제출 버튼 클릭
      const submitButton = screen.getByRole('button', { name: /리뷰 등록/i })
      await user.click(submitButton)

      await waitFor(() => {
        expect(screen.getByText(/10자 이상/i)).toBeInTheDocument()
      })
    })

    it('리뷰 내용이 1000자를 초과하면 에러를 표시한다', async () => {
      const user = userEvent.setup()
      render(<ReviewForm {...defaultProps} />)

      // 별점 선택
      const stars = screen.getAllByRole('radio')
      await user.click(stars[3])

      // 긴 내용 입력 (1001자)
      const contentInput = screen.getByLabelText(/리뷰 내용/i)
      const longText = '가'.repeat(1001)
      await user.type(contentInput, longText)

      // 제출 버튼 클릭
      const submitButton = screen.getByRole('button', { name: /리뷰 등록/i })
      await user.click(submitButton)

      await waitFor(() => {
        expect(screen.getByText(/1000자 이하/i)).toBeInTheDocument()
      })
    })

    it('유효한 데이터로 제출하면 onSubmit이 호출된다', async () => {
      const user = userEvent.setup()
      render(<ReviewForm {...defaultProps} />)

      // 별점 선택
      const stars = screen.getAllByRole('radio')
      await user.click(stars[3]) // 4점

      // 내용 입력
      const contentInput = screen.getByLabelText(/리뷰 내용/i)
      await user.type(contentInput, '정말 맛있는 음식이었습니다. 강추!')

      // 제출 버튼 클릭
      const submitButton = screen.getByRole('button', { name: /리뷰 등록/i })
      await user.click(submitButton)

      await waitFor(() => {
        expect(mockOnSubmit).toHaveBeenCalledWith(
          expect.objectContaining({
            rating: 4,
            content: '정말 맛있는 음식이었습니다. 강추!',
          })
        )
      })
    })
  })

  describe('취소 버튼', () => {
    it('취소 버튼 클릭 시 onCancel이 호출된다', async () => {
      const user = userEvent.setup()
      render(<ReviewForm {...defaultProps} />)

      const cancelButton = screen.getByRole('button', { name: /취소/i })
      await user.click(cancelButton)

      expect(mockOnCancel).toHaveBeenCalled()
    })

    it('onCancel이 없으면 취소 버튼이 렌더링되지 않는다', () => {
      const { onCancel, ...propsWithoutCancel } = defaultProps
      render(<ReviewForm {...propsWithoutCancel} />)

      expect(screen.queryByRole('button', { name: /취소/i })).not.toBeInTheDocument()
    })
  })

  describe('isSubmitting 상태', () => {
    it('isSubmitting이 true이면 제출 버튼이 비활성화된다', () => {
      render(<ReviewForm {...defaultProps} isSubmitting={true} />)

      const submitButton = screen.getByRole('button', { name: /등록 중/i })
      expect(submitButton).toBeDisabled()
    })

    it('isSubmitting이 true이면 로딩 텍스트가 표시된다', () => {
      render(<ReviewForm {...defaultProps} isSubmitting={true} />)

      expect(screen.getByText(/등록 중/i)).toBeInTheDocument()
    })

    it('isSubmitting이 true이면 별점 입력이 비활성화된다', () => {
      render(<ReviewForm {...defaultProps} isSubmitting={true} />)

      const radiogroup = screen.getByRole('radiogroup')
      expect(radiogroup).toHaveAttribute('aria-disabled', 'true')
    })
  })

  describe('방문일 입력', () => {
    it('방문일을 선택할 수 있다', async () => {
      const user = userEvent.setup()
      render(<ReviewForm {...defaultProps} />)

      const dateInput = screen.getByLabelText(/방문일/i)
      await user.type(dateInput, '2026-01-20')

      expect(dateInput).toHaveValue('2026-01-20')
    })

    it('방문일은 선택사항이다', async () => {
      const user = userEvent.setup()
      render(<ReviewForm {...defaultProps} />)

      // 별점 선택
      const stars = screen.getAllByRole('radio')
      await user.click(stars[3])

      // 내용 입력 (방문일 미입력)
      const contentInput = screen.getByLabelText(/리뷰 내용/i)
      await user.type(contentInput, '정말 맛있는 음식이었습니다. 강추!')

      // 제출 버튼 클릭
      const submitButton = screen.getByRole('button', { name: /리뷰 등록/i })
      await user.click(submitButton)

      await waitFor(() => {
        expect(mockOnSubmit).toHaveBeenCalled()
      })
    })
  })

  describe('글자 수 표시', () => {
    it('입력된 글자 수가 표시된다', async () => {
      const user = userEvent.setup()
      render(<ReviewForm {...defaultProps} />)

      const contentInput = screen.getByLabelText(/리뷰 내용/i)
      await user.type(contentInput, '테스트 내용입니다')

      expect(screen.getByText(/9\/1000/)).toBeInTheDocument()
    })
  })
})
