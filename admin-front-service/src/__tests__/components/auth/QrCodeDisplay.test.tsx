import { describe, it, expect } from '@jest/globals'
import { render, screen } from '@testing-library/react'
import { QrCodeDisplay } from '@/components/auth/QrCodeDisplay'

describe('QrCodeDisplay', () => {
  const defaultProps = {
    qrCodeUrl: 'https://example.com/qr.png',
    secret: 'ABCD1234EFGH5678',
  }

  describe('렌더링', () => {
    it('QR 코드 이미지를 렌더링한다', () => {
      render(<QrCodeDisplay {...defaultProps} />)
      const img = screen.getByRole('img', { name: /QR 코드/i })
      expect(img).toBeInTheDocument()
      expect(img).toHaveAttribute('src', defaultProps.qrCodeUrl)
    })

    it('시크릿 키를 표시한다', () => {
      render(<QrCodeDisplay {...defaultProps} />)
      expect(screen.getByText(defaultProps.secret)).toBeInTheDocument()
    })

    it('안내 문구를 표시한다', () => {
      render(<QrCodeDisplay {...defaultProps} />)
      expect(screen.getByText(/Google Authenticator/i)).toBeInTheDocument()
    })
  })

  describe('접근성', () => {
    it('QR 코드 이미지에 alt 텍스트가 있다', () => {
      render(<QrCodeDisplay {...defaultProps} />)
      const img = screen.getByRole('img')
      expect(img).toHaveAttribute('alt')
    })
  })
})
