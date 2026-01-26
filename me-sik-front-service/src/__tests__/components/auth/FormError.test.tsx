import { describe, it, expect } from '@jest/globals'
import { render, screen } from '@testing-library/react'
import { FormError } from '@/components/auth/FormError'

describe('FormError', () => {
  it('에러 메시지가 없으면 아무것도 렌더링하지 않는다', () => {
    const { container } = render(<FormError message={undefined} />)
    expect(container).toBeEmptyDOMElement()
  })

  it('빈 문자열이면 아무것도 렌더링하지 않는다', () => {
    const { container } = render(<FormError message="" />)
    expect(container).toBeEmptyDOMElement()
  })

  it('에러 메시지를 표시한다', () => {
    render(<FormError message="이메일을 입력해주세요" />)
    expect(screen.getByText('이메일을 입력해주세요')).toBeInTheDocument()
  })

  it('에러 메시지에 error role을 부여한다', () => {
    render(<FormError message="에러 메시지" />)
    expect(screen.getByRole('alert')).toBeInTheDocument()
  })

  it('에러 아이콘을 포함한다', () => {
    render(<FormError message="에러 메시지" />)
    expect(screen.getByTestId('error-icon')).toBeInTheDocument()
  })
})
