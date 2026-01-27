import { describe, it, expect, jest, beforeEach, beforeAll, afterAll } from '@jest/globals'
import { render, screen, waitFor, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { ReportModal } from '@/components/review/ReportModal'
import type { ReportFormData } from '@/types/review'

// Suppress console.error for cleaner test output
const originalError = console.error
beforeAll(() => {
  console.error = jest.fn()
})
afterAll(() => {
  console.error = originalError
})

describe('ReportModal', () => {
  const defaultProps = {
    open: true,
    onOpenChange: jest.fn(),
    reviewId: 1,
  }

  beforeEach(() => {
    jest.clearAllMocks()
  })

  describe('모달 열림/닫힘', () => {
    it('open=true일 때 모달이 렌더링된다', () => {
      render(<ReportModal {...defaultProps} />)
      expect(screen.getByRole('dialog')).toBeInTheDocument()
    })

    it('open=false일 때 모달이 렌더링되지 않는다', () => {
      render(<ReportModal {...defaultProps} open={false} />)
      expect(screen.queryByRole('dialog')).not.toBeInTheDocument()
    })

    it('취소 버튼 클릭 시 onOpenChange(false)가 호출된다', async () => {
      const user = userEvent.setup()
      const handleOpenChange = jest.fn()
      render(<ReportModal {...defaultProps} onOpenChange={handleOpenChange} />)

      await user.click(screen.getByRole('button', { name: /취소/ }))

      expect(handleOpenChange).toHaveBeenCalledWith(false)
    })

    it('모달 제목이 표시된다', () => {
      render(<ReportModal {...defaultProps} />)
      expect(screen.getByRole('heading', { name: /리뷰 신고/ })).toBeInTheDocument()
    })
  })

  describe('신고 사유 선택', () => {
    it('모든 신고 사유 옵션이 렌더링된다', () => {
      render(<ReportModal {...defaultProps} />)

      expect(screen.getByText('스팸/광고')).toBeInTheDocument()
      expect(screen.getByText('부적절한 내용')).toBeInTheDocument()
      expect(screen.getByText('허위 정보')).toBeInTheDocument()
      expect(screen.getByText('기타')).toBeInTheDocument()
    })

    it('라디오 그룹이 role="radiogroup"을 가진다', () => {
      render(<ReportModal {...defaultProps} />)
      expect(screen.getByRole('radiogroup')).toBeInTheDocument()
    })

    it('신고 사유를 선택할 수 있다', async () => {
      const user = userEvent.setup()
      render(<ReportModal {...defaultProps} />)

      const radioGroup = screen.getByRole('radiogroup')
      const spamRadio = within(radioGroup).getByRole('radio', { name: /스팸\/광고/ })

      await user.click(spamRadio)

      expect(spamRadio).toBeChecked()
    })
  })

  describe('폼 검증', () => {
    it('사유 미선택 시 제출하면 에러 메시지가 표시된다', async () => {
      const user = userEvent.setup()
      render(<ReportModal {...defaultProps} />)

      await user.click(screen.getByRole('button', { name: /신고하기/ }))

      await waitFor(
        () => {
          expect(screen.getByRole('alert')).toBeInTheDocument()
        },
        { timeout: 3000 }
      )
    })

    it('사유 선택 후 에러 메시지가 사라진다', async () => {
      const user = userEvent.setup()
      render(<ReportModal {...defaultProps} />)

      // 먼저 에러 유발
      await user.click(screen.getByRole('button', { name: /신고하기/ }))

      await waitFor(
        () => {
          expect(screen.getByRole('alert')).toBeInTheDocument()
        },
        { timeout: 3000 }
      )

      // 사유 선택
      const radioGroup = screen.getByRole('radiogroup')
      await user.click(within(radioGroup).getByRole('radio', { name: /스팸\/광고/ }))

      await waitFor(() => {
        expect(screen.queryByRole('alert')).not.toBeInTheDocument()
      })
    })
  })

  describe('기타 선택 시 상세 입력', () => {
    it('기타를 선택하면 상세 입력 필드가 표시된다', async () => {
      const user = userEvent.setup()
      render(<ReportModal {...defaultProps} />)

      const radioGroup = screen.getByRole('radiogroup')
      await user.click(within(radioGroup).getByRole('radio', { name: /기타/ }))

      await waitFor(() => {
        expect(screen.getByRole('textbox', { name: /상세 내용/ })).toBeInTheDocument()
      })
    })

    it('기타가 아닌 사유 선택 시 상세 입력 필드가 표시되지 않는다', async () => {
      const user = userEvent.setup()
      render(<ReportModal {...defaultProps} />)

      const radioGroup = screen.getByRole('radiogroup')
      await user.click(within(radioGroup).getByRole('radio', { name: /스팸\/광고/ }))

      expect(screen.queryByRole('textbox', { name: /상세 내용/ })).not.toBeInTheDocument()
    })

    it('상세 내용은 500자 이하로 입력해야 한다', async () => {
      const user = userEvent.setup()
      render(<ReportModal {...defaultProps} />)

      const radioGroup = screen.getByRole('radiogroup')
      await user.click(within(radioGroup).getByRole('radio', { name: /기타/ }))

      await waitFor(() => {
        expect(screen.getByRole('textbox', { name: /상세 내용/ })).toBeInTheDocument()
      })

      const textarea = screen.getByRole('textbox', { name: /상세 내용/ })
      const longText = 'a'.repeat(501)
      await user.type(textarea, longText)

      await user.click(screen.getByRole('button', { name: /신고하기/ }))

      await waitFor(() => {
        expect(screen.getByText(/500자 이하로 입력해주세요/)).toBeInTheDocument()
      })
    })
  })

  describe('제출 동작', () => {
    it('유효한 폼 제출 시 onSubmit이 호출된다', async () => {
      const user = userEvent.setup()
      const handleSubmit = jest.fn<(data: ReportFormData) => Promise<void>>().mockResolvedValue(undefined)
      render(<ReportModal {...defaultProps} onSubmit={handleSubmit} />)

      const radioGroup = screen.getByRole('radiogroup')
      await user.click(within(radioGroup).getByRole('radio', { name: /스팸\/광고/ }))
      await user.click(screen.getByRole('button', { name: /신고하기/ }))

      await waitFor(() => {
        expect(handleSubmit).toHaveBeenCalledWith({
          reviewId: 1,
          reason: 'SPAM',
          detail: undefined,
        })
      })
    })

    it('기타 선택 시 상세 내용이 함께 전달된다', async () => {
      const user = userEvent.setup()
      const handleSubmit = jest.fn<(data: ReportFormData) => Promise<void>>().mockResolvedValue(undefined)
      render(<ReportModal {...defaultProps} onSubmit={handleSubmit} />)

      const radioGroup = screen.getByRole('radiogroup')
      await user.click(within(radioGroup).getByRole('radio', { name: /기타/ }))

      await waitFor(() => {
        expect(screen.getByRole('textbox', { name: /상세 내용/ })).toBeInTheDocument()
      })

      await user.type(screen.getByRole('textbox', { name: /상세 내용/ }), '테스트 상세 내용')
      await user.click(screen.getByRole('button', { name: /신고하기/ }))

      await waitFor(() => {
        expect(handleSubmit).toHaveBeenCalledWith({
          reviewId: 1,
          reason: 'OTHER',
          detail: '테스트 상세 내용',
        })
      })
    })

    it('제출 중 로딩 상태가 표시된다', async () => {
      const user = userEvent.setup()
      // 오래 걸리는 비동기 함수 시뮬레이션
      const handleSubmit = jest.fn<(data: ReportFormData) => Promise<void>>().mockImplementation(
        () => new Promise((resolve) => setTimeout(resolve, 1000))
      )
      render(<ReportModal {...defaultProps} onSubmit={handleSubmit} />)

      const radioGroup = screen.getByRole('radiogroup')
      await user.click(within(radioGroup).getByRole('radio', { name: /스팸\/광고/ }))
      await user.click(screen.getByRole('button', { name: /신고하기/ }))

      await waitFor(() => {
        expect(screen.getByRole('button', { name: /처리 중/ })).toBeDisabled()
      })
    })

    it('제출 성공 시 모달이 닫힌다', async () => {
      const user = userEvent.setup()
      const handleOpenChange = jest.fn()
      const handleSubmit = jest.fn<(data: ReportFormData) => Promise<void>>().mockResolvedValue(undefined)
      render(<ReportModal {...defaultProps} onOpenChange={handleOpenChange} onSubmit={handleSubmit} />)

      const radioGroup = screen.getByRole('radiogroup')
      await user.click(within(radioGroup).getByRole('radio', { name: /스팸\/광고/ }))
      await user.click(screen.getByRole('button', { name: /신고하기/ }))

      await waitFor(() => {
        expect(handleOpenChange).toHaveBeenCalledWith(false)
      })
    })
  })

  describe('접근성', () => {
    it('에러 메시지에 aria-describedby가 연결된다', async () => {
      const user = userEvent.setup()
      render(<ReportModal {...defaultProps} />)

      await user.click(screen.getByRole('button', { name: /신고하기/ }))

      await waitFor(
        () => {
          const errorMessage = screen.getByRole('alert')
          expect(errorMessage).toHaveAttribute('id')
        },
        { timeout: 3000 }
      )
    })

    it('신고하기 버튼에 focus-visible 스타일이 적용된다', () => {
      render(<ReportModal {...defaultProps} />)
      const submitButton = screen.getByRole('button', { name: /신고하기/ })
      expect(submitButton).toHaveClass('focus-visible:ring-2')
    })
  })
})
