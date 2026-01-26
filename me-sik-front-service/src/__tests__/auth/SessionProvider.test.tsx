/**
 * @jest-environment jsdom
 */
import { describe, it, expect, jest, beforeEach } from '@jest/globals'
import { render, screen } from '@testing-library/react'
import React from 'react'

// Mock next-auth/react
jest.mock('next-auth/react', () => ({
  SessionProvider: ({ children }: { children: React.ReactNode }) => (
    <div data-testid="session-provider">{children}</div>
  ),
  useSession: jest.fn(() => ({
    data: null,
    status: 'unauthenticated',
  })),
}))

describe('SessionProvider 설정', () => {
  beforeEach(() => {
    jest.clearAllMocks()
  })

  describe('Providers 컴포넌트', () => {
    it('SessionProvider로 children을 감싸야 한다', async () => {
      const { Providers } = await import('@/app/providers')

      render(
        <Providers>
          <div data-testid="child">Child Content</div>
        </Providers>
      )

      expect(screen.getByTestId('session-provider')).toBeInTheDocument()
      expect(screen.getByTestId('child')).toBeInTheDocument()
    })

    it('클라이언트 컴포넌트로 선언되어야 한다', async () => {
      // Providers 파일이 'use client' 지시어를 포함하는지 확인
      const fs = await import('fs')
      const path = await import('path')

      const filePath = path.join(
        process.cwd(),
        'src/app/providers.tsx'
      )
      const content = fs.readFileSync(filePath, 'utf-8')

      expect(content).toContain("'use client'")
    })
  })
})
