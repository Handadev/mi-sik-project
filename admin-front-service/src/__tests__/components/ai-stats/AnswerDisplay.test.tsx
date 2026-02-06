import { render, screen } from '@testing-library/react'
import { AnswerDisplay } from '@/components/ai-stats/AnswerDisplay'

describe('AnswerDisplay', () => {
  it('답변 텍스트를 표시한다', () => {
    render(<AnswerDisplay answer="분석 결과입니다." />)

    expect(screen.getByText('분석 결과입니다.')).toBeInTheDocument()
  })

  it('처리 시간을 초 단위로 표시한다', () => {
    render(<AnswerDisplay answer="결과" processingTimeMs={9342} />)

    expect(screen.getByText(/9\.3초/)).toBeInTheDocument()
  })

  it('처리 시간이 없으면 처리 시간을 표시하지 않는다', () => {
    render(<AnswerDisplay answer="결과" />)

    expect(screen.queryByText(/초/)).not.toBeInTheDocument()
  })

  it('줄바꿈이 포함된 텍스트를 유지한다', () => {
    render(<AnswerDisplay answer={'첫째 줄\n둘째 줄'} />)

    const answerElement = screen.getByText(/첫째 줄/)
    expect(answerElement).toHaveClass('whitespace-pre-wrap')
  })

  it('답변 아이콘에 aria-hidden이 있다', () => {
    render(<AnswerDisplay answer="결과" />)

    const icon = screen.getByTestId('answer-icon')
    expect(icon).toHaveAttribute('aria-hidden', 'true')
  })
})
