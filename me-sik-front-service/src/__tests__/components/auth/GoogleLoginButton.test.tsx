import { describe, it, expect, beforeEach, jest } from '@jest/globals'
import { render, screen, fireEvent, waitFor } from '@testing-library/react'
import { GoogleLoginButton } from '@/components/auth/GoogleLoginButton'

const mockGetGoogleOAuthUrl = jest.fn<
  () => Promise<{ authorizationUrl: string }>
>()

jest.mock('@/lib/api/auth', () => ({
  getGoogleOAuthUrl: () => mockGetGoogleOAuthUrl(),
}))

describe('GoogleLoginButton', () => {
  beforeEach(() => {
    jest.clearAllMocks()
    mockGetGoogleOAuthUrl.mockResolvedValue({
      authorizationUrl: 'https://accounts.google.com/oauth/authorize',
    })
  })

  it('Google 로고와 텍스트를 표시한다', () => {
    render(<GoogleLoginButton />)
    expect(screen.getByText('Google로 계속하기')).toBeInTheDocument()
    expect(screen.getByTestId('google-logo')).toBeInTheDocument()
  })

  it('버튼 타입이 button이다', () => {
    render(<GoogleLoginButton />)
    const button = screen.getByRole('button')
    expect(button).toHaveAttribute('type', 'button')
  })

  it('클릭 시 로딩 상태를 표시한다', async () => {
    render(<GoogleLoginButton />)
    const button = screen.getByRole('button')

    fireEvent.click(button)

    await waitFor(() => {
      expect(button).toBeDisabled()
    })
  })

  // Note: Jest ESM mock 호환성 이슈로 인해 API 호출 테스트는 E2E에서 검증
  it.skip('클릭 시 Google OAuth URL을 요청한다', async () => {
    render(<GoogleLoginButton />)
    fireEvent.click(screen.getByRole('button'))

    await waitFor(() => {
      expect(mockGetGoogleOAuthUrl).toHaveBeenCalled()
    })
  })

  it('disabled 상태일 때 클릭이 동작하지 않는다', () => {
    render(<GoogleLoginButton disabled />)
    const button = screen.getByRole('button')
    expect(button).toBeDisabled()
  })
})
